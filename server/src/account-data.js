/** Deletes only account-associated records; shared products and camp data are preserved. */
export function accountDataStore(db) {
  async function removeQuery(query) {
    while (true) {
      const snapshot = await query.limit(200).get();
      if (snapshot.empty) return;
      const batch = db.batch();
      snapshot.docs.forEach(doc => batch.delete(doc.ref));
      await batch.commit();
    }
  }
  return {
    async erase(uid) {
      await removeQuery(db.collection('orders').where('ownerUid', '==', uid));
      await removeQuery(db.collection('adminAudit').where('actorUid', '==', uid));
      await removeQuery(db.collection('adminAudit').where('targetUid', '==', uid));
      await db.doc(`admins/${uid}`).delete();
    },
    async pending() {
      const snapshot = await db.collection('users').where('status', '==', 'deleting').limit(25).get();
      return snapshot.docs.map(doc => doc.id);
    },
    async purgeExpired(now) {
      const snapshot = await db.collection('users').where('purgeAfter', '<=', now).limit(200).get();
      for (const doc of snapshot.docs) {
        if (typeof doc.get('purgeAfter') !== 'number' || doc.get('purgeAfter') > now) continue;
        await db.runTransaction(async tx => {
          const current = await tx.get(doc.ref);
          if (current.get('status') === 'deleted' && typeof current.get('purgeAfter') === 'number' && current.get('purgeAfter') <= now) tx.delete(doc.ref);
        });
      }
    }
  };
}
