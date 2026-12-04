import { useEffect,useState } from "react";
import { Link,useOutletContext } from "react-router-dom";
import api from "../../api/auditApi";
import { Modal,PageHeading } from "../../components/ui/Workspace";
import { ErrorBox,Loading,Pagination, PAGE_SIZE as size,dateText,downloadBlob } from "../Devices/shared";
import "./AuditLogs.css";

export const categories={ACCOUNT:"Tài khoản",DEVICE:"Thiết bị",SCHEDULE:"Kế hoạch bảo trì",REQUEST:"Yêu cầu sửa chữa"};
const roles={ADMIN:"Quản trị viên",USER:"Người dùng",TECHNICIAN:"Kỹ thuật viên",SYSTEM:"Hệ thống"};
const empty={from:"",to:"",actor:"",role:"",category:"",action:"",search:""};
const paramsOf=values=>Object.fromEntries(Object.entries(values).filter(([,value])=>value!==""));
function errorText(error){return ({401:"Phiên đăng nhập đã hết hạn.",403:"Bạn không có quyền xem nhật ký hoạt động.",404:"Không tìm thấy nhật ký này."})[error.response?.status] || (error.response?.status===400 ? error.response?.data?.message || "Bộ lọc chưa hợp lệ." : "Không thể tải nhật ký hoạt động. Vui lòng thử lại.");}
const formatValue=value=>value==null||value==="" ? "—" : /^\d{4}-\d{2}-\d{2}T/.test(value) ? dateText(value) : value;

function AuditDetail({id,onClose}){
  const [entry,setEntry]=useState(null),[error,setError]=useState(""),[retry,setRetry]=useState(0);
  useEffect(()=>{let active=true;const controller=new AbortController();setError("");setEntry(null);api.detail(id,controller.signal).then(response=>{if(active)setEntry(response.data.data);}).catch(failure=>{if(active)setError(errorText(failure));});return()=>{active=false;controller.abort();};},[id,retry]);
  const keys=entry ? [...new Set([...Object.keys(entry.before || {}),...Object.keys(entry.after || {})])].filter(key=>entry.before?.[key]!==entry.after?.[key]) : [];
  const destination=entry?.category==="REQUEST"?`/maintenance-requests/${entry.entityId}`:entry?.category==="DEVICE"?`/devices/${entry.entityId}`:entry?.category==="SCHEDULE"?`/maintenance-schedules?view=${entry.entityId}`:null;
  return <Modal title="Chi tiết hoạt động" eyebrow="NHẬT KÝ HỆ THỐNG" onClose={onClose}>
    <div className="ws-dialog-body audit-detail">{error ? <ErrorBox message={error} onRetry={()=>setRetry(value=>value+1)}/> : !entry ? <Loading/> : <>
      <span className="audit-success">✓ Thành công</span><h3>{entry.action}</h3><p className="audit-detail-summary">{entry.summary}</p>
      <dl className="audit-meta"><div><dt>Người thực hiện</dt><dd>{entry.actorName}{entry.actorUsername && <small>@{entry.actorUsername}</small>}</dd></div><div><dt>Vai trò</dt><dd>{roles[entry.actorRole]}</dd></div><div><dt>Thời gian</dt><dd>{dateText(entry.occurredAt)}</dd></div><div><dt>Nhóm chức năng</dt><dd>{categories[entry.category]}</dd></div><div><dt>Đối tượng</dt><dd>{entry.entityName}</dd></div>{entry.deviceName && <div><dt>Thiết bị</dt><dd>{entry.deviceName}</dd></div>}{entry.ownerName && <div><dt>Chủ sở hữu</dt><dd>{entry.ownerName}</dd></div>}</dl>
      <h4>Thông tin thay đổi</h4>{keys.length ? <div className="ws-table-scroll"><table className="ws-table audit-changes"><thead><tr><th>Thông tin</th><th>Trước</th><th>Sau</th></tr></thead><tbody>{keys.map(key=><tr key={key}><th scope="row">{key}</th><td>{formatValue(entry.before?.[key])}</td><td>{formatValue(entry.after?.[key])}</td></tr>)}</tbody></table></div> : <p className="ws-muted">Hoạt động không thay đổi thông tin hiển thị.</p>}
      {destination && entry.after?.["Trạng thái"]!=="Đã xóa" && <Link className="ws-button audit-object-link" to={destination} onClick={onClose}>Mở {entry.category==="REQUEST"?"yêu cầu sửa chữa":entry.category==="DEVICE"?"thiết bị":"kế hoạch bảo trì"} ↗</Link>}
    </>}</div><div className="ws-dialog-actions"><button type="button" className="ws-button" onClick={onClose}>Đóng</button></div>
  </Modal>;
}

