package com.example.data

data class CouponOffer(
  val code: String,
  val title: String,
  val description: String,
  val discountType: DiscountType,
  val discountValue: Long,
  val maxDiscount: Long,
  val minOrderAmount: Long,
  val validUntil: String,
  val terms: List<String>,
  val expired: Boolean = false,
) {
  fun computeDiscount(subtotal: Long): Long {
    if (expired || subtotal < minOrderAmount || subtotal <= 0L) return 0L
    return when (discountType) {
      DiscountType.PERCENT -> ((subtotal * discountValue) / 100L).coerceAtMost(maxDiscount)
      DiscountType.FLAT -> discountValue.coerceAtMost(subtotal)
    }
  }
}

enum class DiscountType {
  PERCENT,
  FLAT,
}

data class ServicePackageOption(
  val id: String,
  val name: String,
  val subtitle: String,
  val extraPrice: Long,
  val extraMinutes: Long,
)

data class ServiceReviewSample(
  val reviewerName: String,
  val city: String,
  val rating: Double,
  val comment: String,
  val dateLabel: String,
)

data class FaqEntry(
  val category: String,
  val question: String,
  val answer: String,
)

data class HelpTopic(
  val id: String,
  val title: String,
  val subtitle: String,
  val articles: List<Pair<String, String>>,
)

enum class LegalPolicyType(val title: String, val lastUpdated: String) {
  PRIVACY("Privacy Policy", "Updated December 2026"),
  TERMS("Terms & Conditions", "Updated December 2026"),
  CANCELLATION("Cancellation Policy", "Updated December 2026"),
  REFUND("Refund Policy", "Updated December 2026"),
  PAYMENT("Payment Policy", "Updated December 2026"),
  PRO_TERMS("Service Professional Terms", "Updated December 2026"),
}

data class PolicySection(
  val heading: String,
  val body: String,
)

object MarketplaceCatalogData {
  val offers: List<CouponOffer> =
    listOf(
      CouponOffer(
        code = "WELCOME20",
        title = "20% Off Home Services",
        description = "Save 20% up to ₹300 on plumbing, electrical, cleaning & salon.",
        discountType = DiscountType.PERCENT,
        discountValue = 20L,
        maxDiscount = 300L,
        minOrderAmount = 499L,
        validUntil = "Valid till 31 Dec 2026",
        terms = listOf("Minimum order ₹499", "Maximum discount ₹300", "Applicable on all categories"),
      ),
      CouponOffer(
        code = "SALON150",
        title = "Flat ₹150 Off Salon & Spa",
        description = "Studio-grade facials and relaxing spa care at home.",
        discountType = DiscountType.FLAT,
        discountValue = 150L,
        maxDiscount = 150L,
        minOrderAmount = 999L,
        validUntil = "Valid till 31 Dec 2026",
        terms = listOf("Minimum cart value ₹999", "Single-use sterile kit included"),
      ),
      CouponOffer(
        code = "CLEAN200",
        title = "Flat ₹200 Off Deep Cleaning",
        description = "Kitchen degreasing, bathroom descaling & pest control combos.",
        discountType = DiscountType.FLAT,
        discountValue = 200L,
        maxDiscount = 200L,
        minOrderAmount = 899L,
        validUntil = "Valid till 31 Dec 2026",
        terms = listOf("Minimum order ₹899", "Includes eco-safe sanitization solutions"),
      ),
      CouponOffer(
        code = "FIRST100",
        title = "Flat ₹100 Instant Savings",
        description = "Quick savings on tap repair, switches, fan install & checks.",
        discountType = DiscountType.FLAT,
        discountValue = 100L,
        maxDiscount = 100L,
        minOrderAmount = 249L,
        validUntil = "Valid till 31 Dec 2026",
        terms = listOf("Minimum order ₹249", "Valid across all service cities"),
      ),
      CouponOffer(
        code = "MONSOON10",
        title = "10% Monsoon Shield Bonus",
        description = "Seasonal waterproof coating & damp-check promotion.",
        discountType = DiscountType.PERCENT,
        discountValue = 10L,
        maxDiscount = 250L,
        minOrderAmount = 799L,
        validUntil = "Expired on 30 Nov 2026",
        terms = listOf("Offer period ended"),
        expired = true,
      ),
    )

