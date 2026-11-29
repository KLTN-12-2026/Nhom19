import { useEffect, useRef, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import authApi from "../../api/authApi";
import { saveSession } from "../../utils/authSession";
import "./Login.css";

function Icon({ name }) {
  const paths = {
    bolt: "M13 3 4 14h7l-1 7 10-12h-7l1-6Z",
    user: "M20 21a8 8 0 0 0-16 0M16 7a4 4 0 1 1-8 0 4 4 0 0 1 8 0Z",
    lock: "M7 10V7a5 5 0 0 1 10 0v3M5 10h14v11H5zM12 14v3",
    eye: "M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12Zm13 0a3 3 0 1 1-6 0 3 3 0 0 1 6 0Z",
    hidden: "m3 3 18 18M10.6 5.1 12 5c6 0 10 7 10 7a20 20 0 0 1-3.3 4M6.2 6.2C3.5 8.3 2 12 2 12s4 7 10 7c2 0 3.8-.7 5.3-1.7M10 10a3 3 0 0 0 4 4",
    shield: "m12 3 8 3v5c0 5-8 10-8 10S4 16 4 11V6l8-3Zm-4 8 3 3 5-6",
    check: "m5 12 4 4L19 6",
  };
  return <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d={paths[name]} /></svg>;
}

function EquipmentIllustration() {
  return (
    <svg className="login-illustration" viewBox="0 0 360 220" fill="none" aria-hidden="true">
      <path d="M30 188h300M68 167V66a9 9 0 0 1 9-9h171a9 9 0 0 1 9 9v101" stroke="#36507a" strokeWidth="2" />
      <rect x="85" y="73" width="155" height="94" rx="7" fill="#15294b" stroke="#4970aa" />
      <rect x="98" y="87" width="129" height="63" rx="3" fill="#0c1b34" />
      <path d="m107 126 22-14 20 9 22-26 20 12 27-10" stroke="#60a5fa" strokeWidth="3" strokeLinecap="round" strokeLinejoin="round" />
      <path d="M152 168v19m21-19v19m-40 1h59" stroke="#4970aa" strokeWidth="3" strokeLinecap="round" />
      <rect x="260" y="107" width="43" height="81" rx="6" fill="#15294b" stroke="#4970aa" />
      <path d="M271 121h21m-21 9h21m-21 9h21" stroke="#4970aa" strokeWidth="2" strokeLinecap="round" />
      <circle cx="281" cy="173" r="3" fill="#60a5fa" />
      <rect x="207" y="33" width="52" height="52" rx="15" fill="#2563eb" />
      <path d="m221 59 8 8 16-18" stroke="white" strokeWidth="3" strokeLinecap="round" strokeLinejoin="round" />
      <circle cx="52" cy="99" r="4" fill="#36507a" /><circle cx="299" cy="60" r="3" fill="#36507a" />
      <path d="M44 146h12m-6-6v12m239-62h10m-5-5v10" stroke="#36507a" strokeWidth="2" strokeLinecap="round" />
    </svg>
  );
}

export default function Login() {
  const navigate = useNavigate();
  const errorRef = useRef(null);
  const [identifier, setIdentifier] = useState("");
  const [password, setPassword] = useState("");
  const [visible, setVisible] = useState(false);
  const [remember, setRemember] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    const previousTitle = document.title;
    document.title = "Đăng nhập | NexMaint AI";
    return () => { document.title = previousTitle; };
  }, []);
  useEffect(() => { if (error) errorRef.current?.focus(); }, [error]);

  async function handleSubmit(event) {
    event.preventDefault();
    if (loading) return;
    setError("");
    if (!identifier.trim() || !password) {
      setError("Vui lòng nhập tên đăng nhập/email và mật khẩu.");
      return;
    }
    setLoading(true);
    try {
      const response = await authApi.login({ identifier: identifier.trim(), password });
      const data = response.data?.data;
      if (!data?.accessToken) throw new Error("INVALID_LOGIN_RESPONSE");
      const { accessToken, ...user } = data;
      saveSession({ accessToken, user }, remember);
      navigate("/dashboard", { replace: true });
    } catch (failure) {
      const status = failure.response?.status;
      if (status === 401 || status === 400) setError("Tên đăng nhập/email hoặc mật khẩu không chính xác.");
      else if (status === 403) setError("Tài khoản không thể truy cập. Vui lòng liên hệ quản trị viên.");
      else if (status === 429) setError("Bạn đã thử quá nhiều lần. Vui lòng thử lại sau.");
      else if (failure.code === "ERR_NETWORK" || failure.code === "ECONNABORTED") setError("Không thể kết nối đến hệ thống. Vui lòng thử lại sau.");
      else setError("Chưa thể đăng nhập lúc này. Vui lòng thử lại.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="login-page">
      <header className="login-header">
        <a className="login-brand" href="/" aria-label="NexMaint AI — Trang chủ">
          <span className="login-brand-icon"><Icon name="bolt" /></span>
          <span>NexMaint <span className="login-brand-ai">AI</span></span>
        </a>
        <span className="login-header-caption">HỆ THỐNG QUẢN LÝ BẢO TRÌ THIẾT BỊ</span>
      </header>
      <main className="login-main">
        <div className="login-card">
          <section className="login-intro" aria-labelledby="login-intro-title">
            <span className="login-eyebrow">SMART EQUIPMENT MAINTENANCE</span>
            <div className="login-intro-content">
              <EquipmentIllustration />
              <h2 id="login-intro-title">Thiết bị ổn định.<br /><span>Vận hành thông suốt.</span></h2>
              <p>Quản lý thiết bị, theo dõi sửa chữa và chủ động bảo trì trong một hệ thống.</p>
              <div className="login-intro-features">
                <span><Icon name="check" /> Quản lý tập trung</span>
                <span><Icon name="check" /> Bảo trì hiệu quả</span>
              </div>
            </div>
            <span className="login-intro-footer">Kết nối công việc. Nâng cao hiệu suất.</span>
          </section>
          <section className="login-form-panel" aria-labelledby="login-title">
            <div className="login-form-heading">
              <span className="login-form-kicker">CHÀO MỪNG TRỞ LẠI</span>
              <h1 id="login-title">Đăng nhập tài khoản</h1>
              <p>Nhập thông tin để truy cập hệ thống của bạn.</p>
            </div>
            <form onSubmit={handleSubmit} className="login-form" aria-busy={loading}>
              {error && <div className="login-error" role="alert" tabIndex={-1} ref={errorRef}>{error}</div>}
              <div className="login-field">
                <label htmlFor="login-identifier">Tên đăng nhập hoặc email</label>
                <div className="login-input-wrap">
                  <Icon name="user" />
                  <input id="login-identifier" name="identifier" type="text" autoComplete="username"
                    placeholder="Nhập tên đăng nhập hoặc email" required maxLength={254}
                    value={identifier} onChange={(event) => setIdentifier(event.target.value)} disabled={loading} />
                </div>
              </div>
              <div className="login-field">
                <label htmlFor="login-password">Mật khẩu</label>
                <div className="login-input-wrap">
                  <Icon name="lock" />
                  <input id="login-password" name="password" type={visible ? "text" : "password"}
                    autoComplete="current-password" placeholder="Nhập mật khẩu" required
                    value={password} onChange={(event) => setPassword(event.target.value)} disabled={loading} />
                  <button className="login-password-toggle" type="button" aria-label={visible ? "Ẩn mật khẩu" : "Hiện mật khẩu"}
                    aria-pressed={visible} onClick={() => setVisible(!visible)} disabled={loading}>
                    <Icon name={visible ? "hidden" : "eye"} />
                  </button>
                </div>
              </div>
              <div className="login-options">
                <label className="login-remember"><input type="checkbox" checked={remember}
                  onChange={(event) => setRemember(event.target.checked)} disabled={loading} />Ghi nhớ đăng nhập</label>
                <Link className="login-text-button" to="/forgot-password">Quên mật khẩu?</Link>
              </div>
              <button className="login-submit" type="submit" disabled={loading}>
                {loading && <span className="login-spinner" aria-hidden="true" />}
                {loading ? "Đang đăng nhập…" : "Đăng nhập"}
              </button>
            </form>
            <div className="login-form-footer"><Icon name="shield" /><span>Tài khoản do quản trị viên hệ thống cấp.</span></div>
          </section>
        </div>
      </main>
      <footer className="login-page-footer">© {new Date().getFullYear()} NexMaint AI<span>Hệ thống quản lý thiết bị & bảo trì thông minh</span></footer>
    </div>
  );
}
