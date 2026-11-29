import axiosClient from "./axiosClient";
import authApi from "./authApi";
import { clearSession, saveSession } from "../utils/authSession";

afterEach(clearSession);

test("password recovery endpoints omit stale bearer tokens", async () => {
  saveSession({accessToken:"expired-token"},false);
  const adapter=jest.fn(async config=>({data:{},status:200,statusText:"OK",headers:{},config}));
  const previous=axiosClient.defaults.adapter;
  axiosClient.defaults.adapter=adapter;
  try {
    await authApi.requestPasswordReset("alice");
    await authApi.verifyResetOtp({challengeId:"challenge",otp:"123456"});
    await authApi.resetPassword({challengeId:"challenge",resetToken:"reset",newPassword:"NewPassword123",confirmPassword:"NewPassword123"});
    expect(adapter.mock.calls.map(([config])=>[config.method,config.url,config.headers.Authorization])).toEqual([
      ["post","/api/v1/auth/password-reset/request",undefined],
      ["post","/api/v1/auth/password-reset/verify",undefined],
      ["post","/api/v1/auth/password-reset/complete",undefined],
    ]);
  } finally {axiosClient.defaults.adapter=previous;}
});

test("login uses the real endpoint contract and sends no previous bearer token", async () => {
  saveSession({ accessToken: "old-token" }, false);
  const adapter = jest.fn(async config => ({ data: { data: { accessToken: "new-token" } }, status: 200, statusText: "OK", headers: {}, config }));
  const previous = axiosClient.defaults.adapter;
  axiosClient.defaults.adapter = adapter;
  try {
    await authApi.login({ identifier: "admin", password: "example-password" });
    const config = adapter.mock.calls[0][0];
    expect(config.url).toBe("/api/v1/auth/login");
    expect(JSON.parse(config.data)).toEqual({ identifier: "admin", password: "example-password" });
    expect(config.headers.Authorization).toBeUndefined();
  } finally { axiosClient.defaults.adapter = previous; }
});

test("account lookup and logout send the saved access token", async () => {
  saveSession({ accessToken: "account-token" }, false);
  const adapter = jest.fn(async config => ({ data: {}, status: 200, statusText: "OK", headers: {}, config }));
  const previous = axiosClient.defaults.adapter;
  axiosClient.defaults.adapter = adapter;
  try {
    await authApi.me(); await authApi.logout();
    expect(adapter.mock.calls.map(([config]) => [config.method, config.url, config.headers.Authorization])).toEqual([
      ["get", "/api/v1/auth/me", "Bearer account-token"],
      ["post", "/api/v1/auth/logout", "Bearer account-token"],
    ]);
  } finally { axiosClient.defaults.adapter = previous; }
});
