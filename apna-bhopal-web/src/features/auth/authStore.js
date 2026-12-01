import { useSyncExternalStore } from "react";

const TOKEN_KEY = "ab_token";

const USER_KEY = "ab_user";

const listeners = new Set();

function read(key) {
  try {
    const raw = localStorage.getItem(key);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

let token = read(TOKEN_KEY);

let user = read(USER_KEY);

let snapshot = { token, user };

function emit() {
  snapshot = { token, user };
  listeners.forEach((l) => l());
}

/** Tiny auth store (JWT + user) persisted in localStorage. */
export const authStore = {
  getToken: () => token,
  getUser: () => user,
  set(newToken, newUser) {
    token = newToken;
    user = newUser;
    try {
      localStorage.setItem(TOKEN_KEY, JSON.stringify(newToken));
      localStorage.setItem(USER_KEY, JSON.stringify(newUser));
    } catch {
      /* private mode: keep in memory only */
    }
    emit();
  },
  clear() {
    token = null;
    user = null;
    try {
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(USER_KEY);
    } catch {
      /* ignore */
    }
    emit();
  },
  subscribe(l) {
    listeners.add(l);
    return () => listeners.delete(l);
  },
  snapshot: () => snapshot,
};
// Keep tabs in sync (login/logout in another tab).
window.addEventListener("storage", (e) => {
  if (e.key === TOKEN_KEY || e.key === USER_KEY) {
    token = read(TOKEN_KEY);
    user = read(USER_KEY);
    emit();
  }
});

export function useAuth() {
  const s = useSyncExternalStore(authStore.subscribe, authStore.snapshot);
  return {
    token: s.token,
    user: s.user,
    isLoggedIn: !!s.token,
    hasRole: (r) => s.user?.role === r,
    logout: authStore.clear,
  };
}

/** Where each role lands after login. */
export function homeFor(role) {
  if (role === "OWNER") return "/owner";
  if (role === "ADMIN") return "/admin";
  return "/";
}
