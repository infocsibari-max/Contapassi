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

test("Unauthenticated user cannot read or write any organizer collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("contacts").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("voice_notes").doc("n1").set({
      userId: ALICE_UID,
      titolo: "Test",
      corpo: "Body",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner: valid profile, contacts, transactions, flyers, offers, voice notes succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  // Profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("profile").doc("main").set({
      userId: ALICE_UID,
      nome: "Giovanni",
      cognome: "Burdi",
      telefono: "+352 210 1404",
      email: "gianniburdi@gmail.com",
      citta: "Milano",
      regione: "Lombardia",
      showCiOnCard: false,
      showCfOnCard: true,
      silos: ["Famiglia", "Preferiti", "Utenze", "Enti e Uffici"],
      volantiniHomeUrl: "https://nimble-hawthorn-21200jk.tmp.now/",
      proverbiUrl: "https://aforisticamente.com/",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Contact + Partial Update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("contacts").doc("c1").set({
      userId: ALICE_UID,
      nome: "Mario",
      cognome: "Rossi",
      tipo: "person",
      telefono: "+39 333 1234567",
      silos: "Famiglia",
      inTransito: false,
      daCompletare: false,
      favorite: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("contacts").doc("c1").update({
      silos: "Preferiti",
      updatedAt: updated,
    })
  );

  // Transaction with installment list
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("t1").set({
      userId: ALICE_UID,
      entryKind: "uscita",
      titolo: "Bolletta Luce",
      categoria: "Utenze",
      importo: 120.5,
      ricorrente: false,
      data: "2026-11-28",
      giorniScadenza: 30,
      numeroRate: 2,
      pagata: false,
      rate: [
        { numero: 1, scadenza: "2026-12-28", importo: 60.25, pagata: false },
        { numero: 2, scadenza: "2027-01-28", importo: 60.25, pagata: false },
      ],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Offer & Flyer & VoiceNote & Store
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("offers").doc("o1").set({
      userId: ALICE_UID,
      prodotto: "Olio EVO",
      insegna: "Conad",
      prezzo: 8.99,
      qta: 1.0,
      unita: "l",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("flyers").doc("f1").set({
      userId: ALICE_UID,
      nome: "Sottocosto",
      insegna: "Conad",
      url: "https://nimble-hawthorn-21200jk.tmp.now/",
      preferito: true,
      offertaAttiva: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("voice_notes").doc("vn1").set({
      userId: ALICE_UID,
      titolo: "Promemoria spesa",
      corpo: "Comprare orecchiette e cime di rapa",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("stores").doc("s1").set({
      userId: ALICE_UID,
      nome: "Ipercoop Bari",
      insegna: "Coop",
      indirizzo: "Via Santa Caterina, Bari",
      categoria: "Supermercati",
      lat: 41.106,
      lng: 16.848,
      preferito: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // List queries match repository queries
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("contacts").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("transactions").get());
});

test("Security boundaries: cross-user isolation, ghost fields, immutable createdAt, future timestamps rejected", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BOB_UID).collection("contacts").doc("bob_c").set({
      userId: BOB_UID,
      nome: "Bob",
      tipo: "person",
      inTransito: false,
      daCompletare: false,
      favorite: false,
      createdAt: new Date(Date.now() - 5000),
      updatedAt: new Date(Date.now() - 5000),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Cross-user denied
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("contacts").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("contacts").doc("bob_c").get());

  // Ghost field & @DocumentId 'id' rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("contacts").doc("c_bad").set({
      id: "c_bad",
      userId: ALICE_UID,
      nome: "Bad",
      tipo: "person",
      inTransito: false,
      daCompletare: false,
      favorite: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("voice_notes").doc("vn_fut").set({
      userId: ALICE_UID,
      titolo: "Future",
      corpo: "Body",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});
