const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, ts = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    seededDefaults: true,
    soundEnabled: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validTaskPayload(uid, overrides = {}, ts = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    title: "Spelling",
    badgeName: "Word Wizard",
    careType: "FEED",
    iconKey: "spelling",
    stardustReward: 20,
    activeDays: [1, 2, 3, 4, 5, 6, 7],
    sortOrder: 0,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validCompletionPayload(uid, taskId, overrides = {}, ts = new Date(Date.now() - 1000)) {
  return {
    userId: uid,
    taskId,
    dateKey: "2026-11-20",
    taskTitle: "Spelling",
    badgeName: "Word Wizard",
    careType: "FEED",
    iconKey: "spelling",
    stardustEarned: 20,
    completedAt: ts,
    ...overrides,
  };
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

test("Unauthenticated user cannot read or write profiles, tasks, or completions", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("tasks").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tasks")
      .doc("preset_spelling")
      .set(validTaskPayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("completions").get()
  );
});

test("Owner can create, read, and partially update their profile; cross-user & ghost fields denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update of soundEnabled succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      soundEnabled: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt change rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field shadow update rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read & write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      soundEnabled: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Users root collection list rejected
  await assertFails(aliceDb.collection("users").get());
});

test("Owner can create, list, update, and delete Kotlin-aligned tasks; invalid payloads rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Empty subcollection list succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").get()
  );

  // Create daily preset task
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tasks")
      .doc("preset_spelling")
      .set(validTaskPayload(ALICE_UID, {}, created))
  );

  // Create weekend preset task (Piano)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tasks")
      .doc("preset_piano")
      .set(
        validTaskPayload(
          ALICE_UID,
          {
            title: "Piano",
            badgeName: "Melody Maestro",
            careType: "PLAYTIME",
            iconKey: "piano",
            stardustReward: 30,
            activeDays: [6, 7],
            sortOrder: 3,
          },
          created
        )
      )
  );

  // List tasks succeeds for owner, fails for Bob
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tasks")
      .orderBy("sortOrder")
      .get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("tasks").get()
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tasks")
      .doc("preset_spelling")
      .update({
        title: "Daily Spelling Practice",
        stardustReward: 25,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject extra @DocumentId 'id' field on create
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tasks")
      .doc("bad_id_task")
      .set({
        id: "bad_id_task",
        ...validTaskPayload(ALICE_UID, {}, created),
      })
  );

  // Reject invalid activeDays (day 8) and future timestamp
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tasks")
      .doc("bad_days")
      .set(validTaskPayload(ALICE_UID, { activeDays: [1, 8] }, created))
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tasks")
      .doc("future_ts")
      .set(validTaskPayload(ALICE_UID, {}, new Date(Date.now() + 60000)))
  );

  // Reject cross-user delete
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tasks")
      .doc("preset_spelling")
      .delete()
  );

  // Owner delete succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tasks")
      .doc("preset_piano")
      .delete()
  );
});

test("Completions enforce parent task existence, ownership, schema, and disallow updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Creating completion for non-existent task fails
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("completions")
      .doc("2026-11-20_missing_task")
      .set(validCompletionPayload(ALICE_UID, "missing_task"))
  );

  // Seed existing task first
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tasks")
      .doc("preset_spelling")
      .set(validTaskPayload(ALICE_UID))
  );

  // Create valid completion succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("completions")
      .doc("2026-11-20_preset_spelling")
      .set(validCompletionPayload(ALICE_UID, "preset_spelling"))
  );

  // List completions succeeds for owner, fails for Bob
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("completions").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("completions").get()
  );

  // Update completion rejected (append/delete only)
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("completions")
      .doc("2026-11-20_preset_spelling")
      .update({ stardustEarned: 100 })
  );

  // Invalid dateKey rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("completions")
      .doc("bad_date_preset_spelling")
      .set(
        validCompletionPayload(ALICE_UID, "preset_spelling", {
          dateKey: "20-11-2026",
        })
      )
  );

  // Owner delete succeeds (unchecking a task)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("completions")
      .doc("2026-11-20_preset_spelling")
      .delete()
  );
});
