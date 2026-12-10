import { useEffect, useRef } from "react";
import ProtectedImage from "../common/ProtectedImage";

export const roleNames = { 1: "Người dùng", 2: "Quản trị viên", 3: "Kỹ thuật viên" };
export function Avatar({ name, src, large=false }) {
  const initials=(name || "?").trim().split(/\s+/).slice(-2).map(part => part[0]).join("").toUpperCase();
  return <span className={`ws-avatar ${large ? "large" : ""}`}><ProtectedImage src={src} alt={`Ảnh đại diện ${name || "tài khoản"}`} fallback={initials}/></span>;
}
export function Badge({ active, children }) {
  return <span className={`ws-badge ${active ? "positive" : "neutral"}`}>{children || (active ? "Đang hoạt động" : "Đã khóa")}</span>;
}
export function PageHeading({ eyebrow, title, description, children }) {
  return <div className="ws-page-heading"><div><span className="ws-eyebrow">{eyebrow}</span><h1>{title}</h1><p>{description}</p></div>{children}</div>;
}
export function errorMessage(error) {
  const status=error.response?.status;
  const message=error.response?.data?.message;
  if ([400,409].includes(status) && (message?.startsWith("Căn hộ") || message?.startsWith("Vui lòng chọn căn hộ"))) return message;
  if (status===409) return "Thông tin bị trùng hoặc thao tác không được phép với tài khoản này. Vui lòng kiểm tra lại.";
  if (status===400) return "Thông tin chưa hợp lệ. Vui lòng kiểm tra các trường trong biểu mẫu.";
  if (status===403) return "Bạn không có quyền thực hiện thao tác này.";
  if (status===401) return "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.";
  if (status===404) return "Không tìm thấy tài khoản. Có thể tài khoản đã bị xóa.";
  return "Không thể kết nối hệ thống. Vui lòng thử lại.";
}
export function Modal({ title, onClose, children, busy=false, eyebrow="QUẢN LÝ TÀI KHOẢN" }) {
  const ref=useRef(null);
  const closeRef=useRef(onClose);
  closeRef.current=onClose;
  useEffect(() => {
    const previous=document.activeElement;
    const bodyOverflow=document.body.style.overflow;
    document.body.style.overflow="hidden";
    ref.current?.focus();
    return () => { document.body.style.overflow=bodyOverflow; previous?.focus(); };
  }, []);
  function onKeyDown(event) {
    if (event.key==="Escape" && !busy) closeRef.current();
    if (event.key!=="Tab") return;
    const items=ref.current.querySelectorAll('button:not(:disabled), input:not(:disabled), select:not(:disabled), [tabindex="0"]');
    const first=items[0], last=items[items.length-1];
    if (event.shiftKey && (document.activeElement===first || document.activeElement===ref.current)) { event.preventDefault(); last?.focus(); }
    else if (!event.shiftKey && document.activeElement===last) { event.preventDefault(); first?.focus(); }
  }
  return <div className="ws-modal-backdrop" onMouseDown={event => { if (event.target===event.currentTarget && !busy) onClose(); }}>
    <section className="ws-modal" role="dialog" aria-modal="true" aria-labelledby="ws-dialog-title" tabIndex={-1} ref={ref} onKeyDown={onKeyDown}>
      <header><div><span className="ws-eyebrow">{eyebrow}</span><h2 id="ws-dialog-title">{title}</h2></div><button type="button" className="ws-icon-button" aria-label="Đóng" onClick={onClose} disabled={busy}>×</button></header>
      {children}
    </section>
  </div>;
}
