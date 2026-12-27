const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE = "alice_star_001";
const BOB = "bob_star_002";
const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(ms = 2000) {
  return new Date(Date.now() - ms);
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("rooms").where("status", "==", "LIVE").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE).set({
      userId: ALICE,
      displayName: "Hacker",
      coins: 1500,
      giftsSent: 0,
      giftsReceived: 0,
      xp: 0,
      level: 1,
      roomsHosted: 0,
      gamesWon: 0,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("User profile create enforces initial coin balance and blocks shadow fields or coin minting", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const ts = pastDate(5000);

  // Valid Kotlin create payload
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).set({
      userId: ALICE,
      displayName: "Alice Star",
      bio: "Ready to light up AS Star Fire!",
      coins: 1500,
      giftsSent: 0,
      giftsReceived: 0,
      xp: 0,
      level: 1,
      roomsHosted: 0,
      gamesWon: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject inflated initial coins
  await assertFails(
    testEnv.authenticatedContext(BOB).firestore().collection("users").doc(BOB).set({
      userId: BOB,
      displayName: "Rich Bob",
      coins: 999999,
      giftsSent: 0,
      giftsReceived: 0,
      xp: 0,
      level: 1,
      roomsHosted: 0,
      gamesWon: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject huge coin jump (+500 max per update)
  await assertFails(
    aliceDb.collection("users").doc(ALICE).update({
      coins: 50000,
      updatedAt: pastDate(1000),
    })
  );

  // Allow valid daily bonus (+500)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).update({
      coins: 2000,
      xp: 50,
      level: 1,
      lastDailyClaimDay: "2026-12-21",
      updatedAt: pastDate(1000),
    })
  );

  // Reject shadow field
  await assertFails(
    aliceDb.collection("users").doc(ALICE).update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );

  // Reject @DocumentId `id` field in body
  await assertFails(
    testEnv.authenticatedContext(BOB).firestore().collection("users").doc(BOB).set({
      id: BOB,
      userId: BOB,
      displayName: "Bob",
      coins: 1500,
      giftsSent: 0,
      giftsReceived: 0,
      xp: 0,
      level: 1,
      roomsHosted: 0,
      gamesWon: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Atomic room creation with seat_0 and live queries match security rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const ts = pastDate(5000);
  const roomId = "room_star_1";

  const batch = aliceDb.batch();
  const roomRef = aliceDb.collection("rooms").doc(roomId);
  batch.set(roomRef, {
    hostId: ALICE,
    hostName: "Alice Star",
    title: "Midnight Starlight Lounge",
    category: "MUSIC",
    themeKey: "MUSIC",
    announcement: "Welcome everyone!",
    status: "LIVE",
    activeCount: 1,
    totalGiftValue: 0,
    seatCount: 8,
    createdAt: ts,
    updatedAt: ts,
  });
  batch.set(roomRef.collection("seats").doc("seat_0"), {
    roomId,
    hostId: ALICE,
    seatIndex: 0,
    occupantId: ALICE,
    occupantName: "Alice Star",
    micMuted: true,
    seatLocked: false,
    speaking: false,
    updatedAt: ts,
  });
  batch.set(roomRef.collection("seats").doc("seat_1"), {
    roomId,
    hostId: ALICE,
    seatIndex: 1,
    occupantId: "",
    occupantName: "",
    micMuted: true,
    seatLocked: false,
    speaking: false,
    updatedAt: ts,
  });
  await assertSucceeds(batch.commit());

  // Filtered live rooms query succeeds; unfiltered query fails
  await assertSucceeds(
    bobDb.collection("rooms").where("status", "==", "LIVE").get()
  );
  await assertFails(bobDb.collection("rooms").get());

  // Scoped seats & messages queries succeed
  await assertSucceeds(
    bobDb.collection("rooms").doc(roomId).collection("seats").where("roomId", "==", roomId).get()
  );
  await assertSucceeds(
    bobDb.collection("rooms").doc(roomId).collection("messages").where("roomId", "==", roomId).get()
  );

  // Bob takes unlocked empty seat_1
  await assertSucceeds(
    bobDb.collection("rooms").doc(roomId).collection("seats").doc("seat_1").update({
      occupantId: BOB,
      occupantName: "Bob Fire",
      occupantAvatarUrl: "",
      micMuted: true,
      speaking: false,
      updatedAt: pastDate(1000),
    })
  );

  // Bob cannot hijack host's seat_0
  await assertFails(
    bobDb.collection("rooms").doc(roomId).collection("seats").doc("seat_0").update({
      occupantId: BOB,
      occupantName: "Hijack",
      updatedAt: pastDate(500),
    })
  );

  // Bob posts chat message; cannot update or delete append-only message
  const msgRef = bobDb.collection("rooms").doc(roomId).collection("messages").doc("msg_1");
  await assertSucceeds(
    msgRef.set({
      roomId,
      senderId: BOB,
      senderName: "Bob Fire",
      senderLevel: 2,
      msgType: "CHAT",
      text: "Awesome music vibe!",
      createdAt: pastDate(1000),
    })
  );
  await assertFails(msgRef.update({ text: "Edited!" }));
  await assertFails(msgRef.delete());

  // Host ends room -> terminal lock blocks subsequent updates
  await assertSucceeds(
    aliceDb.collection("rooms").doc(roomId).update({
      status: "ENDED",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    bobDb.collection("rooms").doc(roomId).update({
      totalGiftValue: 100,
      updatedAt: pastDate(200),
    })
  );
});

test("Cross-user gift awards work safely while private gift ledger remains isolated", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    const ts = pastDate(8000);
    await db.collection("users").doc(ALICE).set({
      userId: ALICE,
      displayName: "Alice",
      coins: 1500,
      giftsSent: 0,
      giftsReceived: 0,
      xp: 0,
      level: 1,
      roomsHosted: 0,
      gamesWon: 0,
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("users").doc(BOB).set({
      userId: BOB,
      displayName: "Bob",
      coins: 1500,
      giftsSent: 0,
      giftsReceived: 0,
      xp: 0,
      level: 1,
      roomsHosted: 0,
      gamesWon: 0,
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();

  // Alice can increment Bob's giftsReceived & xp ONLY when sending a gift
  await assertSucceeds(
    aliceDb.collection("users").doc(BOB).update({
      giftsReceived: 60,
      xp: 30,
      updatedAt: pastDate(1000),
    })
  );

  // Alice CANNOT touch Bob's coins
  await assertFails(
    aliceDb.collection("users").doc(BOB).update({
      coins: 0,
      updatedAt: pastDate(500),
    })
  );

  // Private gift log isolation
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("gifts").doc("g_1").set({
      userId: ALICE,
      roomId: "room_1",
      giftName: "Golden Mic",
      coinCost: 60,
      direction: "SENT",
      counterpartyName: "Bob",
      createdAt: pastDate(1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE).collection("gifts").get()
  );
});

test("Future timestamps are rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  await assertFails(
    aliceDb.collection("users").doc(ALICE).set({
      userId: ALICE,
      displayName: "Time Traveler",
      coins: 1500,
      giftsSent: 0,
      giftsReceived: 0,
      xp: 0,
      level: 1,
      roomsHosted: 0,
      gamesWon: 0,
      createdAt: new Date(Date.now() + 120000),
      updatedAt: new Date(Date.now() + 120000),
    })
  );
});

test("Moments feed enforces public list filter, likes, and owner-only delete", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const ts = pastDate(3000);

  await assertFails(unauthDb.collection("moments").where("visibility", "==", "PUBLIC").get());

  const postRef = aliceDb.collection("moments").doc("moment_1");
  await assertSucceeds(
    postRef.set({
      authorId: ALICE,
      authorName: "Alice Star",
      authorAvatarUrl: "",
      authorLevel: 3,
      authorFrame: "GOLD",
      text: "Starting a late night music party! Come join seat 2!",
      moodTag: "Music",
      likeCount: 0,
      likedBy: [],
      visibility: "PUBLIC",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Scoped query works; unfiltered list denied
  await assertSucceeds(bobDb.collection("moments").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("moments").get());

  // Bob can like Alice's moment
  await assertSucceeds(
    bobDb.collection("moments").doc("moment_1").update({
      likeCount: 1,
      likedBy: [BOB],
      updatedAt: pastDate(1000),
    })
  );

  // Bob cannot edit post text or delete Alice's post
  await assertFails(
    bobDb.collection("moments").doc("moment_1").update({
      text: "Tampered text",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(bobDb.collection("moments").doc("moment_1").delete());

  // Alice can delete her own post
  await assertSucceeds(postRef.delete());
});

test("AvatarFrame, PK Battle scores, REACTION messages, and gift combos obey security rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const ts = pastDate(5000);

  // Alice profile with activeFrame
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).set({
      userId: ALICE,
      displayName: "Alice Star",
      activeFrame: "FLAME",
      coins: 1500,
      giftsSent: 0,
      giftsReceived: 0,
      xp: 0,
      level: 1,
      roomsHosted: 0,
      gamesWon: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid frame switch succeeds; invalid frame enum rejected
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).update({
      activeFrame: "GOLD",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE).update({
      activeFrame: "INVALID_FRAME",
      updatedAt: pastDate(800),
    })
  );

  // Create room with PK scores initialized
  const roomId = "room_pk_1";
  const roomRef = aliceDb.collection("rooms").doc(roomId);
  await assertSucceeds(
    roomRef.set({
      hostId: ALICE,
      hostName: "Alice Star",
      title: "PK Showdown",
      category: "PARTY",
      themeKey: "FESTIVAL",
      status: "LIVE",
      activeCount: 1,
      totalGiftValue: 0,
      seatCount: 8,
      pkActive: false,
      pkRedScore: 0,
      pkBlueScore: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Host toggles PK mode; Bob cannot toggle PK mode
  await assertFails(
    bobDb.collection("rooms").doc(roomId).update({
      pkActive: true,
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    roomRef.update({
      pkActive: true,
      pkRedScore: 0,
      pkBlueScore: 0,
      updatedAt: pastDate(1000),
    })
  );

  // Bob cheers Red team (+10) and sends emoji REACTION
  await assertSucceeds(
    bobDb.collection("rooms").doc(roomId).update({
      pkRedScore: 10,
      updatedAt: pastDate(800),
    })
  );
  // Bob cannot jump PK score by +5000
  await assertFails(
    bobDb.collection("rooms").doc(roomId).update({
      pkRedScore: 5000,
      updatedAt: pastDate(700),
    })
  );
  await assertSucceeds(
    bobDb.collection("rooms").doc(roomId).collection("messages").doc("react_1").set({
      roomId,
      senderId: BOB,
      senderName: "Bob Fire",
      senderLevel: 2,
      msgType: "REACTION",
      text: "🔥",
      createdAt: pastDate(600),
    })
  );

  // Combo gift increment (+1200 within 20000 cap) succeeds
  await assertSucceeds(
    bobDb.collection("rooms").doc(roomId).update({
      totalGiftValue: 1200,
      updatedAt: pastDate(500),
    })
  );
});

test("Store cosmetics, VIP/SVIP, Diamonds exchange, Withdrawals, and open room theme switching", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const ts = pastDate(8000);

  // Seed Alice & Bob profiles
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE).set({
      userId: ALICE,
      displayName: "Alice Royal",
      activeFrame: "FLAME",
      activeTag: "HOST",
      activeBadge: "MIC_PRO",
      activeRoomTheme: "LION_KING",
      specialId: "",
      vipLevel: 0,
      svipLevel: 0,
      ownedItems: [],
      coins: 1500,
      diamonds: 600,
      giftsSent: 0,
      giftsReceived: 0,
      xp: 0,
      level: 1,
      roomsHosted: 0,
      gamesWon: 0,
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("users").doc(BOB).set({
      userId: BOB,
      displayName: "Bob Guest",
      coins: 1500,
      diamonds: 1200,
      giftsSent: 0,
      giftsReceived: 0,
      xp: 0,
      level: 1,
      roomsHosted: 0,
      gamesWon: 0,
      createdAt: ts,
      updatedAt: ts,
    });
  });

  // 1. Store buy/equip: frame, tag, badge, specialId, ownedItems
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).update({
      activeFrame: "EMERALD_DRAGON",
      activeTag: "KING",
      activeBadge: "LION_KING",
      activeRoomTheme: "EMERALD_PALACE",
      specialId: "777777",
      ownedItems: ["frame_EMERALD_DRAGON", "tag_KING", "badge_LION_KING", "theme_EMERALD_PALACE", "id_777777"],
      coins: 1100,
      updatedAt: pastDate(2000),
    })
  );

  // 2. VIP & SVIP valid levels succeed; out-of-range fails
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).update({
      vipLevel: 4,
      svipLevel: 2,
      updatedAt: pastDate(1800),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE).update({
      vipLevel: 9,
      updatedAt: pastDate(1700),
    })
  );

  // 3. Cross-user gift awards diamonds + giftsReceived + xp
  await assertSucceeds(
    aliceDb.collection("users").doc(BOB).update({
      giftsReceived: 500,
      diamonds: 1700,
      xp: 250,
      updatedAt: pastDate(1500),
    })
  );

  // 4. Proportional Diamond -> Coin exchange succeeds (500 diamonds -> +525 coins)
  await assertSucceeds(
    bobDb.collection("users").doc(BOB).update({
      diamonds: 1200,
      coins: 2025,
      updatedAt: pastDate(1400),
    })
  );

  // Unbacked coin jump without decreasing diamonds fails
  await assertFails(
    bobDb.collection("users").doc(BOB).update({
      coins: 5000,
      updatedAt: pastDate(1300),
    })
  );

  // 5. Withdrawals subcollection: owner can create PENDING >= 1000, immutable, private
  const wRef = bobDb.collection("users").doc(BOB).collection("withdrawals").doc("w_1");
  await assertSucceeds(
    wRef.set({
      userId: BOB,
      diamondsAmount: 1000,
      estimatedInr: 100,
      method: "UPI",
      accountHandle: "bob@upi",
      status: "PENDING",
      createdAt: pastDate(1200),
    })
  );
  // Cannot create pre-approved withdrawal
  await assertFails(
    bobDb.collection("users").doc(BOB).collection("withdrawals").doc("w_bad").set({
      userId: BOB,
      diamondsAmount: 1000,
      estimatedInr: 100,
      method: "UPI",
      accountHandle: "bob@upi",
      status: "APPROVED",
      createdAt: pastDate(1100),
    })
  );
  // Cannot withdraw < 1000 diamonds
  await assertFails(
    bobDb.collection("users").doc(BOB).collection("withdrawals").doc("w_small").set({
      userId: BOB,
      diamondsAmount: 500,
      estimatedInr: 50,
      method: "UPI",
      accountHandle: "bob@upi",
      status: "PENDING",
      createdAt: pastDate(1000),
    })
  );
  // Cross-user cannot read or mutate
  await assertFails(aliceDb.collection("users").doc(BOB).collection("withdrawals").get());
  await assertFails(wRef.update({ status: "APPROVED" }));

  // 6. Open room theme switching: ANY signed-in participant can update themeKey on a LIVE room
  const roomId = "room_theme_1";
  await assertSucceeds(
    aliceDb.collection("rooms").doc(roomId).set({
      hostId: ALICE,
      hostName: "Alice Royal",
      title: "Royal Lounge",
      category: "PARTY",
      themeKey: "ROYAL_QUEEN",
      status: "LIVE",
      activeCount: 1,
      totalGiftValue: 0,
      seatCount: 8,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    bobDb.collection("rooms").doc(roomId).update({
      themeKey: "LION_KING",
      updatedAt: pastDate(900),
    })
  );
  // Non-host still cannot change title while switching theme
  await assertFails(
    bobDb.collection("rooms").doc(roomId).update({
      themeKey: "GOLDEN_KING",
      title: "Hijacked Title",
      updatedAt: pastDate(800),
    })
  );
  // Invalid themeKey rejected
  await assertFails(
    bobDb.collection("rooms").doc(roomId).update({
      themeKey: "FAKE_THEME",
      updatedAt: pastDate(700),
    })
  );
});

test("Coin Top-Up requests and Official Resellers obey zero-trust security rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const ts = pastDate(5000);

  // 1. Coin Top-Up: owner creates PENDING request; cross-user denied; pre-APPROVED denied
  const topupRef = aliceDb.collection("users").doc(ALICE).collection("topups").doc("t_1");
  await assertSucceeds(
    topupRef.set({
      userId: ALICE,
      coinsAmount: 1200,
      bonusCoins: 120,
      priceInr: 99,
      method: "UPI",
      referenceNote: "UTR123456",
      status: "PENDING",
      createdAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE).collection("topups").doc("t_bad").set({
      userId: ALICE,
      coinsAmount: 1200,
      bonusCoins: 120,
      priceInr: 99,
      method: "UPI",
      status: "APPROVED",
      createdAt: ts,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE).collection("topups").get());
  await assertFails(topupRef.update({ status: "APPROVED" }));

  // 2. Resellers: user submits PENDING application; cannot self-verify; only VERIFIED visible publicly
  const appRef = aliceDb.collection("resellers").doc("res_alice");
  await assertSucceeds(
    appRef.set({
      ownerId: ALICE,
      name: "Star Fire Coins Agency",
      region: "Mumbai, India",
      contactType: "WHATSAPP",
      contactHandle: "+919876543210",
      languages: "Hindi, English",
      minPackCoins: 500,
      note: "Fast verified coin support",
      status: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  // Cannot self-verify on create or update
  await assertFails(
    bobDb.collection("resellers").doc("res_fake").set({
      ownerId: BOB,
      name: "Fake Verified",
      region: "Delhi",
      contactType: "UPI",
      contactHandle: "fake@upi",
      minPackCoins: 500,
      status: "VERIFIED",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    appRef.update({
      status: "VERIFIED",
      updatedAt: pastDate(1000),
    })
  );
  // Bob cannot read Alice's PENDING application directly
  await assertFails(bobDb.collection("resellers").doc("res_alice").get());
  // Owner can list own applications
  await assertSucceeds(aliceDb.collection("resellers").where("ownerId", "==", ALICE).get());

  // Admin-seeded VERIFIED reseller is visible to all signed-in users
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("resellers").doc("res_verified").set({
      ownerId: ALICE,
      name: "Royal Official Desk",
      region: "India",
      contactType: "TELEGRAM",
      contactHandle: "@starfire_official",
      minPackCoins: 500,
      status: "VERIFIED",
      createdAt: ts,
      updatedAt: ts,
    });
  });
  await assertSucceeds(bobDb.collection("resellers").where("status", "==", "VERIFIED").get());
  // Alice can delete her own application
  await assertSucceeds(appRef.delete());
});

test("Sequential user ID counter (100001+) and single-device session fields obey security rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const ts = pastDate(5000);
  const oneYearMs = Date.now() + 365 * 24 * 60 * 60 * 1000;

  // Counter starts by creating nextId = 100002 (first user receives 100001)
  const counterRef = aliceDb.collection("counters").doc("user_id");
  await assertFails(counterRef.set({ nextId: 999 }));
  await assertSucceeds(counterRef.set({ nextId: 100002 }));

  // Alice creates profile with numericId 100001 and single-device 1-year session
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).set({
      userId: ALICE,
      displayName: "Alice First",
      numericId: 100001,
      activeDeviceId: "dev_alice_phone1",
      sessionValidUntilMs: oneYearMs,
      coins: 1500,
      giftsSent: 0,
      giftsReceived: 0,
      xp: 0,
      level: 1,
      roomsHosted: 0,
      gamesWon: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Next user increments counter strictly by +1 (100002 -> 100003)
  await assertFails(bobDb.collection("counters").doc("user_id").update({ nextId: 100050 }));
  await assertSucceeds(bobDb.collection("counters").doc("user_id").update({ nextId: 100003 }));

  // numericId cannot be changed once assigned
  await assertFails(
    aliceDb.collection("users").doc(ALICE).update({
      numericId: 100999,
      updatedAt: pastDate(1000),
    })
  );

  // Alice CAN update activeDeviceId & sessionValidUntilMs when signing in on a new phone
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).update({
      activeDeviceId: "dev_alice_phone2",
      sessionValidUntilMs: oneYearMs + 10000,
      updatedAt: pastDate(900),
    })
  );

  // Cannot delete counter
  await assertFails(counterRef.delete());
});

test("Face verification registry enforces 1-face-1-ID ownership and admin-only reset", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const adminDb = testEnv.authenticatedContext("admin_uid", {
    email: "asfsocialdreamhubpvtltd@gmail.com",
    email_verified: true,
  }).firestore();
  const ts = pastDate(2000);
  const faceHash = "face_hash_abc123def456";
  const sig = [0.62, 0.61, 0.91, 0.92, 0.45, 0.95, 1.52, 0.71, 0.72, 0.36];

  const ref = aliceDb.collection("face_verifications").doc(faceHash);
  await assertSucceeds(
    ref.set({
      faceHash,
      ownerUid: ALICE,
      ownerDisplayId: "100001",
      ownerName: "Alice Star",
      faceSignature: sig,
      verifiedAt: ts,
    })
  );

  // Bob cannot hijack or overwrite Alice's bound face
  await assertFails(
    bobDb.collection("face_verifications").doc(faceHash).set({
      faceHash,
      ownerUid: BOB,
      ownerDisplayId: "100002",
      ownerName: "Bob",
      faceSignature: sig,
      verifiedAt: pastDate(1000),
    })
  );
  await assertFails(
    bobDb.collection("face_verifications").doc(faceHash).update({
      ownerUid: BOB,
    })
  );
  // Neither Alice nor Bob can delete a face lock themselves
  await assertFails(ref.delete());
  await assertFails(bobDb.collection("face_verifications").doc(faceHash).delete());

  // Admin can reset/delete a face lock
  await assertSucceeds(adminDb.collection("face_verifications").doc(faceHash).delete());
});





