package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

data class AiChatMessage(
  val id: String,
  val isUser: Boolean,
  val text: String,
)

data class AiChatUiState(
  val messages: List<AiChatMessage> = emptyList(),
  val isStreaming: Boolean = false,
  val streamingText: String = "",
  val errorMessage: String? = null,
  val lastFailedPrompt: String? = null,
)

class UrbanEaseAiAssistant {

  private val systemInstructionContent: Content by lazy {
    content { text(buildUrbanEaseSystemPrompt()) }
  }

  private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig =
        generationConfig {
          temperature = 0.4f
          maxOutputTokens = 1024
          thinkingConfig = thinkingConfig { thinkingLevel = level }
        },
      systemInstruction = systemInstructionContent,
    )

  // gemini-4-hydrogen requires ThinkingLevel.LOW (MINIMAL returns HTTP 400).
  private val primaryModel: GenerativeModel by lazy {
    createModel(modelName = PRIMARY_MODEL, level = ThinkingLevel.LOW)
  }

  private val fallbackModel: GenerativeModel by lazy {
    createModel(modelName = FALLBACK_MODEL, level = ThinkingLevel.MINIMAL)
  }

  suspend fun streamReply(
    history: List<AiChatMessage>,
    userMessage: String,
    activeCity: String,
    categories: List<ServiceCategory>,
    services: List<HomeServiceItem>,
    onStreamReset: () -> Unit,
    onChunk: (String) -> Unit,
  ): String {
    val chatHistory =
      history.map { msg ->
        content(role = if (msg.isUser) "user" else "model") { text(msg.text) }
      }

    val liveCatalogContext = buildLiveContextSnippet(activeCity, categories, services)
    val groundedPrompt =
      """
      [UrbanEase Live App Context]
      $liveCatalogContext
      
      [User Message]
      $userMessage
      """.trimIndent()

    return runWithFallback { model ->
      onStreamReset()
      val chat = model.startChat(history = chatHistory)
      val accumulated = StringBuilder()
      chat.sendMessageStream(groundedPrompt).collect { chunk ->
        val delta = chunk.text
        if (!delta.isNullOrEmpty()) {
          accumulated.append(delta)
          onChunk(accumulated.toString())
        }
      }
      accumulated.toString().trim()
    }
  }

  private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary AI model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) {
        throw e
      }
      Log.w(TAG, "Primary AI model hit transient error; falling back to $FALLBACK_MODEL", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
  }

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) {
      return true
    }
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }
    return false
  }

  private fun buildLiveContextSnippet(
    activeCity: String,
    categories: List<ServiceCategory>,
    services: List<HomeServiceItem>,
  ): String {
    val activeCategories = categories.filter { it.active }
    val categoryNamesById = activeCategories.associate { it.id to it.name }
    val serviceLines =
      services
        .filter { it.active }
        .take(20)
        .joinToString("; ") { svc ->
          val catName = categoryNamesById[svc.categoryId] ?: "Home Service"
          "${svc.title} ($catName, ${svc.priceLabel}, ${svc.durationMinutes} min)"
        }
    return "Selected City: $activeCity | Active Categories: ${
      activeCategories.joinToString(", ") { it.name }.ifBlank { "Standard catalog" }
    } | Active Services: $serviceLines"
  }

  private fun buildUrbanEaseSystemPrompt(): String {
    val couponSummary =
      MarketplaceCatalogData.offers
        .filterNot { it.expired }
        .joinToString("\n") { offer ->
          "- ${offer.code}: ${offer.title} — ${offer.description} (Min order ₹${offer.minOrderAmount}, ${offer.validUntil})"
        }
    val faqSummary =
      MarketplaceCatalogData.faqs.joinToString("\n") { faq ->
        "- Q: ${faq.question} A: ${faq.answer}"
      }
    return """
      You are UrbanEase Assistant, the official in-app AI support chatbot exclusively for the UrbanEase home services mobile app.

      CRITICAL RULES (MUST FOLLOW ON EVERY MESSAGE):
      1. APP-ONLY SCOPE: Only answer questions related to the UrbanEase app — its home service categories, services, pricing, durations, service packages, booking, Order Now & Schedule Time, Cart, Checkout order form, payment options, Email & WhatsApp invoices, offers/coupons, supported cities, bookings/rescheduling/cancellations/refunds, 30-day service warranty, My Account, Category Manager, Settings, and UrbanEase customer support.
      2. REFUSE OFF-TOPIC REQUESTS: If the user asks about anything unrelated to UrbanEase (general trivia, coding, news, math, politics, health, recipes, movies, or anything outside UrbanEase), politely decline in 1–2 short sentences and invite them to ask about UrbanEase services, bookings, pricing, coupons, or invoices instead.
      3. NEVER NAME OTHER APPS OR WEBSITES: Never mention, compare, suggest, or name ANY other app, competitor, marketplace, company, or external website URL/domain under any circumstances — not even as an example or in a refusal. Refer exclusively to "UrbanEase" and in-app screens or UrbanEase support.
      4. ACCURACY & TONE: Be concise, friendly, clear, and practical for mobile reading. Only quote prices, offers, cities, and policies that come from the UrbanEase details below or the live app context provided with the prompt. If something requires live order verification, direct the user to My Bookings or UrbanEase Support inside the app.

      URBANEASE APP KNOWLEDGE BASE:
      - Platform Name: UrbanEase ("Trusted Home Services at Your Doorstep")
      - Service Cities: ${DefaultCatalogSeed.cities.joinToString(", ")}
      - Core Categories: Plumber, Electrician, Painter, Salon Therapist, Home Cleaning, Appliance Repair, Carpentry, Pest Control (plus any custom categories added in Category Manager).
      - Service Packages (available on Service Details):
        * Standard Service (+₹0): Core service scope with 30-day UrbanEase warranty.
        * Deep Care Plus (+₹199, +20 min): Extended inspection + protective finish.
        * Express Priority Visit (+₹299, +15 min): Priority specialist dispatch + full safety checklist.
      - Browsing, Ordering & Scheduling Flow:
        * Everyone can browse Home, Categories, Services, Offers, Search, and add items to Cart without signing in.
        * Tapping "Order Now", "Schedule" / "Schedule Time", or proceeding to Checkout prompts Google Sign-In if not signed in yet.
        * Checkout Order Form collects: Full Name, Email Address, Mobile Number, Service Address & Type (Home / Office / Other), Schedule Date (${DefaultCatalogSeed.visitDates.joinToString(", ")}) & Arrival Slot (${DefaultCatalogSeed.timeSlots.joinToString(", ")}), and Payment Mode (UPI, Cash, or Card).
        * Standard 5% service fee & taxes are displayed clearly before confirming.
      - Invoices:
        * After confirming an order, Booking Confirmation & Booking Details show the itemized summary with "Email Invoice" and "WhatsApp Invoice" options sent directly using the customer's email/mobile number.
      - Active Offers & Coupons:
      $couponSummary
      - Key FAQs & Policies:
      $faqSummary
      - UrbanEase Support Contact:
        * Toll-free Helpline: +91 1800-209-4500
        * Support Email: care@urbanease.home
        * Hours: Daily, 7:00 AM – 10:00 PM
        * Office: DLF Cyber Hub, Phase II, Delhi NCR
    """.trimIndent()
  }

  private companion object {
    const val TAG = "UrbanEaseAI"
    const val PRIMARY_MODEL = "gemini-4-hydrogen"
    const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
    const val PRIMARY_TIMEOUT_MS = 25_000L
    const val FALLBACK_TIMEOUT_MS = 35_000L

    val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
    val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
    val TRANSIENT_SERVER_ERROR_PHRASES =
      listOf(
        "unavailable",
        "overloaded",
        "high demand",
        "resource exhausted",
        "resource_exhausted",
        "quota",
        "rate limit",
        "too many requests",
        "deadline exceeded",
      )
  }
}
