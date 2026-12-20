import { test, before, after, beforeEach } from 'node:test';
import fs from 'node:fs';
import {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails
} from '@firebase/rules-unit-testing';

const PROJECT_ID = 'gen-lang-client-0319426937';
const DB_ID = 'ai-studio-android-dantech-016f0df7-a516-43f0-a20e-348511e74a14';

let testEnv;

function validRequest(overrides = {}) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: 'client-1',
    clientEmail: 'client1@example.com',
    orderRef: 'DAN-ORD-1024',
    clientName: 'Grace Wanjiku',
    clientPhone: '0712345678',
    siteLocation: 'Kilimani, Nairobi',
    regionTierId: 'TIER_A',
    regionLabel: 'Nairobi Metro',
    distanceKm: 0,
    serviceId: 'srv-db-upgrade',
    serviceTitle: 'Consumer Unit Upgrade',
    callOutFeeKes: 1500,
    mileageFeeKes: 0,
    labourFeeKes: 6500,
    partsSubtotalKes: 8400,
    grandTotalKes: 16400,
    itemCount: 3,
    itemsSummary: '1x Schneider 8-Way DB, 2x MCB 32A',
    faultNotes: 'Frequent tripping when oven runs',
    status: 'Scheduled',
    clientFollowUp: '',
    adminResponse: '',
    technicianName: '',
    scheduledWindow: '',
    confirmedTotalKes: 0,
    createdAt: now,
    updatedAt: now,
    ...overrides
  };
}

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      databaseId: DB_ID,
      host: '127.0.0.1',
      port: 8085,
      rules: fs.readFileSync('firestore.rules', 'utf8')
    }
  });
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

after(async () => {
  await testEnv.cleanup();
});

test('unauthenticated users cannot read or create service requests', async () => {
  const unauth = testEnv.unauthenticatedContext().firestore(DB_ID);
  await assertFails(unauth.collection('service_requests').doc('req_1').get());
  await assertFails(unauth.collection('service_requests').doc('req_1').set(validRequest()));
});

test('client can create and read own service request and filtered list', async () => {
  const alice = testEnv.authenticatedContext('client-1', {
    email: 'client1@example.com',
    email_verified: true
  }).firestore(DB_ID);

  await assertSucceeds(alice.collection('service_requests').doc('req_1').set(validRequest()));
  await assertSucceeds(alice.collection('service_requests').doc('req_1').get());
  await assertSucceeds(
    alice.collection('service_requests').where('userId', '==', 'client-1').get()
  );
  // Unfiltered list must fail for non-admin
  await assertFails(alice.collection('service_requests').get());
});

test('cross-user read, update, and delete are denied', async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore(DB_ID).collection('service_requests').doc('req_1').set(validRequest());
  });

  const bob = testEnv.authenticatedContext('client-2', {
    email: 'client2@example.com',
    email_verified: true
  }).firestore(DB_ID);

  await assertFails(bob.collection('service_requests').doc('req_1').get());
  await assertFails(
    bob.collection('service_requests').doc('req_1').update({
      clientFollowUp: 'Intrusion',
      updatedAt: new Date()
    })
  );
  await assertFails(bob.collection('service_requests').doc('req_1').delete());
});

test('client cannot spoof admin response, ghost id field, future timestamp, or invalid email', async () => {
  const alice = testEnv.authenticatedContext('client-1', {
    email: 'client1@example.com',
    email_verified: true
  }).firestore(DB_ID);

  await assertFails(
    alice.collection('service_requests').doc('req_bad_1').set(
      validRequest({ adminResponse: 'Free work' })
    )
  );
  await assertFails(
    alice.collection('service_requests').doc('req_bad_2').set(
      validRequest({ id: 'req_bad_2' })
    )
  );
  await assertFails(
    alice.collection('service_requests').doc('req_bad_3').set(
      validRequest({ createdAt: new Date(Date.now() + 86400_000) })
    )
  );
  await assertFails(
    alice.collection('service_requests').doc('req_bad_4').set(
      validRequest({ clientEmail: 'someoneelse@example.com' })
    )
  );
});

test('client can post follow-up and cancel before completion, locked after completion', async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore(DB_ID).collection('service_requests').doc('req_open').set(validRequest());
    await ctx.firestore(DB_ID).collection('service_requests').doc('req_done').set(
      validRequest({ status: 'Completed' })
    );
  });

  const alice = testEnv.authenticatedContext('client-1', {
    email: 'client1@example.com',
    email_verified: true
  }).firestore(DB_ID);

  await assertSucceeds(
    alice.collection('service_requests').doc('req_open').update({
      clientFollowUp: 'Gate code is 4412',
      updatedAt: new Date()
    })
  );
  await assertFails(
    alice.collection('service_requests').doc('req_open').update({
      adminResponse: 'Approved discount',
      updatedAt: new Date()
    })
  );
  await assertSucceeds(
    alice.collection('service_requests').doc('req_open').update({
      status: 'Cancelled',
      updatedAt: new Date()
    })
  );
  await assertFails(
    alice.collection('service_requests').doc('req_done').update({
      clientFollowUp: 'Too late',
      updatedAt: new Date()
    })
  );
  await assertFails(alice.collection('service_requests').doc('req_done').delete());
});

test('only verified admin can read all requests and send technician responses', async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore(DB_ID).collection('service_requests').doc('req_1').set(validRequest());
  });

  const spoofedAdmin = testEnv.authenticatedContext('spoof', {
    email: 'dantuitoek@gmail.com',
    email_verified: false
  }).firestore(DB_ID);
  await assertFails(spoofedAdmin.collection('service_requests').get());

  const admin = testEnv.authenticatedContext('admin-uid', {
    email: 'dantuitoek@gmail.com',
    email_verified: true
  }).firestore(DB_ID);

  await assertSucceeds(admin.collection('service_requests').get());
  await assertSucceeds(
    admin.collection('service_requests').doc('req_1').update({
      status: 'Dispatched',
      adminResponse: 'Technician Peter arriving at 10:00 AM',
      technicianName: 'Peter Kamau',
      scheduledWindow: 'Tomorrow 10:00 - 12:00',
      confirmedTotalKes: 15800,
      respondedAt: new Date(),
      updatedAt: new Date()
    })
  );
  // Admin cannot mutate client ownership or immutable fields
  await assertFails(
    admin.collection('service_requests').doc('req_1').update({
      userId: 'other-user',
      updatedAt: new Date()
    })
  );
});
