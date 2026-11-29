import { useCallback, useEffect, useRef, useState } from "react";
import { Link, useOutletContext } from "react-router-dom";
import api from "../../api/dashboardApi";
import technicianApi from "../../api/technicianApi";
import { getSession, saveSession } from "../../utils/authSession";
import { Avatar, PageHeading } from "../../components/ui/Workspace";
import { ErrorBox, Loading } from "../Devices/shared";
import { statuses, closed } from "../Maintenance/shared";
import { vnDay } from "../Schedules/shared";
import "./Dashboard.css";

function Icon({name}) {
  const paths={equipment:"M3 4h18v13H3zM8 21h8m-4-4v4",tasks:"M8 5H5v16h14V5h-3M8 3h8v4H8zM8 12h8m-8 4h5",calendar:"M4 5h16v16H4zM8 3v4m8-4v4M4 10h16m-12 4h2m4 0h2m-8 3h2",cost:"M3 6h18v14H3zM3 10h18m-5 5h2M6 3h12",tool:"m14 6 4 4 3-3a7 7 0 0 1-9 9l-6 6-4-4 6-6a7 7 0 0 1 9-9z",check:"m5 12 4 4L19 6",shield:"m12 3 8 3v5c0 5-8 10-8 10S4 16 4 11V6l8-3Zm-4 8 3 3 5-6",star:"m12 3 3 6 6 1-4.5 4.5 1 6.5-5.5-3-5.5 3 1-6.5L3 10l6-1z",plus:"M12 5v14M5 12h14",clock:"M12 8v5l3 2M22 12a10 10 0 1 1-20 0 10 10 0 0 1 20 0Z"};
  return <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d={paths[name] || paths.tasks}/></svg>;
}

