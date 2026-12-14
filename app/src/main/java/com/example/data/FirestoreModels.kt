package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class CategoryIconKey(val label: String) {
  PLUMBING("Plumbing"),
  ELECTRICAL("Electrical"),
  PAINTING("Painting"),
  SALON("Salon & Spa"),
  CLEANING("Cleaning"),
  APPLIANCE("Appliances"),
  CARPENTRY("Carpentry"),
  PEST_CONTROL("Pest Control"),
  CUSTOM("Custom");

  companion object {
    fun fromRaw(raw: String): CategoryIconKey =
      entries.firstOrNull { it.name == raw } ?: CUSTOM
  }
}

enum class CategoryGroup(val displayName: String) {
  REPAIR("Home Repair"),
  BEAUTY("Salon & Spa"),
  CLEANING("Cleaning"),
  RENOVATION("Painting & Wood"),
  OTHER("Other");

  companion object {
    fun fromRaw(raw: String): CategoryGroup =
      entries.firstOrNull { it.name == raw } ?: OTHER
  }
}

enum class BookingStatus(val label: String) {
  SCHEDULED("Scheduled"),
  CONFIRMED("Confirmed"),
  COMPLETED("Completed"),
  CANCELLED("Cancelled");

  companion object {
    fun fromRaw(raw: String): BookingStatus =
      entries.firstOrNull { it.name == raw } ?: SCHEDULED
  }
}

enum class DarkThemeMode(val label: String) {
  SYSTEM("System Default"),
  LIGHT("Light"),
  DARK("Dark");

  companion object {
    fun fromRaw(raw: String): DarkThemeMode =
      entries.firstOrNull { it.name == raw } ?: LIGHT
  }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "UrbanEase Member",
  val email: String = "",
  val city: String = "Delhi NCR",
  val address: String? = null,
  val savedAddresses: List<String> = emptyList(),
  val phone: String? = null,
  val notificationsEnabled: Boolean = true,
  val darkThemeMode: String = DarkThemeMode.LIGHT.name,
  val crmStage: String = "Active",
  val crmNotes: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val themeModeEnum: DarkThemeMode
    get() = DarkThemeMode.fromRaw(darkThemeMode)
}

@Keep
@IgnoreExtraProperties
data class StorefrontConfig(
  @DocumentId val id: String = "main",
  val brandName: String = "UrbanEase",
  val tagline: String = "Home Services Marketplace",
  val heroHeading: String = "Home Services, Made Easy",
  val heroSubtitle: String =
    "Browse verified plumbers, electricians, painters, cleaners & salon pros — order right away or schedule your preferred arrival time.",
  val announcementText: String? = "Flat 20% Off your first booking with code WELCOME20",
  val announcementActive: Boolean = false,
  val primaryColorHex: String = "#6E42C1",
  val defaultThemeMode: String = DarkThemeMode.LIGHT.name,
  val enabledPaymentMethods: List<String> = listOf("UPI", "Cash", "Card"),
  val taxPercent: Long = 5L,
  val enabledCities: List<String> =
    listOf("Delhi NCR", "Bengaluru", "Mumbai", "Hyderabad", "Pune", "Chennai"),
  val supportPhone: String = "+91 1800-209-4500",
  val supportEmail: String = "care@urbanease.home",
  val supportHours: String = "Mon - Sun, 7:00 AM - 10:00 PM",
  val supportHq: String = "Tower B, DLF Cyber Hub, Gurugram, Delhi NCR",
  val aboutHeadline: String = "About UrbanEase",
  val aboutBody: String =
    "We make doorstep home maintenance, deep cleaning, and salon wellness effortless with background-verified experts and fixed rate cards.",
  val showOffersSection: Boolean = true,
  val showReviewsSection: Boolean = true,
  val showFaqSection: Boolean = true,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val defaultThemeModeEnum: DarkThemeMode
    get() = DarkThemeMode.fromRaw(defaultThemeMode)
}

