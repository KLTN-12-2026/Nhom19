import { useState } from "react";
import { Link, NavLink, Outlet, useLocation, useNavigate, useOutletContext } from "react-router-dom";
import authApi from "../api/authApi";
import { clearSession } from "../utils/authSession";
import { Avatar, roleNames } from "../components/ui/Workspace";
import NotificationBell from "../components/common/NotificationBell";
import AiAssistantLauncher from "../components/common/AiAssistantLauncher";
import AppFooter from "../components/common/AppFooter";
import BrandLogo from "../components/common/BrandLogo";
import "./Workspace.css";

export default function MainLayout() {
  const context=useOutletContext();
  const {account}=context;
  const location=useLocation();
  const navigate=useNavigate();
  const [busy,setBusy]=useState(false);
  const [error,setError]=useState("");
  const [menu,setMenu]=useState(false);
  const title=location.pathname==="/audit-logs" ? "Nhật ký hoạt động" : location.pathname.startsWith("/ai/sessions") ? "Cuộc trò chuyện AI" : location.pathname==="/maintenance-schedules/calendar" ? "Lịch bảo trì & sửa chữa" : location.pathname==="/maintenance-schedules" ? "Kế hoạch bảo trì" : location.pathname.startsWith("/maintenance-requests") ? "Yêu cầu sửa chữa" : location.pathname.startsWith("/catalogs") ? "Danh mục & vị trí" : location.pathname.startsWith("/accounts") ? "Quản lý tài khoản" : location.pathname==="/profile" ? "Hồ sơ cá nhân" : location.pathname==="/devices/lookup" ? "Tra cứu thiết bị" : location.pathname.startsWith("/devices/") ? "Chi tiết thiết bị" : location.pathname==="/devices" ? "Thiết bị" : "Tổng quan";
  async function logout() {
    setBusy(true); setError("");
    try { await authApi.logout(); clearSession(); navigate("/login",{replace:true}); }
    catch(failure) {
      if ([401,403].includes(failure.response?.status)) {clearSession(); navigate("/login",{replace:true});}
      else setError("Không thể đăng xuất. Vui lòng thử lại.");
    } finally {setBusy(false);}
  }
  return <div className="workspace">
    {menu && <button className="ws-nav-overlay" aria-label="Đóng menu" onClick={()=>setMenu(false)} />}
    <aside className={`ws-sidebar ${menu ? "open" : ""}`}>
      <Link to="/" className="ws-brand" aria-label="Đại học Duy Tân — Trang chủ"><BrandLogo light/></Link>
      <div className="ws-platform">QUẢN LÝ THIẾT BỊ & BẢO TRÌ</div>
      <span className="ws-nav-label">KHÔNG GIAN LÀM VIỆC</span>
      <nav onClick={()=>setMenu(false)} aria-label="Điều hướng chính">
        <NavLink to="/dashboard"><span aria-hidden="true">▦</span>Tổng quan</NavLink>
        {account.roleId!==3 && <NavLink to="/devices" end><span aria-hidden="true">▤</span>{account.roleId===1 ? "Thiết bị của tôi" : "Danh sách thiết bị"}</NavLink>}
        <NavLink to="/devices/lookup"><span aria-hidden="true">⌗</span>Tra cứu thiết bị</NavLink>
        <NavLink to="/maintenance-requests"><span aria-hidden="true">▧</span>Yêu cầu sửa chữa</NavLink>
        {account.roleId===2 && <NavLink to="/maintenance-schedules" end><span aria-hidden="true">▣</span>Kế hoạch bảo trì</NavLink>}
        {[1,3].includes(account.roleId) && <NavLink to="/maintenance-schedules/calendar"><span aria-hidden="true">▦</span>Lịch bảo trì & sửa chữa</NavLink>}
        {account.roleId===2 && <NavLink to="/catalogs"><span aria-hidden="true">▥</span>Danh mục & vị trí</NavLink>}
        {account.roleId===2 && <NavLink to="/accounts"><span aria-hidden="true">♙</span>Quản lý tài khoản</NavLink>}
        {account.roleId===2 && <NavLink to="/audit-logs"><span aria-hidden="true">☷</span>Nhật ký hoạt động</NavLink>}
        <NavLink to="/profile"><span aria-hidden="true">◉</span>Hồ sơ cá nhân</NavLink>
      </nav>
      <div className="ws-sidebar-bottom"><div className="ws-sidebar-user"><Avatar name={account.fullName || account.userName} src={account.avatarUrl}/><div><strong>{account.fullName || account.userName}</strong><span>{roleNames[account.roleId]}</span></div></div>
        {error && <p role="alert">{error}</p>}
        <button className="ws-logout" onClick={logout} disabled={busy}>{busy ? "Đang đăng xuất…" : "Đăng xuất"}</button>
      </div>
    </aside>
    <div className="ws-main">
      <header className="ws-topbar"><div><button className="ws-menu-button" aria-label="Mở menu" onClick={()=>setMenu(!menu)}>☰</button><span className="ws-breadcrumb">Không gian làm việc <span>/</span> <strong>{title}</strong></span></div>
        <div className="ws-topbar-actions"><NotificationBell key={account.userId}/><Link to="/profile" className="ws-topbar-user"><div><strong>{account.fullName || account.userName}</strong><span>{roleNames[account.roleId]}</span></div><Avatar name={account.fullName || account.userName} src={account.avatarUrl}/></Link></div>
      </header>
      <main className="ws-content"><Outlet context={context}/></main>
      <AppFooter/>
    </div>
    <AiAssistantLauncher key={account.userId} account={account}/>
  </div>;
}
