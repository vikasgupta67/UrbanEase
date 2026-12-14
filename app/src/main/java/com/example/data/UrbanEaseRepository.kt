package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class UrbanEaseRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = com.google.firebase.Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  fun isAdminUser(user: FirebaseUser? = auth.currentUser): Boolean {
    if (user == null || !user.isEmailVerified) return false
    val candidateEmails =
      buildList {
        user.email?.let { add(it) }
        user.providerData.forEach { info -> info.email?.let { add(it) } }
      }
    return candidateEmails.any { it.equals(AdminAuthConfig.ADMIN_EMAIL, ignoreCase = true) }
  }

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
  }

  private fun requireAdminUser(): FirebaseUser {
    val user = auth.currentUser
    if (!isAdminUser(user)) {
      throw IllegalStateException("Verified administrator account required.")
    }
    return user!!
  }

  private fun <T> Flow<T>.wrapFirestoreFlowErrors(path: String, op: OperationType): Flow<T> =
    catch { error ->
      val firestoreError =
        generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      val toLog = firestoreError ?: (error as? Exception)
      if (toLog != null && auth.currentUser != null) {
        handleFirestoreError(toLog, op, path)
      }
      throw error
    }

  suspend fun ensureUserInitialized(user: FirebaseUser): Result<Unit> {
    val uid = user.uid
    val userPath = "users/$uid"
    return try {
      val userDocRef = db.collection("users").document(uid)
      val userSnap = userDocRef.get().await()
      if (!userSnap.exists()) {
        val safeName =
          (user.displayName?.trim()?.take(60)).takeUnless { it.isNullOrBlank() }
            ?: "UrbanEase Member"
        val safeEmail = (user.email?.trim()?.take(120)) ?: ""
        val profilePayload =
          mapOf(
            "userId" to uid,
            "displayName" to safeName,
            "email" to safeEmail,
            "city" to "Delhi NCR",
            "savedAddresses" to listOf("Home: Sector 18, Delhi NCR"),
            "notificationsEnabled" to true,
            "darkThemeMode" to DarkThemeMode.LIGHT.name,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        userDocRef.set(profilePayload).await()
      }

      if (isAdminUser(user)) {
        seedGlobalStorefrontDefaults(forceOverwrite = false)
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, userPath)
      Result.failure(e)
    }
  }

  // --- Public / Storefront Live Observers ---

  fun observeStorefrontConfig(): Flow<StorefrontConfig?> = flow {
    val path = "storefront/main"
    emitAll(
      db.collection("storefront")
        .document("main")
        .snapshots()
        .map { snap ->
          snap.toObject(StorefrontConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        .wrapFirestoreFlowErrors(path, OperationType.GET)
    )
  }

  fun observeGlobalCategories(): Flow<List<ServiceCategory>> = flow {
    val path = "catalogCategories"
    emitAll(
      db.collection("catalogCategories")
        .whereEqualTo("active", true)
        .snapshots()
        .map { snap ->
          snap
            .toObjects(ServiceCategory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedWith(compareBy<ServiceCategory> { it.sortOrder }.thenBy { it.name })
        }
        .wrapFirestoreFlowErrors(path, OperationType.LIST)
    )
  }

  fun observeGlobalServices(): Flow<List<HomeServiceItem>> = flow {
    val path = "catalogServices"
    emitAll(
      db.collection("catalogServices")
        .whereEqualTo("active", true)
        .snapshots()
        .map { snap ->
          snap
            .toObjects(HomeServiceItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedBy { it.title }
        }
        .wrapFirestoreFlowErrors(path, OperationType.LIST)
    )
  }

  fun observeGlobalOffers(): Flow<List<StorefrontOffer>> = flow {
    val path = "catalogOffers"
    emitAll(
      db.collection("catalogOffers")
        .whereEqualTo("active", true)
        .snapshots()
        .map { snap ->
          snap
            .toObjects(StorefrontOffer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedBy { it.code }
        }
        .wrapFirestoreFlowErrors(path, OperationType.LIST)
    )
  }

  fun observeGlobalPages(): Flow<List<CmsPageItem>> = flow {
    val path = "catalogPages"
    emitAll(
      db.collection("catalogPages")
        .whereEqualTo("published", true)
        .snapshots()
        .map { snap ->
          snap
            .toObjects(CmsPageItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedWith(compareBy<CmsPageItem> { it.sortOrder }.thenBy { it.title })
        }
        .wrapFirestoreFlowErrors(path, OperationType.LIST)
    )
  }

  // --- Signed-In User Observers ---

  fun observeProfile(userId: String): Flow<UserProfile?> = flow {
    require(userId.isNotBlank()) { "User ID required" }
    val path = "users/$userId"
    emitAll(
      db.collection("users")
        .document(userId)
        .snapshots()
        .map { snap ->
          snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        .wrapFirestoreFlowErrors(path, OperationType.GET)
    )
  }

  fun observeBookings(userId: String): Flow<List<ServiceBooking>> = flow {
    require(userId.isNotBlank()) { "User ID required" }
    val path = "bookings"
    emitAll(
      db.collection("bookings")
        .whereEqualTo("userId", userId)
        .snapshots()
        .map { snap ->
          snap
            .toObjects(ServiceBooking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .wrapFirestoreFlowErrors(path, OperationType.LIST)
    )
  }

  fun observeInquiries(userId: String): Flow<List<ContactInquiry>> = flow {
    require(userId.isNotBlank()) { "User ID required" }
    val path = "inquiries"
    emitAll(
      db.collection("inquiries")
        .whereEqualTo("userId", userId)
        .snapshots()
        .map { snap ->
          snap
            .toObjects(ContactInquiry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .wrapFirestoreFlowErrors(path, OperationType.LIST)
    )
  }

  // --- Admin Observers ---

  fun observeAdminAuth(): Flow<AdminAuthConfig?> = flow {
    val path = "platformSettings/adminAuth"
    emitAll(
      db.collection("platformSettings")
        .document("adminAuth")
        .snapshots()
        .map { snap ->
          if (!snap.exists()) null
          else snap.toObject(AdminAuthConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        .wrapFirestoreFlowErrors(path, OperationType.GET)
    )
  }

  fun observeAllCategoriesAdmin(): Flow<List<ServiceCategory>> = flow {
    val path = "catalogCategories"
    emitAll(
      db.collection("catalogCategories")
        .snapshots()
        .map { snap ->
          snap
            .toObjects(ServiceCategory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedWith(compareBy<ServiceCategory> { it.sortOrder }.thenBy { it.name })
        }
        .wrapFirestoreFlowErrors(path, OperationType.LIST)
    )
  }

  fun observeAllServicesAdmin(): Flow<List<HomeServiceItem>> = flow {
    val path = "catalogServices"
    emitAll(
      db.collection("catalogServices")
        .snapshots()
        .map { snap ->
          snap
            .toObjects(HomeServiceItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedBy { it.title }
        }
        .wrapFirestoreFlowErrors(path, OperationType.LIST)
    )
  }

  fun observeAllOffersAdmin(): Flow<List<StorefrontOffer>> = flow {
    val path = "catalogOffers"
    emitAll(
      db.collection("catalogOffers")
        .snapshots()
        .map { snap ->
          snap
            .toObjects(StorefrontOffer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedBy { it.code }
        }
        .wrapFirestoreFlowErrors(path, OperationType.LIST)
    )
  }

  fun observeAllPagesAdmin(): Flow<List<CmsPageItem>> = flow {
    val path = "catalogPages"
    emitAll(
      db.collection("catalogPages")
        .snapshots()
        .map { snap ->
          snap
            .toObjects(CmsPageItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedWith(compareBy<CmsPageItem> { it.pageType }.thenBy { it.sortOrder }.thenBy { it.title })
        }
        .wrapFirestoreFlowErrors(path, OperationType.LIST)
    )
  }

  fun observeAllBookingsAdmin(): Flow<List<ServiceBooking>> = flow {
    val path = "bookings"
    emitAll(
      db.collection("bookings")
        .snapshots()
        .map { snap ->
          snap
            .toObjects(ServiceBooking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .wrapFirestoreFlowErrors(path, OperationType.LIST)
    )
  }

  fun observeAllInquiriesAdmin(): Flow<List<ContactInquiry>> = flow {
    val path = "inquiries"
    emitAll(
      db.collection("inquiries")
        .snapshots()
        .map { snap ->
          snap
            .toObjects(ContactInquiry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .wrapFirestoreFlowErrors(path, OperationType.LIST)
    )
  }

  fun observeAllCustomersAdmin(): Flow<List<UserProfile>> = flow {
    val path = "users"
    emitAll(
      db.collection("users")
        .snapshots()
        .map { snap ->
          snap
            .toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.updatedAt?.seconds ?: 0L }
        }
        .wrapFirestoreFlowErrors(path, OperationType.LIST)
    )
  }

  // --- Admin Auth & Storefront Seeding ---

  suspend fun setupOrUpdateAdminPasscode(passcode: String): Result<Unit> {
    if (passcode.length < 6) {
      return Result.failure(IllegalArgumentException("Admin password must be at least 6 characters"))
    }
    val path = "platformSettings/adminAuth"
    return try {
      requireAdminUser()
      val hashed = AdminPasswordHasher.hashPasscode(passcode)
      val ref = db.collection("platformSettings").document("adminAuth")
      val snap = ref.get().await()
      if (!snap.exists()) {
        val payload =
          mapOf(
            "adminEmail" to AdminAuthConfig.ADMIN_EMAIL,
            "passcodeSalt" to hashed.saltBase64,
            "passcodeHash" to hashed.hashBase64,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ref.set(payload).await()
      } else {
        val updates =
          mapOf(
            "adminEmail" to AdminAuthConfig.ADMIN_EMAIL,
            "passcodeSalt" to hashed.saltBase64,
            "passcodeHash" to hashed.hashBase64,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ref.update(updates).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun seedGlobalStorefrontDefaults(forceOverwrite: Boolean = false): Result<Unit> {
    val path = "storefront/main"
    return try {
      requireAdminUser()
      val storefrontRef = db.collection("storefront").document("main")
      val existingStore = storefrontRef.get().await()
      val existingCats = db.collection("catalogCategories").limit(1).get().await()
      val existingSvcs = db.collection("catalogServices").limit(1).get().await()
      val existingOffers = db.collection("catalogOffers").limit(1).get().await()
      val existingPages = db.collection("catalogPages").limit(1).get().await()

      val batch = db.batch()
      var hasWrites = false

      if (forceOverwrite || !existingStore.exists()) {
        batch.set(storefrontRef, storefrontPayload(StorefrontConfig()))
        hasWrites = true
      }

      if (forceOverwrite || existingCats.isEmpty) {
        DefaultCatalogSeed.categories.forEach { cat ->
          val ref = db.collection("catalogCategories").document(cat.docId)
          batch.set(
            ref,
            mapOf(
              "name" to cat.name,
              "shortDescription" to cat.shortDescription,
              "iconKey" to cat.iconKey.name,
              "group" to cat.group.name,
              "sortOrder" to cat.sortOrder,
              "active" to true,
              "featured" to cat.featured,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
        }
        hasWrites = true
      }

      if (forceOverwrite || existingSvcs.isEmpty) {
        DefaultCatalogSeed.services.forEach { svc ->
          val ref = db.collection("catalogServices").document(svc.docId)
          batch.set(
            ref,
            mapOf(
              "categoryId" to svc.categoryId,
              "title" to svc.title,
              "shortDescription" to svc.shortDescription,
              "priceAmount" to svc.priceAmount,
              "priceLabel" to svc.priceLabel,
              "durationMinutes" to svc.durationMinutes,
              "rating" to svc.rating,
              "active" to true,
              "featured" to svc.featured,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
        }
        hasWrites = true
      }

      if (forceOverwrite || existingOffers.isEmpty) {
        DefaultCatalogSeed.seedOfferModels().forEach { offer ->
          val ref = db.collection("catalogOffers").document(offer.code)
          batch.set(
            ref,
            mapOf(
              "code" to offer.code,
              "title" to offer.title,
              "description" to offer.description,
              "discountType" to offer.discountType,
              "discountValue" to offer.discountValue,
              "maxDiscount" to offer.maxDiscount,
              "minOrderAmount" to offer.minOrderAmount,
              "validUntil" to offer.validUntil,
              "terms" to offer.terms,
              "active" to offer.active,
              "expired" to offer.expired,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
        }
        hasWrites = true
      }

      if (forceOverwrite || existingPages.isEmpty) {
        DefaultCatalogSeed.seedCmsPages().forEach { page ->
          val ref = db.collection("catalogPages").document(page.id)
          batch.set(
            ref,
            mapOf(
              "slug" to page.slug,
              "title" to page.title,
              "pageType" to page.pageType,
              "categoryLabel" to page.categoryLabel,
              "body" to page.body,
              "published" to page.published,
              "sortOrder" to page.sortOrder,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
        }
        hasWrites = true
      }

      if (hasWrites) {
        batch.commit().await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  private fun storefrontPayload(config: StorefrontConfig): Map<String, Any> {
    val cleanBrand = config.brandName.trim().take(40).ifBlank { "UrbanEase" }
    val cleanTagline = config.tagline.trim().take(120).ifBlank { "Home Services Marketplace" }
    val cleanHeroHeading = config.heroHeading.trim().take(80).ifBlank { "Home Services, Made Easy" }
    val cleanHeroSubtitle =
      config.heroSubtitle.trim().take(220).ifBlank { "Verified pros at your doorstep." }
    val cleanColor =
      if (Regex("^#[0-9A-Fa-f]{6}$").matches(config.primaryColorHex.trim())) {
        config.primaryColorHex.trim().uppercase()
      } else "#6E42C1"
    val cleanPayments =
      config.enabledPaymentMethods
        .filter { it in listOf("UPI", "Cash", "Card") }
        .distinct()
        .ifEmpty { listOf("UPI", "Cash", "Card") }
    val cleanCities =
      config.enabledCities
        .map { it.trim().take(40) }
        .filter { it.length >= 2 }
        .distinct()
        .take(20)
        .ifEmpty { DefaultCatalogSeed.cities }

    return mapOf(
      "brandName" to cleanBrand,
      "tagline" to cleanTagline,
      "heroHeading" to cleanHeroHeading,
      "heroSubtitle" to cleanHeroSubtitle,
      "announcementText" to config.announcementText?.trim()?.take(160)?.takeIf { it.isNotEmpty() },
      "announcementActive" to config.announcementActive,
      "primaryColorHex" to cleanColor,
      "defaultThemeMode" to config.defaultThemeModeEnum.name,
      "enabledPaymentMethods" to cleanPayments,
      "taxPercent" to config.taxPercent.coerceIn(0L, 30L),
      "enabledCities" to cleanCities,
      "supportPhone" to config.supportPhone.trim().take(30).ifBlank { "+91 1800-209-4500" },
      "supportEmail" to config.supportEmail.trim().take(120).ifBlank { "care@urbanease.home" },
      "supportHours" to config.supportHours.trim().take(80).ifBlank { "Mon - Sun, 7:00 AM - 10:00 PM" },
      "supportHq" to config.supportHq.trim().take(160).ifBlank { "DLF Cyber Hub, Delhi NCR" },
      "aboutHeadline" to config.aboutHeadline.trim().take(100).ifBlank { "About UrbanEase" },
      "aboutBody" to config.aboutBody.trim().take(500).ifBlank { "Trusted doorstep home services." },
      "showOffersSection" to config.showOffersSection,
      "showReviewsSection" to config.showReviewsSection,
      "showFaqSection" to config.showFaqSection,
      "updatedAt" to FieldValue.serverTimestamp(),
    ).filterValues { it != null } as Map<String, Any>
  }

  suspend fun saveStorefrontConfig(config: StorefrontConfig): Result<Unit> {
    val path = "storefront/main"
    return try {
      requireAdminUser()
      db.collection("storefront").document("main").set(storefrontPayload(config)).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  // --- Profile & Addresses ---

  suspend fun updateProfileSettings(
    displayName: String,
    city: String,
    address: String?,
    phone: String?,
    notificationsEnabled: Boolean,
    darkThemeMode: DarkThemeMode,
  ): Result<Unit> {
    val cleanName = displayName.trim().take(60)
    val cleanCity = city.trim().take(60)
    if (cleanName.isEmpty()) return Result.failure(IllegalArgumentException("Name cannot be empty"))
    if (cleanCity.length < 2) return Result.failure(IllegalArgumentException("City is too short"))

    var path = "users/unknown"
    return try {
      val uid = requireUserId()
      path = "users/$uid"
      val updates =
        mutableMapOf<String, Any>(
          "displayName" to cleanName,
          "city" to cleanCity,
          "notificationsEnabled" to notificationsEnabled,
          "darkThemeMode" to darkThemeMode.name,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      val cleanAddress = address?.trim()?.take(200)
      if (!cleanAddress.isNullOrEmpty()) {
        updates["address"] = cleanAddress
      }
      val cleanPhone = phone?.trim()?.take(25)
      if (!cleanPhone.isNullOrEmpty()) {
        updates["phone"] = cleanPhone
      }
      db.collection("users").document(uid).update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateSavedAddresses(addresses: List<String>, defaultAddress: String?): Result<Unit> {
    val cleanList = addresses.map { it.trim().take(200) }.filter { it.length >= 4 }.distinct().take(5)
    var path = "users/unknown"
    return try {
      val uid = requireUserId()
      path = "users/$uid"
      val updates =
        mutableMapOf<String, Any>(
          "savedAddresses" to cleanList,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      val cleanDefault = defaultAddress?.trim()?.take(200)
      if (!cleanDefault.isNullOrEmpty()) {
        updates["address"] = cleanDefault
      }
      db.collection("users").document(uid).update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  // --- Global Catalog Admin CRUD (and user-scoped fallback when non-admin) ---

  suspend fun saveCategory(
    existingId: String?,
    name: String,
    shortDescription: String,
    iconKey: CategoryIconKey,
    group: CategoryGroup,
    sortOrder: Long,
    active: Boolean,
    featured: Boolean,
  ): Result<Unit> {
    val cleanName = name.trim()
    val cleanDesc = shortDescription.trim()
    if (cleanName.length !in 2..50) {
      return Result.failure(IllegalArgumentException("Category name must be 2–50 characters"))
    }
    if (cleanDesc.length !in 4..140) {
      return Result.failure(IllegalArgumentException("Description must be 4–140 characters"))
    }
    val boundedOrder = sortOrder.coerceIn(0L, 1000L)

    var path = "catalogCategories"
    return try {
      val uid = requireUserId()
      val isAdmin = isAdminUser()
      val collection =
        if (isAdmin) db.collection("catalogCategories")
        else db.collection("users").document(uid).collection("categories")
      val prefixPath = if (isAdmin) "catalogCategories" else "users/$uid/categories"

      if (existingId.isNullOrBlank()) {
        val docId = "cat_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        path = "$prefixPath/$docId"
        val payload =
          mapOf(
            "name" to cleanName,
            "shortDescription" to cleanDesc,
            "iconKey" to iconKey.name,
            "group" to group.name,
            "sortOrder" to boundedOrder,
            "active" to active,
            "featured" to featured,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        collection.document(docId).set(payload).await()
      } else {
        path = "$prefixPath/$existingId"
        val updates =
          mapOf(
            "name" to cleanName,
            "shortDescription" to cleanDesc,
            "iconKey" to iconKey.name,
            "group" to group.name,
            "sortOrder" to boundedOrder,
            "active" to active,
            "featured" to featured,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        collection.document(existingId).update(updates).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(
        e,
        if (existingId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE,
        path,
      )
      Result.failure(e)
    }
  }

  suspend fun toggleCategoryActive(categoryId: String, active: Boolean): Result<Unit> {
    var path = "catalogCategories/$categoryId"
    return try {
      val uid = requireUserId()
      val isAdmin = isAdminUser()
      val col =
        if (isAdmin) db.collection("catalogCategories")
        else db.collection("users").document(uid).collection("categories")
      path = if (isAdmin) "catalogCategories/$categoryId" else "users/$uid/categories/$categoryId"
      col.document(categoryId)
        .update(mapOf("active" to active, "updatedAt" to FieldValue.serverTimestamp()))
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteCategory(categoryId: String): Result<Unit> {
    var path = "catalogCategories/$categoryId"
    return try {
      val uid = requireUserId()
      val isAdmin = isAdminUser()
      if (isAdmin) {
        path = "catalogCategories/$categoryId"
        val linkedServices =
          db.collection("catalogServices").whereEqualTo("categoryId", categoryId).get().await()
        val batch = db.batch()
        linkedServices.documents.forEach { batch.delete(it.reference) }
        batch.delete(db.collection("catalogCategories").document(categoryId))
        batch.commit().await()
      } else {
        path = "users/$uid/categories/$categoryId"
        val userRef = db.collection("users").document(uid)
        val linkedServices =
          userRef.collection("services").whereEqualTo("categoryId", categoryId).get().await()
        val batch = db.batch()
        linkedServices.documents.forEach { batch.delete(it.reference) }
        batch.delete(userRef.collection("categories").document(categoryId))
        batch.commit().await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun saveService(
    existingId: String?,
    categoryId: String,
    title: String,
    shortDescription: String,
    priceAmount: Long,
    durationMinutes: Long,
    featured: Boolean,
    active: Boolean = true,
  ): Result<Unit> {
    val cleanTitle = title.trim()
    val cleanDesc = shortDescription.trim()
    if (categoryId.isBlank()) {
      return Result.failure(IllegalArgumentException("Please pick a category"))
    }
    if (cleanTitle.length !in 2..70) {
      return Result.failure(IllegalArgumentException("Service title must be 2–70 characters"))
    }
    if (cleanDesc.length !in 4..160) {
      return Result.failure(IllegalArgumentException("Description must be 4–160 characters"))
    }
    val cleanPrice = priceAmount.coerceIn(0L, 500000L)
    val cleanDuration = durationMinutes.coerceIn(5L, 1440L)
    val priceLabel = "₹$cleanPrice"

    var path = "catalogServices"
    return try {
      val uid = requireUserId()
      val isAdmin = isAdminUser()
      val col =
        if (isAdmin) db.collection("catalogServices")
        else db.collection("users").document(uid).collection("services")
      val prefixPath = if (isAdmin) "catalogServices" else "users/$uid/services"

      if (existingId.isNullOrBlank()) {
        val docId = "svc_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        path = "$prefixPath/$docId"
        val payload =
          mapOf(
            "categoryId" to categoryId,
            "title" to cleanTitle,
            "shortDescription" to cleanDesc,
            "priceAmount" to cleanPrice,
            "priceLabel" to priceLabel,
            "durationMinutes" to cleanDuration,
            "rating" to 4.8,
            "active" to active,
            "featured" to featured,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        col.document(docId).set(payload).await()
      } else {
        path = "$prefixPath/$existingId"
        val updates =
          mapOf(
            "categoryId" to categoryId,
            "title" to cleanTitle,
            "shortDescription" to cleanDesc,
            "priceAmount" to cleanPrice,
            "priceLabel" to priceLabel,
            "durationMinutes" to cleanDuration,
            "active" to active,
            "featured" to featured,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        col.document(existingId).update(updates).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(
        e,
        if (existingId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE,
        path,
      )
      Result.failure(e)
    }
  }

  suspend fun toggleServiceActiveAdmin(serviceId: String, active: Boolean): Result<Unit> {
    val path = "catalogServices/$serviceId"
    return try {
      requireAdminUser()
      db.collection("catalogServices")
        .document(serviceId)
        .update(mapOf("active" to active, "updatedAt" to FieldValue.serverTimestamp()))
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteService(serviceId: String): Result<Unit> {
    var path = "catalogServices/$serviceId"
    return try {
      val uid = requireUserId()
      val isAdmin = isAdminUser()
      if (isAdmin) {
        path = "catalogServices/$serviceId"
        db.collection("catalogServices").document(serviceId).delete().await()
      } else {
        path = "users/$uid/services/$serviceId"
        db.collection("users").document(uid).collection("services").document(serviceId).delete().await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  // --- Admin Offers / Coupons CRUD ---

  suspend fun saveOfferAdmin(
    existingCode: String?,
    code: String,
    title: String,
    description: String,
    discountType: DiscountType,
    discountValue: Long,
    maxDiscount: Long,
    minOrderAmount: Long,
    validUntil: String,
    terms: List<String>,
    active: Boolean,
    expired: Boolean,
  ): Result<Unit> {
    val cleanCode =
      code.trim().uppercase().replace(Regex("[^A-Z0-9_-]"), "").take(30)
    val cleanTitle = title.trim().take(80)
    val cleanDesc = description.trim().take(200)
    if (cleanCode.length !in 2..30) {
      return Result.failure(IllegalArgumentException("Offer code must be 2–30 letters/digits"))
    }
    if (cleanTitle.length < 2) {
      return Result.failure(IllegalArgumentException("Offer title is too short"))
    }
    if (cleanDesc.length < 4) {
      return Result.failure(IllegalArgumentException("Offer description is too short"))
    }

    val targetId = existingCode?.takeIf { it.isNotBlank() } ?: cleanCode
    val path = "catalogOffers/$targetId"
    return try {
      requireAdminUser()
      val docRef = db.collection("catalogOffers").document(targetId)
      val snap = docRef.get().await()
      val cleanTerms = terms.map { it.trim().take(120) }.filter { it.isNotEmpty() }.take(8)
      if (!snap.exists()) {
        val payload =
          mapOf(
            "code" to cleanCode,
            "title" to cleanTitle,
            "description" to cleanDesc,
            "discountType" to discountType.name,
            "discountValue" to discountValue.coerceIn(1L, 50000L),
            "maxDiscount" to maxDiscount.coerceIn(1L, 100000L),
            "minOrderAmount" to minOrderAmount.coerceIn(0L, 500000L),
            "validUntil" to validUntil.trim().take(60).ifBlank { "Valid till 31 Dec 2026" },
            "terms" to cleanTerms,
            "active" to active,
            "expired" to expired,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        docRef.set(payload).await()
      } else {
        val updates =
          mapOf(
            "code" to cleanCode,
            "title" to cleanTitle,
            "description" to cleanDesc,
            "discountType" to discountType.name,
            "discountValue" to discountValue.coerceIn(1L, 50000L),
            "maxDiscount" to maxDiscount.coerceIn(1L, 100000L),
            "minOrderAmount" to minOrderAmount.coerceIn(0L, 500000L),
            "validUntil" to validUntil.trim().take(60).ifBlank { "Valid till 31 Dec 2026" },
            "terms" to cleanTerms,
            "active" to active,
            "expired" to expired,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        docRef.update(updates).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteOfferAdmin(offerCode: String): Result<Unit> {
    val path = "catalogOffers/$offerCode"
    return try {
      requireAdminUser()
      db.collection("catalogOffers").document(offerCode).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  // --- Admin CMS Pages & FAQs CRUD ---

  suspend fun saveCmsPageAdmin(
    existingId: String?,
    slug: String,
    title: String,
    pageType: String,
    categoryLabel: String,
    body: String,
    published: Boolean,
    sortOrder: Long,
  ): Result<Unit> {
    val cleanTitle = title.trim().take(120)
    val cleanBody = body.trim().take(2000)
    val cleanCat = categoryLabel.trim().take(50).ifBlank { "General" }
    val cleanSlug =
      slug
        .trim()
        .lowercase()
        .replace(Regex("[^a-z0-9-]"), "-")
        .trim('-')
        .take(60)
        .ifBlank { cleanTitle.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').take(50).ifBlank { "page" } }
    val safeType = if (pageType == "PAGE") "PAGE" else "FAQ"

    if (cleanTitle.length < 2) {
      return Result.failure(IllegalArgumentException("Title must be at least 2 characters"))
    }
    if (cleanBody.length < 4) {
      return Result.failure(IllegalArgumentException("Content must be at least 4 characters"))
    }

    var path = "catalogPages"
    return try {
      requireAdminUser()
      val col = db.collection("catalogPages")
      if (existingId.isNullOrBlank()) {
        val docId = "pg_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        path = "catalogPages/$docId"
        val payload =
          mapOf(
            "slug" to cleanSlug.take(60).padEnd(2, 'x'),
            "title" to cleanTitle,
            "pageType" to safeType,
            "categoryLabel" to cleanCat.padEnd(2, ' '),
            "body" to cleanBody,
            "published" to published,
            "sortOrder" to sortOrder.coerceIn(0L, 1000L),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        col.document(docId).set(payload).await()
      } else {
        path = "catalogPages/$existingId"
        val updates =
          mapOf(
            "slug" to cleanSlug.take(60).padEnd(2, 'x'),
            "title" to cleanTitle,
            "pageType" to safeType,
            "categoryLabel" to cleanCat.padEnd(2, ' '),
            "body" to cleanBody,
            "published" to published,
            "sortOrder" to sortOrder.coerceIn(0L, 1000L),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        col.document(existingId).update(updates).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteCmsPageAdmin(pageId: String): Result<Unit> {
    val path = "catalogPages/$pageId"
    return try {
      requireAdminUser()
      db.collection("catalogPages").document(pageId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  // --- Bookings & SRM ---

  suspend fun createBooking(
    service: HomeServiceItem,
    categoryName: String,
    unitPrice: Long,
    quantity: Int,
    scheduledDate: String,
    timeSlot: String,
    address: String,
    addressType: String,
    paymentMethod: String,
    customerName: String? = null,
    customerEmail: String? = null,
    customerPhone: String? = null,
    couponCode: String?,
    discountAmount: Long,
    taxAmount: Long,
    finalTotal: Long,
    notes: String?,
  ): Result<ServiceBooking> {
    val cleanDate = scheduledDate.trim().take(40)
    val cleanSlot = timeSlot.trim().take(40)
    val cleanAddress = address.trim().take(200)
    val cleanType = if (addressType in DefaultCatalogSeed.addressTypes) addressType else "Home"
    val cleanMethod =
      if (paymentMethod in DefaultCatalogSeed.paymentMethods || paymentMethod == "Pay on Service") paymentMethod
      else "Cash"
    val payStatus = if (cleanMethod == "Cash" || cleanMethod == "Pay on Service") "Pending" else "Paid"

    if (cleanDate.length < 4) return Result.failure(IllegalArgumentException("Select a valid date"))
    if (cleanSlot.length < 3) return Result.failure(IllegalArgumentException("Select a time slot"))
    if (cleanAddress.length < 4) {
      return Result.failure(IllegalArgumentException("Enter a complete service address"))
    }

    val safeUnitPrice = unitPrice.coerceIn(0L, 500000L)
    val safeQty = quantity.toLong().coerceIn(1L, 20L)
    val safeDiscount = discountAmount.coerceIn(0L, 500000L)
    val safeTax = taxAmount.coerceIn(0L, 100000L)
    val safeTotal = finalTotal.coerceIn(0L, 5000000L)
    val cleanCategory = categoryName.ifBlank { "Home Service" }.take(50)
    val (proName, proPhone, proRating) = MarketplaceCatalogData.proForCategory(cleanCategory)
    val cleanCustomerName = customerName?.trim()?.take(60)?.takeIf { it.isNotEmpty() }
    val cleanCustomerEmail = customerEmail?.trim()?.take(120)?.takeIf { it.isNotEmpty() }
    val cleanCustomerPhone = customerPhone?.trim()?.take(25)?.takeIf { it.isNotEmpty() }
    val cleanNotes = notes?.trim()?.take(250)?.takeIf { it.isNotEmpty() }
    val cleanCoupon = couponCode?.trim()?.take(30)?.takeIf { it.isNotEmpty() }

    var path = "bookings"
    return try {
      val uid = requireUserId()
      val docId = "UE-${UUID.randomUUID().toString().replace("-", "").take(8).uppercase()}"
      path = "bookings/$docId"
      val payload =
        mapOf(
          "userId" to uid,
          "serviceId" to service.id,
          "serviceTitle" to service.title.take(70),
          "categoryName" to cleanCategory,
          "priceAmount" to safeUnitPrice,
          "priceLabel" to "₹$safeUnitPrice".take(30),
          "quantity" to safeQty,
          "scheduledDate" to cleanDate,
          "timeSlot" to cleanSlot,
          "address" to cleanAddress,
          "addressType" to cleanType,
          "paymentMethod" to cleanMethod,
          "paymentStatus" to payStatus,
          "customerName" to cleanCustomerName,
          "customerEmail" to cleanCustomerEmail,
          "customerPhone" to cleanCustomerPhone,
          "couponCode" to cleanCoupon,
          "discountAmount" to safeDiscount,
          "taxAmount" to safeTax,
          "finalTotal" to safeTotal,
          "assignedProName" to proName,
          "assignedProPhone" to proPhone,
          "assignedProRating" to proRating,
          "notes" to cleanNotes,
          "status" to BookingStatus.SCHEDULED.name,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null } as Map<String, Any>

      db.collection("bookings").document(docId).set(payload).await()
      Result.success(
        ServiceBooking(
          id = docId,
          userId = uid,
          serviceId = service.id,
          serviceTitle = service.title.take(70),
          categoryName = cleanCategory,
          priceAmount = safeUnitPrice,
          priceLabel = "₹$safeUnitPrice",
          quantity = safeQty,
          scheduledDate = cleanDate,
          timeSlot = cleanSlot,
          address = cleanAddress,
          addressType = cleanType,
          paymentMethod = cleanMethod,
          paymentStatus = payStatus,
          customerName = cleanCustomerName,
          customerEmail = cleanCustomerEmail,
          customerPhone = cleanCustomerPhone,
          couponCode = cleanCoupon,
          discountAmount = safeDiscount,
          taxAmount = safeTax,
          finalTotal = safeTotal,
          assignedProName = proName,
          assignedProPhone = proPhone,
          assignedProRating = proRating,
          notes = cleanNotes,
          status = BookingStatus.SCHEDULED.name,
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateBookingStatus(
    bookingId: String,
    status: BookingStatus,
    currentPaymentStatus: String,
  ): Result<Unit> {
    val path = "bookings/$bookingId"
    return try {
      requireUserId()
      val nextPayStatus =
        if (status == BookingStatus.CANCELLED && currentPaymentStatus == "Paid") "Refunded"
        else currentPaymentStatus
      db.collection("bookings")
        .document(bookingId)
        .update(
          mapOf(
            "status" to status.name,
            "paymentStatus" to nextPayStatus,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateBookingAdmin(
    bookingId: String,
    status: BookingStatus,
    paymentStatus: String,
    assignedProName: String,
    assignedProPhone: String?,
    adminNote: String?,
  ): Result<Unit> {
    val cleanPro = assignedProName.trim().take(60).ifBlank { "Rajesh Kumar" }
    val safePayStatus = if (paymentStatus in listOf("Pending", "Paid", "Refunded")) paymentStatus else "Pending"
    val path = "bookings/$bookingId"
    return try {
      requireAdminUser()
      val updates =
        mutableMapOf<String, Any>(
          "status" to status.name,
          "paymentStatus" to safePayStatus,
          "assignedProName" to cleanPro,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      assignedProPhone?.trim()?.take(30)?.let { updates["assignedProPhone"] = it }
      adminNote?.trim()?.take(300)?.let { updates["adminNote"] = it }
      db.collection("bookings").document(bookingId).update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun rescheduleBooking(
    bookingId: String,
    scheduledDate: String,
    timeSlot: String,
    address: String,
    addressType: String,
  ): Result<Unit> {
    val cleanDate = scheduledDate.trim().take(40)
    val cleanSlot = timeSlot.trim().take(40)
    val cleanAddress = address.trim().take(200)
    val cleanType = if (addressType in DefaultCatalogSeed.addressTypes) addressType else "Home"
    if (cleanAddress.length < 4) {
      return Result.failure(IllegalArgumentException("Enter a valid address"))
    }
    val path = "bookings/$bookingId"
    return try {
      requireUserId()
      db.collection("bookings")
        .document(bookingId)
        .update(
          mapOf(
            "scheduledDate" to cleanDate,
            "timeSlot" to cleanSlot,
            "address" to cleanAddress,
            "addressType" to cleanType,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun submitBookingReview(
    bookingId: String,
    rating: Double,
    reviewText: String,
  ): Result<Unit> {
    val cleanRating = rating.coerceIn(1.0, 5.0)
    val cleanReview = reviewText.trim().take(300)
    val path = "bookings/$bookingId"
    return try {
      requireUserId()
      val updates =
        mutableMapOf<String, Any>(
          "userRating" to cleanRating,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      if (cleanReview.isNotEmpty()) {
        updates["userReview"] = cleanReview
      }
      db.collection("bookings")
        .document(bookingId)
        .update(updates)
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  // --- Contact Inquiries & CRM ---

  suspend fun submitContactInquiry(
    senderName: String?,
    senderEmail: String?,
    subject: String,
    topic: String,
    message: String,
    contactPhone: String?,
  ): Result<Unit> {
    val cleanSubject = subject.trim().take(100)
    val cleanTopic = topic.trim().take(50)
    val cleanMessage = message.trim().take(600)
    if (cleanSubject.length < 2) {
      return Result.failure(IllegalArgumentException("Subject must be at least 2 characters"))
    }
    if (cleanMessage.length < 5) {
      return Result.failure(IllegalArgumentException("Message must be at least 5 characters"))
    }

    var path = "inquiries"
    return try {
      val uid = requireUserId()
      val docId = "inq_${UUID.randomUUID().toString().replace("-", "").take(12)}"
      path = "inquiries/$docId"
      val payload =
        mapOf(
          "userId" to uid,
          "senderName" to senderName?.trim()?.take(60)?.takeIf { it.isNotEmpty() },
          "senderEmail" to senderEmail?.trim()?.take(120)?.takeIf { it.isNotEmpty() },
          "subject" to cleanSubject,
          "topic" to cleanTopic.ifBlank { "General" },
          "message" to cleanMessage,
          "contactPhone" to contactPhone?.trim()?.take(25)?.takeIf { it.isNotEmpty() },
          "status" to "OPEN",
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null } as Map<String, Any>

      db.collection("inquiries").document(docId).set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateInquiryAdmin(
    inquiryId: String,
    status: String,
    adminReply: String?,
  ): Result<Unit> {
    val safeStatus = if (status in listOf("OPEN", "IN_PROGRESS", "RESOLVED")) status else "OPEN"
    val path = "inquiries/$inquiryId"
    return try {
      requireAdminUser()
      val updates =
        mutableMapOf<String, Any>(
          "status" to safeStatus,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      adminReply?.trim()?.take(500)?.let { updates["adminReply"] = it }
      db.collection("inquiries").document(inquiryId).update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateCustomerCrm(
    targetUserId: String,
    crmStage: String,
    crmNotes: String?,
  ): Result<Unit> {
    val safeStage = if (crmStage in DefaultCatalogSeed.crmStages) crmStage else "Active"
    val path = "users/$targetUserId"
    return try {
      requireAdminUser()
      val updates =
        mutableMapOf<String, Any>(
          "crmStage" to safeStage,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      crmNotes?.trim()?.take(400)?.let { updates["crmNotes"] = it }
      db.collection("users").document(targetUserId).update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }
}
