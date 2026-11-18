export class ApiError extends Error {
  constructor(status, message) { super(message); this.status = status; }
}

export function validUid(value) {
  if (typeof value !== 'string' || !value || value.length > 128 || /[\u0000-\u0020/\\]/u.test(value)) {
    throw new ApiError(400, 'Geçersiz kullanıcı kimliği.');
  }
  return value;
}

function fieldsOnly(body, keys) {
  if (!body || typeof body !== 'object' || Array.isArray(body) || Object.keys(body).some(k => !keys.includes(k))) {
    throw new ApiError(400, 'İstek alanları geçersiz.');
  }
}

function isoDate(value) {
  const time = Date.parse(value || '');
  return Number.isFinite(time) ? new Date(time).toISOString() : '';
}
function publicUser(user, admin = false, profile = {}) {
  return {
    uid: user.uid, name: user.displayName || '', email: user.email || '',
    emailVerified: user.emailVerified === true, disabled: user.disabled === true || ['disabled', 'deleted', 'deleting'].includes(profile.status),
    isAdmin: admin, createdAt: isoDate(user.metadata?.creationTime), lastSignInAt: isoDate(user.metadata?.lastSignInTime)
  };
}

/** All administrative SDK access lives behind this service; client role claims are ignored. */
export function createService({ auth, profiles, admins, audit, accountData, now = Date.now }) {
  const locks = new Set();
  async function serial(uid, operation) {
    if (locks.has(uid)) throw new ApiError(409, 'Bu hesap için başka bir işlem sürüyor. Yenileyip tekrar dene.');
    locks.add(uid);
    try { return await operation(); } finally { locks.delete(uid); }
  }
  async function actor(token) {
    if (!token) throw new ApiError(401, 'Önce giriş yapmalısın.');
    let claims;
    try { claims = await auth.verifyIdToken(token, true); }
    catch { throw new ApiError(401, 'Oturum geçersiz veya kapatılmış. Yeniden giriş yap.'); }
    if (!claims.email_verified) throw new ApiError(403, 'Önce e-posta adresini doğrula.');
    validUid(claims.uid);
    if (['disabled', 'deleted', 'deleting'].includes((await profiles.get(claims.uid))?.status)) {
      throw new ApiError(403, 'Hesap pasif. Yeniden açılması için yöneticiyle iletişime geç.');
    }
    return claims;
  }
  async function adminActor(token, recent = false) {
    const claims = await actor(token);
    if (!(await admins.has(claims.uid))) throw new ApiError(403, 'Bu işlem için yönetici yetkisi gerekiyor.');
    if (recent) requireRecent(claims);
    return claims;
  }
  function requireRecent(claims) {
    const age = now() / 1000 - Number(claims.auth_time);
    if (!Number.isFinite(age) || age < -60 || age > 600) {
      throw new ApiError(401, 'Güvenlik için mevcut şifreni yeniden doğrula.');
    }
  }
  async function target(uid, actorUid) {
    validUid(uid);
    if (uid === actorUid) throw new ApiError(409, 'Kendi hesabını Profil → Hesap ayarları bölümünden yönet.');
    if (await admins.has(uid)) throw new ApiError(409, 'Yönetici hesapları bu panelden değiştirilemez.');
    if (['deleting', 'deleted'].includes((await profiles.get(uid))?.status)) throw new ApiError(409, 'Bu hesap siliniyor veya silinmiş.');
    return auth.getUser(uid);
  }
  async function logged(who, uid, action, operation) {
    // Write intent first so an unavailable audit store prevents an unlogged mutation.
    const entry = await audit.begin({ actorUid: who.uid, targetUid: uid, action });
    try {
      const result = await operation();
      try { await audit.finish(entry, 'completed'); }
      catch { return { ...result, warning: 'İşlem tamamlandı; işlem kaydının sonuç durumu yazılamadı.' }; }
      return result;
    } catch (error) {
      await audit.finish(entry, 'failed').catch(() => {});
      throw error;
    }
  }
  async function completeDeletion(uid) {
    await accountData.erase(uid);
    try { await auth.deleteUser(uid); }
    catch (error) { if (error.code !== 'auth/user-not-found') throw error; }
    // Old Firestore ID tokens expire within an hour. Keep no name/email in this 24h barrier.
    await profiles.replace(uid, { uid, status: 'deleted', purgeAfter: now() + 24 * 60 * 60 * 1000 });
  }
  async function mirror(user) {
    if (['deleting', 'deleted'].includes((await profiles.get(user.uid))?.status)) throw new ApiError(409, 'Hesap silme işlemi devam ediyor.');
    await profiles.merge(user.uid, {
      uid: user.uid, name: user.displayName || '', email: user.email || '', emailVerified: user.emailVerified === true,
      status: user.disabled ? 'disabled' : 'active'
    });
  }
  async function changeStatus(uid, disabled) {
    const before = await profiles.get(uid);
    // Block Firestore immediately, including clients holding an older valid ID token.
    if (disabled) await profiles.merge(uid, { uid, status: 'disabled' });
    let changed;
    try { changed = await auth.updateUser(uid, { disabled }); }
    catch (error) {
      if (disabled) await profiles.replace(uid, before || { uid, status: 'active' });
      throw error;
    }
    try {
      await mirror(changed);
      if (disabled) await auth.revokeRefreshTokens(uid);
    } catch {
      throw new ApiError(503, 'Hesabın giriş durumu değişti; eşitleme tamamlanamadı. Listeyi yenileyip işlemi tekrarla.');
    }
    return { user: publicUser(changed) };
  }
  return {
    async deleteSelf(token, body) {
      if (!token) throw new ApiError(401, 'Önce giriş yapmalısın.');
      let who;
      try { who = await auth.verifyIdToken(token, true); }
      catch { throw new ApiError(401, 'Oturum geçersiz. Yeniden giriş yap.'); }
      validUid(who.uid); requireRecent(who);
      fieldsOnly(body, ['confirm', 'confirmationEmail']);
      if (body.confirm !== true) throw new ApiError(400, 'Kalıcı silme için açık onay gerekiyor.');
      return serial(who.uid, async () => {
        const user = await auth.getUser(who.uid);
        if (!user.email || typeof body.confirmationEmail !== 'string' || body.confirmationEmail.trim().toLowerCase() !== user.email.toLowerCase()) throw new ApiError(400, 'Kendi hesabının e-posta adresini tekrar yaz.');
        if (!accountData) throw new ApiError(503, 'Hesap silme servisi yapılandırılmamış.');
        // Persist the request and block old Firestore tokens before any irreversible work.
        await profiles.replace(who.uid, { uid: who.uid, status: 'deleting', deletionRequestedAt: now() });
        try { await completeDeletion(who.uid); return { deleted: true, message: 'Hesabın ve ilişkili sunucu verilerin silindi.' }; }
        catch { return { deletionPending: true, message: 'Silme talebin alındı. Hesabın kapatıldı; sunucu silmeyi otomatik yeniden deneyecek.' }; }
      });
    },
    async maintainDeletions() {
      if (!accountData) return;
      for (const uid of await accountData.pending()) {
        if (locks.has(uid)) continue;
        try { await serial(uid, () => completeDeletion(validUid(uid))); }
        catch { /* Durable request stays blocked and is retried on the next sweep. */ }
      }
      await accountData.purgeExpired(now());
    },
    async listUsers(token, pageToken) {
      await adminActor(token);
      if (pageToken && (typeof pageToken !== 'string' || pageToken.length > 2048)) throw new ApiError(400, 'Geçersiz sayfa.');
      const result = await auth.listUsers(40, pageToken || undefined);
      const flags = await admins.flags(result.users.map(u => u.uid));
      const users = await Promise.all(result.users.map(async u => publicUser(u, flags.has(u.uid), await profiles.get(u.uid))));
      return { users, nextPageToken: result.pageToken || null };
    },
    async updateUser(token, uid, body) {
      const who = await adminActor(token, true);
      fieldsOnly(body, ['name', 'email']);
      if (typeof body.name !== 'string' || body.name.trim().length > 120 || body.name.trim().split(/\s+/u).length < 2) {
        throw new ApiError(400, 'Ad ve soyad gir; en fazla 120 karakter kullan.');
      }
      if (typeof body.email !== 'string' || body.email.length > 254 || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/u.test(body.email.trim())) {
        throw new ApiError(400, 'Geçerli bir e-posta adresi gir.');
      }
      return serial(validUid(uid), async () => {
        const old = await target(uid, who.uid);
        const changedEmail = old.email?.toLowerCase() !== body.email.trim().toLowerCase();
        return logged(who, uid, 'profile_updated', async () => {
          const user = await auth.updateUser(uid, { displayName: body.name.trim(), email: body.email.trim(), ...(changedEmail ? { emailVerified: false } : {}) });
          try {
            await mirror(user);
            if (changedEmail) await auth.revokeRefreshTokens(uid);
          } catch { throw new ApiError(503, 'Firebase hesabı güncellendi; eşitleme tamamlanamadı. Listeyi yenile.'); }
          return { user: publicUser(user) };
        });
      });
    },
    async setDisabled(token, uid, body) {
      const who = await adminActor(token, true);
      fieldsOnly(body, ['disabled']);
      if (typeof body.disabled !== 'boolean') throw new ApiError(400, 'Hesap durumu geçersiz.');
      return serial(validUid(uid), async () => {
        await target(uid, who.uid);
        return logged(who, uid, body.disabled ? 'account_disabled' : 'account_enabled', () => changeStatus(uid, body.disabled));
      });
    },
    async deleteUser(token, uid, body) {
      const who = await adminActor(token, true);
      fieldsOnly(body, ['confirmationEmail']);
      return serial(validUid(uid), async () => {
        const old = await target(uid, who.uid);
        if (!old.email || typeof body.confirmationEmail !== 'string' || body.confirmationEmail.trim().toLowerCase() !== old.email.toLowerCase()) {
          throw new ApiError(400, 'Silmek istediğin hesabın e-posta adresini tekrar yaz.');
        }
        return logged(who, uid, 'account_deleted', async () => {
          const before = await profiles.get(uid);
          await profiles.replace(uid, { uid, status: 'deleted' });
          try { await auth.deleteUser(uid); }
          catch (error) { await profiles.replace(uid, before || { uid, status: 'active' }); throw error; }
          // Keep only a tombstone: old tokens must not regain Firestore access. Orders remain intact.
          return { deletedUid: uid };
        });
      });
    },
    async deactivateSelf(token, body) {
      const who = await actor(token); requireRecent(who); fieldsOnly(body, ['confirm']);
      if (body.confirm !== true) throw new ApiError(400, 'Hesabını pasifleştirmek için onay gerekiyor.');
      if (await admins.has(who.uid)) throw new ApiError(409, 'Yönetici hesabı buradan pasifleştirilemez.');
      return serial(who.uid, () => logged(who, who.uid, 'self_deactivated', () => changeStatus(who.uid, true)));
    },
    async syncSelf(token) {
      const who = await actor(token);
      return serial(who.uid, async () => {
        const user = await auth.getUser(who.uid);
        await mirror(user);
        return { user: publicUser(user, await admins.has(who.uid)) };
      });
    },
    async auditLog(token) { await adminActor(token); return { entries: await audit.list(30) }; }
  };
}
