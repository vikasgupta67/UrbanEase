const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_positive";
const ADMIN_EMAIL = "positivesoch@gmail.com";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedAdminContext() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Security bounds: unauthenticated and non-admin denied on private/admin docs", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const spoofDb = spoofedAdminContext().firestore();
  const now = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").get());
  await assertFails(unauthDb.collection("bookings").where("userId", "==", ALICE_UID).get());
  await assertFails(unauthDb.collection("platformSettings").doc("adminAuth").get());
  await assertFails(aliceDb.collection("users").get());
  await assertFails(aliceDb.collection("bookings").get());
  await assertFails(aliceDb.collection("platformSettings").doc("adminAuth").get());

  // Email spoofing test (email_verified: false must fail admin writes)
  await assertFails(
    spoofDb.collection("catalogCategories").doc("cat_hack").set({
      name: "Hack",
      shortDescription: "Spoofed email attempt.",
      iconKey: "CUSTOM",
      group: "OTHER",
      sortOrder: 0,
      active: true,
      featured: false,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Admin backend: verified admin manages storefront config, auth lock, catalog, offers & CMS pages", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    adminDb.collection("storefront").doc("main").set({
      brandName: "UrbanEase",
      tagline: "Trusted Home Services at Your Doorstep",
      heroHeading: "Home Services, Made Easy",
      heroSubtitle: "Verified plumbers, electricians, painters & salon pros.",
      announcementText: "Use WELCOME20 for 20% Off!",
      announcementActive: true,
      primaryColorHex: "#6E42C1",
      defaultThemeMode: "LIGHT",
      enabledPaymentMethods: ["UPI", "Cash", "Card"],
      taxPercent: 5,
      enabledCities: ["Delhi NCR", "Bengaluru"],
      supportPhone: "+91 1800-209-4500",
      supportEmail: "care@urbanease.home",
      supportHours: "Daily, 7:00 AM – 10:00 PM",
      supportHq: "DLF Cyber Hub, Phase II, Delhi NCR",
      aboutHeadline: "About UrbanEase",
      aboutBody: "Doorstep verified home care with transparent pricing.",
      showOffersSection: true,
      showReviewsSection: true,
      showFaqSection: true,
      updatedAt: now,
    })
  );

  // Regular user can read public storefront/main, cannot write
  await assertSucceeds(aliceDb.collection("storefront").doc("main").get());
  await assertFails(
    aliceDb.collection("storefront").doc("main").update({
      taxPercent: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Admin auth lock hash write & read
  await assertSucceeds(
    adminDb.collection("platformSettings").doc("adminAuth").set({
      adminEmail: ADMIN_EMAIL,
      passcodeSalt: "c2FsdF8xMjM0NTY3ODkwMTIzNDU2",
      passcodeHash: "aGFzaF8xMjM0NTY3ODkwMTIzNDU2Nzg5MDEyMzQ1Njc4OTA=",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(adminDb.collection("platformSettings").doc("adminAuth").get());

  // Atomic batch catalog category + service + offer + page
  const batch = adminDb.batch();
  batch.set(adminDb.collection("catalogCategories").doc("cat_plumber"), {
    name: "Plumber",
    shortDescription: "Leak repairs, taps, pipes & bathroom fittings.",
    iconKey: "PLUMBING",
    group: "REPAIR",
    sortOrder: 0,
    active: true,
    featured: true,
    createdAt: now,
    updatedAt: now,
  });
  batch.set(adminDb.collection("catalogServices").doc("svc_tap"), {
    categoryId: "cat_plumber",
    title: "Tap & Mixer Repair",
    shortDescription: "Quick washer & cartridge replacement.",
    priceAmount: 249,
    priceLabel: "₹249",
    durationMinutes: 45,
    rating: 4.8,
    active: true,
    featured: true,
    createdAt: now,
    updatedAt: now,
  });
  batch.set(adminDb.collection("catalogOffers").doc("WELCOME20"), {
    code: "WELCOME20",
    title: "20% Off Home Services",
    description: "Save 20% up to ₹300 on home services.",
    discountType: "PERCENT",
    discountValue: 20,
    maxDiscount: 300,
    minOrderAmount: 499,
    validUntil: "Valid till 31 Dec 2026",
    terms: ["Minimum order ₹499"],
    active: true,
    expired: false,
    createdAt: now,
    updatedAt: now,
  });
  batch.set(adminDb.collection("catalogPages").doc("faq_1"), {
    slug: "faq-warranty",
    title: "What does the 30-day warranty cover?",
    pageType: "FAQ",
    categoryLabel: "Service Professionals",
    body: "Free rework within 30 days if the exact issue returns.",
    published: true,
    sortOrder: 1,
    createdAt: now,
    updatedAt: now,
  });
  await assertSucceeds(batch.commit());

  // Customer filtered queries succeed; unfiltered draft-bypassing query fails
  await assertSucceeds(aliceDb.collection("catalogCategories").where("active", "==", true).get());
  await assertSucceeds(aliceDb.collection("catalogServices").where("active", "==", true).get());
  await assertSucceeds(aliceDb.collection("catalogOffers").where("active", "==", true).get());
  await assertSucceeds(aliceDb.collection("catalogPages").where("published", "==", true).get());
  await assertFails(aliceDb.collection("catalogServices").get());
});

test("Global Bookings & CRM Inquiries: customer isolation vs admin SRM/CRM management", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 4000);

  // User profile creation & CRM protection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Sharma",
      email: "alice@example.com",
      city: "Delhi NCR",
      notificationsEnabled: true,
      darkThemeMode: "LIGHT",
      createdAt: now,
      updatedAt: now,
    })
  );
  // User cannot escalate/modify CRM stage
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      crmStage: "VIP",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Admin can list users and update CRM metadata
  await assertSucceeds(adminDb.collection("users").get());
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      crmStage: "VIP",
      crmNotes: "Repeat salon & AC customer",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Customer creates booking in root /bookings
  const bkRef = aliceDb.collection("bookings").doc("UE-1001");
  await assertSucceeds(
    bkRef.set({
      userId: ALICE_UID,
      serviceId: "svc_tap",
      serviceTitle: "Tap & Mixer Repair",
      categoryName: "Plumber",
      priceAmount: 249,
      priceLabel: "₹249",
      quantity: 1,
      scheduledDate: "Today",
      timeSlot: "ASAP (Within 60 mins)",
      address: "H-14, Sector 18, Noida",
      addressType: "Home",
      paymentMethod: "UPI",
      paymentStatus: "Paid",
      customerName: "Alice Sharma",
      customerEmail: "alice@example.com",
      customerPhone: "+91 9876543210",
      discountAmount: 0,
      taxAmount: 12,
      finalTotal: 261,
      assignedProName: "Vikram Singh",
      assignedProPhone: "+91 98104 77210",
      assignedProRating: 4.8,
      status: "SCHEDULED",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Customer queries scoped by userId succeed; Bob cannot read/list
  await assertSucceeds(aliceDb.collection("bookings").where("userId", "==", ALICE_UID).get());
  await assertFails(bobDb.collection("bookings").doc("UE-1001").get());
  await assertFails(bobDb.collection("bookings").where("userId", "==", ALICE_UID).get());

  // Admin can list all bookings and update SRM status / pro assignment / adminNote
  await assertSucceeds(adminDb.collection("bookings").get());
  await assertSucceeds(
    adminDb.collection("bookings").doc("UE-1001").update({
      status: "CONFIRMED",
      assignedProName: "Rajesh Kumar",
      adminNote: "Dispatched early",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Customer Inquiry + Admin CRM reply
  await assertSucceeds(
    aliceDb.collection("inquiries").doc("inq_1").set({
      userId: ALICE_UID,
      senderName: "Alice Sharma",
      senderEmail: "alice@example.com",
      subject: "Need weekend slot",
      topic: "Booking Help",
      message: "Can a plumber visit before 9 AM?",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("inquiries").where("userId", "==", ALICE_UID).get());
  await assertFails(bobDb.collection("inquiries").where("userId", "==", ALICE_UID).get());
  await assertSucceeds(
    adminDb.collection("inquiries").doc("inq_1").update({
      status: "RESOLVED",
      adminReply: "Yes! Confirmed for 8:30 AM slot.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
