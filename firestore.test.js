const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_user_123";
const BOB_UID = "bob_user_456";
const ADMIN_UID = "admin_owner_999";
const ADMIN_EMAIL = "samimhassan963@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

function adminCtx() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedAdminCtx() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
}

function validProfilePayload(uid, now) {
  return {
    userId: uid,
    displayName: "Rahim Uddin",
    email: "rahim@example.com",
    coinBalance: 100,
    totalEarnedCoins: 100,
    totalWithdrawnCoins: 0,
    streakDays: 0,
    completedTasksCount: 0,
    referralCode: "TRALICE1",
    referredCount: 0,
    withdrawBlocked: false,
    accountBlocked: false,
    createdAt: now,
    updatedAt: now,
  };
}

function validConfigPayload(now) {
  return {
    adsEnabled: true,
    adsterraEnabled: true,
    adsterraBannerCode: "<script>console.log('adsterra')</script>",
    adsterraDirectLink: "https://auctionr.org/4/913b24dae2a23a592f271231c8a3e47f",
    mandatoryAdSeconds: 15,
    bonusTaskCoins: 60,
    globalWithdrawEnabled: true,
    enabledPaymentMethods: ["bKash", "Nagad", "Rocket", "MobileRecharge", "Binance", "PayPal"],
    coinsPerBdt: 100,
    minWithdrawCoins: 1000,
    noticeBanner: "স্বাগতম!",
    updatedAt: now,
  };
}

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("appConfig").doc("global").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("withdrawals").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, now)));
});

test("AppConfig: signed-in users can read; only verified admin can write", async () => {
  const now = new Date(Date.now() - 1000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = adminCtx().firestore();
  const spoofDb = spoofedAdminCtx().firestore();

  await assertFails(aliceDb.collection("appConfig").doc("global").set(validConfigPayload(now)));
  await assertFails(spoofDb.collection("appConfig").doc("global").set(validConfigPayload(now)));
  await assertSucceeds(adminDb.collection("appConfig").doc("global").set(validConfigPayload(now)));
  await assertSucceeds(aliceDb.collection("appConfig").doc("global").get());
  await assertSucceeds(adminDb.collection("appConfig").doc("global").update({
    adsEnabled: false,
    updatedAt: new Date(Date.now() - 500),
  }));
});

test("User profiles: owner bounded updates, no self-unblock, admin full coin/block control", async () => {
  const created = new Date(Date.now() - 5000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = adminCtx().firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created)));
  await assertFails(aliceDb.collection("users").get());
  await assertSucceeds(adminDb.collection("users").get());

  // Owner cannot inflate coins beyond +500 or self-toggle withdrawBlocked
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({
    coinBalance: 5000,
    totalEarnedCoins: 5000,
    updatedAt: new Date(Date.now() - 1000),
  }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({
    withdrawBlocked: true,
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Admin can adjust coins & toggle block status
  await assertSucceeds(adminDb.collection("users").doc(ALICE_UID).update({
    coinBalance: 5000,
    totalEarnedCoins: 5000,
    withdrawBlocked: true,
    updatedAt: new Date(Date.now() - 900),
  }));

  // Admin can write ADMIN_ADJUST transaction, owner cannot
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_bad").set({
    userId: ALICE_UID,
    title: "Fake adjust",
    type: "ADMIN_ADJUST",
    coins: 500,
    status: "COMPLETED",
    createdAt: new Date(Date.now() - 800),
  }));
  await assertSucceeds(adminDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_adm").set({
    userId: ALICE_UID,
    title: "Admin bonus",
    type: "ADMIN_ADJUST",
    coins: 500,
    status: "COMPLETED",
    createdAt: new Date(Date.now() - 800),
  }));
});

test("Root withdrawals: owner filtered query, blocked user denied, admin approve/reject", async () => {
  const created = new Date(Date.now() - 5000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = adminCtx().firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created)));

  const wdPayload = {
    userId: ALICE_UID,
    userName: "Rahim Uddin",
    userEmail: "rahim@example.com",
    method: "bKash",
    accountInfo: "01712345678",
    accountName: "Rahim Uddin",
    coinsRequested: 2000,
    amountBdt: 20.0,
    amountUsd: 0.17,
    status: "PENDING",
    referenceCode: "TRW100001",
    createdAt: created,
    updatedAt: created,
  };

  await assertSucceeds(aliceDb.collection("withdrawals").doc("wd_1").set(wdPayload));
  await assertSucceeds(aliceDb.collection("withdrawals").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("withdrawals").get());
  await assertFails(bobDb.collection("withdrawals").doc("wd_1").get());
  await assertFails(aliceDb.collection("withdrawals").doc("wd_1").update({
    status: "COMPLETED",
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Admin can list all and approve
  await assertSucceeds(adminDb.collection("withdrawals").get());
  await assertSucceeds(adminDb.collection("withdrawals").doc("wd_1").update({
    status: "COMPLETED",
    adminNote: "Paid via bKash",
    updatedAt: new Date(Date.now() - 900),
  }));

  // Terminal state locking: cannot re-edit COMPLETED withdrawal
  await assertFails(adminDb.collection("withdrawals").doc("wd_1").update({
    status: "REJECTED",
    updatedAt: new Date(Date.now() - 500),
  }));

  // When withdrawBlocked is true, user cannot submit new withdrawal
  await assertSucceeds(adminDb.collection("users").doc(ALICE_UID).update({
    withdrawBlocked: true,
    updatedAt: new Date(Date.now() - 400),
  }));
  await assertFails(aliceDb.collection("withdrawals").doc("wd_blocked").set({
    ...wdPayload,
    referenceCode: "TRW100002",
  }));
});
