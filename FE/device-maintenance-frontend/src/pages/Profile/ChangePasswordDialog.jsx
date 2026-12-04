import { useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import authApi from "../../api/authApi";
import { clearSession } from "../../utils/authSession";
import { Modal } from "../../components/ui/Workspace";
import "./Profile.css";

export default function ChangePasswordDialog({ onClose }) {
  const navigate = useNavigate();
  const [currentPassword, setCurrentPassword] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [verification, setVerification] = useState("idle");
  const [currentError, setCurrentError] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [done, setDone] = useState(false);
  const validationId = useRef(0);
  useEffect(() => () => { validationId.current++; }, []);
  useEffect(() => {
    if (!done) return;
    const timer = setTimeout(() => navigate("/login", { replace: true }), 3000);
    return () => clearTimeout(timer);
  }, [done, navigate]);

  function finish() { navigate("/login", { replace: true }); }
  function changeCurrent(value) {
    validationId.current++;
    setCurrentPassword(value);
    setVerification("idle");
    setCurrentError(""); setError("");
    setNewPassword(""); setConfirmPassword("");
  }
  async function verify() {
    if (verification === "valid" || verification === "checking") return;
    const requestId = ++validationId.current;
    if (!currentPassword.trim() || new Blob([currentPassword]).size > 72) {
      setCurrentError("Nhập mật khẩu hiện tại hợp lệ (tối đa 72 byte).");
      setVerification("invalid"); return;
    }
    setVerification("checking"); setCurrentError("");
    try {
      const response = await authApi.verifyPassword(currentPassword);
      if (requestId !== validationId.current) return;
      const valid = response.data.data.valid;
      setVerification(valid ? "valid" : "invalid");
      if (!valid) setCurrentError("Mật khẩu hiện tại không đúng.");
    } catch (failure) {
      if (requestId !== validationId.current) return;
      setVerification("error");
      setCurrentError(failure.response?.status === 401 ? "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại." : "Không thể kiểm tra mật khẩu. Rời ô nhập để thử lại.");
    }
  }

  const newError = newPassword && (newPassword.length < 8 || !newPassword.trim() || new Blob([newPassword]).size > 72)
    ? "Mật khẩu mới cần ít nhất 8 ký tự và tối đa 72 byte." : newPassword && newPassword === currentPassword ? "Mật khẩu mới phải khác mật khẩu hiện tại." : "";
  const confirmError = confirmPassword && confirmPassword !== newPassword ? "Mật khẩu xác nhận chưa khớp." : "";
  const canSubmit = verification === "valid" && newPassword && confirmPassword && !newError && !confirmError;

  async function submit(event) {
    event.preventDefault();
    if (!canSubmit || busy) return;
    setBusy(true); setError("");
    try {
      await authApi.changePassword({ currentPassword, newPassword, confirmPassword });
      clearSession();
      setCurrentPassword(""); setNewPassword(""); setConfirmPassword("");
      setDone(true);
    } catch (failure) {
      if (failure.response?.status === 403) {
        setVerification("invalid"); setCurrentError("Mật khẩu hiện tại không đúng. Vui lòng kiểm tra lại.");
      } else setError(({400: "Mật khẩu mới hoặc xác nhận chưa hợp lệ.", 409: "Mật khẩu mới phải khác mật khẩu hiện tại.", 401: "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại."})[failure.response?.status] || "Không thể đổi mật khẩu. Vui lòng thử lại.");
    } finally { setBusy(false); }
  }

  return <Modal title={done ? "Đổi mật khẩu thành công" : "Đổi mật khẩu"} eyebrow="BẢO MẬT TÀI KHOẢN" onClose={done ? finish : onClose} busy={busy}>
    {done ? <div className="password-success" role="status"><span className="password-success-icon" aria-hidden="true">✓</span><h3>Mật khẩu đã được cập nhật</h3><p>Vui lòng đăng nhập lại bằng mật khẩu mới để tiếp tục sử dụng tài khoản.</p><button className="ws-button primary" onClick={finish}>Đăng nhập lại</button><small>Tự động chuyển đến trang đăng nhập sau 3 giây.</small></div> :
      <form onSubmit={submit}>
        <div className="ws-dialog-body password-form">
          <p className="password-intro">Xác minh mật khẩu hiện tại, sau đó tạo mật khẩu mới cho tài khoản của bạn.</p>
          <label>Mật khẩu hiện tại<input type="password" autoComplete="current-password" maxLength={72} required disabled={busy} value={currentPassword} onChange={event => changeCurrent(event.target.value)} onBlur={verify} aria-invalid={Boolean(currentError)} aria-describedby="current-password-message"/></label>
          <div id="current-password-message" aria-live="polite">{currentError ? <p className="password-error" role="alert">{currentError}</p> : verification === "checking" ? <p>Đang kiểm tra mật khẩu…</p> : verification === "valid" ? <p className="password-valid">✓ Mật khẩu hiện tại chính xác.</p> : null}</div>
          <fieldset className="ws-fields" disabled={busy || verification !== "valid"}>
            <label>Mật khẩu mới<input type="password" autoComplete="new-password" minLength={8} maxLength={72} required value={newPassword} onChange={event => { setNewPassword(event.target.value); setError(""); }} aria-invalid={Boolean(newError)} aria-describedby="new-password-message"/></label>
            <p id="new-password-message" className={newError ? "password-error" : "password-hint"}>{newError || "Ít nhất 8 ký tự, tối đa 72 byte và khác mật khẩu hiện tại."}</p>
            <label>Xác nhận mật khẩu mới<input type="password" autoComplete="new-password" maxLength={72} required value={confirmPassword} onChange={event => setConfirmPassword(event.target.value)} aria-invalid={Boolean(confirmError)} aria-describedby="confirm-password-message"/></label>
            <p id="confirm-password-message" className="password-error" aria-live="polite">{confirmError}</p>
          </fieldset>
          {error && <p className="ws-alert error" role="alert">{error}</p>}
        </div>
        <div className="ws-dialog-actions"><button type="button" className="ws-button" disabled={busy} onClick={onClose}>Hủy</button><button className="ws-button primary" disabled={busy || !canSubmit}>{busy ? "Đang đổi mật khẩu…" : "Lưu mật khẩu mới"}</button></div>
      </form>}
  </Modal>;
}