  fun findCoupon(code: String): CouponOffer? =
    offers.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) }

  fun packagesForService(service: HomeServiceItem): List<ServicePackageOption> =
    listOf(
      ServicePackageOption(
        id = "standard",
        name = "Standard Service",
        subtitle = "Core service scope with 30-day warranty",
        extraPrice = 0L,
        extraMinutes = 0L,
      ),
      ServicePackageOption(
        id = "plus",
        name = "Deep Care Plus",
        subtitle = "Extended inspection + protective finish",
        extraPrice = 199L,
        extraMinutes = 20L,
      ),
      ServicePackageOption(
        id = "priority",
        name = "Express Priority Visit",
        subtitle = "Priority specialist dispatch + full safety checklist",
        extraPrice = 299L,
        extraMinutes = 15L,
      ),
    )

  fun includedItemsFor(iconKey: CategoryIconKey): List<String> =
    when (iconKey) {
      CategoryIconKey.PLUMBING ->
        listOf("Leak & pressure inspection", "Precision seal/washer fitting", "Post-work cleanup", "30-day rework warranty")
      CategoryIconKey.ELECTRICAL ->
        listOf("Circuit & load safety check", "Insulated tool execution", "Testing after repair", "30-day service warranty")
      CategoryIconKey.PAINTING ->
        listOf("Floor & furniture masking", "Putty & primer prep", "Clean brush/roller finish", "Post-paint site cleanup")
      CategoryIconKey.SALON ->
        listOf("Single-use sterile disposable kit", "Branded salon-grade serums", "Calming ambiance setup", "Hygiene-first therapist")
      CategoryIconKey.CLEANING ->
        listOf("Eco-safe hospital-grade agents", "Hard-to-reach corner scrubbing", "Fixture shine & wipe-down", "Final walkthrough check")
      CategoryIconKey.APPLIANCE ->
        listOf("Multi-point diagnostics", "Airflow/cooling test", "Filter & coil cleaning", "30-day repair guarantee")
      else ->
        listOf("Verified specialist visit", "Upfront fixed inspection scope", "Sanitized toolkit", "30-day UrbanEase warranty")
    }

  fun notIncludedItems(): List<String> =
    listOf(
      "Major hardware or spare parts (billed only with your approval)",
      "Heavy structural masonry or external scaffolding",
      "Work outside the booked time scope without prior quote",
    )

  fun subcategoriesFor(iconKey: CategoryIconKey): List<String> =
    when (iconKey) {
      CategoryIconKey.PLUMBING -> listOf("Tap & Mixer", "Basin & Sink", "Bathroom Fittings", "Drain Unclog", "Water Tank")
      CategoryIconKey.ELECTRICAL -> listOf("Switchboard", "Ceiling Fan", "MCB & Fuse", "Lighting", "Inverter Setup")
      CategoryIconKey.PAINTING -> listOf("Single Room", "Waterproofing", "Texture Wall", "Wood Polish", "Touch-Up")
      CategoryIconKey.SALON -> listOf("Hydra Facial", "Aroma Spa", "Waxing & Threading", "Mani-Pedi", "Hair Styling")
      CategoryIconKey.CLEANING -> listOf("Kitchen Deep Clean", "Bathroom Descale", "Sofa Shampoo", "Full Home", "Move-in Clean")
      CategoryIconKey.APPLIANCE -> listOf("AC Foam-Jet", "Washing Machine", "Refrigerator", "Microwave", "RO Purifier")
      CategoryIconKey.CARPENTRY -> listOf("Door Hinges", "Lock Fitting", "Shelving", "Cupboard Repair", "Curtain Rods")
      CategoryIconKey.PEST_CONTROL -> listOf("Cockroach Gel", "Termite Shield", "Bedbug Care", "Ant Control", "Full Home")
      CategoryIconKey.CUSTOM -> listOf("Inspection", "Maintenance", "Custom Visit")
    }

  fun proForCategory(categoryName: String): Triple<String, String, Double> =
    when {
      categoryName.contains("Salon", ignoreCase = true) -> Triple("Meera Kapoor", "+91 98100 42190", 4.9)
      categoryName.contains("Plumb", ignoreCase = true) -> Triple("Vikram Singh", "+91 98104 77210", 4.8)
      categoryName.contains("Electr", ignoreCase = true) -> Triple("Arjun Sharma", "+91 98112 63045", 4.9)
      categoryName.contains("Paint", ignoreCase = true) -> Triple("Suresh Verma", "+91 98118 55102", 4.8)
      categoryName.contains("Clean", ignoreCase = true) -> Triple("Kavita & Team", "+91 98109 33418", 4.9)
      else -> Triple("Rajesh Kumar", "+91 98100 42190", 4.9)
    }

  val sampleReviews =
    listOf(
      ServiceReviewSample("Ananya Verma", "Delhi NCR", 5.0, "Arrived 5 minutes early, carried sealed kits, and cleaned up completely.", "2 days ago"),
      ServiceReviewSample("Rohan Mehta", "Bengaluru", 4.9, "Transparent pricing with zero surprises. Fixed the issue on the first visit.", "5 days ago"),
      ServiceReviewSample("Priya Nair", "Mumbai", 4.8, "Polite, skilled specialist and super easy rescheduling in the app.", "1 week ago"),
    )

  val faqCategories =
    listOf("General", "Booking", "Payments", "Cancellation", "Refunds", "Service Professionals")

  val faqs: List<FaqEntry> =
    listOf(
      FaqEntry("General", "What is UrbanEase?", "UrbanEase is a doorstep home services marketplace offering verified plumbers, electricians, painters, salon therapists, cleaners, and appliance specialists."),
      FaqEntry("General", "Which cities do you currently serve?", "We serve Delhi NCR, Bengaluru, Mumbai, Hyderabad, Pune, and Chennai."),
      FaqEntry("Booking", "How do I book a service?", "Pick a category or service, select your preferred date, time slot, and address, then confirm your booking in Checkout."),
      FaqEntry("Booking", "Can I book multiple services together?", "Yes. Tap Add on multiple services to bundle them in your Cart and check out in one visit."),
      FaqEntry("Payments", "What payment options are supported?", "You can choose UPI, Cash, or Credit/Debit Card directly in the order form."),
      FaqEntry("Payments", "Are there any hidden charges?", "No. Your total shows service charge, coupon discount, and standard taxes upfront before you confirm."),
      FaqEntry("Cancellation", "How do I cancel or reschedule a booking?", "Open My Bookings, tap View Details on an upcoming booking, and pick Reschedule or Cancel."),
      FaqEntry("Refunds", "How long do refunds take?", "Prepaid cancelled bookings are refunded back to your original payment method within 3–5 business days."),
      FaqEntry("Service Professionals", "Are UrbanEase professionals verified?", "Yes. Every specialist undergoes identity verification, background screening, and skill assessment."),
      FaqEntry("Service Professionals", "What does the 30-day warranty cover?", "If the same service issue reappears within 30 days of completion, we dispatch a pro for a free rework."),
    )

  val helpTopics: List<HelpTopic> =
    listOf(
      HelpTopic(
        id = "booking",
        title = "Booking & Scheduling",
        subtitle = "Creating, rescheduling, and bundling appointments",
        articles =
          listOf(
            "How to change your booking date or time slot" to "Go to My Bookings -> View Details -> Reschedule to pick a new day and time window.",
            "Adding special instructions for your specialist" to "Include gate codes, landmark tips, or brand model info in the Checkout instructions field.",
          ),
      ),
      HelpTopic(
        id = "payment",
        title = "Payments & Coupons",
        subtitle = "Applying promo codes, UPI, cards & invoices",
        articles =
          listOf(
            "How to apply a promo code" to "Browse Offers & Coupons or enter codes like WELCOME20 inside Cart or Checkout.",
            "Viewing your service invoice" to "Open any booking in Booking Details and tap View Invoice for the full itemized summary.",
          ),
      ),
      HelpTopic(
        id = "cancel",
        title = "Cancellation & Refunds",
        subtitle = "Free cancellation windows and refund timelines",
        articles =
          listOf(
            "Free cancellation window" to "Cancel any scheduled booking anytime before dispatch with zero cancellation penalty.",
            "Tracking your refund" to "Refunds on UPI or card payments settle within 3–5 business days.",
          ),
      ),
      HelpTopic(
        id = "pros",
        title = "Professionals & Safety",
        subtitle = "Background checks, hygiene kits & 30-day warranty",
        articles =
          listOf(
            "Verified specialist standards" to "All specialists carry verified IDs and follow UrbanEase hygiene & masking guidelines.",
            "Claiming the 30-day service warranty" to "Contact support with your Booking ID within 30 days for a complimentary rework.",
          ),
      ),
    )

  fun policySections(type: LegalPolicyType): List<PolicySection> =
    when (type) {
      LegalPolicyType.PRIVACY ->
        listOf(
          PolicySection("1. Data We Collect", "We collect your Google account name, email, chosen service city, service addresses, and booking details strictly to deliver your home service appointments."),
          PolicySection("2. Private Account Isolation", "Your bookings, categories, addresses, and support inquiries are stored privately under your authenticated user scope and are never shared with unrelated third parties."),
          PolicySection("3. Data Control", "You can update your profile, city, saved addresses, and notification settings anytime from My Account or Settings."),
        )
      LegalPolicyType.TERMS ->
        listOf(
          PolicySection("1. Marketplace Role", "UrbanEase connects households with vetted home service professionals across plumbing, electrical, painting, salon, cleaning, and appliance care."),
          PolicySection("2. Transparent Pricing", "Listed prices cover standard labor and scope. Any extra spare parts or custom materials are quoted and approved by you before installation."),
          PolicySection("3. Service Warranty", "Eligible repairs carry a 30-day UrbanEase rework warranty covering the exact task performed."),
        )
      LegalPolicyType.CANCELLATION ->
        listOf(
          PolicySection("1. Flexible Rescheduling", "Reschedule upcoming bookings from Booking Details up to 2 hours before the selected time slot at no charge."),
          PolicySection("2. Cancelling a Visit", "Scheduled bookings can be cancelled directly in the app. Cancelled appointments cannot be reopened; simply tap Book Again to create a new slot."),
        )
      LegalPolicyType.REFUND ->
        listOf(
          PolicySection("1. Full Refund Eligibility", "Cancelled prepaid bookings and unfulfilled visits qualify for a 100% refund to the original payment method."),
          PolicySection("2. Settlement Window", "Refunds are initiated immediately upon cancellation and typically appear in 3–5 business days."),
        )
      LegalPolicyType.PAYMENT ->
        listOf(
          PolicySection("1. Supported Methods", "Choose between UPI, Cash, or Credit/Debit Card in the order checkout form."),
          PolicySection("2. Taxes & Convenience", "A 5% standard service fee & tax summary is displayed transparently before you confirm any booking."),
        )
      LegalPolicyType.PRO_TERMS ->
        listOf(
          PolicySection("1. Verification & Hygiene", "Every UrbanEase specialist completes KYC verification, tool sanitization training, and quality audits."),
          PolicySection("2. Punctuality & Conduct", "Professionals adhere to confirmed time windows, clean post-service workspaces, and transparent rate cards."),
        )
    }
}
