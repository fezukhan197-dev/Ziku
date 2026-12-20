const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_101";
const BOB_UID = "bob_uid_202";
const CHARLIE_UID = "charlie_uid_303";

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

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("rooms").where("active", "==", true).get());
  await assertFails(unauthDb.collection("public_profiles").where("searchable", "==", true).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
});

test("UserPrivate: owner create, partial update, cross-user denial & immutable fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      zikuId: "1004829",
      displayName: "Ziku King",
      photoUrl: "",
      email: "alice@example.com",
      coins: 5000000,
      xp: 0,
      userLevel: 1,
      claimedMilestones: [],
      vipLevel: 0,
      svipLevel: 0,
      equippedFrame: "NONE",
      country: "India",
      securityPinEnabled: false,
      twoFactorEnabled: false,
      inviteCode: "ZIKU4829",
      invitedCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner partial update (wallet + level + VIP + profile edit)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Ziku Maharaja",
      country: "UAE",
      photoUrl: "file:///data/user/0/com.aistudio.zikuvoiceparty.kxqrmz/files/dp_alice.jpg",
      gender: "MALE",
      coins: 35000000,
      userLevel: 10,
      claimedMilestones: [10],
      vipLevel: 3,
      equippedFrame: "VIP_3",
      updatedAt: pastDate(1000),
    })
  );

  // Reject immutable zikuId change
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      zikuId: "9999999",
      updatedAt: pastDate(500),
    })
  );

  // Reject cross-user read or write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      coins: 0,
      updatedAt: pastDate(500),
    })
  );

  // Reject ghost field on create
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      zikuId: "2008811",
      displayName: "Bob",
      coins: 1000,
      xp: 0,
      userLevel: 1,
      vipLevel: 0,
      svipLevel: 0,
      equippedFrame: "NONE",
      isAdmin: true,
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("PublicProfile: searchable list succeeds, unfiltered fails, cross-user update fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("public_profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      zikuId: "1004829",
      displayName: "Ziku King",
      photoUrl: "",
      userLevel: 1,
      vipLevel: 2,
      svipLevel: 0,
      equippedFrame: "VIP_2",
      country: "India",
      searchable: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner profile edit on public_profiles succeeds
  await assertSucceeds(
    aliceDb.collection("public_profiles").doc(ALICE_UID).update({
      displayName: "Ziku Maharaja",
      country: "UAE",
      photoUrl: "file:///data/user/0/com.aistudio.zikuvoiceparty.kxqrmz/files/dp_alice.jpg",
      updatedAt: pastDate(1000),
    })
  );

  // Filtered query succeeds
  await assertSucceeds(
    bobDb.collection("public_profiles").where("searchable", "==", true).get()
  );

  // Unfiltered query fails
  await assertFails(bobDb.collection("public_profiles").get());

  // Bob cannot overwrite Alice's public profile
  await assertFails(
    bobDb.collection("public_profiles").doc(ALICE_UID).update({
      displayName: "Hacked",
      updatedAt: pastDate(500),
    })
  );
});

