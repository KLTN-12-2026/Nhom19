import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getSession } from "../../utils/authSession";
import "./Home.css";

function Icon({name}) {
  const paths={bolt:"M13 3 4 14h7l-1 7 10-12h-7l1-6Z",equipment:"M3 4h18v13H3zM8 21h8m-4-4v4",tool:"m14 6 4 4 3-3a7 7 0 0 1-9 9l-6 6-4-4 6-6a7 7 0 0 1 9-9z",calendar:"M4 5h16v16H4zM8 3v4m8-4v4M4 10h16m-12 4h3m2 0h3m-8 3h3",qr:"M3 3h6v6H3zM15 3h6v6h-6zM3 15h6v6H3zM15 15h2v2h-2zm6 0v3h-3v3m3 0h-1",shield:"m12 3 8 3v5c0 5-8 10-8 10S4 16 4 11V6l8-3Zm-4 8 3 3 5-6",user:"M20 21a8 8 0 0 0-16 0M16 7a4 4 0 1 1-8 0 4 4 0 0 1 8 0Z",check:"m5 12 4 4L19 6",layers:"m12 3 10 5-10 5L2 8l10-5Zm-10 9 10 5 10-5M2 16l10 5 10-5"};
  return <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d={paths[name]}/></svg>;
}
function SystemIllustration() {
  return <div className="home-system" role="img" aria-label="Minh họa quy trình quản lý thiết bị và bảo trì">
    <div className="home-system-top"><span>KHÔNG GIAN VẬN HÀNH</span><span>NexMaint AI</span></div>
    <div className="home-system-grid" aria-hidden="true"/>
    <div className="home-system-core"><span className="home-core-symbol"><Icon name="equipment"/></span><span>Thiết bị của bạn</span><strong>Một hệ thống.<br/>Kết nối mọi công việc.</strong></div>
    <div className="home-orbit home-orbit-top"><span className="home-orbit-icon"><Icon name="qr"/></span><div><strong>Nhận diện tài sản</strong><span>Tra cứu bằng mã & QR</span></div></div>
    <div className="home-orbit home-orbit-right"><span className="home-orbit-icon green"><Icon name="calendar"/></span><div><strong>Bảo trì định kỳ</strong><span>Chủ động theo kế hoạch</span></div></div>
    <div className="home-orbit home-orbit-bottom"><span className="home-orbit-icon violet"><Icon name="tool"/></span><div><strong>Xử lý sự cố</strong><span>Theo dõi đến khi hoàn tất</span></div></div>
    <svg className="home-system-lines" viewBox="0 0 520 430" fill="none" aria-hidden="true"><path d="M140 84v65q0 20 30 20h70M390 180h-50q-25 0-25 30v30M155 340v-42q0-20 30-20h50" stroke="#41659c" strokeWidth="1.5" strokeDasharray="5 7"/><circle cx="240" cy="169" r="4" fill="#60a5fa"/><circle cx="315" cy="240" r="4" fill="#34d399"/><circle cx="235" cy="278" r="4" fill="#a78bfa"/></svg>
    <div className="home-system-bottom"><Icon name="layers"/><span>Thiết bị · Con người · Quy trình</span></div>
  </div>;
}

const features=[
  {icon:"equipment",tag:"TÀI SẢN",title:"Hiểu rõ từng thiết bị",description:"Tập trung mã tài sản, vị trí, tài liệu kỹ thuật và lịch sử bảo trì. Thông tin cần thiết luôn ở cùng một nơi.",color:"blue"},
  {icon:"tool",tag:"SỬA CHỮA",title:"Theo sát từng yêu cầu",description:"Gửi sự cố, phân công kỹ thuật viên, cập nhật tiến độ và trao đổi trong suốt quá trình xử lý.",color:"amber"},
  {icon:"calendar",tag:"KẾ HOẠCH",title:"Chủ động lịch bảo trì",description:"Lập kế hoạch định kỳ, theo dõi công việc đến hạn và sử dụng checklist để kiểm tra nhất quán.",color:"green"},
  {icon:"qr",tag:"TRA CỨU",title:"Tìm đúng, thao tác nhanh",description:"Nhập mã thiết bị hoặc quét QR bằng camera để mở thông tin tài sản, tài liệu và các nội dung liên quan.",color:"violet"},
];
const roles=[
  {icon:"shield",name:"Quản trị viên",subtitle:"Điều phối và quản lý",items:["Quản lý tài khoản và thiết bị","Phân công kỹ thuật viên phụ trách","Theo dõi tiến độ và kết quả bảo trì"],color:"blue"},
  {icon:"user",name:"Người dùng",subtitle:"Gửi yêu cầu và theo dõi",items:["Tra cứu thông tin thiết bị","Gửi và theo dõi yêu cầu sửa chữa","Xác nhận kết quả, đánh giá dịch vụ"],color:"violet"},
  {icon:"tool",name:"Kỹ thuật viên",subtitle:"Tiếp nhận và xử lý",items:["Theo dõi công việc được giao","Cập nhật tiến độ và checklist","Ghi nhận kết quả sửa chữa"],color:"green"},
];

