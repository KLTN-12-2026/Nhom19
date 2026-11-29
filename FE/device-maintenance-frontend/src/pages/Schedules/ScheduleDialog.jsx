import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api from "../../api/scheduleApi";
import devices from "../../api/deviceApi";
import { Modal } from "../../components/ui/Workspace";
import { ErrorBox, Loading, dateText, loadOptions } from "../Devices/shared";
import { fromVnInput, scheduleError, scheduleStatuses, units, vnInput } from "./shared";

export default function ScheduleDialog({mode,id,onClose,onSaved}){
  const [record,setRecord]=useState(null),[device,setDevice]=useState(null),[code,setCode]=useState(""),[technicians,setTechnicians]=useState([]),[templates,setTemplates]=useState([]);
  const [form,setForm]=useState({name:"",description:"",intervalValue:"1",intervalUnit:"MONTH",nextDueAt:"",templateId:"",preferredTechnicianId:""});
  const [loading,setLoading]=useState(true),[templateLoading,setTemplateLoading]=useState(false),[error,setError]=useState(""),[busy,setBusy]=useState(false),[retry,setRetry]=useState(0),[generation,setGeneration]=useState(null);
  const editing=["create","edit"].includes(mode);
  useEffect(()=>{
    let active=true;const controller=new AbortController();setLoading(true);setError("");
    Promise.all([id ? api.detail(id,controller.signal) : Promise.resolve(null),editing ? loadOptions(devices.technicians,{active:true}) : Promise.resolve([])])
      .then(async([response,people])=>{
        if(!active)return;setTechnicians(people);
        if(response){const row=response.data.data;setRecord(row);setCode(row.equipmentCode);setForm({name:row.name,description:row.description || "",intervalValue:String(row.intervalValue),intervalUnit:row.intervalUnit,nextDueAt:vnInput(row.nextDueAt),templateId:row.templateId ? String(row.templateId) : "",preferredTechnicianId:row.preferredTechnicianId ? String(row.preferredTechnicianId) : ""});
          if(mode==="edit"){const equipment=await devices.getById(row.equipmentId,controller.signal);if(active)setDevice(equipment.data.data);}
        }
      }).catch(failure=>{if(active)setError(scheduleError(failure));}).finally(()=>{if(active)setLoading(false);});
    return()=>{active=false;controller.abort();};
  },[id,mode,editing,retry]);
  useEffect(()=>{
    if(!editing || !device){setTemplates([]);return;}
    let active=true;setTemplateLoading(true);
    loadOptions(api.templates,{active:true,categoryId:device.categoryId}).then(rows=>{if(active)setTemplates(rows);}).catch(failure=>{if(active)setError(scheduleError(failure));}).finally(()=>{if(active)setTemplateLoading(false);});
    return()=>{active=false;};
  },[device,editing]);
  function change(event){setForm({...form,[event.target.name]:event.target.value});}
  async function lookup(){setBusy(true);setError("");setDevice(null);try{const response=await devices.lookup(code.trim());setDevice(response.data.data);setForm(value=>({...value,templateId:""}));}catch(failure){setError(scheduleError(failure));}finally{setBusy(false);}}
  async function submit(event){event.preventDefault();setBusy(true);setError("");try{
    if(editing){if(!device || !form.name.trim()){setError("Tra cứu thiết bị và nhập đầy đủ thông tin kế hoạch.");return;}
      const nextDueAt=record && vnInput(record.nextDueAt)===form.nextDueAt ? record.nextDueAt : fromVnInput(form.nextDueAt);
      const payload={equipmentId:device.id,name:form.name.trim(),description:form.description.trim() || null,templateId:form.templateId ? Number(form.templateId) : null,preferredTechnicianId:form.preferredTechnicianId ? Number(form.preferredTechnicianId) : null,intervalValue:Number(form.intervalValue),intervalUnit:form.intervalUnit,nextDueAt};
      if(mode==="create")await api.create(payload);else await api.update(id,payload);
      onSaved("Đã lưu kế hoạch bảo trì.");
    }else if(mode==="generate"){
      const response=await api.generate(id,record.nextDueAt);setGeneration({request:response.data.data,created:response.status===201});
      onSaved(response.status===201 ? "Đã tạo công việc bảo trì." : "Kỳ bảo trì này đã có công việc.",true);
    }else{if(mode==="stop")await api.stop(id);else await api.status(id,mode==="pause" ? "PAUSED" : "ACTIVE");onSaved("Đã cập nhật trạng thái kế hoạch.");}
  }catch(failure){setError(scheduleError(failure));}finally{setBusy(false);}}
  const titles={create:"Tạo kế hoạch bảo trì",edit:"Chỉnh sửa kế hoạch",detail:"Chi tiết kế hoạch",generate:"Tạo công việc bảo trì",pause:"Tạm dừng kế hoạch",resume:"Kích hoạt kế hoạch",stop:"Ngừng kế hoạch"};
  const validState=!record || (mode==="generate" ? record.status==="ACTIVE" : mode==="pause" ? record.status==="ACTIVE" : mode==="resume" ? record.status==="PAUSED" : mode==="edit" ? record.status!=="INACTIVE" : true);
  return <Modal title={titles[mode]} eyebrow="BẢO TRÌ ĐỊNH KỲ" onClose={onClose} busy={busy}>{loading ? <Loading/> : error && !record && id ? <ErrorBox message={error} onRetry={()=>setRetry(retry+1)}/> : generation ? <div className="ws-dialog-body"><p className="ws-alert success" role="status">{generation.created ? "Đã tạo công việc mới." : "Công việc của kỳ này đã được tạo trước đó."}</p><h3>#{generation.request.id} · {generation.request.title}</h3><p>Kế hoạch đã tự chuyển sang kỳ đến hạn tiếp theo. Tải lại hoặc mở kế hoạch để xem thời điểm mới.</p><Link className="ws-button primary" to={`/maintenance-requests/${generation.request.id}`}>Mở chi tiết công việc</Link></div> : mode==="detail" ? <div className="ws-dialog-body"><span className={`schedule-status plan-${record.status}`}>{scheduleStatuses[record.status]}</span><h3>{record.name}</h3><dl className="ws-detail-list"><div><dt>Thiết bị</dt><dd><Link to={`/devices/${record.equipmentId}`}>{record.equipmentName} · {record.equipmentCode}</Link></dd></div><div><dt>Chu kỳ</dt><dd>Mỗi {record.intervalValue} {units[record.intervalUnit]}</dd></div><div><dt>Kỳ đến hạn tiếp theo</dt><dd>{dateText(record.nextDueAt)}</dd></div><div><dt>Mẫu checklist</dt><dd>{record.templateId ? `#${record.templateId}` : "Không sử dụng"}</dd></div><div><dt>Kỹ thuật viên dự kiến</dt><dd>{record.preferredTechnicianId ? `#${record.preferredTechnicianId}` : "Chưa chọn"}</dd></div><div><dt>Người tạo</dt><dd>#{record.createdBy}</dd></div><div><dt>Ngày tạo</dt><dd>{dateText(record.createdAt)}</dd></div><div><dt>Cập nhật</dt><dd>{dateText(record.updatedAt)}</dd></div></dl><p className="schedule-description">{record.description || "Chưa có mô tả."}</p></div> : <form onSubmit={submit}><div className="ws-dialog-body">{error && <p role="alert" className="ws-alert error">{error}</p>}{!validState && <p className="ws-alert error">Trạng thái kế hoạch đã thay đổi. Hãy đóng và tải lại danh sách.</p>}<fieldset className="ws-fields mr-form" disabled={busy || !validState}>
    {editing ? <><div><label htmlFor="schedule-device-code">Mã thiết bị <span className="ws-required">*</span></label><div className="mr-code-search"><input id="schedule-device-code" required maxLength={100} readOnly={mode==="edit"} value={code} onChange={event=>{setCode(event.target.value);setDevice(null);setForm({...form,templateId:""});}}/>{mode==="create" && <button className="ws-button" type="button" disabled={!code.trim()} onClick={lookup}>Tra cứu</button>}</div>{device && <div className="mr-verified-device"><strong>{device.name}</strong><span>{device.categoryName} · {device.location || "Chưa cập nhật vị trí"}</span>{device.status==="RETIRED" && <p>Thiết bị đã thanh lý, không thể lập kế hoạch.</p>}</div>}{mode==="edit" && <small>Thiết bị không thể thay đổi sau khi tạo kế hoạch.</small>}</div>
      <label>Tên kế hoạch <span className="ws-required">*</span><input name="name" maxLength={200} required value={form.name} onChange={change}/></label>
      <div className="ws-form-grid"><label>Chu kỳ lặp <span className="ws-required">*</span><input name="intervalValue" type="number" min="1" max="10000" step="1" required value={form.intervalValue} onChange={change}/></label><label>Đơn vị<select name="intervalUnit" value={form.intervalUnit} onChange={change}>{Object.entries(units).map(([key,value])=><option key={key} value={key}>{value}</option>)}</select></label></div>
      <label>Lần đến hạn tiếp theo (giờ Việt Nam) <span className="ws-required">*</span><input name="nextDueAt" type="datetime-local" required min="1900-01-01T00:00" max="9998-12-31T23:59" value={form.nextDueAt} onChange={change}/></label>
      <label>Mẫu checklist<select name="templateId" disabled={!device || templateLoading} value={form.templateId} onChange={change}><option value="">Không sử dụng checklist</option>{record?.templateId && !templates.some(item=>item.id===record.templateId) && <option disabled value={record.templateId}>#{record.templateId} (không còn khả dụng)</option>}{templates.map(item=><option key={item.id} value={item.id}>{item.name} · {item.itemCount} hạng mục</option>)}</select><small>{templateLoading ? "Đang tải mẫu…" : "Chỉ hiển thị mẫu đang sử dụng cùng danh mục thiết bị."}</small></label>
      <label>Kỹ thuật viên dự kiến<select name="preferredTechnicianId" value={form.preferredTechnicianId} onChange={change}><option value="">Tự phân công sau</option>{record?.preferredTechnicianId && !technicians.some(item=>item.userId===record.preferredTechnicianId) && <option disabled value={record.preferredTechnicianId}>#{record.preferredTechnicianId} (không còn khả dụng)</option>}{technicians.map(item=><option key={item.userId} value={item.userId}>{item.fullName || item.userName}</option>)}</select><small>Nếu người được chọn không sẵn sàng khi sinh việc, công việc sẽ vào hàng đợi.</small></label>
      <label>Mô tả<textarea name="description" rows={3} maxLength={10000} value={form.description} onChange={change}/></label><p className="ws-inline-note">Kế hoạch đang hoạt động sẽ tự sinh công việc khi đến hạn. Khi thay đổi ngày đến hạn hoặc chu kỳ, mốc lặp sẽ được tính lại.</p>
    </> : <><h3>{record.name}</h3><p>{record.equipmentCode} · {record.equipmentName}</p>{mode==="generate" ? <><p>Chuẩn bị tạo công việc cho kỳ <strong>{dateText(record.nextDueAt)}</strong>.</p>{new Date(record.nextDueAt)>new Date() && <p className="ws-inline-note">Kỳ bảo trì chưa đến hạn. Xác nhận sẽ tạo công việc trước hạn và chuyển kế hoạch sang kỳ tiếp theo.</p>}<p className="ws-muted">Nếu kỳ này đã có công việc, hệ thống sẽ trả về công việc hiện có.</p></> : <p>{mode==="stop" ? "Ngừng kế hoạch vĩnh viễn. Không thể sửa hoặc kích hoạt lại; công việc đã tạo vẫn được giữ." : mode==="pause" ? "Tạm ngừng sinh công việc tự động. Có thể kích hoạt lại sau." : "Kích hoạt lại kế hoạch. Nếu đã quá hạn, hệ thống có thể sinh công việc ở lượt chạy tự động tiếp theo."}</p>}</>}
    </fieldset></div><div className="ws-dialog-actions"><button type="button" className="ws-button" onClick={onClose} disabled={busy}>Đóng</button><button className={`ws-button ${mode==="stop" ? "danger" : "primary"}`} disabled={busy || !validState || templateLoading || (editing && (!device || device.status==="RETIRED"))}>{busy ? "Đang xử lý…" : editing ? "Lưu kế hoạch" : mode==="generate" ? "Tạo công việc" : "Xác nhận"}</button></div></form>}</Modal>;
}