test("VoiceRoom, 12 Seats, and RoomMessages: host create, participant seat claim/mute, lock/kick & gift rocket heat", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(5000);
  const roomId = "room_india_101";

  await assertSucceeds(
    aliceDb.collection("rooms").doc(roomId).set({
      hostId: ALICE_UID,
      hostZikuId: "1004829",
      hostName: "Ziku King",
      hostVipLevel: 4,
      hostSvipLevel: 0,
      title: "Desi Midnight Party",
      country: "India",
      category: "Music",
      roomCode: "884120",
      active: true,
      activeCount: 1,
      rocketHeat: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Host creates seat 0, seat 1, and seat 11 (12th seat), while seat 12 is rejected
  await assertSucceeds(
    aliceDb.collection("rooms").doc(roomId).collection("seats").doc("0").set({
      seatIndex: 0,
      occupantUid: ALICE_UID,
      occupantZikuId: "1004829",
      occupantName: "Ziku King",
      occupantPhotoUrl: "",
      vipLevel: 4,
      svipLevel: 0,
      equippedFrame: "VIP_4",
      muted: false,
      locked: false,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("rooms").doc(roomId).collection("seats").doc("1").set({
      seatIndex: 1,
      occupantUid: "",
      occupantZikuId: "",
      occupantName: "",
      occupantPhotoUrl: "",
      vipLevel: 0,
      svipLevel: 0,
      equippedFrame: "NONE",
      muted: true,
      locked: false,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("rooms").doc(roomId).collection("seats").doc("11").set({
      seatIndex: 11,
      occupantUid: "",
      occupantZikuId: "",
      occupantName: "",
      occupantPhotoUrl: "",
      vipLevel: 0,
      svipLevel: 0,
      equippedFrame: "NONE",
      muted: true,
      locked: true,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("rooms").doc(roomId).collection("seats").doc("12").set({
      seatIndex: 12,
      occupantUid: "",
      occupantZikuId: "",
      occupantName: "",
      occupantPhotoUrl: "",
      vipLevel: 0,
      svipLevel: 0,
      equippedFrame: "NONE",
      muted: true,
      locked: false,
      updatedAt: created,
    })
  );

  // Active rooms filtered query succeeds, unfiltered fails
  await assertSucceeds(bobDb.collection("rooms").where("active", "==", true).get());
  await assertFails(bobDb.collection("rooms").get());

  // Seat query aligned with rules
  await assertSucceeds(
    bobDb.collection("rooms").doc(roomId).collection("seats").where("seatIndex", ">=", 0).orderBy("seatIndex").get()
  );

  // Bob CANNOT claim locked seat 11 or unlock it
  await assertFails(
    bobDb.collection("rooms").doc(roomId).collection("seats").doc("11").update({
      occupantUid: BOB_UID,
      occupantZikuId: "2008811",
      occupantName: "Bob",
      occupantPhotoUrl: "",
      vipLevel: 1,
      svipLevel: 0,
      equippedFrame: "VIP_1",
      muted: false,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    bobDb.collection("rooms").doc(roomId).collection("seats").doc("1").update({
      locked: true,
      updatedAt: pastDate(1000),
    })
  );

  // Bob claims unlocked seat 1 and unmutes himself
  await assertSucceeds(
    bobDb.collection("rooms").doc(roomId).collection("seats").doc("1").update({
      occupantUid: BOB_UID,
      occupantZikuId: "2008811",
      occupantName: "Bob",
      occupantPhotoUrl: "",
      vipLevel: 1,
      svipLevel: 0,
      equippedFrame: "VIP_1",
      muted: false,
      updatedAt: pastDate(1000),
    })
  );

  // Host (Alice) can kick Bob off seat 1 and lock seat 11 open/closed
  await assertSucceeds(
    aliceDb.collection("rooms").doc(roomId).collection("seats").doc("1").update({
      occupantUid: "",
      occupantZikuId: "",
      occupantName: "",
      occupantPhotoUrl: "",
      vipLevel: 0,
      svipLevel: 0,
      equippedFrame: "NONE",
      muted: true,
      updatedAt: pastDate(950),
    })
  );
  await assertSucceeds(
    aliceDb.collection("rooms").doc(roomId).collection("seats").doc("11").update({
      locked: false,
      updatedAt: pastDate(940),
    })
  );

  // Bob cannot hijack Alice's occupied seat 0
  await assertFails(
    bobDb.collection("rooms").doc(roomId).collection("seats").doc("0").update({
      occupantUid: BOB_UID,
      occupantName: "Hijack",
      updatedAt: pastDate(500),
    })
  );

  // Bob sends a rocket gift (updates rocketHeat + writes RoomMessage)
  await assertSucceeds(
    bobDb.collection("rooms").doc(roomId).update({
      rocketHeat: 500,
      updatedAt: pastDate(900),
    })
  );
  await assertFails(
    bobDb.collection("rooms").doc(roomId).update({
      title: "Hacked Room Title",
      updatedAt: pastDate(900),
    })
  );
  await assertSucceeds(
    bobDb.collection("rooms").doc(roomId).collection("messages").doc("msg_1").set({
      roomId,
      senderId: BOB_UID,
      senderZikuId: "2008811",
      senderName: "Bob",
      vipLevel: 1,
      svipLevel: 0,
      text: "Sent Golden Rocket!",
      msgType: "ROCKET",
      giftName: "Golden Rocket",
      giftCoins: 50000,
      createdAt: pastDate(800),
    })
  );
  await assertSucceeds(
    bobDb.collection("rooms").doc(roomId).collection("messages").where("roomId", "==", roomId).get()
  );
});

test("DirectChat & DirectMessages: only participants can read/write", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const created = pastDate(4000);
  const chatId = `${ALICE_UID}_${BOB_UID}`;

  await assertSucceeds(
    aliceDb.collection("direct_chats").doc(chatId).set({
      participantIds: [ALICE_UID, BOB_UID],
      peer1Uid: ALICE_UID,
      peer1Name: "Alice",
      peer1ZikuId: "1004829",
      peer2Uid: BOB_UID,
      peer2Name: "Bob",
      peer2ZikuId: "2008811",
      lastMessage: "Namaste!",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    bobDb.collection("direct_chats").where("participantIds", "array-contains", BOB_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("direct_chats").doc(chatId).collection("messages").doc("dm_1").set({
      participantIds: [ALICE_UID, BOB_UID],
      senderId: BOB_UID,
      senderName: "Bob",
      text: "Hey Alice!",
      createdAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("direct_chats").doc(chatId).collection("messages").where("participantIds", "array-contains", ALICE_UID).get()
  );

  // Charlie (non-participant) cannot read chat, read message, list unfiltered, or send message
  await assertFails(charlieDb.collection("direct_chats").doc(chatId).get());
  await assertFails(charlieDb.collection("direct_chats").doc(chatId).collection("messages").doc("dm_1").get());
  await assertFails(charlieDb.collection("direct_chats").doc(chatId).collection("messages").get());
  await assertFails(
    charlieDb.collection("direct_chats").doc(chatId).collection("messages").doc("dm_2").set({
      participantIds: [ALICE_UID, BOB_UID],
      senderId: CHARLIE_UID,
      senderName: "Charlie",
      text: "Snooping",
      createdAt: pastDate(500),
    })
  );
});

test("Notifications, SupportTickets, and WalletTransactions: strictly owner-scoped", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("n1").set({
      userId: ALICE_UID,
      title: "App Glitch Alert",
      body: "Audio patch deployed cleanly.",
      category: "GLITCH_ALERT",
      unread: true,
      createdAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("support_tickets").doc("t1").set({
      userId: ALICE_UID,
      zikuId: "1004829",
      subject: "Mic echo",
      description: "Hearing minor echo in room 884120.",
      status: "OPEN",
      createdAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx1").set({
      userId: ALICE_UID,
      title: "Wallet Recharge Rs.100",
      amountCoins: 3000000,
      amountInr: 100,
      txType: "RECHARGE",
      createdAt: created,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notifications").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("transactions").get());
});

test("Store, Medals, CP Space, CD-KEY, Rocket Tier & FamilyGroup security rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      zikuId: "101168422",
      displayName: "Fezu Khan",
      coins: 100000000,
      xp: 5000,
      userLevel: 5,
      vipLevel: 1,
      svipLevel: 0,
      equippedFrame: "NONE",
      gender: "MALE",
      ownedVehicles: [],
      equippedVehicle: "NONE",
      ownedFrames: [],
      ownedThemes: [],
      equippedTheme: "NONE",
      ownedMedals: [],
      showcaseMedals: [],
      cpPartnerUid: "",
      cpPartnerName: "",
      cpPartnerZikuId: "",
      cpLevel: 0,
      familyId: "",
      familyName: "",
      redeemedCdKeys: [],
      welcomeBonusClaimed: true,
      dailyTaskClaimedDays: [],
      dailyTaskLastClaimEpochDay: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Store purchase, Medal equip, CP bind, Daily Task & CD-KEY redeem partial updates succeed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 102500000,
      ownedVehicles: ["VEH_PINK_KOI"],
      equippedVehicle: "VEH_PINK_KOI",
      ownedMedals: ["MEDAL_CP_MEMORIAL"],
      showcaseMedals: ["MEDAL_CP_MEMORIAL"],
      cpPartnerUid: BOB_UID,
      cpPartnerName: "Bob",
      cpPartnerZikuId: "2008811",
      cpLevel: 1,
      redeemedCdKeys: ["ZIKU2026"],
      dailyTaskClaimedDays: [1],
      dailyTaskLastClaimEpochDay: 20500,
      updatedAt: pastDate(1000),
    })
  );

  // welcomeBonusClaimed cannot be flipped after account creation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      welcomeBonusClaimed: false,
      updatedAt: pastDate(950),
    })
  );

  // New WalletTransaction types succeed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_store").set({
      userId: ALICE_UID,
      title: "Store Purchase: Sakura Koi",
      amountCoins: -2500000,
      amountInr: 0,
      txType: "STORE_BUY",
      createdAt: pastDate(900),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_cdkey").set({
      userId: ALICE_UID,
      title: "CD-KEY Redeemed: ZIKU2026",
      amountCoins: 5000000,
      amountInr: 0,
      txType: "CDKEY_REDEEM",
      createdAt: pastDate(850),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_daily").set({
      userId: ALICE_UID,
      title: "Daily Task Day 1 (1 Million Coins)",
      amountCoins: 1000000,
      amountInr: 0,
      txType: "DAILY_TASK",
      createdAt: pastDate(800),
    })
  );

  // FamilyGroup create, list, join update, and cross-leader immutable guard
  const famId = "fam_royal_1";
  await assertSucceeds(
    aliceDb.collection("families").doc(famId).set({
      name: "ZIKU ROYAL",
      motto: "United We Party!",
      leaderUid: ALICE_UID,
      leaderName: "Fezu Khan",
      memberUids: [ALICE_UID],
      memberCount: 1,
      weeklyScoreCoins: 500000,
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(bobDb.collection("families").where("active", "==", true).get());
  await assertFails(bobDb.collection("families").get());
  await assertSucceeds(
    bobDb.collection("families").doc(famId).update({
      memberUids: [ALICE_UID, BOB_UID],
      memberCount: 2,
      weeklyScoreCoins: 600000,
      updatedAt: pastDate(700),
    })
  );
  await assertFails(
    bobDb.collection("families").doc(famId).update({
      leaderUid: BOB_UID,
      updatedAt: pastDate(600),
    })
  );
  await assertFails(bobDb.collection("families").doc(famId).delete());
});

test("RBAC Admin Panel: Primary Super Admin verification, protection, self-escalation denial, Coin Seller atomic transfers, Manager & CS Work", async () => {
  const PRIMARY_UID = "primary_fezu_uid";
  const SECOND_SUPER_UID = "second_super_uid";
  const SELLER_UID = "seller_uid_404";
  const MANAGER_UID = "manager_uid_505";
  const CS_UID = "cs_uid_606";

  const primaryDb = testEnv.authenticatedContext(PRIMARY_UID, {
    email: "fezuk06@gmail.com",
    email_verified: true,
  }).firestore();
  const spoofUnverifiedDb = testEnv.authenticatedContext("spoof_uid", {
    email: "fezuk06@gmail.com",
    email_verified: false,
  }).firestore();
  const secondSuperDb = testEnv.authenticatedContext(SECOND_SUPER_UID, {
    email: "subadmin@example.com",
    email_verified: true,
  }).firestore();
  const sellerDb = testEnv.authenticatedContext(SELLER_UID, {
    email: "seller@example.com",
    email_verified: true,
  }).firestore();
  const managerDb = testEnv.authenticatedContext(MANAGER_UID, {
    email: "mgr@example.com",
    email_verified: true,
  }).firestore();
  const csDb = testEnv.authenticatedContext(CS_UID, {
    email: "cs@example.com",
    email_verified: true,
  }).firestore();
  const normalBobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  const created = pastDate(5000);

  // 1. Normal user cannot self-escalate role on create or update
  await assertFails(
    normalBobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      zikuId: "123456",
      displayName: "Bob",
      email: "bob@example.com",
      role: "SUPER_ADMIN",
      accountStatus: "ACTIVE",
      coins: 500000,
      xp: 0,
      userLevel: 1,
      vipLevel: 0,
      svipLevel: 0,
      equippedFrame: "NONE",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    normalBobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      zikuId: "123456",
      displayName: "Bob",
      email: "bob@example.com",
      role: "NORMAL_USER",
      accountStatus: "ACTIVE",
      coins: 500000,
      xp: 0,
      userLevel: 1,
      vipLevel: 0,
      svipLevel: 0,
      equippedFrame: "NONE",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    normalBobDb.collection("users").doc(BOB_UID).update({
      role: "MANAGER",
      updatedAt: pastDate(1000),
    })
  );

  // 2. Unverified email claiming fezuk06@gmail.com cannot bootstrap Primary Super Admin
  await assertFails(
    spoofUnverifiedDb.collection("admin_roles").doc("spoof_uid").set({
      userId: "spoof_uid",
      zikuId: "999999",
      displayName: "Spoof",
      email: "fezuk06@gmail.com",
      role: "SUPER_ADMIN",
      permissionStatus: "ACTIVE",
      accountStatus: "ACTIVE",
      primarySuperAdmin: true,
      sellerInventoryCoins: 0,
      sellerTotalDistributedCoins: 0,
      sellerMaxLimitCoins: 0,
      assignedByUid: "spoof_uid",
      createdAt: created,
      updatedAt: created,
    })
  );

  // 3. Verified fezuk06@gmail.com initializes Primary Super Admin cleanly
  await assertSucceeds(
    primaryDb.collection("users").doc(PRIMARY_UID).set({
      userId: PRIMARY_UID,
      zikuId: "101168422",
      displayName: "Fezu Primary",
      email: "fezuk06@gmail.com",
      role: "SUPER_ADMIN",
      accountStatus: "ACTIVE",
      coins: 100000000,
      xp: 0,
      userLevel: 1,
      vipLevel: 0,
      svipLevel: 0,
      equippedFrame: "NONE",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    primaryDb.collection("admin_roles").doc(PRIMARY_UID).set({
      userId: PRIMARY_UID,
      zikuId: "101168422",
      displayName: "Fezu Primary",
      email: "fezuk06@gmail.com",
      role: "SUPER_ADMIN",
      permissionStatus: "ACTIVE",
      accountStatus: "ACTIVE",
      primarySuperAdmin: true,
      sellerInventoryCoins: 0,
      sellerTotalDistributedCoins: 0,
      sellerMaxLimitCoins: 0,
      assignedByUid: PRIMARY_UID,
      assignedByEmail: "fezuk06@gmail.com",
      createdAt: created,
      updatedAt: created,
    })
  );

  // 4. Primary Super Admin assigns Second Super Admin, Coin Seller (with 1M inventory), Manager, and CS Work
  await assertSucceeds(
    primaryDb.collection("admin_roles").doc(SECOND_SUPER_UID).set({
      userId: SECOND_SUPER_UID,
      zikuId: "222333",
      displayName: "Sub Super",
      email: "subadmin@example.com",
      role: "SUPER_ADMIN",
      permissionStatus: "ACTIVE",
      accountStatus: "ACTIVE",
      primarySuperAdmin: false,
      sellerInventoryCoins: 0,
      sellerTotalDistributedCoins: 0,
      sellerMaxLimitCoins: 0,
      assignedByUid: PRIMARY_UID,
      assignedByEmail: "fezuk06@gmail.com",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    primaryDb.collection("admin_roles").doc(SELLER_UID).set({
      userId: SELLER_UID,
      zikuId: "778899",
      displayName: "Zoya Seller",
      email: "seller@example.com",
      role: "COIN_SELLER",
      permissionStatus: "ACTIVE",
      accountStatus: "ACTIVE",
      primarySuperAdmin: false,
      sellerInventoryCoins: 1000000,
      sellerTotalDistributedCoins: 0,
      sellerMaxLimitCoins: 5000000,
      assignedByUid: PRIMARY_UID,
      assignedByEmail: "fezuk06@gmail.com",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    primaryDb.collection("admin_roles").doc(MANAGER_UID).set({
      userId: MANAGER_UID,
      zikuId: "665544",
      displayName: "Kabir Manager",
      email: "mgr@example.com",
      role: "MANAGER",
      permissionStatus: "ACTIVE",
      accountStatus: "ACTIVE",
      primarySuperAdmin: false,
      sellerInventoryCoins: 0,
      sellerTotalDistributedCoins: 0,
      sellerMaxLimitCoins: 0,
      assignedByUid: PRIMARY_UID,
      assignedByEmail: "fezuk06@gmail.com",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    primaryDb.collection("admin_roles").doc(CS_UID).set({
      userId: CS_UID,
      zikuId: "554433",
      displayName: "Meera CS",
      email: "cs@example.com",
      role: "CS_WORK",
      permissionStatus: "ACTIVE",
      accountStatus: "ACTIVE",
      primarySuperAdmin: false,
      sellerInventoryCoins: 0,
      sellerTotalDistributedCoins: 0,
      sellerMaxLimitCoins: 0,
      assignedByUid: PRIMARY_UID,
      assignedByEmail: "fezuk06@gmail.com",
      createdAt: created,
      updatedAt: created,
    })
  );

  // 5. Secondary Super Admin CANNOT demote, suspend, or modify Primary Super Admin
  await assertFails(
    secondSuperDb.collection("admin_roles").doc(PRIMARY_UID).update({
      role: "NORMAL_USER",
      permissionStatus: "SUSPENDED",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    secondSuperDb.collection("users").doc(PRIMARY_UID).update({
      role: "NORMAL_USER",
      accountStatus: "SUSPENDED",
      updatedAt: pastDate(500),
    })
  );

  // 6. Primary Super Admin adds +50,000 coins to Bob (500,000 -> 550,000) & writes immutable tx
  await assertSucceeds(
    primaryDb.collection("users").doc(BOB_UID).update({
      coins: 550000,
      updatedAt: pastDate(900),
    })
  );
  await assertSucceeds(
    primaryDb.collection("admin_transactions").doc("adm_tx_1").set({
      txCode: "ADM-ADD-1001",
      senderUid: PRIMARY_UID,
      senderZikuId: "101168422",
      senderName: "Fezu Primary",
      senderRole: "SUPER_ADMIN",
      receiverUid: BOB_UID,
      receiverZikuId: "123456",
      receiverName: "Bob",
      txType: "ADMIN_ADD",
      amountCoins: 50000,
      previousBalance: 500000,
      newBalance: 550000,
      status: "COMPLETED",
      note: "Top-up test",
      createdAt: pastDate(900),
    })
  );

  // Immutable admin_transactions & admin_activity_logs cannot be updated or deleted
  await assertFails(
    primaryDb.collection("admin_transactions").doc("adm_tx_1").update({ amountCoins: 1 })
  );
  await assertFails(
    primaryDb.collection("admin_transactions").doc("adm_tx_1").delete()
  );

  // 7. Coin Seller CANNOT increase their own inventory or credit user without atomic inventory decrement
  await assertFails(
    sellerDb.collection("admin_roles").doc(SELLER_UID).update({
      sellerInventoryCoins: 9999999,
      updatedAt: pastDate(800),
    })
  );
  await assertFails(
    sellerDb.collection("users").doc(BOB_UID).update({
      coins: 600000,
      updatedAt: pastDate(800),
    })
  );

  // Atomic batch/transaction by Coin Seller (50,000 coins from inventory 1,000,000 -> 950,000; Bob 550,000 -> 600,000) SUCCEEDS
  const sellerBatch = sellerDb.batch();
  sellerBatch.update(sellerDb.collection("admin_roles").doc(SELLER_UID), {
    sellerInventoryCoins: 950000,
    sellerTotalDistributedCoins: 50000,
    updatedAt: pastDate(700),
  });
  sellerBatch.update(sellerDb.collection("users").doc(BOB_UID), {
    coins: 600000,
    updatedAt: pastDate(700),
  });
  await assertSucceeds(sellerBatch.commit());

  // Coin Seller CANNOT credit self, transfer negative coins, or exceed sellerInventoryCoins
  await assertSucceeds(
    sellerDb.collection("users").doc(SELLER_UID).set({
      userId: SELLER_UID,
      zikuId: "778899",
      displayName: "Zoya Seller",
      email: "seller@example.com",
      role: "NORMAL_USER",
      accountStatus: "ACTIVE",
      coins: 10000,
      xp: 0,
      userLevel: 1,
      vipLevel: 0,
      svipLevel: 0,
      equippedFrame: "NONE",
      createdAt: created,
      updatedAt: created,
    })
  );
  const selfBatch = sellerDb.batch();
  selfBatch.update(sellerDb.collection("admin_roles").doc(SELLER_UID), {
    sellerInventoryCoins: 940000,
    sellerTotalDistributedCoins: 60000,
    updatedAt: pastDate(650),
  });
  selfBatch.update(sellerDb.collection("users").doc(SELLER_UID), {
    coins: 20000,
    updatedAt: pastDate(650),
  });
  selfBatch.set(sellerDb.collection("admin_transactions").doc("adm_tx_self"), {
    txCode: "SEL-SELF-01",
    senderUid: SELLER_UID,
    senderZikuId: "778899",
    senderName: "Zoya Seller",
    senderRole: "COIN_SELLER",
    receiverUid: SELLER_UID,
    receiverZikuId: "778899",
    receiverName: "Zoya Seller",
    txType: "SELLER_TRANSFER",
    amountCoins: 10000,
    previousBalance: 10000,
    newBalance: 20000,
    status: "COMPLETED",
    note: "Self transfer attempt",
    createdAt: pastDate(650),
  });
  await assertFails(selfBatch.commit());

  const overCapBatch = sellerDb.batch();
  overCapBatch.update(sellerDb.collection("admin_roles").doc(SELLER_UID), {
    sellerInventoryCoins: -50000,
    sellerTotalDistributedCoins: 1050000,
    updatedAt: pastDate(640),
  });
  overCapBatch.update(sellerDb.collection("users").doc(BOB_UID), {
    coins: 1600000,
    updatedAt: pastDate(640),
  });
  await assertFails(overCapBatch.commit());

  const deductBatch = sellerDb.batch();
  deductBatch.update(sellerDb.collection("admin_roles").doc(SELLER_UID), {
    sellerInventoryCoins: 960000,
    sellerTotalDistributedCoins: 40000,
    updatedAt: pastDate(630),
  });
  deductBatch.update(sellerDb.collection("users").doc(BOB_UID), {
    coins: 590000,
    updatedAt: pastDate(630),
  });
  await assertFails(deductBatch.commit());

  // 8. Manager can suspend Normal User, CANNOT edit coins or roles; CS WORK can reply to ticket, CANNOT edit coins
  await assertSucceeds(
    managerDb.collection("users").doc(BOB_UID).update({
      accountStatus: "SUSPENDED",
      updatedAt: pastDate(600),
    })
  );
  await assertFails(
    managerDb.collection("users").doc(BOB_UID).update({
      coins: 9999999,
      updatedAt: pastDate(550),
    })
  );
  await assertFails(
    csDb.collection("users").doc(BOB_UID).update({
      coins: 9999999,
      updatedAt: pastDate(550),
    })
  );

  await assertSucceeds(
    normalBobDb.collection("admin_support_tickets").doc("tkt_1").set({
      userId: BOB_UID,
      zikuId: "123456",
      displayName: "Bob",
      subject: "Need help",
      description: "Cannot unmute on seat 3",
      category: "SUPPORT",
      status: "OPEN",
      replyText: "",
      handledByUid: "",
      handledByRole: "",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    csDb.collection("admin_support_tickets").doc("tkt_1").update({
      status: "RESOLVED",
      replyText: "Fixed seat permission.",
      handledByUid: CS_UID,
      handledByRole: "CS_WORK",
      updatedAt: pastDate(500),
    })
  );
});


