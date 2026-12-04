// File này chứa các hàm gọi API xác thực (đăng nhập, đăng xuất, đăng ký).

import axiosClient from "./axiosClient";

const authApi = {
  login: (payload) => axiosClient.post("/api/v1/auth/login", payload),
  me: (config) => axiosClient.get("/api/v1/auth/me", config),
  uploadAvatar: (file) => {
    const body = new FormData(); body.append("file", file);
    return axiosClient.post("/api/v1/auth/me/avatar", body, { headers: { "Content-Type": undefined }, timeout: 60000 });
  },
  updateMe: (payload) => axiosClient.put("/api/v1/auth/me", payload),
  verifyPassword: (currentPassword) => axiosClient.post("/api/v1/auth/me/password/verify", { currentPassword }),
  changePassword: (payload) => axiosClient.put("/api/v1/auth/me/password", payload),
  requestPasswordReset: (identifier) => axiosClient.post("/api/v1/auth/password-reset/request", { identifier }),
  verifyResetOtp: (payload) => axiosClient.post("/api/v1/auth/password-reset/verify", payload),
  resetPassword: (payload) => axiosClient.post("/api/v1/auth/password-reset/complete", payload),
  logout: () => axiosClient.post("/api/v1/auth/logout"),
};

export default authApi;
