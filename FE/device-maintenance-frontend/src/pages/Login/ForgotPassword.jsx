import { useEffect, useState } from "react";
import BrandLogo from "../../components/common/BrandLogo";
import { Link, useNavigate } from "react-router-dom";
import authApi from "../../api/authApi";
import { clearSession } from "../../utils/authSession";
import { Modal } from "../../components/ui/Workspace";
import "../../layouts/Workspace.css";
import "../Profile/Profile.css";
import "./Login.css";
import "./ForgotPassword.css";

export default function ForgotPassword() {
  const navigate = useNavigate();
  const [step, setStep] = useState(0);
  const [identifier, setIdentifier] = useState("");
  const [otp, setOtp] = useState("");
  const [challengeId, setChallengeId] = useState("");
  const [resetToken, setResetToken] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [busy, setBusy] = useState(false);
  const [popup, setPopup] = useState(null);
  useEffect(() => {
    const previous = document.title;
    document.title = "Quên mật khẩu | NexMaint AI";
    return () => { document.title = previous; };
  }, []);
  useEffect(() => {
    if (!popup?.success) return;
    const timer = setTimeout(() => navigate("/login", { replace:true }), 3000);
    return () => clearTimeout(timer);
  }, [popup, navigate]);
  function fail(message) { setPopup({ success:false, message }); }
  function closePopup() { if (popup.success) navigate("/login", { replace:true }); else setPopup(null); }
  async function submit(event) {
    event.preventDefault();
    if (busy || popup?.success) return;
    if (step === 0 && !identifier.trim()) return fail("Vui lòng nhập tên đăng nhập hoặc email.");
    const code = otp.replace(/\s/g, "");
    if (step === 1 && !/^\d{6}$/.test(code)) return fail("Vui lòng nhập mã OTP gồm 6 chữ số.");
    if (step === 2) {
      if (newPassword !== confirmPassword) return fail("Mật khẩu mới và xác nhận mật khẩu không trùng nhau. Vui lòng nhập lại.");
      if (!newPassword.trim() || newPassword.length < 8 || new Blob([newPassword]).size > 72) return fail("Mật khẩu mới cần ít nhất 8 ký tự và tối đa 72 byte.");
    }
    setBusy(true);
    try {
      if (step === 0) {
        const response = await authApi.requestPasswordReset(identifier.trim());
        setChallengeId(response.data.data.challengeId); setStep(1);
      } else if (step === 1) {
        const response = await authApi.verifyResetOtp({ challengeId, otp:code });
        setResetToken(response.data.data.resetToken); setOtp(""); setStep(2);
      } else {
        await authApi.resetPassword({ challengeId, resetToken, newPassword, confirmPassword });
        clearSession(); setNewPassword(""); setConfirmPassword(""); setResetToken(""); setChallengeId("");
        setPopup({ success:true, message:"Mật khẩu đã được đặt lại. Bạn có thể đăng nhập bằng mật khẩu mới." });
      }
    } catch (failure) {
      const status = failure.response?.status;
      if (step === 0 && status === 404) return fail("Tên đăng nhập hoặc email không tồn tại trong hệ thống. Vui lòng kiểm tra lại.");
      if (step === 0 && status === 403) return fail("Tài khoản đã bị khóa hoặc ngừng hoạt động. Vui lòng liên hệ quản trị viên.");
      fail(({429:"Bạn đã thử quá nhiều lần. Vui lòng bắt đầu lại hoặc thử lại sau.", 409:"Mật khẩu mới phải khác mật khẩu cũ.", 503:"Hệ thống chưa thể gửi email OTP. Vui lòng thử lại sau hoặc liên hệ quản trị viên."})[status] ||
        (status === 400 ? (step === 1 ? "Mã OTP không đúng, thông tin tài khoản không hợp lệ hoặc phiên xác nhận đã hết hạn." : "Thông tin chưa hợp lệ hoặc phiên xác nhận đã hết hạn. Vui lòng kiểm tra lại hoặc bắt đầu lại.") : "Không thể kết nối hệ thống. Vui lòng thử lại."));
    } finally { setBusy(false); }
  }
  function restart() {
    setStep(0); setOtp(""); setChallengeId(""); setResetToken(""); setNewPassword(""); setConfirmPassword("");
  }
  return <div className="login-page recovery-page">
    <header className="login-header"><Link className="login-brand" to="/" aria-label="Đại học Duy Tân — Trang chủ"><BrandLogo light/></Link></header>
    <main className="recovery-main"><section className="recovery-card">
      <span className="login-form-kicker">KHÔI PHỤC TÀI KHOẢN</span>
      <h1>Quên mật khẩu</h1><p className="recovery-description">Lấy lại quyền truy cập tài khoản của bạn qua ba bước.</p>
      <ol className="recovery-steps" aria-label="Tiến trình khôi phục">{["Tài khoản","Xác nhận OTP","Mật khẩu mới"].map((label,index)=><li key={label} aria-current={step === index ? "step" : undefined} className={step >= index ? "active" : ""}>{label}</li>)}</ol>
      <h2>{["Xác định tài khoản","Nhập mã xác nhận","Tạo mật khẩu mới"][step]}</h2>
      <form className="login-form" noValidate onSubmit={submit} aria-busy={busy}>
        <fieldset disabled={busy || popup?.success} className="recovery-fields">
          {step === 0 && <label>Tên đăng nhập hoặc email<input autoComplete="username" maxLength={254} value={identifier} onChange={event=>setIdentifier(event.target.value)} placeholder="Nhập username hoặc email"/></label>}
          {step === 1 && <><p>Mã OTP gồm 6 chữ số đã được gửi đến email đã đăng ký của bạn. Vui lòng kiểm tra hộp thư và thư rác. Mã có hiệu lực trong 5 phút.</p><label>Mã OTP<input className="recovery-otp" autoComplete="one-time-code" inputMode="numeric" maxLength={11} value={otp} onChange={event=>setOtp(event.target.value.replace(/[^\d\s]/g,""))} placeholder="000000"/></label></>}
          {step === 2 && <><label>Mật khẩu mới<input type="password" autoComplete="new-password" maxLength={72} value={newPassword} onChange={event=>setNewPassword(event.target.value)}/></label><p>Ít nhất 8 ký tự, tối đa 72 byte.</p><label>Xác nhận mật khẩu mới<input type="password" autoComplete="new-password" maxLength={72} value={confirmPassword} onChange={event=>setConfirmPassword(event.target.value)}/></label></>}
          <button className="login-submit" type="submit">{busy ? "Đang xử lý…" : ["Tiếp tục","Xác nhận OTP","Đặt lại mật khẩu"][step]}</button>
        </fieldset>
      </form>
      <div className="recovery-links"><Link to="/login">Quay về đăng nhập</Link>{step > 0 && <button type="button" className="login-text-button" disabled={busy || popup?.success} onClick={restart}>Bắt đầu lại</button>}</div>
    </section></main>
    {popup && <Modal title={popup.success ? "Đặt lại mật khẩu thành công" : "Đặt lại mật khẩu thất bại"} eyebrow="KHÔI PHỤC TÀI KHOẢN" onClose={closePopup}>
      <div className={`password-success ${popup.success ? "" : "recovery-failure"}`} role={popup.success ? "status" : "alert"}><span className="password-success-icon" aria-hidden="true">{popup.success ? "✓" : "!"}</span><h3>{popup.success ? "Bạn đã có mật khẩu mới" : "Chưa thể hoàn tất"}</h3><p>{popup.message}</p><button className="ws-button primary" onClick={closePopup}>{popup.success ? "Đăng nhập ngay" : "Thử lại"}</button>{popup.success && <small>Tự động quay về đăng nhập sau 3 giây.</small>}</div>
    </Modal>}
  </div>;
}
