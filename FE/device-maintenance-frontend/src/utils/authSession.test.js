import { clearSession, getSession, saveSession } from "./authSession";

const sessionKey = "nexmaint.session";
const session = { token: "test-token", profile: { userName: "tester" } };

beforeEach(() => {
  window.localStorage.clear();
  window.sessionStorage.clear();
});

test("returns null when no session has been saved", () => {
  expect(getSession()).toBeNull();
});

test("keeps a temporary session only in session storage", () => {
  saveSession({ token: "old-token" }, true);
  saveSession(session, false);

  expect(getSession()).toEqual(session);
  expect(window.localStorage.getItem(sessionKey)).toBeNull();
  expect(JSON.parse(window.sessionStorage.getItem(sessionKey))).toEqual(session);
});

test("remembers a session without leaving a stale temporary session", () => {
  saveSession({ token: "old-token" }, false);
  saveSession(session, true);

  expect(getSession()).toEqual(session);
  expect(window.sessionStorage.getItem(sessionKey)).toBeNull();
  expect(JSON.parse(window.localStorage.getItem(sessionKey))).toEqual(session);
});

test("prefers the current tab session over a remembered session", () => {
  window.localStorage.setItem(sessionKey, JSON.stringify({ token: "old-token" }));
  window.sessionStorage.setItem(sessionKey, JSON.stringify(session));

  expect(getSession()).toEqual(session);
});

test("handles corrupted saved data without crashing", () => {
  window.localStorage.setItem(sessionKey, "invalid-json");

  expect(getSession()).toBeNull();
});

test("clears sessions from both storage locations on logout", () => {
  window.localStorage.setItem(sessionKey, JSON.stringify(session));
  window.sessionStorage.setItem(sessionKey, JSON.stringify(session));
  clearSession();

  expect(getSession()).toBeNull();
  expect(window.localStorage.getItem(sessionKey)).toBeNull();
  expect(window.sessionStorage.getItem(sessionKey)).toBeNull();
});
