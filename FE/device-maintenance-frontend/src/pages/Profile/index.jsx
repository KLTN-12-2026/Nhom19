import { useState } from "react";
import { useOutletContext } from "react-router-dom";
import authApi from "../../api/authApi";
import ImageUpload from "../../components/common/ImageUpload";
import ChangePasswordDialog from "./ChangePasswordDialog";
import { getSession, saveSession } from "../../utils/authSession";
import { Avatar, Badge, PageHeading, roleNames, errorMessage } from "../../components/ui/Workspace";

export default function Profile() {
  const {account,setAccount}=useOutletContext();
  const initial=()=>({fullName:account.fullName || "",email:account.email || "",phone:account.phone || ""});
  const [form,setForm]=useState(initial);
  const [busy,setBusy]=useState(false);
  const [error,setError]=useState("");
  const [success,setSuccess]=useState("");
  const [passwordDialog,setPasswordDialog]=useState(false);
  const changed=form.fullName!==(account.fullName || "") || form.email!==(account.email || "") || form.phone!==(account.phone || "");
  function change(event) {setForm({...form,[event.target.name]:event.target.value});setSuccess("");}
  async function submit(event) {
    event.preventDefault(); setError("");setSuccess("");
    if (!form.fullName.trim() || !form.email.trim()) {setError("Vui lòng nhập họ tên và email.");return;}
    if (form.phone && !/^0[0-9]{9}$/.test(form.phone)) {setError("Số điện thoại phải có đúng 10 chữ số và bắt đầu bằng 0.");return;}
    setBusy(true);
    try {
      const response=await authApi.updateMe({fullName:form.fullName.trim(),email:form.email.trim(),phone:form.phone || null});
      const updated=response.data.data;
      const session=getSession();
      if(session) saveSession({...session,user:updated},Boolean(window.localStorage.getItem("nexmaint.session")));
      setAccount(updated);setForm({fullName:updated.fullName || "",email:updated.email,phone:updated.phone || ""});
      setSuccess("Đã cập nhật hồ sơ cá nhân.");
    } catch(failure) {setError(errorMessage(failure));} finally {setBusy(false);}
  }
  return <>
    <PageHeading eyebrow="TÀI KHOẢN CỦA TÔI" title="Hồ sơ cá nhân"><button className="ws-button" disabled={busy} onClick={()=>setPasswordDialog(true)}>Đổi mật khẩu</button></PageHeading>
    <div className="ws-profile-grid">
      <aside className="ws-card ws-profile-card"><div className="ws-profile-cover"/>
        <ImageUpload label="Đổi ảnh đại diện" disabled={busy} upload={authApi.uploadAvatar} onUploaded={updated=>{
          const session=getSession();
          if(session)saveSession({...session,user:updated},Boolean(window.localStorage.getItem("nexmaint.session")));
          setAccount(updated);
        }}><Avatar name={account.fullName || account.userName} src={account.avatarUrl} large/></ImageUpload>
        <h2>{account.fullName || account.userName}</h2><p>@{account.userName}</p><span className="ws-role">{roleNames[account.roleId]}</span>
        <div className="ws-profile-status"><Badge active={account.active}/></div>
        <dl className="ws-summary"><div><dt>Vai trò</dt><dd>{roleNames[account.roleId]}</dd></div>{account.roleId===3 && <div><dt>Nhận công việc</dt><dd>{account.available ? "Sẵn sàng" : "Chưa sẵn sàng"}</dd></div>}</dl>
      </aside>
      <section className="ws-card"><header className="ws-card-heading"><h2>Thông tin cá nhân</h2></header>
        <form onSubmit={submit} className="ws-form">
          {error && <div role="alert" className="ws-alert error">{error}</div>}{success && <div role="status" className="ws-alert success">{success}</div>}
          <fieldset disabled={busy} className="ws-fields"><div className="ws-form-grid">
            <label>Họ và tên <span className="ws-required">*</span><input name="fullName" autoComplete="name" maxLength={150} required value={form.fullName} onChange={change}/></label>
            <label>Tên đăng nhập<input aria-label="Tên đăng nhập" value={account.userName} readOnly className="ws-readonly"/></label>
            <label>Email <span className="ws-required">*</span><input name="email" type="email" autoComplete="email" maxLength={254} required value={form.email} onChange={change}/></label>
            <label>Số điện thoại<input name="phone" type="tel" autoComplete="tel" maxLength={10} pattern="0[0-9]{9}" inputMode="numeric" title="Số điện thoại phải có đúng 10 chữ số và bắt đầu bằng 0" placeholder="Chưa cập nhật" value={form.phone} onChange={change}/></label>
          </div></fieldset>
          <div className="ws-form-actions" style={{justifyContent:"flex-end"}}><div><button type="button" className="ws-button" disabled={!changed || busy} onClick={()=>{setForm(initial());setError("");setSuccess("");}}>Hủy thay đổi</button><button className="ws-button primary" disabled={busy || !changed}>{busy ? "Đang lưu…" : "Lưu thay đổi"}</button></div></div>
        </form>
      </section>
    </div>
    {passwordDialog && <ChangePasswordDialog onClose={()=>setPasswordDialog(false)}/>}
  </>;
}