const integer=value=>Number(value || 0).toLocaleString("vi-VN");
const timestamp=value=>new Date(value).toLocaleString("vi-VN",{timeZone:"Asia/Ho_Chi_Minh",day:"2-digit",month:"2-digit",year:"numeric",hour:"2-digit",minute:"2-digit"});
const total=counts=>Object.values(counts || {}).reduce((sum,value)=>sum+Number(value),0);
function Status({value}) {
  const color=({IN_PROGRESS:"blue",ACCEPTED:"blue",ON_HOLD:"amber",PENDING:"amber",RESOLVED:"violet",COMPLETED:"green",SELF_RESOLVED:"green"})[value] || "neutral";
  return <span className={"db-status "+color}>{statuses[value] || value}</span>;
}
function Metrics({data,role}) {
  const count=key=>data.requestStatusCounts[key] || 0;
  const open=Object.entries(data.requestStatusCounts).filter(([key])=>!closed.includes(key)).reduce((sum,[,value])=>sum+value,0);
  const cards=role===2 ? [
    {label:"Tổng thiết bị",value:integer(data.equipmentCount),note:"Thiết bị chưa bị xóa",icon:"equipment",color:"blue"},
    {label:"Yêu cầu đang mở",value:integer(open),note:"Bao gồm yêu cầu chờ xác nhận",icon:"tasks",color:"amber"},
    {label:"Chờ phân công",value:integer(count("PENDING")),note:"Yêu cầu trong hàng đợi tiếp nhận",icon:"calendar",color:"violet"},
  ] : role===1 ? [
    {label:"Thiết bị của tôi",value:integer(data.equipmentCount),note:"Thiết bị hiện đang sở hữu",icon:"equipment",color:"blue"},
    {label:"Yêu cầu đang mở",value:integer(open),note:"Bảo trì và sửa chữa của bạn",icon:"tool",color:"amber"},
    {label:"Chờ xác nhận",value:integer(count("RESOLVED")),note:"Kiểm tra kết quả sửa chữa",icon:"check",color:"violet"},
    {label:"Đã xử lý",value:integer(count("COMPLETED")+count("SELF_RESOLVED")),note:"Hoàn tất hoặc đã tự xử lý",icon:"shield",color:"green"},
  ] : [
    {label:"Công việc hôm nay",value:integer(data.dailyCapacity?.used)+"/"+(data.dailyCapacity?.limit || 4),note:"Chưa hoàn tất, gồm lịch bảo trì dự kiến",icon:"calendar",color:"blue"},
    {label:"Đang thực hiện",value:integer(count("ACCEPTED")+count("IN_PROGRESS")+count("ON_HOLD")),note:"Công việc đang do bạn phụ trách",icon:"tool",color:"amber"},
    {label:"Hoàn tất tuần này",value:integer(data.completedThisWeek),note:"Theo thời điểm hoàn tất thực tế",icon:"check",color:"green"},
    {label:"Đánh giá trung bình",value:data.averageRating==null ? "—" : Number(data.averageRating).toLocaleString("vi-VN",{maximumFractionDigits:1}),unit:data.averageRating==null ? "" : "/ 5",note:data.ratingCount ? integer(data.ratingCount)+" đánh giá" : "Chưa có đánh giá",icon:"star",color:"violet"},
  ];
  return <div className="db-metrics" style={{"--metric-columns":cards.length}}>{cards.map(item=><section className="ws-card db-metric" key={item.label}><div className="db-metric-top"><span>{item.label}</span><span className={"db-icon "+item.color}><Icon name={item.icon}/></span></div><div className="db-metric-value">{item.value}{item.unit && <small> {item.unit}</small>}</div><p>{item.note}</p></section>)}</div>;
}
function CardHeader({title,description,children}) {
  return <header className="db-card-header"><div><h2>{title}</h2>{description && <p>{description}</p>}</div>{children}</header>;
}
function RequestTable({rows,isUser=false}) {
  if(!rows.length)return <div className="ws-empty"><p>Chưa có yêu cầu phù hợp.</p></div>;
  return <div className="ws-table-scroll"><table className="ws-table db-request-table"><thead><tr><th>Yêu cầu / Thiết bị</th>{!isUser && <th>Phụ trách</th>}<th>Trạng thái</th><th>Ngày tạo</th><th><span className="db-sr-only">Chi tiết</span></th></tr></thead><tbody>{rows.map(row=><tr key={row.id}>
    <td><span className="db-request-id">#{row.id} · {row.requestType==="PREVENTIVE" ? "Bảo trì" : "Sửa chữa"}</span><Link className="ws-name-button db-request-title" to={"/maintenance-requests/"+row.id}>{row.title}</Link><span className="db-device-text">{row.equipmentCode} · {row.equipmentName}</span></td>
    {!isUser && <td><div className="db-person">{row.technicianId && <Avatar name={row.technicianFullName}/>}<span>{row.technicianFullName || "Chưa phân công"}</span></div></td>}
    <td><Status value={row.status}/></td><td className="db-date">{timestamp(row.createdAt)}</td><td><Link className="db-text-button" aria-label={"Xem yêu cầu #"+row.id} to={"/maintenance-requests/"+row.id}>Chi tiết</Link></td>
  </tr>)}</tbody></table></div>;
}
function TrendChart({points,period,onPeriod}) {
  const max=Math.max(4,Math.ceil(Math.max(0,...points.flatMap(point=>[point.created,point.completed]))/4)*4);
  const created=points.reduce((sum,point)=>sum+point.created,0),completed=points.reduce((sum,point)=>sum+point.completed,0);
  return <section className="ws-card"><CardHeader title="Xu hướng yêu cầu" description="Thống kê theo ngày tạo và ngày hoàn tất, giờ Việt Nam"><select aria-label="Khoảng thời gian biểu đồ" className="db-period" value={period} onChange={event=>onPeriod(event.target.value)}><option value="week">Tuần này</option><option value="month">Tháng này</option></select></CardHeader>
    <div className="db-chart-legend"><span><i className="blue"/>Yêu cầu mới</span><span><i className="light-blue"/>Hoàn tất / tự xử lý</span></div>
    <div className="db-bar-chart" role="img" aria-label={"Biểu đồ "+(period==="week" ? "tuần" : "tháng")+": "+created+" yêu cầu mới, "+completed+" hoàn tất"}>
      <div className="db-chart-axis">{[max,max*.75,max*.5,max*.25,0].map(value=><span key={value}>{value}</span>)}</div>
      <div className="db-chart-plot"><div className="db-grid-lines">{[0,1,2,3,4].map(i=><span key={i}/>)}</div>
        {points.map(point=><div className="db-bar-group" key={point.from}><div className="db-bar-pair"><div className="db-bar new" style={{height:point.created/max*100+"%",minHeight:point.created ? 2 : 0}} title={point.label+": "+point.created+" yêu cầu mới"}/><div className="db-bar done" style={{height:point.completed/max*100+"%",minHeight:point.completed ? 2 : 0}} title={point.label+": "+point.completed+" hoàn tất"}/></div><span>{point.label}</span></div>)}
      </div>
    </div>
  </section>;
}
function EquipmentHealth({data}) {
  const parts=[["ACTIVE","Đang hoạt động","#10b981"],["UNDER_MAINTENANCE","Đang bảo trì","#3b82f6"],["INACTIVE","Ngừng hoạt động","#f59e0b"],["RETIRED","Đã thanh lý","#94a3b8"]];
  let offset=0;
  const slices=parts.map(([key,,color])=>{const from=offset;offset+=data.equipmentCount ? (data.equipmentStatusCounts[key] || 0)/data.equipmentCount*100 : 0;return color+" "+from+"% "+offset+"%";});
  const background=data.equipmentCount ? "conic-gradient("+slices.join(",")+")" : "#e2e8f0";
  return <section className="ws-card"><CardHeader title="Tình trạng thiết bị" description={integer(data.equipmentCount)+" thiết bị trong hệ thống"}/><div className="db-health"><div className="db-donut" style={{background}} role="img" aria-label={parts.map(([key,label])=>integer(data.equipmentStatusCounts[key])+" "+label.toLowerCase()).join(", ")}><div><strong>{integer(data.equipmentCount)}</strong><span>thiết bị</span></div></div><ul>{parts.map(([key,label,color])=><li key={key}><span><i style={{background:color}}/>{label}</span><strong>{integer(data.equipmentStatusCounts[key])}</strong></li>)}</ul></div></section>;
}
function ScheduleCard({events}) {
  return <section className="ws-card"><CardHeader title="Lịch 7 ngày tới" description="Bảo trì và sửa chữa của bạn"><Link className="db-text-button" to="/maintenance-schedules/calendar">Xem lịch</Link></CardHeader>
    {!events.length ? <div className="ws-empty"><p>Chưa có lịch sắp tới.</p></div> : <div className="db-schedule-list">{events.map(item=>{const day=vnDay(item.scheduledFor);return <div className="db-schedule-item" key={item.eventId}><div className="db-calendar-day"><strong>{Number(day.slice(8))}</strong><span>TH{Number(day.slice(5,7))}</span></div><div><h3>{item.requestId ? <Link to={"/maintenance-requests/"+item.requestId}>{item.name}</Link> : item.name}</h3><p>{item.equipmentCode} · {item.equipmentName}</p><span>{item.requestType==="CORRECTIVE" ? "Sửa chữa" : "Bảo trì"} · {item.requestId ? statuses[item.requestStatus] : "Dự kiến"}</span></div></div>;})}</div>}
  </section>;
}
function ActivityCard({items}) {
  return <section className="ws-card"><CardHeader title="Hoạt động gần đây"/>{!items.length ? <div className="ws-empty"><p>Chưa có hoạt động mới.</p></div> : <div className="db-activity">{items.map(item=><div key={item.id}><i className="blue"/><div><Link to={item.requestId ? "/maintenance-requests/"+item.requestId : "/maintenance-schedules/calendar"}><strong>{item.title}</strong></Link><span>{timestamp(item.createdAt)}</span></div></div>)}</div>}</section>;
}
function Filters({value,onChange,technician=false}) {
  const options=technician ? [["","Tất cả"],["ASSIGNED","Đã phân công"],["IN_PROGRESS","Đang xử lý"],["RESOLVED","Chờ xác nhận"]] : [["","Tất cả"],["IN_PROGRESS","Đang xử lý"],["RESOLVED","Chờ xác nhận"],["COMPLETED","Hoàn tất"]];
  return <div className="db-tabs" role="group" aria-label={technician ? "Lọc công việc hôm nay" : "Lọc yêu cầu của tôi"}>{options.map(([key,label])=><button key={key} className={value===key ? "active" : ""} aria-pressed={value===key} onClick={()=>onChange(key)}>{label}</button>)}</div>;
}
function AdminDashboard({data,period,onPeriod}) {
  const counts=data.requestStatusCounts;
  return <><Metrics data={data} role={2}/><div className="db-grid two-one"><TrendChart points={data.trends} period={period} onPeriod={onPeriod}/><EquipmentHealth data={data}/></div>
    <div className="db-grid two-one"><section className="ws-card"><CardHeader title="Yêu cầu gần đây" description="5 yêu cầu cập nhật gần nhất"><Link className="db-text-button" to="/maintenance-requests">Xem tất cả</Link></CardHeader><RequestTable rows={data.recentRequests}/></section>
      <section className="ws-card db-confirm-card"><span className="db-icon amber"><Icon name="tasks"/></span><h2>Cần điều phối</h2><p>{integer(counts.PENDING)} yêu cầu chờ tiếp nhận và {integer(counts.RESOLVED)} công việc đã sửa xong, chờ xác nhận.</p><Link className="ws-button primary" to="/maintenance-requests?status=PENDING">Xem yêu cầu chờ tiếp nhận</Link><div className="db-mini-stats"><div><strong>{integer(total(counts))}</strong><span>Tổng yêu cầu</span></div><div><strong>{integer(data.completedThisWeek)}</strong><span>Hoàn tất tuần này</span></div></div></section>
    </div>
  </>;
}
function UserDashboard({data,name,status,onStatus}) {
  const awaiting=data.requestStatusCounts.RESOLVED || 0;
  return <><div className="db-welcome"><div><span className="db-welcome-label">KHÔNG GIAN CỦA BẠN</span><h2>Chào {name}, hôm nay bạn cần hỗ trợ gì?</h2><p>Theo dõi thiết bị, lịch bảo trì và tiến độ sửa chữa của bạn.</p></div><span className="db-welcome-art"><Icon name="equipment"/></span></div><Metrics data={data} role={1}/>
    <div className="db-grid two-one"><section className="ws-card"><CardHeader title="Yêu cầu của tôi" description="5 yêu cầu cập nhật gần nhất theo bộ lọc"><Link className="db-text-button" to="/maintenance-requests">Xem tất cả</Link></CardHeader><Filters value={status} onChange={onStatus}/><RequestTable rows={data.recentRequests} isUser/></section><div className="db-stack"><section className="ws-card db-confirm-card"><span className="db-icon violet"><Icon name="check"/></span><h2>{integer(awaiting)} yêu cầu chờ xác nhận</h2><p>{awaiting ? "Thiết bị đã được sửa xong. Kiểm tra kết quả và xác nhận để hoàn tất công việc." : "Hiện bạn không có yêu cầu cần xác nhận."}</p>{awaiting>0 && <button className="ws-button" onClick={()=>onStatus("RESOLVED")}>Xem yêu cầu chờ xác nhận</button>}</section><ScheduleCard events={data.upcoming}/><ActivityCard items={data.activities}/></div></div>
  </>;
}
function TechnicianDashboard({data,status,onStatus,busy,onAvailability}) {
  return <><div className="db-technician-banner"><div><span className="db-icon blue"><Icon name="tool"/></span><div><strong>Công việc của bạn hôm nay</strong><p>{integer(data.dailyCapacity?.used)} công việc chưa hoàn tất trong lịch hôm nay · còn {integer(data.dailyCapacity?.remaining)} chỗ nhận việc.</p></div></div><button className={"db-availability"+(data.available ? " available" : "")} role="switch" aria-checked={data.available} aria-label="Khả năng nhận việc" disabled={busy} onClick={onAvailability}><span className="db-switch-track"><i/></span>{busy ? "Đang cập nhật…" : data.available ? "Sẵn sàng nhận việc" : "Tạm ngừng nhận việc"}</button></div>
    <Metrics data={data} role={3}/><div className="db-grid two-one"><section className="ws-card"><CardHeader title="Công việc hôm nay" description="Công việc đã tạo, được phân công cho bạn và chưa hoàn tất"/><Filters value={status} onChange={onStatus} technician/>
      {!data.todayJobs.length ? <div className="ws-empty"><p>Chưa có công việc phù hợp trong hôm nay.</p><Link className="db-text-button" to="/maintenance-schedules/calendar">Xem lịch bảo trì dự kiến</Link></div> : <div className="db-job-list">{data.todayJobs.map(job=><article className="db-job" key={job.id}><div className="db-job-time"><Icon name="calendar"/><span>{job.workDate?.split("-").reverse().join("/")}</span></div><div className="db-job-main"><span className="db-request-id">#{job.id} · {job.requestType==="PREVENTIVE" ? "Bảo trì" : "Sửa chữa"}</span><h3><Link to={"/maintenance-requests/"+job.id}>{job.title}</Link></h3><p>{job.equipmentCode} · {job.equipmentName}</p><p>Chủ sở hữu: {job.requesterFullName || "Chưa cập nhật"}</p><div className="db-job-footer"><Status value={job.status}/><Link className="db-text-button" to={"/maintenance-requests/"+job.id}>Xem công việc</Link></div></div></article>)}</div>}
    </section><div className="db-stack"><ScheduleCard events={data.upcoming}/><section className="ws-card db-confirm-card"><h2>Kết quả công việc</h2><p>{integer(data.completedThisWeek)} công việc hoàn tất trong tuần. {integer(data.requestStatusCounts.RESOLVED)} công việc đang chờ xác nhận.</p><Link className="ws-button" to="/maintenance-requests">Công việc được giao</Link></section><ActivityCard items={data.activities}/></div></div>
  </>;
}
export default function Dashboard() {
  const {account,setAccount}=useOutletContext(),role=Number(account.roleId);
  const [period,setPeriod]=useState("week"),[status,setStatus]=useState(""),[data,setData]=useState(null),[loading,setLoading]=useState(true),[error,setError]=useState(""),[busy,setBusy]=useState(false);
  const sequence=useRef(0);
  const invalidate=useCallback(()=>{sequence.current++;},[]);
  const load=useCallback(async(silent=false)=>{
    const current=++sequence.current;if(!silent)setLoading(true);
    try {
      const response=await api.summary({period,...(status ? {status} : {})});
      if(current!==sequence.current)return;
      setData(response.data.data);setError("");
    } catch(failure) {
      if(current===sequence.current)setError(failure.response?.status===401 ? "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại." : "Không thể tải dữ liệu tổng quan. Vui lòng thử lại.");
    } finally {if(current===sequence.current)setLoading(false);}
  },[period,status]);
  useEffect(()=>{
    load();
    const refresh=()=>{if(!document.hidden)load(true);};
    const timer=setInterval(refresh,30000);
    window.addEventListener("focus",refresh);window.addEventListener("dashboard:changed",refresh);window.addEventListener("notifications:changed",refresh);document.addEventListener("visibilitychange",refresh);
    return()=>{invalidate();clearInterval(timer);window.removeEventListener("focus",refresh);window.removeEventListener("dashboard:changed",refresh);window.removeEventListener("notifications:changed",refresh);document.removeEventListener("visibilitychange",refresh);};
  },[load,invalidate,account.userId,role]);
  async function availability() {
    if(busy || !data)return;
    setBusy(true);invalidate();
    try {
      const response=await technicianApi.availability(account.userId,!data.available);
      const available=response.data.data.available,updated={...account,available};
      if(typeof available!=="boolean")throw new Error("Invalid availability response");
      setData(current=>({...current,available}));
      const session=getSession();if(session)saveSession({...session,user:updated},Boolean(window.localStorage.getItem("nexmaint.session")));
      setAccount(updated);setError("");
    }catch(failure){setError("Không thể cập nhật trạng thái nhận việc. Vui lòng thử lại.");}
    finally{setBusy(false);}
  }
  const title=({2:"Tổng quan hệ thống",1:"Tổng quan của tôi",3:"Không gian kỹ thuật viên"})[role] || "Tổng quan";
  return <div className="dashboard"><PageHeading eyebrow="KHÔNG GIAN LÀM VIỆC" title={title} description={role===2 ? "Theo dõi thiết bị và yêu cầu toàn hệ thống." : "Số liệu và công việc thuộc tài khoản của bạn."}><div className="db-heading-meta">{data && <span className="db-snapshot-date"><Icon name="calendar"/>Cập nhật {timestamp(data.generatedAt)}</span>}<button className="ws-button" disabled={loading} onClick={()=>load()}>Tải lại</button></div></PageHeading>
    {loading ? <section className="ws-card"><Loading/></section> : error && !data ? <section className="ws-card"><ErrorBox message={error} onRetry={()=>load()}/></section> : data && <>{error && <p className="ws-alert error" role="alert">{error} Đang hiển thị số liệu cập nhật gần nhất.</p>}
      {role===2 ? <AdminDashboard data={data} period={period} onPeriod={setPeriod}/> : role===1 ? <UserDashboard data={data} name={account.fullName || account.userName} status={status} onStatus={setStatus}/> : role===3 ? <TechnicianDashboard data={data} status={status} onStatus={setStatus} busy={busy} onAvailability={availability}/> : <ErrorBox message="Vai trò không được hỗ trợ."/>}
    </>}
    {data && <p className="db-refresh-note">Tự cập nhật mỗi 30 giây. Các mốc ngày được tính theo giờ Việt Nam.</p>}
  </div>;
}