@Keep
@IgnoreExtraProperties
data class AdminAuthConfig(
  @DocumentId val id: String = "adminAuth",
  val adminEmail: String = ADMIN_EMAIL,
  val passcodeSalt: String = "",
  val passcodeHash: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  companion object {
    const val ADMIN_EMAIL = "positivesoch@gmail.com"
  }
}

@Keep
@IgnoreExtraProperties
data class ServiceCategory(
  @DocumentId val id: String = "",
  val name: String = "",
  val shortDescription: String = "",
  val iconKey: String = CategoryIconKey.CUSTOM.name,
  val group: String = CategoryGroup.REPAIR.name,
  val sortOrder: Long = 0L,
  val active: Boolean = true,
  val featured: Boolean = true,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val iconEnum: CategoryIconKey
    get() = CategoryIconKey.fromRaw(iconKey)

  val groupEnum: CategoryGroup
    get() = CategoryGroup.fromRaw(group)
}

@Keep
@IgnoreExtraProperties
data class HomeServiceItem(
  @DocumentId val id: String = "",
  val categoryId: String = "",
  val title: String = "",
  val shortDescription: String = "",
  val priceAmount: Long = 0L,
  val priceLabel: String = "",
  val durationMinutes: Long = 45L,
  val rating: Double = 4.8,
  val active: Boolean = true,
  val featured: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class StorefrontOffer(
  @DocumentId val id: String = "",
  val code: String = "",
  val title: String = "",
  val description: String = "",
  val discountType: String = DiscountType.PERCENT.name,
  val discountValue: Long = 10L,
  val maxDiscount: Long = 200L,
  val minOrderAmount: Long = 0L,
  val validUntil: String = "Valid till 31 Dec 2026",
  val terms: List<String> = emptyList(),
  val active: Boolean = true,
  val expired: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toCouponOffer(): CouponOffer =
    CouponOffer(
      code = code,
      title = title,
      description = description,
      discountType = if (discountType == DiscountType.FLAT.name) DiscountType.FLAT else DiscountType.PERCENT,
      discountValue = discountValue,
      maxDiscount = maxDiscount,
      minOrderAmount = minOrderAmount,
      validUntil = validUntil,
      terms = terms,
      expired = expired,
    )
}

@Keep
@IgnoreExtraProperties
data class CmsPageItem(
  @DocumentId val id: String = "",
  val slug: String = "",
  val title: String = "",
  val pageType: String = "FAQ",
  val categoryLabel: String = "General",
  val body: String = "",
  val published: Boolean = true,
  val sortOrder: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toFaqEntry(): FaqEntry =
    FaqEntry(
      category = categoryLabel.ifBlank { "General" },
      question = title,
      answer = body,
    )
}

@Keep
@IgnoreExtraProperties
data class ServiceBooking(
  @DocumentId val id: String = "",
  val userId: String = "",
  val serviceId: String = "",
  val serviceTitle: String = "",
  val categoryName: String = "",
  val priceAmount: Long = 0L,
  val priceLabel: String = "",
  val quantity: Long = 1L,
  val scheduledDate: String = "",
  val timeSlot: String = "",
  val address: String = "",
  val addressType: String = "Home",
  val paymentMethod: String = "Cash",
  val paymentStatus: String = "Pending",
  val customerName: String? = null,
  val customerEmail: String? = null,
  val customerPhone: String? = null,
  val couponCode: String? = null,
  val discountAmount: Long = 0L,
  val taxAmount: Long = 0L,
  val finalTotal: Long = 0L,
  val assignedProName: String = "Rajesh Kumar",
  val assignedProPhone: String? = "+91 98100 42190",
  val assignedProRating: Double = 4.9,
  val notes: String? = null,
  val adminNote: String? = null,
  val userRating: Double? = null,
  val userReview: String? = null,
  val status: String = BookingStatus.SCHEDULED.name,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val statusEnum: BookingStatus
    get() = BookingStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class ContactInquiry(
  @DocumentId val id: String = "",
  val userId: String = "",
  val senderName: String? = null,
  val senderEmail: String? = null,
  val subject: String = "",
  val topic: String = "",
  val message: String = "",
  val contactPhone: String? = null,
  val adminReply: String? = null,
  val status: String = "OPEN",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class SeedCategorySpec(
  val docId: String,
  val name: String,
  val shortDescription: String,
  val iconKey: CategoryIconKey,
  val group: CategoryGroup,
  val sortOrder: Long,
  val featured: Boolean,
)

data class SeedServiceSpec(
  val docId: String,
  val categoryId: String,
  val title: String,
  val shortDescription: String,
  val priceAmount: Long,
  val priceLabel: String,
  val durationMinutes: Long,
  val rating: Double,
  val featured: Boolean,
)

object DefaultCatalogSeed {
  val cities = listOf("Delhi NCR", "Bengaluru", "Mumbai", "Hyderabad", "Pune", "Chennai")

  val visitDates = listOf("Today", "Tomorrow", "In 2 Days", "This Weekend")

  val timeSlots =
    listOf(
      "ASAP (Within 60 mins)",
      "09:00 AM - 10:30 AM",
      "11:00 AM - 12:30 PM",
      "02:00 PM - 03:30 PM",
      "04:30 PM - 06:00 PM",
      "06:30 PM - 08:00 PM",
    )

  val addressTypes = listOf("Home", "Office", "Other")

  val paymentMethods = listOf("UPI", "Cash", "Card")

  val crmStages = listOf("Lead", "Active", "VIP", "At Risk")

  fun defaultStorefrontConfig(): StorefrontConfig = StorefrontConfig()

  fun seedCategoryModels(): List<ServiceCategory> =
    categories.map { spec ->
      ServiceCategory(
        id = spec.docId,
        name = spec.name,
        shortDescription = spec.shortDescription,
        iconKey = spec.iconKey.name,
        group = spec.group.name,
        sortOrder = spec.sortOrder,
        active = true,
        featured = spec.featured,
      )
    }

  fun seedServiceModels(): List<HomeServiceItem> =
    services.map { spec ->
      HomeServiceItem(
        id = spec.docId,
        categoryId = spec.categoryId,
        title = spec.title,
        shortDescription = spec.shortDescription,
        priceAmount = spec.priceAmount,
        priceLabel = spec.priceLabel,
        durationMinutes = spec.durationMinutes,
        rating = spec.rating,
        active = true,
        featured = spec.featured,
      )
    }

  fun seedOfferModels(): List<StorefrontOffer> =
    MarketplaceCatalogData.offers.map { offer ->
      StorefrontOffer(
        id = offer.code,
        code = offer.code,
        title = offer.title,
        description = offer.description,
        discountType = offer.discountType.name,
        discountValue = offer.discountValue,
        maxDiscount = offer.maxDiscount,
        minOrderAmount = offer.minOrderAmount,
        validUntil = offer.validUntil,
        terms = offer.terms,
        active = true,
        expired = offer.expired,
      )
    }

  fun seedCmsPages(): List<CmsPageItem> =
    MarketplaceCatalogData.faqs.mapIndexed { index, faq ->
      CmsPageItem(
        id = "faq_${index + 1}",
        slug = "faq-${index + 1}",
        title = faq.question,
        pageType = "FAQ",
        categoryLabel = faq.category,
        body = faq.answer,
        published = true,
        sortOrder = index.toLong(),
      )
    }

  val categories =
    listOf(
      SeedCategorySpec(
        docId = "cat_plumber",
        name = "Plumber",
        shortDescription = "Leak repairs, taps, pipes & bathroom fittings.",
        iconKey = CategoryIconKey.PLUMBING,
        group = CategoryGroup.REPAIR,
        sortOrder = 0L,
        featured = true,
      ),
      SeedCategorySpec(
        docId = "cat_electrician",
        name = "Electrician",
        shortDescription = "Switches, wiring, fans & safety checks.",
        iconKey = CategoryIconKey.ELECTRICAL,
        group = CategoryGroup.REPAIR,
        sortOrder = 1L,
        featured = true,
      ),
      SeedCategorySpec(
        docId = "cat_painter",
        name = "Painter",
        shortDescription = "Interior walls, touch-ups & waterproof coats.",
        iconKey = CategoryIconKey.PAINTING,
        group = CategoryGroup.RENOVATION,
        sortOrder = 2L,
        featured = true,
      ),
      SeedCategorySpec(
        docId = "cat_salon",
        name = "Salon Therapist",
        shortDescription = "At-home facials, grooming & relaxing spa.",
        iconKey = CategoryIconKey.SALON,
        group = CategoryGroup.BEAUTY,
        sortOrder = 3L,
        featured = true,
      ),
      SeedCategorySpec(
        docId = "cat_cleaning",
        name = "Home Cleaning",
        shortDescription = "Deep kitchen, bath & full-home sanitization.",
        iconKey = CategoryIconKey.CLEANING,
        group = CategoryGroup.CLEANING,
        sortOrder = 4L,
        featured = true,
      ),
      SeedCategorySpec(
        docId = "cat_appliance",
        name = "Appliance Repair",
        shortDescription = "AC servicing, fridge, washer & microwave care.",
        iconKey = CategoryIconKey.APPLIANCE,
        group = CategoryGroup.REPAIR,
        sortOrder = 5L,
        featured = true,
      ),
      SeedCategorySpec(
        docId = "cat_carpentry",
        name = "Carpentry",
        shortDescription = "Door hinges, locks, shelving & furniture fixes.",
        iconKey = CategoryIconKey.CARPENTRY,
        group = CategoryGroup.RENOVATION,
        sortOrder = 6L,
        featured = true,
      ),
      SeedCategorySpec(
        docId = "cat_pest",
        name = "Pest Control",
        shortDescription = "Odorless gel & spray protection for your home.",
        iconKey = CategoryIconKey.PEST_CONTROL,
        group = CategoryGroup.CLEANING,
        sortOrder = 7L,
        featured = true,
      ),
    )

  val services =
    listOf(
      SeedServiceSpec(
        docId = "svc_tap_repair",
        categoryId = "cat_plumber",
        title = "Tap & Mixer Repair",
        shortDescription = "Quick washer, spindle, or cartridge fix for leaking taps.",
        priceAmount = 249L,
        priceLabel = "₹249",
        durationMinutes = 45L,
        rating = 4.8,
        featured = true,
      ),
      SeedServiceSpec(
        docId = "svc_basin_install",
        categoryId = "cat_plumber",
        title = "Washbasin & Drain Unclog",
        shortDescription = "High-pressure drain clearing and seal replacement.",
        priceAmount = 399L,
        priceLabel = "₹399",
        durationMinutes = 60L,
        rating = 4.7,
        featured = false,
      ),
      SeedServiceSpec(
        docId = "svc_switch_board",
        categoryId = "cat_electrician",
        title = "Switchboard & Socket Repair",
        shortDescription = "Safe replacement for faulty switches, dimmers & sockets.",
        priceAmount = 299L,
        priceLabel = "₹299",
        durationMinutes = 40L,
        rating = 4.9,
        featured = true,
      ),
      SeedServiceSpec(
        docId = "svc_ceiling_fan",
        categoryId = "cat_electrician",
        title = "Ceiling Fan & Light Install",
        shortDescription = "Precision mounting and balancing with safety check.",
        priceAmount = 349L,
        priceLabel = "₹349",
        durationMinutes = 45L,
        rating = 4.8,
        featured = false,
      ),
      SeedServiceSpec(
        docId = "svc_wall_paint",
        categoryId = "cat_painter",
        title = "Single Room Wall Refresh",
        shortDescription = "Putty touch-up and 2 coats of low-VOC matte emulsion.",
        priceAmount = 2499L,
        priceLabel = "₹2,499",
        durationMinutes = 240L,
        rating = 4.8,
        featured = true,
      ),
      SeedServiceSpec(
        docId = "svc_waterproof_coat",
        categoryId = "cat_painter",
        title = "Damp-Proof Wall Treatment",
        shortDescription = "Anti-fungal primer & waterproof seal for damp patches.",
        priceAmount = 1499L,
        priceLabel = "₹1,499",
        durationMinutes = 150L,
        rating = 4.7,
        featured = false,
      ),
      SeedServiceSpec(
        docId = "svc_hydra_facial",
        categoryId = "cat_salon",
        title = "Hydra Glow Facial Therapy",
        shortDescription = "60-min studio facial with botanical serums & steam.",
        priceAmount = 1199L,
        priceLabel = "₹1,199",
        durationMinutes = 60L,
        rating = 4.9,
        featured = true,
      ),
      SeedServiceSpec(
        docId = "svc_swedish_spa",
        categoryId = "cat_salon",
        title = "Stress-Relief Aroma Therapy",
        shortDescription = "Soothing full-body massage with warm essential oils.",
        priceAmount = 1399L,
        priceLabel = "₹1,399",
        durationMinutes = 60L,
        rating = 4.9,
        featured = true,
      ),
      SeedServiceSpec(
        docId = "svc_kitchen_clean",
        categoryId = "cat_cleaning",
        title = "Deep Kitchen Degreasing",
        shortDescription = "Chimney, tiles, cabinets & hob scrubbed spotless.",
        priceAmount = 999L,
        priceLabel = "₹999",
        durationMinutes = 120L,
        rating = 4.8,
        featured = true,
      ),
      SeedServiceSpec(
        docId = "svc_bath_clean",
        categoryId = "cat_cleaning",
        title = "Intense Bathroom Sanitization",
        shortDescription = "Descaling of tiles, glass partitions & chrome fixtures.",
        priceAmount = 499L,
        priceLabel = "₹499",
        durationMinutes = 60L,
        rating = 4.8,
        featured = false,
      ),
      SeedServiceSpec(
        docId = "svc_ac_foam",
        categoryId = "cat_appliance",
        title = "Foam-Jet AC Servicing",
        shortDescription = "Deep coil & filter wash for peak cooling efficiency.",
        priceAmount = 599L,
        priceLabel = "₹599",
        durationMinutes = 60L,
        rating = 4.9,
        featured = true,
      ),
      SeedServiceSpec(
        docId = "svc_washer_check",
        categoryId = "cat_appliance",
        title = "Washing Machine Diagnostics",
        shortDescription = "Drum, inlet valve & motor inspection for all brands.",
        priceAmount = 349L,
        priceLabel = "₹349",
        durationMinutes = 45L,
        rating = 4.7,
        featured = false,
      ),
      SeedServiceSpec(
        docId = "svc_door_hinge",
        categoryId = "cat_carpentry",
        title = "Door Lock & Hinge Alignment",
        shortDescription = "Smooth closing repair, handle & latch fitting.",
        priceAmount = 299L,
        priceLabel = "₹299",
        durationMinutes = 45L,
        rating = 4.8,
        featured = false,
      ),
      SeedServiceSpec(
        docId = "svc_pest_cockroach",
        categoryId = "cat_pest",
        title = "Kitchen Pest Gel Shield",
        shortDescription = "Safe, odorless gel baiting with 90-day protection.",
        priceAmount = 799L,
        priceLabel = "₹799",
        durationMinutes = 45L,
        rating = 4.8,
        featured = false,
      ),
    )
}
