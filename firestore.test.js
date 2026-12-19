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

function validProfile(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Alice Runner",
    email: "alice@example.com",
    currentWeightKg: 74,
    goalWeightKg: 66,
    weightUnit: "KG",
    fitnessLevel: "BEGINNER",
    safetyAccepted: true,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Unauthenticated user cannot read, list, or write profiles", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID))
  );
});

test("Owner can create, read, update, and delete own profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update preserves immutable userId and createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Fit",
      currentWeightKg: 72.5,
      weightUnit: "LBS",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Listing /users is forbidden even for authenticated users
  await assertFails(aliceDb.collection("users").get());

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).delete());
});

test("Cross-user access and privilege/schema tampering are denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BOB_UID).set(validProfile(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      displayName: "Tampered",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Spoofed userId on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(BOB_UID))
  );

  // Shadow/extra @DocumentId field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(
      validProfile(ALICE_UID, { id: ALICE_UID })
    )
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(
      validProfile(ALICE_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );

  // Out-of-bounds weight and invalid enum rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(
      validProfile(ALICE_UID, { currentWeightKg: 5 })
    )
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(
      validProfile(ALICE_UID, { fitnessLevel: "GODMODE" })
    )
  );
});