function AuditList(){
  const [filters,setFilters]=useState(empty),[query,setQuery]=useState(empty),[page,setPage]=useState(0),[revision,setRevision]=useState(0);
  const [data,setData]=useState(null),[loading,setLoading]=useState(true),[error,setError]=useState(""),[filterError,setFilterError]=useState(""),[actions,setActions]=useState([]),[selected,setSelected]=useState(null),[exporting,setExporting]=useState(false),[exportError,setExportError]=useState("");
  useEffect(()=>{let active=true;const controller=new AbortController();setLoading(true);setError("");api.list({...paramsOf(query),page,size},controller.signal).then(response=>{if(!active)return;if(page>0&&page>=response.data.totalPages){setPage(Math.max(0,response.data.totalPages-1));return;}setData(response.data);}).catch(failure=>{if(active)setError(errorText(failure));}).finally(()=>{if(active)setLoading(false);});return()=>{active=false;controller.abort();};},[query,page,revision]);
  useEffect(()=>{let active=true;const controller=new AbortController();api.actions(controller.signal).then(response=>{if(active)setActions(response.data.data);}).catch(()=>{});return()=>{active=false;controller.abort();};},[revision]);
  function change(event){setFilters(value=>({...value,[event.target.name]:event.target.value}));setFilterError("");}
  function apply(event){event.preventDefault();if(filters.from&&filters.to&&filters.from>filters.to){setFilterError("Ngày bắt đầu phải trước hoặc bằng ngày kết thúc.");return;}setQuery(Object.fromEntries(Object.entries(filters).map(([k,v])=>[k,v.trim()])));setPage(0);setExportError("");}
  function reset(){setFilters(empty);setQuery(empty);setPage(0);setFilterError("");setExportError("");}
  async function exportExcel(){setExporting(true);setExportError("");try{const response=await api.export(paramsOf(query));downloadBlob(response.data,"nhat-ky-hoat-dong.xlsx");}catch(failure){let message="Không thể xuất Excel. Vui lòng thử lại.";try{if(failure.response?.data instanceof Blob){const body=JSON.parse(await failure.response.data.text());if([400,401,403].includes(failure.response.status))message=body.message || message;}else if(failure.response?.status)message=errorText(failure);}catch{}setExportError(message);}finally{setExporting(false);}}
  const pending=JSON.stringify(filters)!==JSON.stringify(query);
  return <>
    <PageHeading eyebrow="QUẢN TRỊ HỆ THỐNG" title="Nhật ký hoạt động" description="Theo dõi các thay đổi đã được lưu trong hệ thống."><button className="ws-button primary" disabled={exporting||loading||Boolean(error)||!data?.total} onClick={exportExcel}><svg className="audit-export-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" aria-hidden="true"><path d="M12 3v12m-5-5 5 5 5-5M4 16v5h16v-5"/></svg>{exporting?"Đang xuất…":"Xuất Excel"}</button></PageHeading>
    <section className="ws-card audit-card"><form className="audit-filters" onSubmit={apply}>
      <label>Từ ngày<input type="date" name="from" value={filters.from} onChange={change}/></label><label>Đến ngày<input type="date" name="to" value={filters.to} onChange={change}/></label>
      <label>Người thực hiện<input name="actor" maxLength={150} placeholder="Họ tên hoặc tên đăng nhập…" value={filters.actor} onChange={change}/></label>
      <label>Vai trò<select name="role" value={filters.role} onChange={change}><option value="">Tất cả vai trò</option>{Object.entries(roles).map(([key,label])=><option key={key} value={key}>{label}</option>)}</select></label>
      <label>Nhóm chức năng<select name="category" value={filters.category} onChange={change}><option value="">Tất cả chức năng</option>{Object.entries(categories).map(([key,label])=><option key={key} value={key}>{label}</option>)}</select></label>
      <label>Hành động<select name="action" value={filters.action} onChange={change}><option value="">Tất cả hành động</option>{actions.map(action=><option key={action} value={action}>{action}</option>)}</select></label>
      <label className="audit-search">Tìm kiếm<input name="search" maxLength={254} placeholder="Tên thiết bị, yêu cầu, chủ sở hữu…" value={filters.search} onChange={change}/></label>
      <div className="audit-filter-actions"><button className="ws-button primary">Áp dụng</button><button type="button" className="ws-button" onClick={reset}>Đặt lại</button></div>
      {filterError&&<p role="alert" className="audit-filter-message">{filterError}</p>}
    </form><header className="audit-results"><div><h2>Lịch sử hoạt động <span className="ws-count">{loading?"…":data?.total || 0}</span></h2><p>{pending?"Có bộ lọc chưa áp dụng. File Excel sử dụng bộ lọc đã áp dụng.":"Xuất Excel bao gồm toàn bộ kết quả đã lọc, trên tất cả các trang."}</p></div><button type="button" className="ws-button" disabled={loading} onClick={()=>setRevision(value=>value+1)}>Làm mới</button></header>
      {exportError&&<p className="ws-alert error audit-export-error" role="alert">{exportError}</p>}
      {loading?<Loading/>:error?<ErrorBox message={error} onRetry={()=>setRevision(value=>value+1)}/>:!data?.data?.length?<div className="ws-empty"><h3>Chưa có hoạt động phù hợp</h3><p>Nhật ký được ghi khi có thay đổi mới. Bạn có thể thử điều chỉnh bộ lọc.</p></div>:<div className="ws-table-scroll"><table className="ws-table audit-table"><thead><tr><th>Thời gian</th><th>Người thực hiện</th><th>Hoạt động</th><th>Đối tượng</th><th>Kết quả</th><th><span className="audit-sr-only">Chi tiết</span></th></tr></thead><tbody>{data.data.map(entry=><tr key={entry.id}>
        <td className="audit-time">{dateText(entry.occurredAt)}</td><td><strong>{entry.actorName}</strong><span className={`audit-role role-${entry.actorRole}`}>{roles[entry.actorRole]}</span></td>
        <td><strong>{entry.action}</strong><span>{categories[entry.category]}</span></td><td><strong>{entry.entityName}</strong>{entry.deviceName&&entry.deviceName!==entry.entityName&&<span>{entry.deviceName}</span>}</td><td><span className="audit-success">Thành công</span></td><td><button type="button" className="ws-button" aria-label={`Xem hoạt động ${entry.id}`} onClick={()=>setSelected(entry.id)}>Xem chi tiết</button></td>
      </tr>)}</tbody></table></div>}
      {!error&&data?.data?.length>0&&<Pagination page={page} size={size} total={data.total} totalPages={data.totalPages} onPage={setPage} disabled={loading}/>}
    </section>{selected&&<AuditDetail key={selected} id={selected} onClose={()=>setSelected(null)}/>}
  </>;
}
export default function AuditLogs(){const {account}=useOutletContext();return account.roleId===2?<AuditList/>:<section className="ws-card"><ErrorBox message="Bạn không có quyền truy cập nhật ký hoạt động."/></section>;}
