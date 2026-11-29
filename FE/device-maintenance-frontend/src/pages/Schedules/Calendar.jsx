import { useEffect, useState } from "react";
import { Link, useOutletContext, useSearchParams } from "react-router-dom";
import api from "../../api/scheduleApi";
import { Modal, PageHeading } from "../../components/ui/Workspace";
import { ErrorBox, Loading } from "../Devices/shared";
import { statuses, closed } from "../Maintenance/shared";
import { canReadRequest, monthCells, monthRange, scheduleError, shiftMonth, vnDay } from "./shared";
import "./Schedules.css";

const eventKey=item=>item.eventId || [item.scheduleId,item.requestId,item.scheduledFor].join("-");
const kind=item=>item.requestType==="CORRECTIVE" ? "Sửa chữa" : "Bảo trì";
const dayText=value=>vnDay(value).split("-").reverse().join("/");
export default function MaintenanceCalendar(){
  const {account}=useOutletContext(),[params,setParams]=useSearchParams();
  const initial=params.get("month"),month=/^\d{4}-(0[1-9]|1[0-2])$/.test(initial || "") && Number(initial.slice(0,4))>=1900 && Number(initial.slice(0,4))<=9998 ? initial : vnDay().slice(0,7);
  const filter=params.get("equipmentId") || "";
  const [equipment,setEquipment]=useState(filter),[options,setOptions]=useState([]);
  const [events,setEvents]=useState([]),[loading,setLoading]=useState(true),[error,setError]=useState(""),[retry,setRetry]=useState(0);
  const [selectedDay,setSelectedDay]=useState(null),[selected,setSelected]=useState(null),[type,setType]=useState("");
  const days=monthCells(month),today=vnDay(),allowed=[1,3].includes(account.roleId);
  useEffect(()=>setEquipment(filter),[filter]);
  useEffect(()=>{
    if(!allowed)return;
    let active=true;const controller=new AbortController();
    setLoading(true);setError("");setEvents([]);setSelected(null);setSelectedDay(null);
    api.calendar({...monthRange(month),...(filter ? {equipmentId:filter} : {})},controller.signal)
      .then(response=>{if(active){setEvents(response.data.data);setOptions(current=>Array.from(new Map([...current,...response.data.data].map(item=>[item.equipmentId,item])).values()));}})
      .catch(failure=>{if(active)setError(scheduleError(failure));}).finally(()=>{if(active)setLoading(false);});
    return()=>{active=false;controller.abort();};
  },[month,filter,retry,allowed,account.userId]);
  if(!allowed)return <section className="ws-card ws-empty"><h1>Bạn không có quyền truy cập</h1><p>Lịch dành cho user và kỹ thuật viên. Admin phân công tại danh sách yêu cầu.</p><Link className="ws-button" to="/maintenance-requests">Yêu cầu sửa chữa</Link></section>;
  function go(next){setParams({month:next,...(filter ? {equipmentId:filter} : {})});}
  const visible=events.filter(item=>!type || (item.requestType || "PREVENTIVE")===type);
  const byDay=visible.reduce((map,event)=>{const key=vnDay(event.scheduledFor);(map[key] ||= []).push(event);return map;},{});
  const sorted=visible.filter(event=>!selectedDay || vnDay(event.scheduledFor)===selectedDay);
  const todayMaintenance=account.roleId===1 && events.some(item=>vnDay(item.scheduledFor)===today && item.requestType!=="CORRECTIVE" && item.requestStatus!=="CANCELLED");
  return <>
    <PageHeading eyebrow="LỊCH CÁ NHÂN" title="Lịch bảo trì & sửa chữa" description={account.roleId===1 ? "Bảo trì định kỳ 6 tháng/lần và các yêu cầu sửa chữa cho thiết bị bạn đang sở hữu." : "Bảo trì và sửa chữa đã phân công. Tối đa 4 công việc chưa hoàn tất mỗi ngày."}><Link className="ws-button" to="/maintenance-requests">Danh sách yêu cầu</Link></PageHeading>
    {todayMaintenance && <p className="ws-alert" role="status">Hôm nay là lịch bảo trì định kỳ của bạn. Vui lòng trao đổi trực tiếp với kỹ thuật viên về thiết bị cần sửa thêm; nếu chưa xử lý kịp, bạn có thể gửi yêu cầu vào ngày hôm sau.</p>}
    <section className="ws-card schedule-calendar">
      <div className="calendar-toolbar"><div className="calendar-month-controls">
        <button className="ws-button" aria-label="Tháng trước" disabled={month<="1900-01"} onClick={()=>go(shiftMonth(month,-1))}>‹</button><h2>Tháng {Number(month.slice(5))}, {month.slice(0,4)}</h2><button className="ws-button" aria-label="Tháng sau" disabled={month>="9998-12"} onClick={()=>go(shiftMonth(month,1))}>›</button><button className="ws-button" onClick={()=>go(today.slice(0,7))}>Hôm nay</button><input className="calendar-month-picker" aria-label="Chọn tháng" type="month" min="1900-01" max="9998-12" value={month} onChange={event=>{if(/^\d{4}-(0[1-9]|1[0-2])$/.test(event.target.value) && event.target.validity.valid)go(event.target.value);}}/>
      </div><form onSubmit={event=>{event.preventDefault();setParams({month,...(equipment ? {equipmentId:equipment} : {})});}}><label>Thiết bị<select value={equipment} onChange={event=>setEquipment(event.target.value)}><option value="">Tất cả thiết bị</option>{options.map(item=><option key={item.equipmentId} value={item.equipmentId}>{item.equipmentName} · {item.equipmentCode}</option>)}</select></label><label>Loại công việc<select value={type} onChange={event=>setType(event.target.value)}><option value="">Tất cả</option><option value="PREVENTIVE">Bảo trì</option><option value="CORRECTIVE">Sửa chữa</option></select></label><button className="ws-button primary">Lọc lịch</button><button className="ws-button" type="button" onClick={()=>{setEquipment("");setType("");setParams({month});}}>Đặt lại</button></form></div>
      <div className="calendar-legend"><span><i className="planned"/>Bảo trì định kỳ</span><span><i className="repair"/>Sửa chữa</span><span><i className="completed"/>Đã hoàn tất</span><span>Ngày theo giờ Việt Nam</span></div>
      {loading ? <Loading/> : error ? <ErrorBox message={error} onRetry={()=>setRetry(retry+1)}/> : <>
        <div className="calendar-scroll"><div className="calendar-grid" role="group" aria-label={"Lịch tháng "+month}>
          {["Thứ 2","Thứ 3","Thứ 4","Thứ 5","Thứ 6","Thứ 7","Chủ nhật"].map(day=><div className="calendar-weekday" key={day}>{day}</div>)}
          {days.map(day=>{
            const inMonth=day.startsWith(month),items=byDay[day] || [],open=events.filter(item=>vnDay(item.scheduledFor)===day && !closed.includes(item.requestStatus)).length;
            return <div key={day} className={"calendar-cell "+(inMonth ? "" : "outside ")+(day===today ? "today " : "")+(selectedDay===day ? "selected" : "")}>
              <button className="calendar-day-number" disabled={!inMonth} aria-label={"Xem ngày "+day} aria-pressed={selectedDay===day} onClick={()=>setSelectedDay(selectedDay===day ? null : day)}>{Number(day.slice(8))}</button>
              {account.roleId===3 && items.length>0 && <small className="calendar-capacity">{filter ? open+" việc trong bộ lọc" : open+"/4 việc chưa hoàn tất"}</small>}
              {items.slice(0,3).map(item=><button key={eventKey(item)} className={"calendar-event "+(item.requestStatus==="CANCELLED" ? "cancelled" : closed.includes(item.requestStatus) ? "completed" : item.requestType==="CORRECTIVE" ? "repair" : item.requestId ? "generated" : "planned")} title={kind(item)+" · "+item.equipmentCode+" · "+item.name} onClick={()=>{setSelected(item);setSelectedDay(day);}}><span>{kind(item)}</span><strong>{item.name}</strong><small>{item.equipmentCode}</small></button>)}
              {items.length>3 && <button className="calendar-more" onClick={()=>setSelectedDay(day)}>+{items.length-3} lịch khác</button>}
            </div>;
          })}
        </div></div>
        <div className="calendar-agenda"><header><div><h2>{selectedDay ? "Lịch ngày "+selectedDay.split("-").reverse().join("/") : "Bảo trì và sửa chữa trong tháng"}</h2><p>{sorted.length} lịch bảo trì và sửa chữa.</p></div>{selectedDay && <button className="ws-button" onClick={()=>setSelectedDay(null)}>Xem cả tháng</button>}</header>
          {!sorted.length ? <div className="ws-empty">Không có lịch bảo trì hoặc sửa chữa trong khoảng đã chọn.</div> : <div className="calendar-agenda-list">{sorted.map(item=><button key={eventKey(item)} onClick={()=>setSelected(item)}><span className="calendar-agenda-date">{dayText(item.scheduledFor)}</span><span><strong>{kind(item)} · {item.name}</strong><small>{item.equipmentCode} · {item.equipmentName}{item.ownerFullName ? " · "+item.ownerFullName : ""}</small></span><span className="schedule-status plan-ACTIVE">{item.requestId ? statuses[item.requestStatus] : "Dự kiến"}</span></button>)}</div>}
        </div>
      </>}
    </section>
    {selected && <Modal title={selected.name} eyebrow={kind(selected).toUpperCase()} onClose={()=>setSelected(null)}><div className="ws-dialog-body"><dl className="ws-detail-list">
      <div><dt>Thiết bị</dt><dd><Link to={"/devices/"+selected.equipmentId}>{selected.equipmentName} · {selected.equipmentCode}</Link></dd></div>
      <div><dt>{selected.requestType==="CORRECTIVE" && !selected.technicianId ? "Ngày gửi yêu cầu" : "Ngày xử lý"}</dt><dd>{dayText(selected.scheduledFor)}</dd></div><div><dt>Chủ sở hữu</dt><dd>{selected.ownerFullName || "Chưa cập nhật"}</dd></div>
      <div><dt>Kỹ thuật viên</dt><dd>{selected.technicianFullName || (selected.technicianId ? "#"+selected.technicianId : "Chờ phân công")}</dd></div>
      <div><dt>Trạng thái</dt><dd>{selected.requestId ? statuses[selected.requestStatus] || "Chờ xử lý" : "Lịch bảo trì dự kiến, công việc được tạo khi đến hạn"}</dd></div>
    </dl>{canReadRequest(selected,account) && <Link className="ws-button primary" to={"/maintenance-requests/"+selected.requestId}>Xem công việc</Link>}</div></Modal>}
  </>;
}
