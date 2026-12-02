const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require('@firebase/rules-unit-testing');
const { test, before, after, beforeEach } = require('node:test');
const fs = require('node:fs');

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || 'demo-no-project';
const ALICE_UID = 'alice_123';
const BOB_UID = 'bob_456';

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || '127.0.0.1:8085').split(':');
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, ts = new Date(Date.now() - 1000)) {
  return {
    uid,
    displayName: 'Minh Studio',
    email: 'minh@example.com',
    studioBrandName: 'Locket beta',
    createdAt: ts,
    updatedAt: ts,
  };
}

function validTemplate(userId, overrides = {}) {
  const ts = new Date(Date.now() - 1000);
  return {
    userId,
    title: 'Khung Cưới Tuấn & Vy',
    templateType: 'FRAME',
    category: 'WEDDING',
    requestNote: 'Tone vàng champagne kèm chữ ngày cưới 20/11',
    titleText: 'TUẤN & VY',
    subtitleText: '20.11.2026',
    primaryHex: 0xFF1A1826,
    accentHex: 0xFFF5B749,
    textHex: 0xFFFFFFFF,
    rows: 2,
    cols: 2,
    slotShape: 'RECT',
    saturation: 1.0,
    contrast: 1.0,
    warmth: 0.0,
    isFaceAccessory: false,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

before(async () => {
  const rules = fs.readFileSync('./firestore.rules', 'utf8');
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      host: emulatorHost,
      port: emulatorPort,
      rules,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

test('unauthenticated requests are denied on users and personal_templates', async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  await assertFails(unauthDb.doc(`users/${ALICE_UID}`).get());
  await assertFails(unauthDb.doc(`users/${ALICE_UID}`).set(validProfile(ALICE_UID)));
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/personal_templates`).get());
  await assertFails(
    unauthDb.doc(`users/${ALICE_UID}/personal_templates/tpl1`).set(validTemplate(ALICE_UID))
  );
});

test('owner can create, read, update, and delete own profile while non-owner and list are denied', async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.doc(`users/${ALICE_UID}`).set(validProfile(ALICE_UID)));
  await assertSucceeds(aliceDb.doc(`users/${ALICE_UID}`).get());
  await assertFails(bobDb.doc(`users/${ALICE_UID}`).get());
  await assertFails(aliceDb.collection('users').get());

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}`).update({
      studioBrandName: 'Locket VIP',
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject tampered future timestamp
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}`).update({
      studioBrandName: 'Locket Future',
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject immutable uid mutation
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}`).update({
      uid: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(bobDb.doc(`users/${ALICE_UID}`).delete());
  await assertSucceeds(aliceDb.doc(`users/${ALICE_UID}`).delete());
});

test('owner can create, query with orderBy, update, and delete personal_templates with full schema parity', async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const tplRef = aliceDb.doc(`users/${ALICE_UID}/personal_templates/tpl_wedding_1`);
  await assertSucceeds(
    tplRef.set(
      validTemplate(ALICE_UID, {
        imageBase64: 'UklGRiQAAABXRUJQVlA4IBgAAAAwAQCdASoBAAEAAwA0JaQAA3AA/vuUAAA=',
      })
    )
  );

  await assertSucceeds(tplRef.get());
  // Mirror PersonalTemplateRepository.observePersonalTemplates query
  await assertSucceeds(
    aliceDb
      .collection(`users/${ALICE_UID}/personal_templates`)
      .orderBy('updatedAt', 'desc')
      .get()
  );

  // Cross-user isolation
  await assertFails(bobDb.doc(`users/${ALICE_UID}/personal_templates/tpl_wedding_1`).get());
  await assertFails(
    bobDb
      .collection(`users/${ALICE_UID}/personal_templates`)
      .orderBy('updatedAt', 'desc')
      .get()
  );
  await assertFails(
    bobDb.doc(`users/${ALICE_UID}/personal_templates/tpl_hack`).set(validTemplate(BOB_UID))
  );
  await assertFails(bobDb.doc(`users/${ALICE_UID}/personal_templates/tpl_wedding_1`).delete());

  // Valid full-field update matching toUpdateMap()
  await assertSucceeds(
    tplRef.update({
      title: 'Khung Cưới Tuấn & Vy v2',
      templateType: 'FRAME',
      category: 'WEDDING',
      requestNote: 'Cập nhật tone vàng hồng',
      titleText: 'TUẤN & VY',
      subtitleText: '20.11.2026',
      primaryHex: 0xFF2B283B,
      accentHex: 0xFFF5B749,
      textHex: 0xFFFFFFFF,
      rows: 2,
      cols: 2,
      slotShape: 'ARCH',
      saturation: 1.1,
      contrast: 1.05,
      warmth: 0.1,
      isFaceAccessory: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable userId / createdAt tampering
  await assertFails(
    tplRef.update({
      userId: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    tplRef.update({
      createdAt: new Date(Date.now() - 5000),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject unknown extra fields (including @DocumentId 'id')
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/personal_templates/tpl_extra`).set({
      ...validTemplate(ALICE_UID),
      id: 'tpl_extra',
    })
  );

  // Reject invalid templateType, invalid slotShape, or out-of-range rows
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/personal_templates/tpl_bad_type`).set(
      validTemplate(ALICE_UID, { templateType: 'UNKNOWN' })
    )
  );
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/personal_templates/tpl_bad_shape`).set(
      validTemplate(ALICE_UID, { slotShape: 'TRIANGLE' })
    )
  );
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/personal_templates/tpl_bad_rows`).set(
      validTemplate(ALICE_UID, { rows: 9 })
    )
  );

  // Reject oversized imageBase64 (> 240,000 chars)
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/personal_templates/tpl_huge`).set(
      validTemplate(ALICE_UID, { imageBase64: 'A'.repeat(240001) })
    )
  );

  await assertSucceeds(tplRef.delete());
});
