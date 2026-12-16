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
const ADMIN_UID = "owner_admin_789";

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

test("Unauthenticated user: denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("voice_rooms").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauthDb.collection("announcements").where("active", "==", true).get());
  await assertFails(
    unauthDb.collection("voice_rooms").doc("room_1").set({
      ownerId: ALICE_UID,
      ownerName: "Alice",
      title: "Midnight Vibes",
      category: "Music",
      visibility: "PUBLIC",
      status: "LIVE",
      seatLimit: 8,
      activeSpeakers: [],
      activeSpeakerUids: [],
      totalGiftsCoins: 0,
      announcement: "",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("UserProfile: owner create/update works, shadow fields & privilege escalation blocked, cross-user blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const created = new Date(Date.now() - 5000);

  // Valid create matching Kotlin payload (no @DocumentId `id` field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Star",
      bio: "Voice party host",
      avatarEmoji: "👑",
      coins: 1500,
      vipTier: "NONE",
      giftsSentCount: 0,
      totalCoinsSpent: 0,
      ownerBadge: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject ghost `id` field
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      id: BOB_UID,
      userId: BOB_UID,
      displayName: "Bob",
      bio: "",
      avatarEmoji: "🎤",
      coins: 1500,
      vipTier: "NONE",
      giftsSentCount: 0,
      totalCoinsSpent: 0,
      ownerBadge: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject self-assigned ownerBadge on create
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      bio: "",
      avatarEmoji: "🎤",
      coins: 1500,
      vipTier: "NONE",
      giftsSentCount: 0,
      totalCoinsSpent: 0,
      ownerBadge: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner partial profile update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Royal",
      bio: "VIP DJ",
      avatarEmoji: "💎",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Owner VIP upgrade & coin spend update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 500,
      vipTier: "VIP",
      totalCoinsSpent: 1000,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ownerBadge escalation on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      ownerBadge: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject cross-user read & write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hacked",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("User transactions subcollection: owner can create and list, cross-user denied, updates denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").set({
      userId: ALICE_UID,
      kind: "GIFT",
      title: "Sent Rose Crown",
      deltaCoins: -100,
      targetLabel: "Midnight Lounge",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("transactions").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("transactions").get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").update({
      deltaCoins: 5000,
    })
  );
});

test("VoiceRooms & Messages: filtered queries succeed, unfiltered fail, seat join/gift/owner locks work", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  // Alice creates a PUBLIC LIVE room
  await assertSucceeds(
    aliceDb.collection("voice_rooms").doc("room_pub").set({
      ownerId: ALICE_UID,
      ownerName: "Alice",
      title: "Neon Karaoke Night",
      category: "Karaoke",
      visibility: "PUBLIC",
      status: "LIVE",
      seatLimit: 8,
      activeSpeakers: ["Alice"],
      activeSpeakerUids: [ALICE_UID],
      totalGiftsCoins: 0,
      announcement: "Welcome everyone!",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice creates a PRIVATE room
  await assertSucceeds(
    aliceDb.collection("voice_rooms").doc("room_priv").set({
      ownerId: ALICE_UID,
      ownerName: "Alice",
      title: "Secret Lounge",
      category: "VIP Lounge",
      visibility: "PRIVATE",
      status: "LIVE",
      seatLimit: 4,
      activeSpeakers: ["Alice"],
      activeSpeakerUids: [ALICE_UID],
      totalGiftsCoins: 0,
      announcement: "Invite only",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered PUBLIC query succeeds for Bob
  await assertSucceeds(bobDb.collection("voice_rooms").where("visibility", "==", "PUBLIC").get());
  // Owner-filtered query succeeds for Alice
  await assertSucceeds(aliceDb.collection("voice_rooms").where("ownerId", "==", ALICE_UID).get());
  // Unfiltered query must fail (cannot read Alice's PRIVATE room)
  await assertFails(bobDb.collection("voice_rooms").get());
  await assertFails(bobDb.collection("voice_rooms").doc("room_priv").get());

  // Bob can take a mic seat & send gift coins in PUBLIC LIVE room
  await assertSucceeds(
    bobDb.collection("voice_rooms").doc("room_pub").update({
      activeSpeakers: ["Alice", "Bob"],
      activeSpeakerUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("voice_rooms").doc("room_pub").update({
      totalGiftsCoins: 200,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot hijack room title or status
  await assertFails(
    bobDb.collection("voice_rooms").doc("room_pub").update({
      title: "Bob Hijacked",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Bob posts a chat message in room_pub
  await assertSucceeds(
    bobDb.collection("voice_rooms").doc("room_pub").collection("messages").doc("msg_1").set({
      roomId: "room_pub",
      roomOwnerId: ALICE_UID,
      roomVisibility: "PUBLIC",
      senderId: BOB_UID,
      senderName: "Bob",
      senderVipTier: "VIP",
      messageType: "CHAT",
      text: "Hello party!",
      giftEmoji: "",
      giftCoins: 0,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Filtered messages query succeeds
  await assertSucceeds(
    bobDb.collection("voice_rooms").doc("room_pub").collection("messages").where("roomVisibility", "==", "PUBLIC").get()
  );
  // Spoofing roomVisibility on private room message fails
  await assertFails(
    bobDb.collection("voice_rooms").doc("room_priv").collection("messages").doc("msg_bad").set({
      roomId: "room_priv",
      roomOwnerId: ALICE_UID,
      roomVisibility: "PUBLIC",
      senderId: BOB_UID,
      senderName: "Bob",
      senderVipTier: "NONE",
      messageType: "CHAT",
      text: "Sneaky",
      giftEmoji: "",
      giftCoins: 0,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Alice ends room_pub -> terminal lock prevents non-admin reopening
  await assertSucceeds(
    aliceDb.collection("voice_rooms").doc("room_pub").update({
      status: "ENDED",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(
    aliceDb.collection("voice_rooms").doc("room_pub").update({
      status: "LIVE",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Announcements & Admin: verified owner email can publish; spoofed unverified email or normal user rejected", async () => {
  const ownerDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "dk1858733@gmail.com",
    email_verified: true,
  }).firestore();
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: "dk1858733@gmail.com",
    email_verified: false,
  }).firestore();
  const userDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  const now = new Date(Date.now() - 2000);

  // Verified admin creates announcement
  await assertSucceeds(
    ownerDb.collection("announcements").doc("ann_1").set({
      authorId: ADMIN_UID,
      authorName: "Owner",
      title: "Grand Opening",
      body: "Double coin bonus tonight!",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Spoofed unverified email rejected
  await assertFails(
    spoofDb.collection("announcements").doc("ann_2").set({
      authorId: "spoof_uid",
      authorName: "Spoof",
      title: "Fake",
      body: "Spoofed broadcast",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Regular user cannot create announcement, but can read active ones
  await assertFails(
    userDb.collection("announcements").doc("ann_3").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      title: "User",
      body: "Not allowed",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(userDb.collection("announcements").where("active", "==", true).get());
  await assertFails(userDb.collection("announcements").get());
});
