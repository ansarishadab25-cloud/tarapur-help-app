const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_tarapur_123";
const BOB_UID = "bob_tarapur_456";
const ADMIN_UID = "admin_tarapur_001";
const ADMIN_EMAIL = "ansarishadab25@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

function validProfilePayload(uid, email, now, overrides = {}) {
  return {
    userId: uid,
    displayName: "Ravi Kumar",
    email,
    preferredArea: "Ward 06: Purani Bazaar Dhobi Tola (पुरानी बाजार धोबी टोला)",
    whatsappNumber: "919876543210",
    kycStatus: "UNVERIFIED",
    blocked: false,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validTaskPayload(uid, now, overrides = {}) {
  return {
    userId: uid,
    posterName: "Ravi Kumar",
    title: "Medicine pickup from Tarapur Bazaar",
    description: "Need urgent pickup from medical store near Purani Bazaar.",
    category: "Pickup & Delivery",
    budgetInr: 250,
    whatsappNumber: "919876543210",
    endDate: "Tomorrow",
    area: "Ward 09: Kushwaha Colony Rajguru & Sondiha (कुशवाहा कॉलोनी राजगुरु एवं सोनडिहा)",
    status: "pending",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validApplicationPayload(uid, now, overrides = {}) {
  return {
    userId: uid,
    helperName: "Ravi Kumar",
    taskId: "task_approved_1",
    taskTitle: "Urgent Medicine Pickup",
    taskCategory: "Pickup & Delivery",
    taskArea: "Ward 12: Gogachak (गोगाचक)",
    budgetInr: 250,
    posterName: "Rajeshwar Prasad",
    posterWhatsapp: "919800001122",
    helperMessage: "I am near Gogachak and can pick this up now.",
    helperPhone: "919876543210",
    status: "APPLIED",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function matchingParentTaskPayload(posterUid, now, overrides = {}) {
  return validTaskPayload(posterUid, now, {
    posterName: "Rajeshwar Prasad",
    title: "Urgent Medicine Pickup",
    category: "Pickup & Delivery",
    area: "Ward 12: Gogachak (गोगाचक)",
    whatsappNumber: "919800001122",
    status: "approved",
    ...overrides,
  });
}

function validComplaintPayload(uid, now, overrides = {}) {
  return {
    userId: uid,
    citizenName: "Ravi Kumar",
    citizenMobile: "9876543210",
    title: "Broken streetlight near Ward 14",
    department: "Tarapur Nagar Panchayat (17 Wards)",
    area: "Ward 14: Gandhinagar & Kumhar Tola, Tarapur (गाँधीनगर व कुम्हार टोला, तारापुर)",
    details: "Streetlight pole #12 has been off for 4 days causing safety issues.",
    officerEmail: "contact@np-tarapur.org.in",
    portalUrl: "https://www.tarapurnagarpanchayat.in/grievance",
    status: "SUBMITTED",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

// 1. Guest Mode: denied on approved tasks, pending tasks, users, applications, complaints, and all writes
test("Guest Mode: blocked from approved & pending tasks, private collections, and writes; signed-in user reads approved tasks", async () => {
  const now = new Date(Date.now() - 3000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("tasks").doc("t_approved").set(validTaskPayload(ALICE_UID, now, { status: "approved" }));
    await db.collection("tasks").doc("t_pending").set(validTaskPayload(ALICE_UID, now, { status: "pending" }));
    await db.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, "alice@example.com", now));
  });

  const guestDb = testEnv.unauthenticatedContext().firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com" }).firestore();

  // Guests CANNOT read approved tasks (poster whatsappNumber protection requires sign-in)
  await assertFails(guestDb.collection("tasks").where("status", "==", "approved").get());
  await assertFails(guestDb.collection("tasks").doc("t_approved").get());

  // Signed-in users CAN browse approved Nearby Opportunities
  await assertSucceeds(bobDb.collection("tasks").where("status", "==", "approved").get());
  await assertSucceeds(bobDb.collection("tasks").doc("t_approved").get());

  // Guests CANNOT read pending tasks, unfiltered tasks, users, applications, or complaints
  await assertFails(guestDb.collection("tasks").doc("t_pending").get());
  await assertFails(guestDb.collection("tasks").where("status", "==", "pending").get());
  await assertFails(guestDb.collection("tasks").get());
  await assertFails(guestDb.collection("users").doc(ALICE_UID).get());
  await assertFails(guestDb.collection("helper_applications").get());
  await assertFails(guestDb.collection("complaints").get());

  // Guests CANNOT create any records
  await assertFails(guestDb.collection("tasks").doc("t_guest").set(validTaskPayload(ALICE_UID, now)));
});

// 2. Task Approval Flow: normal user creates ONLY pending tasks; cannot self-approve; only Admin approves/deletes others
test("Task Moderation: users create pending tasks only; Admin approves and deletes; non-admin cannot approve", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com" }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com" }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const created = new Date(Date.now() - 5000);

  // Normal user cannot bypass moderation by creating directly with status: approved
  await assertFails(
    aliceDb.collection("tasks").doc("t_bypass").set(validTaskPayload(ALICE_UID, created, { status: "approved" }))
  );

  // Normal user creates with status: pending
  await assertSucceeds(
    aliceDb.collection("tasks").doc("t_1").set(validTaskPayload(ALICE_UID, created, { status: "pending" }))
  );

  // Normal user cannot self-approve their own pending task
  await assertFails(
    aliceDb.collection("tasks").doc("t_1").update({
      status: "approved",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Another regular user (Bob) cannot approve or list all tasks
  await assertFails(
    bobDb.collection("tasks").doc("t_1").update({
      status: "approved",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("tasks").get());

  // Admin can list ALL tasks and approve t_1
  await assertSucceeds(adminDb.collection("tasks").get());
  await assertSucceeds(
    adminDb.collection("tasks").doc("t_1").update({
      status: "approved",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Post-approval content edit keeping status: 'approved' is DENIED
  await assertFails(
    aliceDb.collection("tasks").doc("t_1").update({
      title: "Edited title keeping approved status",
      updatedAt: new Date(Date.now() - 900),
    })
  );

  // Post-approval content edit resetting status to 'pending' for re-moderation is ALLOWED
  await assertSucceeds(
    aliceDb.collection("tasks").doc("t_1").update({
      title: "Edited title sent back to pending",
      status: "pending",
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Admin can delete any user's task
  await assertSucceeds(adminDb.collection("tasks").doc("t_1").delete());
});

// 3. Blocked Users Enforcement: Admin can block/unblock & verify helper; blocked users cannot post tasks or apply
test("Users & KYC + Blocked Enforcement: Admin toggles Verify/Block; blocked user cannot post tasks or apply", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com" }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com" }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const created = new Date(Date.now() - 5000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("tasks").doc("task_approved_1").set(matchingParentTaskPayload(BOB_UID, created));
  });

  // Alice creates own profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, "alice@example.com", created))
  );

  // Alice cannot self-verify KYC or list all users
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      kycStatus: "VERIFIED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").get());

  // Admin lists all users, verifies Alice, and blocks Alice
  await assertSucceeds(adminDb.collection("users").get());
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      kycStatus: "VERIFIED",
      updatedAt: new Date(Date.now() - 900),
    })
  );
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      blocked: true,
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Blocked Alice CANNOT unblock herself
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      blocked: false,
      updatedAt: new Date(Date.now() - 700),
    })
  );

  // Blocked Alice CANNOT post a new task or submit a helper application
  await assertFails(
    aliceDb.collection("tasks").doc("t_blocked").set(validTaskPayload(ALICE_UID, new Date(Date.now() - 500)))
  );
  await assertFails(
    aliceDb.collection("helper_applications").doc("app_blocked").set(
      validApplicationPayload(ALICE_UID, new Date(Date.now() - 500), {
        posterUserId: BOB_UID,
      })
    )
  );

  // Admin unblocks Alice -> Alice can create task & application again
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      blocked: false,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertSucceeds(
    aliceDb.collection("tasks").doc("t_unblocked").set(validTaskPayload(ALICE_UID, new Date(Date.now() - 300)))
  );
  await assertSucceeds(
    aliceDb.collection("helper_applications").doc("app_unblocked").set(
      validApplicationPayload(ALICE_UID, new Date(Date.now() - 300), {
        posterUserId: BOB_UID,
      })
    )
  );
});

// 4. Helper Applications & Public Shikayatein: Owner-scoped for users; full Admin read/delete
test("Helper Applications & Complaints: owner isolation enforced; Admin lists and deletes all", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com" }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com" }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const created = new Date(Date.now() - 4000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("tasks").doc("task_approved_1").set(matchingParentTaskPayload(BOB_UID, created));
  });

  await assertSucceeds(
    aliceDb.collection("helper_applications").doc("app_1").set(
      validApplicationPayload(ALICE_UID, created, { posterUserId: BOB_UID })
    )
  );
  await assertSucceeds(
    aliceDb.collection("complaints").doc("comp_1").set(validComplaintPayload(ALICE_UID, created))
  );

  // Owner queries succeed
  await assertSucceeds(aliceDb.collection("helper_applications").where("userId", "==", ALICE_UID).get());
  await assertSucceeds(aliceDb.collection("complaints").where("userId", "==", ALICE_UID).get());

  // Cross-user / unfiltered reads fail for non-admin Bob
  await assertFails(bobDb.collection("helper_applications").get());
  await assertFails(bobDb.collection("helper_applications").doc("app_1").get());
  await assertFails(bobDb.collection("complaints").get());
  await assertFails(bobDb.collection("complaints").doc("comp_1").get());

  // Admin can list all applications & complaints and delete any application
  await assertSucceeds(adminDb.collection("helper_applications").get());
  await assertSucceeds(adminDb.collection("complaints").get());
  await assertSucceeds(adminDb.collection("helper_applications").doc("app_1").delete());
});

