// Folder api: nơi gọi API Spring Boot.
// File này tạo Axios client dùng chung (base URL, header, interceptor).

import axios from "axios";
import { getSession } from "../utils/authSession";

const axiosClient = axios.create({
  baseURL: process.env.REACT_APP_API_URL || "",
  timeout: 15000,
  headers: {
    "Content-Type": "application/json",
  },
});

axiosClient.interceptors.request.use((config) => {
  const token = getSession()?.accessToken;
  if (token && config.url !== "/api/v1/auth/login" && !config.url.startsWith("/api/v1/auth/password-reset/")) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

axiosClient.interceptors.response.use(response => {
  const {method,url=""}=response.config;
  if (["post","put","patch","delete"].includes(method) && /^\/api\/v1\/(maintenance-requests|maintenance-schedules|maintenance-costs|maintenance-comments)(\/|$)/.test(url)) {
    window.dispatchEvent(new Event("notifications:changed"));
  }
  if (["post","put","patch","delete"].includes(method) && /^\/api\/v1\/(devices|equipment|technicians)(\/|$)/.test(url)) {
    window.dispatchEvent(new Event("dashboard:changed"));
  }
  return response;
});

export default axiosClient;
