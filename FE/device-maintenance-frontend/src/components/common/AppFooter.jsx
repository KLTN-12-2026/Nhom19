import { useState } from "react";
import { createPortal } from "react-dom";
import { Link } from "react-router-dom";
import { Modal } from "../ui/Workspace";
import "./AppFooter.css";

function Brand({ compact = false }) {
  return <Link to="/" className={`app-footer-brand${compact ? " compact" : ""}`} aria-label="NexMaint AI — Trang chủ">
    <span className="app-footer-mark" aria-hidden="true"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><path d="M13 3 4 14h7l-1 7 10-12h-7l1-6Z"/></svg></span>
    <span>NexMaint <b>AI</b></span>
  </Link>;
}

export default function AppFooter({ variant = "workspace", workspacePath = "/login" }) {
  const [helpOpen,setHelpOpen]=useState(false);
  const year=new Date().getFullYear();
  const helpButton=<button type="button" className="app-footer-help-button" onClick={()=>setHelpOpen(true)}>
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" aria-hidden="true"><circle cx="12" cy="12" r="9"/><path d="M9.5 9a2.5 2.5 0 1 1 4 2c-1 .7-1.5 1.1-1.5 2.5M12 17h.01"/></svg>
    Hỗ trợ sử dụng
  </button>;
  if(variant==="auth")return <footer className="app-footer app-footer-auth">© {year} <Link to="/">NexMaint AI</Link></footer>;
  return <>
    {variant==="public" ? <footer className="app-footer app-footer-public">
      <div className="app-footer-public-inner">
        <div className="app-footer-grid">
          <div className="app-footer-intro"><Brand/><p>Quản lý thiết bị, theo dõi sửa chữa và bảo trì trong cùng một không gian.</p></div>
          <nav className="app-footer-column" aria-label="Khám phá NexMaint"><h3>Khám phá</h3><a href="#features">Chức năng hệ thống</a><a href="#workflow">Quy trình xử lý</a><a href="#roles">Vai trò sử dụng</a></nav>
          <div className="app-footer-column"><h3>Cần hỗ trợ?</h3><p>Liên hệ quản trị viên đã cấp tài khoản nếu bạn cần hỗ trợ truy cập hoặc sử dụng hệ thống.</p>{helpButton}<Link to="/forgot-password">Khôi phục mật khẩu ↗</Link></div>
        </div>
        <div className="app-footer-bottom"><span>© {year} NexMaint AI</span><div><a href="#home-main">Về đầu trang ↑</a><Link to={workspacePath}>{workspacePath==="/login" ? "Đăng nhập" : "Vào hệ thống"} ↗</Link></div></div>
      </div>
    </footer> : <footer className="app-footer app-footer-workspace">
      <div className="app-footer-copyright"><Brand compact/><span>© {year}</span></div>
      <nav aria-label="Liên kết cuối trang"><Link to="/">Trang chủ</Link>{helpButton}</nav>
    </footer>}
    {helpOpen && createPortal(<Modal title="Hỗ trợ sử dụng NexMaint AI" eyebrow="TRUNG TÂM HỖ TRỢ" onClose={()=>setHelpOpen(false)}>
      <div className="ws-dialog-body app-footer-help">
        <p className="app-footer-help-intro">Chọn nội dung phù hợp với vấn đề bạn đang gặp.</p>
        <div><span className="app-footer-help-number">01</span><section><h3>Tài khoản và mật khẩu</h3><p>Tài khoản do quản trị viên hệ thống cấp. Nếu quên mật khẩu, bạn có thể khôi phục bằng email đã đăng ký.</p><Link to="/forgot-password" onClick={()=>setHelpOpen(false)}>Khôi phục mật khẩu ↗</Link></section></div>
        <div><span className="app-footer-help-number">02</span><section><h3>Tra cứu và báo sự cố thiết bị</h3><p>Mở Tra cứu thiết bị, nhập mã hoặc quét QR. Người dùng có thể chọn Báo sự cố tại chi tiết thiết bị; kỹ thuật viên theo dõi việc được giao trong Yêu cầu sửa chữa.</p><Link to="/devices/lookup" onClick={()=>setHelpOpen(false)}>Tra cứu thiết bị ↗</Link></section></div>
        <div><span className="app-footer-help-number">03</span><section><h3>Cần hỗ trợ thêm</h3><p>Liên hệ quản trị viên đã cấp tài khoản. Khi báo lỗi, hãy cung cấp tên thiết bị, thao tác đang thực hiện và thông báo lỗi xuất hiện.</p></section></div>
      </div><div className="ws-dialog-actions"><button type="button" className="ws-button" onClick={()=>setHelpOpen(false)}>Đã hiểu</button></div>
    </Modal>,document.body)}
  </>;
}