// 5. Voluntary Support UPI Settings: Public read (Guest + Signed-in), strict Admin-only write
test("Support UPI Settings: Guests and users can read; only Admin can update UPI settings", async () => {
  const guestDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com" }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  const validUpiPayload = {
    enabled: true,
    deepLinkUpiId: "BHARATPE.0104652875@indus",
    copyUpiId: "9768886886@ptyes",
    receiverName: "MOHAMMAD SHADAB AFTAB ANSARI",
    customQrBase64: "",
    updatedAt: now,
  };

  // Guests and non-admin users CANNOT write Support UPI settings
  await assertFails(guestDb.collection("app_settings").doc("support_upi").set(validUpiPayload));
  await assertFails(aliceDb.collection("app_settings").doc("support_upi").set(validUpiPayload));

  // Admin CAN write valid Support UPI settings
  await assertSucceeds(adminDb.collection("app_settings").doc("support_upi").set(validUpiPayload));

  // Invalid UPI ID rejected even for Admin
  await assertFails(
    adminDb.collection("app_settings").doc("support_upi").set({
      ...validUpiPayload,
      deepLinkUpiId: "not-a-valid-upi-id",
    })
  );

  // Guests and regular users CAN read support_upi settings
  await assertSucceeds(guestDb.collection("app_settings").doc("support_upi").get());
  await assertSucceeds(aliceDb.collection("app_settings").doc("support_upi").get());

  // Non-admin CANNOT read arbitrary app_settings doc or list app_settings
  await assertFails(guestDb.collection("app_settings").doc("other_doc").get());
  await assertFails(aliceDb.collection("app_settings").get());
});

// 6. Urgent Blood Needed: allows ₹0 Free Voluntary Help with bloodGroup & hospitalName, rejects ₹0 for regular categories
test("Urgent Blood Needed: allows ₹0 voluntary blood requests & donor applications; rejects ₹0 for regular tasks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com" }).firestore();
  const now = new Date(Date.now() - 2000);

  // Urgent Blood Needed task with budgetInr = 0, bloodGroup = O+, hospitalName succeeds
  await assertSucceeds(
    aliceDb.collection("tasks").doc("t_blood_1").set(
      validTaskPayload(ALICE_UID, now, {
        title: "Urgent O+ Blood Needed at Anumandal Hospital",
        description: "Patient admitted in emergency ward needs 1 unit O+ blood urgently.",
        category: "Urgent Blood Needed",
        budgetInr: 0,
        bloodGroup: "O+",
        hospitalName: "Anumandal Hospital Tarapur",
        status: "pending",
      })
    )
  );

  // Invalid blood group rejected
  await assertFails(
    aliceDb.collection("tasks").doc("t_blood_bad").set(
      validTaskPayload(ALICE_UID, now, {
        category: "Urgent Blood Needed",
        budgetInr: 0,
        bloodGroup: "Z+",
        hospitalName: "Anumandal Hospital Tarapur",
        status: "pending",
      })
    )
  );

  // Regular category with budgetInr = 0 is still rejected
  await assertFails(
    aliceDb.collection("tasks").doc("t_reg_zero").set(
      validTaskPayload(ALICE_UID, now, {
        category: "Quick Help",
        budgetInr: 0,
        status: "pending",
      })
    )
  );

  // Seed an approved Urgent Blood Needed task posted by Bob so Alice can apply
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("tasks").doc("t_blood_approved").set(
      matchingParentTaskPayload(BOB_UID, now, {
        title: "Urgent O+ Blood Needed",
        description: "Patient admitted in emergency ward needs 1 unit O+ blood urgently.",
        category: "Urgent Blood Needed",
        budgetInr: 0,
        bloodGroup: "O+",
        hospitalName: "Anumandal Hospital Tarapur",
      })
    );
  });

  // Volunteer helper application with budgetInr = 0 for Urgent Blood Needed succeeds
  await assertSucceeds(
    aliceDb.collection("helper_applications").doc("app_blood_1").set(
      validApplicationPayload(ALICE_UID, now, {
        taskId: "t_blood_approved",
        posterUserId: BOB_UID,
        taskTitle: "Urgent O+ Blood Needed",
        taskCategory: "Urgent Blood Needed",
        budgetInr: 0,
        helperMessage: "I am O+ donor near Tarapur Bazaar and can reach in 15 mins.",
      })
    )
  );
});

