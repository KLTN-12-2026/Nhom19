// File này là layout trang xác thực (đăng nhập / đăng ký), không có sidebar.

import { Outlet } from "react-router-dom";
import AppFooter from "../components/common/AppFooter";

export default function AuthLayout() {
  return (
    <div className="auth-layout">
      <div className="auth-layout-content"><Outlet /></div>
      <AppFooter variant="auth"/>
    </div>
  );
}