export default function Home() {
  const [session]=useState(getSession),[menu,setMenu]=useState(false);
  const workspacePath=session?.accessToken ? "/dashboard" : "/login";
  useEffect(()=>{const title=document.title;document.title="NexMaint AI | Quản lý thiết bị & bảo trì";return()=>{document.title=title;};},[]);
  return <div className="home-page">
    <a href="#home-main" className="home-skip">Đến nội dung chính</a>
    <header className="home-header"><div className="home-container home-nav-row">
      <Link to="/" className="home-brand" aria-label="NexMaint AI — Trang chủ"><span><Icon name="bolt"/></span>NexMaint <b>AI</b></Link>
      <button className="home-menu-toggle" aria-expanded={menu} aria-controls="home-navigation" aria-label={menu ? "Đóng menu" : "Mở menu"} onClick={()=>setMenu(!menu)}>{menu ? "×" : "☰"}</button>
      <nav id="home-navigation" className={menu ? "open" : ""} aria-label="Điều hướng trang chủ" onClick={()=>setMenu(false)}><a href="#features">Chức năng</a><a href="#workflow">Quy trình</a><a href="#roles">Vai trò sử dụng</a><Link className="home-nav-login" to={workspacePath}>{session?.accessToken ? "Vào hệ thống" : "Đăng nhập"}</Link></nav>
    </div></header>
    <main id="home-main">
      <section className="home-hero"><div className="home-container home-hero-grid"><div className="home-hero-copy">
        <div className="home-eyebrow"><span/>QUẢN LÝ THIẾT BỊ & BẢO TRÌ</div>
        <h1>Thiết bị ổn định.<br/><span>Vận hành thông suốt.</span></h1>
        <p>Một không gian chung để quản lý tài sản, kết nối đội ngũ và theo dõi bảo trì. Từ ghi nhận sự cố đến hoàn tất sửa chữa, mọi công việc đều rõ ràng.</p>
        <div className="home-hero-actions"><Link className="home-button primary" to={workspacePath}>{session?.accessToken ? "Mở không gian làm việc" : "Đăng nhập hệ thống"}</Link><Link className="home-button secondary" to="/devices/lookup"><Icon name="qr"/>Tra cứu thiết bị</Link></div>
        <div className="home-hero-note"><Icon name="shield"/><span>Không gian làm việc riêng theo vai trò của bạn.</span></div>
      </div><SystemIllustration/></div></section>
      <div className="home-principles"><div className="home-container">{[["layers","Thông tin tập trung"],["user","Phân quyền rõ ràng"],["calendar","Bảo trì có kế hoạch"],["check","Theo dõi xuyên suốt"]].map(([icon,label])=><span key={label}><Icon name={icon}/>{label}</span>)}</div></div>

      <section className="home-section home-container" id="features"><div className="home-section-heading"><span className="home-section-kicker">CÔNG VIỆC RÕ RÀNG HƠN</span><h2>Mọi thông tin cần thiết,<br/>trong cùng một hệ thống.</h2><p>Tổ chức thiết bị, yêu cầu và lịch bảo trì theo đúng cách đội ngũ của bạn làm việc.</p></div><div className="home-features">{features.map(feature=><article key={feature.title}><span className={`home-feature-icon ${feature.color}`}><Icon name={feature.icon}/></span><span className="home-feature-tag">{feature.tag}</span><h3>{feature.title}</h3><p>{feature.description}</p></article>)}</div></section>

      <section className="home-workflow-section" id="workflow"><div className="home-container home-workflow-grid"><div className="home-section-heading"><span className="home-section-kicker">TỪ SỰ CỐ ĐẾN GIẢI PHÁP</span><h2>Một quy trình chung.<br/>Phối hợp liền mạch.</h2><p>Mỗi người nắm rõ công việc của mình, mỗi yêu cầu đều có tiến trình để theo dõi.</p><Link className="home-inline-link" to={workspacePath}>Khám phá không gian làm việc</Link></div><div className="home-workflow">{[["Ghi nhận sự cố","Người dùng mô tả vấn đề, chọn thiết bị và gửi hình ảnh liên quan.","equipment"],["Phối hợp xử lý","Kỹ thuật viên tiếp nhận, cập nhật tiến độ và trao đổi trực tiếp trên yêu cầu.","tool"],["Xác nhận hoàn tất","Kiểm tra kết quả sửa chữa, gửi đánh giá và lưu lại lịch sử của thiết bị.","check"]].map(([title,description,icon])=><article key={title}><span><Icon name={icon}/></span><div><h3>{title}</h3><p>{description}</p></div></article>)}</div></div></section>

      <section className="home-section home-container" id="roles"><div className="home-section-heading centered"><span className="home-section-kicker">ĐÚNG NGƯỜI, ĐÚNG CÔNG VIỆC</span><h2>Không gian riêng cho từng vai trò.</h2><p>Cùng phối hợp trên một nền tảng, với thông tin và thao tác phù hợp.</p></div><div className="home-roles">{roles.map(role=><article key={role.name}><span className={`home-feature-icon ${role.color}`}><Icon name={role.icon}/></span><h3>{role.name}</h3><p>{role.subtitle}</p><ul>{role.items.map(item=><li key={item}><Icon name="check"/>{item}</li>)}</ul></article>)}</div></section>

      <section className="home-container home-cta-wrap"><div className="home-cta"><div><span className="home-section-kicker">BẮT ĐẦU NGÀY LÀM VIỆC</span><h2>Sẵn sàng cho một ngày vận hành hiệu quả?</h2><p>Đăng nhập bằng tài khoản do quản trị viên cấp để bắt đầu.</p></div><Link to={workspacePath} className="home-button primary">{session?.accessToken ? "Vào hệ thống" : "Đăng nhập ngay"}</Link></div></section>
    </main>
    <footer className="home-footer"><div className="home-container"><Link to="/" className="home-brand"><span><Icon name="bolt"/></span>NexMaint <b>AI</b></Link><p>Quản lý tập trung. Vận hành hiệu quả.</p><div><span>© {new Date().getFullYear()} NexMaint AI</span><a href="#home-main">Về đầu trang</a></div></div></footer>
  </div>;
}