// 7. Helper Multi-ID KYC (PAN + Aadhaar + Voter ID + DigiLocker + Aadhaar eSign) & Task Poster Visibility
test("Helper Multi-ID KYC & Task Poster Visibility: Helper submits full KYC; Admin verifies; Poster sees masked KYC only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com" }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com" }).firestore();
  const charlieDb = testEnv.authenticatedContext("charlie_789", { email: "charlie@example.com" }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const created = new Date(Date.now() - 4000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("tasks").doc("task_approved_1").set(matchingParentTaskPayload(BOB_UID, created));
  });

  // Alice creates profile and submits multi-ID KYC (Aadhaar last 4 + PAN + Voter ID + DigiLocker + Aadhaar eSign)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, "alice@example.com", created))
  );

  // Alice can initiate DigiLocker verification step (INITIATED) but CANNOT self-verify it to VERIFIED
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      digiLockerStatus: "INITIATED",
      kycVerificationMethod: "DigiLocker",
      updatedAt: new Date(Date.now() - 2500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      digiLockerStatus: "VERIFIED",
      updatedAt: new Date(Date.now() - 2400),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      aadhaarEsignStatus: "VERIFIED",
      updatedAt: new Date(Date.now() - 2300),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Ravi Kumar",
      preferredArea: "Ward 06: Purani Bazaar Dhobi Tola (पुरानी बाजार धोबी टोला)",
      whatsappNumber: "919876543210",
      kycStatus: "SUBMITTED",
      kycFullName: "Ravi Kumar",
      kycIdType: "Aadhaar Card",
      kycIdLast4: "4829",
      kycAadhaarLast4: "4829",
      kycPanNumber: "ABCDE1234F",
      kycVoterIdNumber: "BR/14/164/012345",
      kycVerificationMethod: "DigiLocker + Aadhaar eSign",
      kycDigiLockerRef: "DL-UIDAI-2026-9981",
      kycAadhaarEsignRef: "ESIGN-TXN-771234",
      kycFullAddress: "Near Purani Bazaar Masjid, Tarapur 813221",
      kycPrimarySkill: "Electrician & Delivery",
      kycArea: "Ward 06: Purani Bazaar Dhobi Tola (पुरानी बाजार धोबी टोला)",
      kycDocAttached: true,
      panDocUploaded: true,
      aadhaarDocUploaded: true,
      voterIdDocUploaded: true,
      digiLockerStatus: "SUBMITTED",
      aadhaarEsignStatus: "SUBMITTED",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Invalid PAN format rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      kycStatus: "SUBMITTED",
      kycPanNumber: "INVALID123",
      updatedAt: new Date(Date.now() - 1800),
    })
  );

  // Task Poster (Bob) CANNOT read Alice's private /users/{uid} doc directly (PAN/Voter ID remain private to Owner & Admin)
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Admin CAN read Alice's full KYC doc and verify her (including DigiLocker & Aadhaar eSign statuses)
  await assertSucceeds(adminDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      kycStatus: "VERIFIED",
      digiLockerStatus: "VERIFIED",
      aadhaarEsignStatus: "VERIFIED",
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Verified Alice can still update preferredArea without resetting KYC
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredArea: "Ward 14: Gandhinagar & Kumhar Tola, Tarapur (गाँधीनगर व कुम्हार टोला, तारापुर)",
      updatedAt: new Date(Date.now() - 1200),
    })
  );

  // Alice applies to Bob's posted task with masked KYC + DigiLocker/Aadhaar eSign authenticity snapshot
  await assertSucceeds(
    aliceDb.collection("helper_applications").doc("app_for_bob").set(
      validApplicationPayload(ALICE_UID, new Date(Date.now() - 1000), {
        posterUserId: BOB_UID,
        helperKycStatus: "VERIFIED",
        helperArea: "Ward 06: Purani Bazaar Dhobi Tola (पुरानी बाजार धोबी टोला)",
        helperKycSummary: "Aadhaar ••••4829 • PAN ABC••••4F • Voter ID ••••2345",
        helperVerificationMethod: "DigiLocker + Aadhaar eSign",
        helperDigiLockerStatus: "VERIFIED",
        helperAadhaarEsignStatus: "VERIFIED",
        helperSkill: "Electrician & Delivery",
      })
    )
  );

  // Task Poster (Bob) CAN list and get applications for his own posted tasks
  await assertSucceeds(bobDb.collection("helper_applications").where("posterUserId", "==", BOB_UID).get());
  await assertSucceeds(bobDb.collection("helper_applications").doc("app_for_bob").get());

  // Unrelated user (Charlie) CANNOT read Bob's incoming applications
  await assertFails(charlieDb.collection("helper_applications").doc("app_for_bob").get());
  await assertFails(charlieDb.collection("helper_applications").where("posterUserId", "==", BOB_UID).get());
});

