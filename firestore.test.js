const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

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

test("Unauthenticated user: cannot read or write pledges, dhikr, or settings", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const pastTime = new Date(Date.now() - 2000);

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("pledges").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("pledges")
      .doc("primary")
      .set({
        userId: ALICE_UID,
        label: "Private Pledge",
        streakStartEpochMs: Date.now() - 86400000,
        longestStreakDays: 1,
        totalCleanDays: 1,
        totalResets: 0,
        lastCheckInDate: "",
        lastReflectionNote: "",
        createdAt: pastTime,
        updatedAt: pastTime,
      })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("dhikr").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("settings")
      .doc("preferences")
      .get()
  );
});

test("Authenticated owner: pledge create, list, daily check-in, reset, rename, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const pledgeRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("pledges")
    .doc("primary");

  await assertSucceeds(
    pledgeRef.set({
      userId: ALICE_UID,
      label: "Private Pledge",
      streakStartEpochMs: Date.now() - 86400000 * 3,
      longestStreakDays: 3,
      totalCleanDays: 3,
      totalResets: 0,
      lastCheckInDate: "",
      lastReflectionNote: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("pledges").get()
  );

  // Daily check-in partial update
  await assertSucceeds(
    pledgeRef.update({
      lastCheckInDate: "2026-12-15",
      lastReflectionNote: "Alhamdulillah for another day of peace.",
      totalCleanDays: 4,
      longestStreakDays: 4,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Rename label partial update
  await assertSucceeds(
    pledgeRef.update({
      label: "Evening Steadfastness",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Renew Tawbah (reset) partial update
  await assertSucceeds(
    pledgeRef.update({
      streakStartEpochMs: Date.now(),
      longestStreakDays: 4,
      totalResets: 1,
      lastReflectionNote: "Renewed intention with hope in Allah's mercy.",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  await assertSucceeds(pledgeRef.delete());
});

test("Pledge security bounds: reject id field, ghost fields, future timestamps, and immutable mutations", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const pledgesCol = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("pledges");

  // Reject @DocumentId 'id' inside payload
  await assertFails(
    pledgesCol.doc("pledge_2").set({
      id: "pledge_2",
      userId: ALICE_UID,
      label: "Private Pledge",
      streakStartEpochMs: Date.now(),
      longestStreakDays: 0,
      totalCleanDays: 0,
      totalResets: 0,
      lastCheckInDate: "",
      lastReflectionNote: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    pledgesCol.doc("pledge_3").set({
      userId: ALICE_UID,
      label: "Private Pledge",
      streakStartEpochMs: Date.now(),
      longestStreakDays: 0,
      totalCleanDays: 0,
      totalResets: 0,
      lastCheckInDate: "",
      lastReflectionNote: "",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: created,
    })
  );

  // Create valid pledge then test invalid updates
  await assertSucceeds(
    pledgesCol.doc("pledge_valid").set({
      userId: ALICE_UID,
      label: "Private Pledge",
      streakStartEpochMs: Date.now(),
      longestStreakDays: 0,
      totalCleanDays: 0,
      totalResets: 0,
      lastCheckInDate: "",
      lastReflectionNote: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    pledgesCol.doc("pledge_valid").update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject ghost field
  await assertFails(
    pledgesCol.doc("pledge_valid").update({
      label: "Updated",
      isAdmin: true,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject oversized label (> 40 chars)
  await assertFails(
    pledgesCol.doc("pledge_valid").update({
      label: "A".repeat(41),
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Dhikr and Settings: owner create/update succeed and invalid settings doc ID fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const dhikrRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("dhikr")
    .doc("astaghfirullah");

  await assertSucceeds(
    dhikrRef.set({
      userId: ALICE_UID,
      phraseKey: "astaghfirullah",
      sessionCount: 1,
      lifetimeCount: 1,
      targetCount: 100,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    dhikrRef.update({
      sessionCount: 33,
      lifetimeCount: 33,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    dhikrRef.update({
      sessionCount: 0,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Settings preferences doc
  const prefRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("settings")
    .doc("preferences");

  await assertSucceeds(
    prefRef.set({
      userId: ALICE_UID,
      nightlyReminderEnabled: true,
      reminderHour: 21,
      reminderMinute: 0,
      hapticFeedbackEnabled: true,
      showTransliteration: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    prefRef.update({
      nightlyReminderEnabled: false,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Wrong settings doc id rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("settings")
      .doc("other")
      .set({
        userId: ALICE_UID,
        nightlyReminderEnabled: true,
        reminderHour: 21,
        reminderMinute: 0,
        hapticFeedbackEnabled: true,
        showTransliteration: true,
        createdAt: created,
        updatedAt: created,
      })
  );
});

test("Cross-user isolation: Alice cannot read or modify Bob's pledges, dhikr, or preferences", async () => {
  const past = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const adminDb = context.firestore();
    await adminDb
      .collection("users")
      .doc(BOB_UID)
      .collection("pledges")
      .doc("primary")
      .set({
        userId: BOB_UID,
        label: "Bob's Private Pledge",
        streakStartEpochMs: Date.now() - 86400000,
        longestStreakDays: 1,
        totalCleanDays: 1,
        totalResets: 0,
        lastCheckInDate: "",
        lastReflectionNote: "",
        createdAt: past,
        updatedAt: past,
      });
    await adminDb
      .collection("users")
      .doc(BOB_UID)
      .collection("dhikr")
      .doc("astaghfirullah")
      .set({
        userId: BOB_UID,
        phraseKey: "astaghfirullah",
        sessionCount: 10,
        lifetimeCount: 50,
        targetCount: 100,
        createdAt: past,
        updatedAt: past,
      });
    await adminDb
      .collection("users")
      .doc(BOB_UID)
      .collection("settings")
      .doc("preferences")
      .set({
        userId: BOB_UID,
        nightlyReminderEnabled: true,
        reminderHour: 21,
        reminderMinute: 0,
        hapticFeedbackEnabled: true,
        showTransliteration: true,
        createdAt: past,
        updatedAt: past,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("pledges").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("pledges")
      .doc("primary")
      .update({ label: "Hijacked", updatedAt: new Date(Date.now() - 500) })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("dhikr")
      .doc("astaghfirullah")
      .get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("settings")
      .doc("preferences")
      .get()
  );
});
