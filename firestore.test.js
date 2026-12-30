import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} from '@firebase/rules-unit-testing';

const PROJECT_ID = 'gen-lang-client-0411074255';
const RULES = fs.readFileSync('firestore.rules', 'utf8');

let testEnv;

test.before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules: RULES,
      host: '127.0.0.1',
      port: 8085,
    },
  });
});

test.after(async () => {
  if (testEnv) await testEnv.cleanup();
});

test.beforeEach(async () => {
  await testEnv.clearFirestore();
});

function makeProfile(userId, overrides = {}) {
  return {
    userId,
    displayName: 'Aarav Sharma',
    email: 'aarav@campus.edu',
    campus: 'IIT Delhi',
    currency: 'INR',
    monthlyBudgetCap: 15000,
    resetDay: 1,
    alertOverspend: true,
    alertBills: true,
    aiDigest: true,
    xp: 450,
    streakDays: 6,
    createdAt: new Date(Date.now() - 10000),
    updatedAt: new Date(Date.now() - 10000),
    ...overrides,
  };
}

function makeTx(userId, overrides = {}) {
  return {
    userId,
    description: 'Campus Canteen Lunch',
    category: 'Canteen',
    amount: 140.5,
    txType: 'EXPENSE',
    method: 'UPI',
    date: '2026-12-15',
    note: 'Masala dosa and chai',
    autoEntry: false,
    createdAt: new Date(Date.now() - 10000),
    updatedAt: new Date(Date.now() - 10000),
    ...overrides,
  };
}

test('unauthenticated users cannot read or write any user profile or transactions', async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection('users').doc('alice').get());
  await assertFails(unauth.collection('users').doc('alice').set(makeProfile('alice')));
  await assertFails(unauth.collection('users').doc('alice').collection('transactions').get());
  await assertFails(unauth.collection('users').doc('alice').collection('transactions').doc('tx1').set(makeTx('alice')));
});

test('owner can create, read, and partially update own profile', async () => {
  const alice = testEnv.authenticatedContext('alice').firestore();
  const ref = alice.collection('users').doc('alice');
  await assertSucceeds(ref.set(makeProfile('alice')));
  await assertSucceeds(ref.get());
  await assertSucceeds(ref.update({ campus: 'BITS Pilani', monthlyBudgetCap: 18000, updatedAt: new Date(Date.now() - 1000) }));
});

test('cross-user access is denied across profile and subcollections', async () => {
  const alice = testEnv.authenticatedContext('alice').firestore();
  const bob = testEnv.authenticatedContext('bob').firestore();
  await assertSucceeds(alice.collection('users').doc('alice').set(makeProfile('alice')));
  await assertSucceeds(alice.collection('users').doc('alice').collection('transactions').doc('tx1').set(makeTx('alice')));
  await assertFails(bob.collection('users').doc('alice').get());
  await assertFails(bob.collection('users').doc('alice').update({ displayName: 'Mallory', updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(bob.collection('users').doc('alice').collection('transactions').get());
  await assertFails(bob.collection('users').doc('alice').collection('transactions').doc('tx1').delete());
});

test('listing top-level users collection is denied', async () => {
  const alice = testEnv.authenticatedContext('alice').firestore();
  await assertFails(alice.collection('users').get());
});

test('transactions CRUD and strict validation work as expected', async () => {
  const alice = testEnv.authenticatedContext('alice').firestore();
  const col = alice.collection('users').doc('alice').collection('transactions');

  // Empty list allowed for owner
  await assertSucceeds(col.get());

  // Valid create + update + delete
  await assertSucceeds(col.doc('tx1').set(makeTx('alice')));
  await assertSucceeds(col.doc('tx1').update({ amount: 180, updatedAt: new Date(Date.now() - 1000) }));
  await assertSucceeds(col.get());

  // Ghost "id" field denied
  await assertFails(col.doc('tx_bad_id').set(makeTx('alice', { id: 'tx_bad_id' })));

  // Negative amount denied
  await assertFails(col.doc('tx_neg').set(makeTx('alice', { amount: -5 })));

  // Invalid date format denied
  await assertFails(col.doc('tx_date').set(makeTx('alice', { date: '15-12-2026' })));

  // Future timestamp denied
  await assertFails(col.doc('tx_future').set(makeTx('alice', { createdAt: new Date(Date.now() + 86400000) })));

  // Immutable createdAt mutation denied
  await assertFails(col.doc('tx1').update({ createdAt: new Date(Date.now() - 5000), updatedAt: new Date(Date.now() - 1000) }));

  // Immutable userId mutation denied
  await assertFails(col.doc('tx1').update({ userId: 'bob', updatedAt: new Date(Date.now() - 1000) }));

  // Delete allowed for owner
  await assertSucceeds(col.doc('tx1').delete());
});

test('budgets, goals, bills, and challenges accept valid owner writes and reject invalid enums', async () => {
  const alice = testEnv.authenticatedContext('alice').firestore();
  const userRef = alice.collection('users').doc('alice');
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(userRef.collection('budgets').doc('Canteen').set({
    userId: 'alice',
    category: 'Canteen',
    monthlyLimit: 3500,
    createdAt: now,
    updatedAt: now,
  }));
  await assertFails(userRef.collection('budgets').doc('Bad').set({
    userId: 'alice',
    category: 'UnknownCat',
    monthlyLimit: 100,
    createdAt: now,
    updatedAt: now,
  }));

  await assertSucceeds(userRef.collection('goals').doc('g1').set({
    userId: 'alice',
    title: 'New Laptop',
    targetAmount: 60000,
    savedAmount: 18000,
    targetDate: '2027-06-01',
    createdAt: now,
    updatedAt: now,
  }));

  await assertSucceeds(userRef.collection('bills').doc('b1').set({
    userId: 'alice',
    title: 'Hostel Wi-Fi',
    amount: 699,
    dueDay: 15,
    frequency: 'Monthly',
    category: 'Subscriptions',
    paidMonth: '2026-12',
    createdAt: now,
    updatedAt: now,
  }));
  await assertFails(userRef.collection('bills').doc('b_bad').set({
    userId: 'alice',
    title: 'Bad Bill',
    amount: 100,
    dueDay: 40,
    frequency: 'Monthly',
    category: 'Other',
    paidMonth: '',
    createdAt: now,
    updatedAt: now,
  }));

  await assertSucceeds(userRef.collection('challenges').doc('c1').set({
    userId: 'alice',
    title: 'No-Delivery Week',
    subtitle: 'Cook or eat at canteen for 7 days',
    currentProgress: 3,
    targetProgress: 7,
    rewardAmount: 1200,
    rewardXp: 150,
    lastCheckInDate: '2026-12-15',
    createdAt: now,
    updatedAt: now,
  }));

  // Owner list queries work on all subcollections
  await assertSucceeds(userRef.collection('budgets').get());
  await assertSucceeds(userRef.collection('goals').get());
  await assertSucceeds(userRef.collection('bills').get());
  await assertSucceeds(userRef.collection('challenges').get());
});