// Live Bihar & Tarapur Notices: public active read, Admin-only CRUD/pin, strict official URL enforcement
test("Bihar Notices: Guest/User reads active notices only; Admin CRUD/Pin succeeds; non-official URLs & non-admin writes fail", async () => {
  const guestDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com" }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const created = new Date(Date.now() - 5000);

  const validNotice = {
    title: "Bihar PMS BC/EBC 2026-27 Last Date",
    summary: "Registration & Finalization open 12 Nov - 30 Nov 2026. Ensure Aadhaar-Bank NPCI DBT seeding.",
    category: "Scholarship",
    deadlineText: "12 Nov – 30 Nov 2026",
    officialUrl: "https://pmsonline.bihar.gov.in/",
    urgent: true,
    pinned: true,
    active: true,
    createdAt: created,
    updatedAt: created,
  };

  // Non-admin and guest CANNOT create notices
  await assertFails(guestDb.collection("bihar_notices").doc("notice_guest").set(validNotice));
  await assertFails(aliceDb.collection("bihar_notices").doc("notice_alice").set(validNotice));

  // Admin CANNOT save third-party private blog URLs
  await assertFails(
    adminDb.collection("bihar_notices").doc("notice_blog").set({
      ...validNotice,
      officialUrl: "https://some-private-blog.com/bihar-scholarship",
    })
  );

  // Admin CAN create valid official active & inactive notices
  await assertSucceeds(adminDb.collection("bihar_notices").doc("notice_1").set(validNotice));
  await assertSucceeds(
    adminDb.collection("bihar_notices").doc("notice_hidden").set({
      ...validNotice,
      title: "Draft Munger University Notice",
      category: "Munger University",
      officialUrl: "https://mungeruniversity.ac.in/AllNotification",
      active: false,
      pinned: false,
    })
  );

  // Guest & normal user CAN query active==true notices and get active doc
  await assertSucceeds(guestDb.collection("bihar_notices").where("active", "==", true).get());
  await assertSucceeds(guestDb.collection("bihar_notices").doc("notice_1").get());
  await assertSucceeds(aliceDb.collection("bihar_notices").where("active", "==", true).get());

  // Guest & normal user CANNOT read hidden (active==false) or unfiltered list
  await assertFails(guestDb.collection("bihar_notices").doc("notice_hidden").get());
  await assertFails(guestDb.collection("bihar_notices").get());
  await assertFails(aliceDb.collection("bihar_notices").get());

  // Admin CAN list all notices, toggle pin/edit, and delete
  await assertSucceeds(adminDb.collection("bihar_notices").get());
  await assertSucceeds(
    adminDb.collection("bihar_notices").doc("notice_1").update({
      pinned: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Reject createdAt tampering
  await assertFails(
    adminDb.collection("bihar_notices").doc("notice_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Regular user CANNOT update or delete
  await assertFails(
    aliceDb.collection("bihar_notices").doc("notice_1").update({
      pinned: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(aliceDb.collection("bihar_notices").doc("notice_1").delete());

  // Admin CAN delete
  await assertSucceeds(adminDb.collection("bihar_notices").doc("notice_hidden").delete());
});

// 9. Community Help Forum & Private Volunteer Replies: strict auth gating, zero-trust private reply isolation, terminal locks
test("Community Help Forum: auth-gated posts, strictly private volunteer replies, terminal state & blocked guards", async () => {
  const guestDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com" }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com" }).firestore();
  const charlieDb = testEnv.authenticatedContext("charlie_tarapur_789", { email: "charlie@example.com" }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const created = new Date(Date.now() - 5000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(
      validProfilePayload(ALICE_UID, "alice@example.com", created, { kycStatus: "VERIFIED" })
    );
    await db.collection("users").doc(BOB_UID).set(
      validProfilePayload(BOB_UID, "bob@example.com", created, { kycStatus: "VERIFIED" })
    );
  });

  const validForumPost = {
    userId: ALICE_UID,
    authorName: "Alice Devi",
    authorKycStatus: "VERIFIED",
    title: "Need BP medicine delivery near Purani Bazaar",
    description: "Elderly mother needs Telma 40mg delivered from Purani Bazaar pharmacy before 6 PM.",
    category: "Medicine Delivery",
    area: "Ward 06: Purani Bazaar Dhobi Tola (पुरानी बाजार धोबी टोला)",
    urgent: true,
    status: "OPEN",
    visibility: "VERIFIED_RESIDENTS",
    createdAt: created,
    updatedAt: created,
  };

  // Guests CANNOT read or create forum posts or replies
  await assertFails(guestDb.collection("forum_posts").where("visibility", "==", "VERIFIED_RESIDENTS").get());
  await assertFails(guestDb.collection("forum_posts").doc("fp_guest").set(validForumPost));
  await assertFails(guestDb.collection("forum_replies").get());

  // Signed-in Alice cannot spoof userId or include ghost field
  await assertFails(
    aliceDb.collection("forum_posts").doc("fp_spoof").set({
      ...validForumPost,
      userId: BOB_UID,
    })
  );
  await assertFails(
    aliceDb.collection("forum_posts").doc("fp_ghost").set({
      ...validForumPost,
      phoneLeak: "9876543210",
    })
  );

  // Alice creates valid forum post
  await assertSucceeds(aliceDb.collection("forum_posts").doc("fp_1").set(validForumPost));

  // Signed-in Bob CAN list with visibility filter, CANNOT run unfiltered list
  await assertSucceeds(bobDb.collection("forum_posts").where("visibility", "==", "VERIFIED_RESIDENTS").get());
  await assertFails(bobDb.collection("forum_posts").get());

  // Bob CANNOT edit or delete Alice's forum post
  await assertFails(
    bobDb.collection("forum_posts").doc("fp_1").update({
      status: "RESOLVED",
      updatedAt: new Date(Date.now() - 3000),
    })
  );
  await assertFails(bobDb.collection("forum_posts").doc("fp_1").delete());

  const validReply = {
    postId: "fp_1",
    postTitle: validForumPost.title,
    postAuthorId: ALICE_UID,
    volunteerId: BOB_UID,
    volunteerName: "Bob Kumar",
    volunteerArea: "Ward 06: Purani Bazaar Dhobi Tola (पुरानी बाजार धोबी टोला)",
    volunteerKycStatus: "VERIFIED",
    message: "Main Purani Bazaar me hi hoon, 20 min me dawai pahuncha sakta hoon.",
    privateContactNote: "9876543210 (Purani Bazaar Chowk)",
    authorResponse: "",
    status: "PENDING",
    createdAt: new Date(Date.now() - 3500),
    updatedAt: new Date(Date.now() - 3500),
  };

  // Alice CANNOT volunteer-reply to her own post
  await assertFails(
    aliceDb.collection("forum_replies").doc("fr_self").set({
      ...validReply,
      volunteerId: ALICE_UID,
    })
  );

  // Bob CANNOT spoof postAuthorId or reference non-existent post
  await assertFails(
    bobDb.collection("forum_replies").doc("fr_bad_author").set({
      ...validReply,
      postAuthorId: "charlie_tarapur_789",
    })
  );
  await assertFails(
    bobDb.collection("forum_replies").doc("fr_orphan").set({
      ...validReply,
      postId: "non_existent_post",
    })
  );

  // Bob sends a private volunteer reply to Alice's post
  await assertSucceeds(bobDb.collection("forum_replies").doc("fr_1").set(validReply));

  // PRIVACY ISOLATION: Alice (post author) & Bob (volunteer) can read/list their scoped queries; Charlie (3rd party) is DENIED
  await assertSucceeds(aliceDb.collection("forum_replies").doc("fr_1").get());
  await assertSucceeds(aliceDb.collection("forum_replies").where("postAuthorId", "==", ALICE_UID).get());
  await assertSucceeds(bobDb.collection("forum_replies").doc("fr_1").get());
  await assertSucceeds(bobDb.collection("forum_replies").where("volunteerId", "==", BOB_UID).get());

  await assertFails(charlieDb.collection("forum_replies").doc("fr_1").get());
  await assertFails(charlieDb.collection("forum_replies").where("postAuthorId", "==", ALICE_UID).get());
  await assertFails(charlieDb.collection("forum_replies").where("volunteerId", "==", BOB_UID).get());
  await assertFails(charlieDb.collection("forum_replies").get());
  await assertFails(bobDb.collection("forum_replies").get());

  // Bob can edit own pending message, CANNOT self-accept
  await assertSucceeds(
    bobDb.collection("forum_replies").doc("fr_1").update({
      message: "Updated: Main 15 minute me pahunch jaunga.",
      updatedAt: new Date(Date.now() - 2500),
    })
  );
  await assertFails(
    bobDb.collection("forum_replies").doc("fr_1").update({
      status: "ACCEPTED",
      updatedAt: new Date(Date.now() - 2400),
    })
  );

  // Alice (post author) privately replies and accepts Bob's offer, then marks completed
  await assertSucceeds(
    aliceDb.collection("forum_replies").doc("fr_1").update({
      authorResponse: "Dhanyawad Bob ji, kripya Masjid Gali gate par call karein.",
      status: "ACCEPTED",
      updatedAt: new Date(Date.now() - 2000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("forum_replies").doc("fr_1").update({
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Terminal state lock: once COMPLETED, neither Bob nor Alice can mutate the reply
  await assertFails(
    aliceDb.collection("forum_replies").doc("fr_1").update({
      status: "PENDING",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice marks post RESOLVED -> terminal state lock prevents further edits & new volunteer replies
  await assertSucceeds(
    aliceDb.collection("forum_posts").doc("fp_1").update({
      status: "RESOLVED",
      updatedAt: new Date(Date.now() - 1200),
    })
  );
  await assertFails(
    aliceDb.collection("forum_posts").doc("fp_1").update({
      status: "OPEN",
      updatedAt: new Date(Date.now() - 900),
    })
  );
  await assertFails(
    charlieDb.collection("forum_replies").doc("fr_late").set({
      ...validReply,
      volunteerId: "charlie_tarapur_789",
      volunteerName: "Charlie",
    })
  );

  // Admin can moderate/delete
  await assertSucceeds(adminDb.collection("forum_replies").get());
  await assertSucceeds(adminDb.collection("forum_posts").doc("fp_1").delete());
});

// 10. Forum Minimal Profile & Available Volunteer Split Collection: Display Name + Volunteer toggle + anti-spoofing
test("Forum Profile & Available Volunteers: owner updates displayName & volunteer toggle; guests & spoofing denied", async () => {
  const guestDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com" }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com" }).firestore();
  const now = new Date(Date.now() - 3000);

  // Alice initializes her user profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, "alice@example.com", now))
  );

  // Alice updates Display Name and marks herself Available Volunteer in /users/{uid}
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Didi (Ward 06)",
      availableVolunteer: true,
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Alice CANNOT spoof kycStatus='VERIFIED' in /forum_volunteers/{uid} while /users/{uid} is UNVERIFIED
  await assertFails(
    aliceDb.collection("forum_volunteers").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Didi (Ward 06)",
      area: "Ward 06: Purani Bazaar Dhobi Tola (पुरानी बाजार धोबी टोला)",
      kycStatus: "VERIFIED",
      available: true,
      updatedAt: new Date(Date.now() - 1800),
    })
  );

  // Alice writes valid PII-free entry to /forum_volunteers/{uid}
  await assertSucceeds(
    aliceDb.collection("forum_volunteers").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Didi (Ward 06)",
      area: "Ward 06: Purani Bazaar Dhobi Tola (पुरानी बाजार धोबी टोला)",
      kycStatus: "UNVERIFIED",
      available: true,
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Signed-in Bob CAN list available==true volunteers; Guest & unfiltered list DENIED
  await assertSucceeds(bobDb.collection("forum_volunteers").where("available", "==", true).get());
  await assertFails(guestDb.collection("forum_volunteers").where("available", "==", true).get());
  await assertFails(bobDb.collection("forum_volunteers").get());

  // Bob CANNOT modify or delete Alice's volunteer profile
  await assertFails(
    bobDb.collection("forum_volunteers").doc(ALICE_UID).update({
      available: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("forum_volunteers").doc(ALICE_UID).delete());

  // Alice marks herself unavailable -> Bob can no longer get her doc directly
  await assertSucceeds(
    aliceDb.collection("forum_volunteers").doc(ALICE_UID).update({
      available: false,
      updatedAt: new Date(Date.now() - 800),
    })
  );
  await assertFails(bobDb.collection("forum_volunteers").doc(ALICE_UID).get());
  await assertSucceeds(aliceDb.collection("forum_volunteers").doc(ALICE_UID).get());
});

// 11. Forum Categories (Medical/Errands/Lost & Found), Status (Pending -> In Progress -> Completed), & Private Chat Sub-collection
test("Forum Categories, Post Status Lifecycle & Private Chat Sub-collection: strict 1-on-1 isolation and immutability", async () => {
  const guestDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com" }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com" }).firestore();
  const charlieDb = testEnv.authenticatedContext("charlie_tarapur_789", { email: "charlie@example.com" }).firestore();
  const created = new Date(Date.now() - 5000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(
      validProfilePayload(ALICE_UID, "alice@example.com", created, { kycStatus: "VERIFIED" })
    );
    await db.collection("users").doc(BOB_UID).set(
      validProfilePayload(BOB_UID, "bob@example.com", created, { kycStatus: "VERIFIED" })
    );
  });

  // Alice creates a Medical help request with initial status: "Pending"
  await assertSucceeds(
    aliceDb.collection("forum_posts").doc("fp_med_1").set({
      userId: ALICE_UID,
      authorName: "Alice Devi",
      authorKycStatus: "VERIFIED",
      title: "Insulin vial needed from Tarapur Bazaar",
      description: "Need quick medical pickup from Tarapur Bazaar pharmacy.",
      category: "Medical",
      area: "Ward 06: Purani Bazaar Dhobi Tola (पुरानी बाजार धोबी टोला)",
      urgent: true,
      status: "Pending",
      visibility: "VERIFIED_RESIDENTS",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Alice transitions status: Pending -> In Progress
  await assertSucceeds(
    aliceDb.collection("forum_posts").doc("fp_med_1").update({
      status: "In Progress",
      updatedAt: new Date(Date.now() - 4000),
    })
  );

  // Bob opens a private volunteer reply thread on Alice's request
  await assertSucceeds(
    bobDb.collection("forum_replies").doc("fr_chat_1").set({
      postId: "fp_med_1",
      postTitle: "Insulin vial needed from Tarapur Bazaar",
      postAuthorId: ALICE_UID,
      volunteerId: BOB_UID,
      volunteerName: "Bob Kumar",
      volunteerArea: "Ward 06: Purani Bazaar Dhobi Tola (पुरानी बाजार धोबी टोला)",
      volunteerKycStatus: "VERIFIED",
      message: "Main medical store ke paas hoon, madad kar sakta hoon.",
      privateContactNote: "",
      authorResponse: "",
      status: "PENDING",
      createdAt: new Date(Date.now() - 3500),
      updatedAt: new Date(Date.now() - 3500),
    })
  );

  const chatCol = (db) => db.collection("forum_replies").doc("fr_chat_1").collection("messages");

  // Bob & Alice exchange private sub-collection chat messages
  await assertSucceeds(
    chatCol(bobDb).doc("msg_1").set({
      senderId: BOB_UID,
      senderName: "Bob Kumar",
      text: "Kaunsi pharmacy se lena hai?",
      postAuthorId: ALICE_UID,
      volunteerId: BOB_UID,
      createdAt: new Date(Date.now() - 3000),
    })
  );
  await assertSucceeds(
    chatCol(aliceDb).doc("msg_2").set({
      senderId: ALICE_UID,
      senderName: "Alice Devi",
      text: "Maa Durga Medical, Purani Bazaar. Dhanyawad!",
      postAuthorId: ALICE_UID,
      volunteerId: BOB_UID,
      createdAt: new Date(Date.now() - 2500),
    })
  );

  // Both Alice & Bob can list messages with their participant filter
  await assertSucceeds(chatCol(aliceDb).where("postAuthorId", "==", ALICE_UID).get());
  await assertSucceeds(chatCol(bobDb).where("volunteerId", "==", BOB_UID).get());

  // ZERO-TRUST ISOLATION: Guest and Charlie (3rd party) CANNOT read, list, or send chat messages in this thread
  await assertFails(chatCol(guestDb).where("postAuthorId", "==", ALICE_UID).get());
  await assertFails(chatCol(charlieDb).doc("msg_1").get());
  await assertFails(chatCol(charlieDb).where("postAuthorId", "==", ALICE_UID).get());
  await assertFails(chatCol(charlieDb).where("volunteerId", "==", BOB_UID).get());
  await assertFails(chatCol(bobDb).get()); // Unfiltered list denied
  await assertFails(
    chatCol(charlieDb).doc("msg_intrude").set({
      senderId: "charlie_tarapur_789",
      senderName: "Charlie",
      text: "Trying to intrude",
      postAuthorId: ALICE_UID,
      volunteerId: BOB_UID,
      createdAt: new Date(Date.now() - 2000),
    })
  );

  // Chat messages are immutable (updates rejected)
  await assertFails(chatCol(bobDb).doc("msg_1").update({ text: "Tampered text" }));

  // Alice marks post Completed -> terminal state locked
  await assertSucceeds(
    aliceDb.collection("forum_posts").doc("fp_med_1").update({
      status: "Completed",
      updatedAt: new Date(Date.now() - 1500),
    })
  );
  await assertFails(
    aliceDb.collection("forum_posts").doc("fp_med_1").update({
      status: "Pending",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

// 12. Favorite Gov Portals & Privacy-Safe Live Location Tracking (Accepted Tasks Only)
test("Favorite Portals & Accepted Task Live Location: strictly isolated to Task Creator & Accepted Helper; blocked on public tasks & non-accepted status", async () => {
  const guestDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com" }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com" }).firestore();
  const charlieDb = testEnv.authenticatedContext("charlie_tarapur_789", { email: "charlie@example.com" }).firestore();
  const now = new Date(Date.now() - 5000);

  // Alice creates profile and saves favorite government portals
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, "alice@example.com", now))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      favoritePortalIds: ["rtps_bihar", "bihar_bhumi", "tarapur_np"],
      updatedAt: new Date(Date.now() - 4000),
    })
  );
  // Bob cannot modify Alice's favorite portals
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      favoritePortalIds: ["rtps_bihar"],
      updatedAt: new Date(Date.now() - 3900),
    })
  );

  // Public /tasks collection MUST reject any GPS fields (never expose GPS publicly on Home feed)
  await assertFails(
    bobDb.collection("tasks").doc("t_gps_leak").set(
      validTaskPayload(BOB_UID, now, {
        helperLat: 25.1615,
        helperLng: 86.6522,
      })
    )
  );

  // Seed approved parent task owned by Bob
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("tasks").doc("task_approved_1").set(matchingParentTaskPayload(BOB_UID, now));
  });

  // Alice applies to Bob's task (status = APPLIED)
  await assertSucceeds(
    aliceDb.collection("helper_applications").doc("app_live_1").set(
      validApplicationPayload(ALICE_UID, now, {
        posterUserId: BOB_UID,
        status: "APPLIED",
      })
    )
  );

  // Jumping directly from APPLIED -> COMPLETED is DENIED (must go through ACCEPTED first)
  await assertFails(
    bobDb.collection("helper_applications").doc("app_live_1").update({
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 3600),
    })
  );
  await assertFails(
    aliceDb.collection("helper_applications").doc("app_live_1").update({
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 3600),
    })
  );

  // Live location CANNOT be written while status is still APPLIED
  await assertFails(
    aliceDb.collection("helper_applications").doc("app_live_1").update({
      helperLat: 25.1615,
      helperLng: 86.6522,
      locationUpdatedAt: new Date(Date.now() - 3500),
      updatedAt: new Date(Date.now() - 3500),
    })
  );

  // Helper (Alice) CANNOT self-accept her own application
  await assertFails(
    aliceDb.collection("helper_applications").doc("app_live_1").update({
      status: "ACCEPTED",
      updatedAt: new Date(Date.now() - 3400),
    })
  );

  // Unrelated Charlie CANNOT accept Bob's task application
  await assertFails(
    charlieDb.collection("helper_applications").doc("app_live_1").update({
      status: "ACCEPTED",
      updatedAt: new Date(Date.now() - 3300),
    })
  );

  // Task Creator (Bob) accepts Alice -> status becomes ACCEPTED
  await assertSucceeds(
    bobDb.collection("helper_applications").doc("app_live_1").update({
      status: "ACCEPTED",
      updatedAt: new Date(Date.now() - 3000),
    })
  );

  // Accepted Helper (Alice) CAN update ONLY helperLat/helperLng
  await assertSucceeds(
    aliceDb.collection("helper_applications").doc("app_live_1").update({
      helperLat: 25.1632,
      helperLng: 86.6541,
      locationUpdatedAt: new Date(Date.now() - 2500),
      updatedAt: new Date(Date.now() - 2500),
    })
  );

  // Helper (Alice) CANNOT overwrite creatorLat/creatorLng
  await assertFails(
    aliceDb.collection("helper_applications").doc("app_live_1").update({
      creatorLat: 25.1615,
      creatorLng: 86.6522,
      locationUpdatedAt: new Date(Date.now() - 2400),
      updatedAt: new Date(Date.now() - 2400),
    })
  );

  // Task Creator (Bob) CAN update ONLY creatorLat/creatorLng
  await assertSucceeds(
    bobDb.collection("helper_applications").doc("app_live_1").update({
      creatorLat: 25.1615,
      creatorLng: 86.6522,
      locationUpdatedAt: new Date(Date.now() - 2000),
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Task Creator (Bob) CANNOT overwrite helperLat/helperLng
  await assertFails(
    bobDb.collection("helper_applications").doc("app_live_1").update({
      helperLat: 25.1700,
      helperLng: 86.6600,
      locationUpdatedAt: new Date(Date.now() - 1900),
      updatedAt: new Date(Date.now() - 1900),
    })
  );

  // PRIVACY ISOLATION: Both Alice & Bob can read live coordinates; Guest & Charlie are strictly DENIED
  await assertSucceeds(aliceDb.collection("helper_applications").doc("app_live_1").get());
  await assertSucceeds(bobDb.collection("helper_applications").doc("app_live_1").get());
  await assertFails(guestDb.collection("helper_applications").doc("app_live_1").get());
  await assertFails(charlieDb.collection("helper_applications").doc("app_live_1").get());
  await assertFails(
    charlieDb.collection("helper_applications").doc("app_live_1").update({
      helperLat: 25.16,
      helperLng: 86.65,
      locationUpdatedAt: new Date(Date.now() - 1800),
      updatedAt: new Date(Date.now() - 1800),
    })
  );

  // Task Creator (Bob) marks application COMPLETED -> further GPS writes are strictly DENIED
  await assertSucceeds(
    bobDb.collection("helper_applications").doc("app_live_1").update({
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 1500),
    })
  );
  await assertFails(
    aliceDb.collection("helper_applications").doc("app_live_1").update({
      helperLat: 25.1640,
      helperLng: 86.6550,
      locationUpdatedAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

// 13. Unverified Admin Email: email_verified: false MUST be denied admin read/write even with matching admin email
test("Unverified Admin Email: email_verified false is denied admin reads and writes", async () => {
  const unverifiedAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const verifiedAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const now = new Date(Date.now() - 4000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, "alice@example.com", now));
    await db.collection("tasks").doc("t_pending_admin").set(validTaskPayload(ALICE_UID, now, { status: "pending" }));
    await db.collection("complaints").doc("comp_admin_check").set(validComplaintPayload(ALICE_UID, now));
  });

  // Unverified admin email CANNOT list users, read pending tasks, approve tasks, list complaints, or update app_settings
  await assertFails(unverifiedAdminDb.collection("users").get());
  await assertFails(unverifiedAdminDb.collection("tasks").get());
  await assertFails(unverifiedAdminDb.collection("tasks").doc("t_pending_admin").get());
  await assertFails(
    unverifiedAdminDb.collection("tasks").doc("t_pending_admin").update({
      status: "approved",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(unverifiedAdminDb.collection("complaints").get());
  await assertFails(
    unverifiedAdminDb.collection("app_settings").doc("support_upi").set({
      enabled: true,
      deepLinkUpiId: "BHARATPE.0104652875@indus",
      copyUpiId: "9768886886@ptyes",
      receiverName: "MOHAMMAD SHADAB AFTAB ANSARI",
      customQrBase64: "",
      updatedAt: now,
    })
  );

  // Verified admin email CAN perform admin reads and writes
  await assertSucceeds(verifiedAdminDb.collection("users").get());
  await assertSucceeds(verifiedAdminDb.collection("tasks").doc("t_pending_admin").get());
  await assertSucceeds(
    verifiedAdminDb.collection("tasks").doc("t_pending_admin").update({
      status: "approved",
      updatedAt: new Date(Date.now() - 900),
    })
  );
  await assertSucceeds(verifiedAdminDb.collection("complaints").get());
});

// 14. Helper Applications KYC Anti-Spoofing: must match owner's /users/{uid} KYC & verification step statuses
test("Helper Applications KYC Anti-Spoofing: spoofing VERIFIED denied; matching status allowed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com" }).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const now = new Date(Date.now() - 4000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(
      validProfilePayload(ALICE_UID, "alice@example.com", now, {
        kycStatus: "UNVERIFIED",
        digiLockerStatus: "NOT_STARTED",
        aadhaarEsignStatus: "NOT_STARTED",
      })
    );
    await db.collection("tasks").doc("task_approved_1").set(
      matchingParentTaskPayload(BOB_UID, now)
    );
  });

  // Spoofing helperKycStatus: 'VERIFIED' while UNVERIFIED is denied
  await assertFails(
    aliceDb.collection("helper_applications").doc("app_spoof_kyc").set(
      validApplicationPayload(ALICE_UID, now, {
        taskId: "task_approved_1",
        posterUserId: BOB_UID,
        helperKycStatus: "VERIFIED",
      })
    )
  );

  // Spoofing helperDigiLockerStatus: 'VERIFIED' while NOT_STARTED is denied
  await assertFails(
    aliceDb.collection("helper_applications").doc("app_spoof_dl").set(
      validApplicationPayload(ALICE_UID, now, {
        taskId: "task_approved_1",
        posterUserId: BOB_UID,
        helperKycStatus: "UNVERIFIED",
        helperDigiLockerStatus: "VERIFIED",
      })
    )
  );

  // Matching UNVERIFIED / NOT_STARTED status is allowed
  await assertSucceeds(
    aliceDb.collection("helper_applications").doc("app_match_unverified").set(
      validApplicationPayload(ALICE_UID, now, {
        taskId: "task_approved_1",
        posterUserId: BOB_UID,
        helperKycStatus: "UNVERIFIED",
        helperDigiLockerStatus: "NOT_STARTED",
      })
    )
  );

  // After Admin verifies Alice, matching VERIFIED status is allowed
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      kycStatus: "VERIFIED",
      digiLockerStatus: "VERIFIED",
      updatedAt: new Date(Date.now() - 2000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("helper_applications").doc("app_match_verified").set(
      validApplicationPayload(ALICE_UID, new Date(Date.now() - 1000), {
        taskId: "task_approved_1",
        posterUserId: BOB_UID,
        helperKycStatus: "VERIFIED",
        helperDigiLockerStatus: "VERIFIED",
      })
    )
  );
});

// 15. Helper Applications Task Integrity: missing/unapproved task or mismatched posterUserId MUST be denied
test("Helper Applications Task Integrity: missing task, pending task, or mismatched posterUserId denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com" }).firestore();
  const now = new Date(Date.now() - 4000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, "alice@example.com", now));
    await db.collection("tasks").doc("task_pending_1").set(
      matchingParentTaskPayload(BOB_UID, now, { status: "pending" })
    );
    await db.collection("tasks").doc("task_approved_2").set(
      matchingParentTaskPayload(BOB_UID, now)
    );
  });

  // Missing taskId denied
  await assertFails(
    aliceDb.collection("helper_applications").doc("app_missing_task").set(
      validApplicationPayload(ALICE_UID, now, {
        taskId: "task_does_not_exist",
        posterUserId: BOB_UID,
      })
    )
  );

  // Unapproved (pending) task denied
  await assertFails(
    aliceDb.collection("helper_applications").doc("app_pending_task").set(
      validApplicationPayload(ALICE_UID, now, {
        taskId: "task_pending_1",
        posterUserId: BOB_UID,
      })
    )
  );

  // Mismatched posterUserId denied
  await assertFails(
    aliceDb.collection("helper_applications").doc("app_bad_poster").set(
      validApplicationPayload(ALICE_UID, now, {
        taskId: "task_approved_2",
        posterUserId: "wrong_poster_uid",
      })
    )
  );

  // Self-application (Bob applying to Bob's own task) is denied
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com" }).firestore();
  await assertFails(
    bobDb.collection("helper_applications").doc("app_self_apply").set(
      validApplicationPayload(BOB_UID, now, {
        taskId: "task_approved_2",
        posterUserId: BOB_UID,
      })
    )
  );

  // Matching approved task & posterUserId succeeds
  await assertSucceeds(
    aliceDb.collection("helper_applications").doc("app_valid_task").set(
      validApplicationPayload(ALICE_UID, now, {
        taskId: "task_approved_2",
        posterUserId: BOB_UID,
      })
    )
  );
});

// 16. Forum Posts & Replies KYC Anti-Spoofing: spoofing VERIFIED KYC denied while UNVERIFIED
test("Forum Posts & Replies KYC Anti-Spoofing: spoofing VERIFIED status denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com" }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com" }).firestore();
  const now = new Date(Date.now() - 4000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(
      validProfilePayload(ALICE_UID, "alice@example.com", now, { kycStatus: "UNVERIFIED" })
    );
    await db.collection("users").doc(BOB_UID).set(
      validProfilePayload(BOB_UID, "bob@example.com", now, { kycStatus: "UNVERIFIED" })
    );
  });

  const baseForumPost = {
    userId: ALICE_UID,
    authorName: "Alice Devi",
    authorKycStatus: "UNVERIFIED",
    title: "Need medicine pickup near Tarapur Bazaar",
    description: "Need urgent pickup from pharmacy near Purani Bazaar.",
    category: "Medicine Delivery",
    area: "Ward 06: Purani Bazaar Dhobi Tola (पुरानी बाजार धोबी टोला)",
    urgent: true,
    status: "OPEN",
    visibility: "VERIFIED_RESIDENTS",
    createdAt: now,
    updatedAt: now,
  };

  // Alice CANNOT spoof authorKycStatus: 'VERIFIED'
  await assertFails(
    aliceDb.collection("forum_posts").doc("fp_spoof_kyc").set({
      ...baseForumPost,
      authorKycStatus: "VERIFIED",
    })
  );

  // Matching UNVERIFIED post succeeds
  await assertSucceeds(aliceDb.collection("forum_posts").doc("fp_unverified_ok").set(baseForumPost));

  const baseReply = {
    postId: "fp_unverified_ok",
    postTitle: baseForumPost.title,
    postAuthorId: ALICE_UID,
    volunteerId: BOB_UID,
    volunteerName: "Bob Kumar",
    volunteerArea: "Ward 06: Purani Bazaar Dhobi Tola (पुरानी बाजार धोबी टोला)",
    volunteerKycStatus: "UNVERIFIED",
    message: "Main madad kar sakta hoon.",
    privateContactNote: "",
    authorResponse: "",
    status: "PENDING",
    createdAt: new Date(Date.now() - 2000),
    updatedAt: new Date(Date.now() - 2000),
  };

  // Bob CANNOT spoof volunteerKycStatus: 'VERIFIED'
  await assertFails(
    bobDb.collection("forum_replies").doc("fr_spoof_kyc").set({
      ...baseReply,
      volunteerKycStatus: "VERIFIED",
    })
  );

  // Matching UNVERIFIED reply succeeds
  await assertSucceeds(bobDb.collection("forum_replies").doc("fr_unverified_ok").set(baseReply));
});

