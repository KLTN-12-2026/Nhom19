import { useEffect, useState } from "react";
import { Modal } from "../../components/ui/Workspace";
import api from "../../api/maintenanceApi";
import deviceApi from "../../api/deviceApi";
import { loadOptions } from "../Devices/shared";
import { actionLabels, errorText } from "./shared";
import { vnDay } from "../Schedules/shared";

export default function RequestDialog({mode,row,onClose,onSaved}){
  const [form,setForm]=useState({title:row?.title || "",description:row?.description || "",technicianId:"",actualCause:"",resolution:"",note:"",workDate:row?.workDate && row.workDate>=vnDay() ? row.workDate : vnDay()});
  const [capacities,setCapacities]=useState([]);
  const [evidence,setEvidence]=useState(null),[evidenceUrl,setEvidenceUrl]=useState(""),[evidenceError,setEvidenceError]=useState(""),[evidenceUploaded,setEvidenceUploaded]=useState(false);
  useEffect(()=>{
    if(!evidence){setEvidenceUrl("");return;}
    const url=URL.createObjectURL(evidence);setEvidenceUrl(url);
    return()=>URL.revokeObjectURL(url);
  },[evidence]);
  const [technicians,setTechnicians]=useState([]),[loading,setLoading]=useState(false),[busy,setBusy]=useState(false),[error,setError]=useState(""),[retry,setRetry]=useState(0);
  useEffect(()=>{
    let active=true;
    if(["assign","reassign"].includes(mode)){setLoading(true);Promise.all([loadOptions(deviceApi.technicians,{active:true,available:true}),deviceApi.dailyCapacity(form.workDate)]).then(([rows,response])=>{if(active){setTechnicians(mode==="reassign" ? rows : rows.filter(item=>item.userId!==row.technicianId));setCapacities(response.data.data);}}).catch(failure=>{if(active)setError(errorText(failure));}).finally(()=>{if(active)setLoading(false);});}
    return()=>{active=false;};
  },[mode,row?.technicianId,retry,form.workDate]);
  function change(event){setForm({...form,[event.target.name]:event.target.value});}
  function chooseEvidence(event){
    const file=event.target.files?.[0];event.target.value="";
    if(!file)return;
    if(!["image/png","image/jpeg"].includes(file.type) || !/\.(png|jpe?g)$/i.test(file.name) || !file.size || file.size>10*1024*1024){
      setEvidenceError("Vui lòng chọn một ảnh PNG/JPEG, dung lượng lớn hơn 0 và tối đa 10 MB.");return;
    }
    setEvidence(file);setEvidenceError("");setError("");
  }
  async function submit(event){event.preventDefault();if(busy)return;setError("");if(mode==="resolve" && evidenceError)return;if(mode==="edit" && (!form.title.trim() || !form.description.trim())){setError("Vui lòng nhập tiêu đề và mô tả sự cố.");return;}setBusy(true);try{
    let response;const note=form.note.trim() || null;
    if(mode==="edit")response=await api.update(row.id,{title:form.title.trim(),description:form.description.trim()});
    else if(["start","pause"].includes(mode))response=await api.progress(row.id,{status:mode==="start" ? "IN_PROGRESS" : "ON_HOLD",note});
    else if(["assign","reassign"].includes(mode))response=await api.action(row.id,mode,{technicianId:Number(form.technicianId),note,workDate:form.workDate});
    else if(mode==="resolve"){
      if(evidence && !evidenceUploaded){
        try{await api.upload(row.id,evidence);setEvidenceUploaded(true);}
        catch(failure){setError(`Không tải được ảnh bằng chứng. Báo cáo chưa được gửi. ${errorText(failure)}`);return;}
      }
      response=await api.action(row.id,"resolve",{actualCause:form.actualCause.trim(),resolution:form.resolution.trim(),note});
    }
    else response=await api.action(row.id,mode,{note});
    onSaved(response.data.data);
  }catch(failure){setError(errorText(failure));}finally{setBusy(false);}}
  return <Modal title={actionLabels[mode]} eyebrow="YÊU CẦU SỬA CHỮA" onClose={onClose} busy={busy}>{loading ? <div className="ws-dialog-body" role="status">Đang tải thông tin…</div> : <form onSubmit={submit}><div className="ws-dialog-body">{error && <div className="ws-alert error" role="alert">{error}{["assign","reassign"].includes(mode) && !technicians.length && <button type="button" className="ws-button" onClick={()=>setRetry(retry+1)}>Tải lại kỹ thuật viên</button>}</div>}<fieldset disabled={busy} className="ws-fields mr-form">
    {mode==="edit" && <><label>Tiêu đề <span className="ws-required">*</span><input name="title" required maxLength={200} value={form.title} onChange={change} placeholder="Ví dụ: Máy tính không lên nguồn"/></label><label>Mô tả sự cố <span className="ws-required">*</span><textarea name="description" required maxLength={10000} rows={4} value={form.description} onChange={change} placeholder="Mô tả hiện tượng, thời điểm và các bước đã kiểm tra"/></label></>}
    {["assign","reassign"].includes(mode) && <><label>Ngày xử lý <span className="ws-required">*</span><input type="date" name="workDate" min={vnDay()} required value={form.workDate} onChange={change}/></label><label>Kỹ thuật viên sẵn sàng <span className="ws-required">*</span><select name="technicianId" value={form.technicianId} required onChange={change}><option value="">Chọn kỹ thuật viên</option>{technicians.map(item=>{const capacity=capacities.find(value=>value.userId===item.userId);return <option key={item.userId} value={item.userId} disabled={capacity?.remaining===0}>{item.fullName || item.userName} · {capacity ? capacity.used+"/4 việc trong ngày"+(capacity.remaining===0 ? " · Đã kín lịch" : "") : item.openTasks+" việc đang mở"}</option>;})}</select>{!technicians.length && <small>Chưa có kỹ thuật viên khác sẵn sàng nhận việc.</small>}</label>{technicians.length>0 && technicians.every(item=>capacities.some(capacity=>capacity.userId===item.userId && capacity.remaining===0)) && <p className="ws-alert error" role="alert">Các kỹ thuật viên đã kín lịch ngày này. Vui lòng chọn ngày khác.</p>}<p className="ws-inline-note">Tối đa 4 công việc chưa hoàn tất/ngày, tính chung bảo trì và sửa chữa. Công việc chờ user xác nhận vẫn giữ chỗ.</p></>}

    {mode==="resolve" && <><p className="ws-inline-note">Ghi rõ nguyên nhân và kết quả sửa chữa. Yêu cầu sẽ chuyển sang chờ xác nhận.</p><label>Nguyên nhân thực tế <span className="ws-required">*</span><textarea required name="actualCause" maxLength={10000} value={form.actualCause} onChange={change}/></label><label>Kết quả / cách xử lý <span className="ws-required">*</span><textarea required name="resolution" maxLength={10000} value={form.resolution} onChange={change}/></label></>}
    {mode==="resolve" && <div className="mr-evidence">
      <label>Ảnh bằng chứng sửa chữa<input type="file" accept="image/png,image/jpeg" onChange={chooseEvidence} disabled={evidenceUploaded}/></label>
      <p className="ws-muted">Đính kèm 1 ảnh kết quả sửa chữa (PNG/JPEG, tối đa 10 MB). Ảnh được lưu cùng yêu cầu để xem lại khi xác nhận.</p>
      {evidenceError && <p className="ws-alert error" role="alert">{evidenceError}<button type="button" className="ws-button" onClick={()=>setEvidenceError("")}>Bỏ qua ảnh vừa chọn</button></p>}
      {evidence && <figure className="mr-evidence-preview">{evidenceUrl && <img src={evidenceUrl} alt="Ảnh bằng chứng sửa chữa đã chọn"/>}<figcaption>{evidence.name}</figcaption>{!evidenceUploaded && <button type="button" className="ws-button" onClick={()=>{setEvidence(null);setEvidenceError("");}}>Bỏ ảnh</button>}</figure>}
      {evidenceUploaded && <p role="status">Ảnh đã được lưu vào tệp đính kèm của yêu cầu. Bạn có thể gửi lại báo cáo mà không cần tải lại ảnh.</p>}
    </div>}
    {mode!=="edit" && <><p className="mr-action-explanation">{({escalate:"Gửi sự cố vào hàng đợi sửa chữa để Admin hoặc kỹ thuật viên tiếp nhận.","self-resolve":"Xác nhận bạn đã tự xử lý thành công sự cố này.",accept:"Tiếp nhận và trở thành kỹ thuật viên phụ trách yêu cầu.",confirm:"Xác nhận thiết bị đã hoạt động bình thường và hoàn tất yêu cầu.",reopen:"Mở lại yêu cầu nếu thiết bị vẫn còn lỗi.",cancel:"Hủy yêu cầu sửa chữa. Vui lòng ghi rõ lý do để mọi người theo dõi.",pause:"Tạm dừng công việc hiện tại.",start:"Bắt đầu hoặc tiếp tục xử lý yêu cầu."})[mode]}</p><label>Ghi chú<textarea name="note" maxLength={2000} rows={3} value={form.note} onChange={change}/></label></>}
    </fieldset></div><div className="ws-dialog-actions"><button className="ws-button" type="button" disabled={busy} onClick={onClose}>Đóng</button><button className={`ws-button ${mode==="cancel" ? "danger" : "primary"}`} disabled={busy || (["assign","reassign"].includes(mode) && capacities.some(item=>item.userId===Number(form.technicianId) && item.remaining===0))}>{busy ? "Đang lưu…" : mode==="edit" ? "Lưu nội dung" : "Xác nhận"}</button></div></form>}</Modal>;
}
