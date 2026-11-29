import { useEffect, useState } from "react";
import { Modal } from "../../components/ui/Workspace";
import QrCodeInput from "../../components/devices/QrCodeInput";
import api from "../../api/maintenanceApi";
import deviceApi from "../../api/deviceApi";
import { loadOptions } from "../Devices/shared";
import { actionLabels, errorText } from "./shared";
import { vnDay } from "../Schedules/shared";

export default function RequestDialog({mode,row,equipmentId,onClose,onSaved}){
  const [form,setForm]=useState({title:row?.title || "",description:row?.description || "",technicianId:"",actualCause:"",resolution:"",note:"",workDate:row?.workDate && row.workDate>=vnDay() ? row.workDate : vnDay()});
  const [capacities,setCapacities]=useState([]),[creation,setCreation]=useState(null),[checkingCreation,setCheckingCreation]=useState(mode==="create");
  const [code,setCode]=useState(row?.equipmentCode || ""),[device,setDevice]=useState(null),[technicians,setTechnicians]=useState([]),[loading,setLoading]=useState(false),[busy,setBusy]=useState(false),[error,setError]=useState(""),[retry,setRetry]=useState(0);
  useEffect(()=>{
    let active=true;
    if(["assign","reassign"].includes(mode)){setLoading(true);Promise.all([loadOptions(deviceApi.technicians,{active:true,available:true}),deviceApi.dailyCapacity(form.workDate)]).then(([rows,response])=>{if(active){setTechnicians(mode==="reassign" ? rows : rows.filter(item=>item.userId!==row.technicianId));setCapacities(response.data.data);}}).catch(failure=>{if(active)setError(errorText(failure));}).finally(()=>{if(active)setLoading(false);});}
    if(mode==="create" && equipmentId){setLoading(true);deviceApi.getById(equipmentId).then(response=>{if(active){setDevice(response.data.data);setCode(response.data.data.code);}}).catch(failure=>{if(active)setError(errorText(failure));}).finally(()=>{if(active)setLoading(false);});}
    return()=>{active=false;};
  },[mode,equipmentId,row?.technicianId,retry,form.workDate]);
  useEffect(()=>{
    if(mode!=="create")return;let active=true;setCheckingCreation(true);
    api.creationAvailability().then(response=>{if(active)setCreation(response.data.data);}).catch(()=>{if(active)setCreation({allowed:false,message:"Không thể kiểm tra lịch bảo trì. Vui lòng đóng và thử lại."});}).finally(()=>{if(active)setCheckingCreation(false);});
    return()=>{active=false;};
  },[mode,retry]);
  async function lookup(rawCode=code){
    const value=rawCode.trim();setDevice(null);setError("");
    if(!value || value.length>100){setError("Mã thiết bị không hợp lệ, tối đa 100 ký tự.");return;}
    setCode(value);setBusy(true);
    try{const response=await deviceApi.lookup(value);setDevice(response.data.data);}catch(failure){setError(failure.response?.status===403 ? "Thiết bị này không thuộc sở hữu của bạn nên không thể tạo yêu cầu sửa chữa." : errorText(failure));}finally{setBusy(false);}
  }
  function change(event){setForm({...form,[event.target.name]:event.target.value});}
  async function submit(event){event.preventDefault();setError("");if(["create","edit"].includes(mode) && (!form.title.trim() || !form.description.trim())){setError("Vui lòng nhập tiêu đề và mô tả sự cố.");return;}if(mode==="create" && !device){setError("Tra cứu và xác nhận thiết bị trước khi tạo yêu cầu.");return;}setBusy(true);try{
    let response;const note=form.note.trim() || null;
    if(mode==="create")response=await api.create({equipmentId:device.id,title:form.title.trim(),description:form.description.trim()});
    else if(mode==="edit")response=await api.update(row.id,{title:form.title.trim(),description:form.description.trim()});
    else if(["start","pause"].includes(mode))response=await api.progress(row.id,{status:mode==="start" ? "IN_PROGRESS" : "ON_HOLD",note});
    else if(["assign","reassign"].includes(mode))response=await api.action(row.id,mode,{technicianId:Number(form.technicianId),note,workDate:form.workDate});
    else if(mode==="resolve")response=await api.action(row.id,"resolve",{actualCause:form.actualCause.trim(),resolution:form.resolution.trim(),note});
    else response=await api.action(row.id,mode,{note});
    onSaved(response.data.data);
  }catch(failure){setError(errorText(failure));}finally{setBusy(false);}}
  return <Modal title={mode==="create" ? "Tạo yêu cầu sửa chữa" : actionLabels[mode]} eyebrow="YÊU CẦU SỬA CHỮA" onClose={onClose} busy={busy}>{loading ? <div className="ws-dialog-body" role="status">Đang tải thông tin…</div> : <form onSubmit={submit}><div className="ws-dialog-body">{error && <div className="ws-alert error" role="alert">{error}{["assign","reassign"].includes(mode) && !technicians.length && <button type="button" className="ws-button" onClick={()=>setRetry(retry+1)}>Tải lại kỹ thuật viên</button>}</div>}{mode==="create" && checkingCreation && <p role="status">Đang kiểm tra lịch bảo trì…</p>}{mode==="create" && creation && !creation.allowed && <p className="ws-alert error" role="alert">{creation.message}</p>}<fieldset disabled={busy || (mode==="create" && (checkingCreation || !creation?.allowed))} className="ws-fields mr-form">
    {mode==="create" && <div><label htmlFor="mr-device-code">Mã thiết bị <span className="ws-required">*</span></label><div className="mr-code-search"><input id="mr-device-code" value={code} maxLength={100} required onChange={event=>{setCode(event.target.value);setDevice(null);}} placeholder="Nhập mã thiết bị"/><button type="button" className="ws-button" disabled={!code.trim()} onClick={()=>lookup()}>Tra cứu</button></div><QrCodeInput onDetected={lookup} onStart={()=>{setDevice(null);setError("");}} onBusyChange={setBusy} disabled={busy}/>{device && <div className="mr-verified-device"><strong>{device.name}</strong><span>{device.code} · {device.location || "Chưa cập nhật vị trí"}</span>{device.status==="RETIRED" && <p>Thiết bị đã thanh lý, không thể tạo yêu cầu mới.</p>}</div>}</div>}
    {["create","edit"].includes(mode) && <><label>Tiêu đề <span className="ws-required">*</span><input name="title" required maxLength={200} value={form.title} onChange={change} placeholder="Ví dụ: Máy tính không lên nguồn"/></label><label>Mô tả sự cố <span className="ws-required">*</span><textarea name="description" required maxLength={10000} rows={4} value={form.description} onChange={change} placeholder="Mô tả hiện tượng, thời điểm và các bước đã kiểm tra"/></label></>}
    {["assign","reassign"].includes(mode) && <><label>Ngày xử lý <span className="ws-required">*</span><input type="date" name="workDate" min={vnDay()} required value={form.workDate} onChange={change}/></label><label>Kỹ thuật viên sẵn sàng <span className="ws-required">*</span><select name="technicianId" value={form.technicianId} required onChange={change}><option value="">Chọn kỹ thuật viên</option>{technicians.map(item=>{const capacity=capacities.find(value=>value.userId===item.userId);return <option key={item.userId} value={item.userId} disabled={capacity?.remaining===0}>{item.fullName || item.userName} · {capacity ? capacity.used+"/4 việc trong ngày"+(capacity.remaining===0 ? " · Đã kín lịch" : "") : item.openTasks+" việc đang mở"}</option>;})}</select>{!technicians.length && <small>Chưa có kỹ thuật viên khác sẵn sàng nhận việc.</small>}</label>{technicians.length>0 && technicians.every(item=>capacities.some(capacity=>capacity.userId===item.userId && capacity.remaining===0)) && <p className="ws-alert error" role="alert">Các kỹ thuật viên đã kín lịch ngày này. Vui lòng chọn ngày khác.</p>}<p className="ws-inline-note">Tối đa 4 công việc chưa hoàn tất/ngày, tính chung bảo trì và sửa chữa. Công việc chờ user xác nhận vẫn giữ chỗ.</p></>}

    {mode==="resolve" && <><p className="ws-inline-note">Hoàn tất checklist bắt buộc trước khi báo sửa xong. Yêu cầu sẽ chuyển sang chờ xác nhận.</p><label>Nguyên nhân thực tế <span className="ws-required">*</span><textarea required name="actualCause" maxLength={10000} value={form.actualCause} onChange={change}/></label><label>Kết quả / cách xử lý <span className="ws-required">*</span><textarea required name="resolution" maxLength={10000} value={form.resolution} onChange={change}/></label></>}
    {!["create","edit"].includes(mode) && <><p className="mr-action-explanation">{({escalate:"Gửi sự cố vào hàng đợi sửa chữa để Admin hoặc kỹ thuật viên tiếp nhận.","self-resolve":"Xác nhận bạn đã tự xử lý thành công sự cố này.",accept:"Tiếp nhận và trở thành kỹ thuật viên phụ trách yêu cầu.",confirm:"Xác nhận thiết bị đã hoạt động bình thường và hoàn tất yêu cầu.",reopen:"Mở lại yêu cầu nếu thiết bị vẫn còn lỗi.",cancel:"Hủy yêu cầu sửa chữa. Vui lòng ghi rõ lý do để mọi người theo dõi.",pause:"Tạm dừng công việc hiện tại.",start:"Bắt đầu hoặc tiếp tục xử lý yêu cầu."})[mode]}</p><label>Ghi chú<textarea name="note" maxLength={2000} rows={3} value={form.note} onChange={change}/></label></>}
    </fieldset></div><div className="ws-dialog-actions"><button className="ws-button" type="button" disabled={busy} onClick={onClose}>Đóng</button><button className={`ws-button ${mode==="cancel" ? "danger" : "primary"}`} disabled={busy || (mode==="create" && (!device || device.status==="RETIRED" || checkingCreation || !creation?.allowed)) || (["assign","reassign"].includes(mode) && capacities.some(item=>item.userId===Number(form.technicianId) && item.remaining===0))}>{busy ? "Đang lưu…" : mode==="create" ? "Tạo yêu cầu" : mode==="edit" ? "Lưu nội dung" : "Xác nhận"}</button></div></form>}</Modal>;
}