// 17. Blocked User Complaints Enforcement: blocked user denied complaints create and update
test("Blocked User Complaints: blocked user denied create and update", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com" }).firestore();
  const now = new Date(Date.now() - 4000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(
      validProfilePayload(ALICE_UID, "alice@example.com", now, { blocked: true })
    );
    await db.collection("complaints").doc("comp_existing_blocked").set(
      validComplaintPayload(ALICE_UID, now, { status: "DRAFT" })
    );
  });

  // Blocked Alice CANNOT create a new complaint
  await assertFails(
    aliceDb.collection("complaints").doc("comp_blocked_create").set(
      validComplaintPayload(ALICE_UID, new Date(Date.now() - 1000))
    )
  );

  // Blocked Alice CANNOT update her existing complaint
  await assertFails(
    aliceDb.collection("complaints").doc("comp_existing_blocked").update({
      details: "Trying to update complaint while blocked.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

// 18. Complaints portalUrl Scheme Validation: http:// and javascript: denied, https:// allowed
test("Complaints portalUrl Scheme: http and javascript denied; https allowed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com" }).firestore();
  const now = new Date(Date.now() - 4000);

  // http:// denied
  await assertFails(
    aliceDb.collection("complaints").doc("comp_http").set(
      validComplaintPayload(ALICE_UID, now, {
        portalUrl: "http://www.tarapurnagarpanchayat.in/grievance",
      })
    )
  );

  // javascript: denied
  await assertFails(
    aliceDb.collection("complaints").doc("comp_js").set(
      validComplaintPayload(ALICE_UID, now, {
        portalUrl: "javascript:alert(1)",
      })
    )
  );

  // https:// allowed
  await assertSucceeds(
    aliceDb.collection("complaints").doc("comp_https").set(
      validComplaintPayload(ALICE_UID, now, {
        portalUrl: "https://www.tarapurnagarpanchayat.in/grievance",
      })
    )
  );
});
