import { useEffect, useState } from "react";
import { Modal } from "../../components/ui/Workspace";
import api from "../../api/deviceApi";
import accountApi from "../../api/accountApi";
import { deviceError, loadOptions, statuses } from "./shared";

export default function DeviceDialog({mode,device,onClose,onSaved}) {
  const [form,setForm]=useState({code:device?.code || "",name:device?.name || "",description:device?.description || "",location:device?.location || "",categoryId:String(device?.categoryId || ""),status:device?.status || "ACTIVE",locationId:"",ownerId:device?.ownerId ? String(device.ownerId) : "",technicianId:""});
  const [options,setOptions]=useState({categories:[],owners:[],locations:[],technicians:[]});
  const [loading,setLoading]=useState(["create","edit","transfer"].includes(mode));
  const [busy,setBusy]=useState(false),[error,setError]=useState(""),[attempt,setAttempt]=useState(0);
  useEffect(()=>{
    if(!["create","edit","transfer"].includes(mode))return;
    let active=true;setLoading(true);setError("");
    const promise=mode==="transfer" ? loadOptions(api.locations,{active:true}).then(locations=>({categories:[],locations})) : Promise.all([loadOptions(api.categories,{active:true}),loadOptions(accountApi.list,{active:true,roleId:1}),mode==="create" ? loadOptions(api.technicians,{active:true,available:true}) : Promise.resolve([])]).then(([categories,owners,technicians])=>({categories,owners,technicians,locations:[]}));
    promise.then(value=>{if(active)setOptions(value);}).catch(failure=>{if(active)setError(deviceError(failure));}).finally(()=>{if(active)setLoading(false);});
    return ()=>{active=false;};
  },[mode,attempt]);
  const selectedOwner = options.owners?.find(item => String(item.userId) === form.ownerId);
  function change(event){setForm({...form,[event.target.name]:event.target.value});}
  async function submit(event){
    event.preventDefault();setError("");
    if(["create","edit"].includes(mode) && (!form.name.trim() || (mode==="create" && !form.code.trim()))) {setError("Vui lòng nhập đầy đủ tên và mã thiết bị.");return;}
    if (["create","edit"].includes(mode) && !selectedOwner?.apartmentId) {setError("Vui lòng gắn căn hộ cho chủ sở hữu trong phần quản lý tài khoản trước.");return;}
    setBusy(true);
    try {
      let response;
      if(["create","edit"].includes(mode)) {
        const payload={ownerId:Number(form.ownerId),name:form.name.trim(),description:form.description.trim() || null,categoryId:Number(form.categoryId)};
        response=mode==="create" ? await api.create({...payload,code:form.code.trim(),...(form.technicianId ? {technicianId:Number(form.technicianId)} : {})}) : await api.update(device.id,payload);
      } else if(mode==="status")response=await api.status(device.id,form.status);
      else if(mode==="transfer")response=await api.transfer(device.id,Number(form.locationId));
      else await api.remove(device.id);
      onSaved(mode,response?.data?.data);
    }catch(failure){setError(deviceError(failure));}finally{setBusy(false);}
  }
  const title=({create:"Thêm thiết bị",edit:"Chỉnh sửa thiết bị",status:"Cập nhật trạng thái",transfer:"Điều chuyển vị trí",delete:"Xóa thiết bị"})[mode];
  const optionError=error && (mode==="transfer" ? options.locations.length===0 : ["create","edit"].includes(mode) && options.categories.length===0);
  return <Modal title={title} eyebrow="QUẢN LÝ THIẾT BỊ" onClose={onClose} busy={busy}>{loading ? <div className="ws-dialog-body" role="status">Đang tải danh mục và thông tin…</div> : <form onSubmit={submit}><div className="ws-dialog-body">{error && <div className="ws-alert error" role="alert">{error}{optionError && <button type="button" className="ws-button" onClick={()=>setAttempt(attempt+1)}>Thử lại</button>}</div>}<fieldset disabled={busy} className="ws-fields">
    {["create","edit"].includes(mode) ? <><div className="ws-form-grid">
      <label>Mã thiết bị <span className="ws-required">*</span><input name="code" value={form.code} maxLength={100} required readOnly={mode==="edit"} className={mode==="edit" ? "ws-readonly" : ""} onChange={change}/>{mode==="edit" && <small>Mã thiết bị là duy nhất và không thể thay đổi.</small>}</label>
      <label>Tên thiết bị <span className="ws-required">*</span><input name="name" required maxLength={200} value={form.name} onChange={change}/></label>
      <label>Danh mục <span className="ws-required">*</span><select name="categoryId" required value={form.categoryId} onChange={change}><option value="">Chọn danh mục</option>{device && !options.categories.some(item=>item.id===device.categoryId) && <option value={device.categoryId} disabled>{device.categoryName} (ngừng sử dụng)</option>}{options.categories.map(item=><option key={item.id} value={item.id}>{item.name}</option>)}</select></label>
      <label>Chủ sở hữu <span className="ws-required">*</span><select name="ownerId" required value={form.ownerId} onChange={change}><option value="">Chọn chủ sở hữu</option>{device?.ownerId && !options.owners.some(item=>item.userId===device.ownerId) && <option disabled value={device.ownerId}>{device.ownerFullName || "Chủ sở hữu hiện tại"} (không hoạt động)</option>}{options.owners.map(item=><option key={item.userId} value={item.userId}>{item.fullName || item.userName} (@{item.userName})</option>)}</select></label>
      {mode==="create" && <label className="device-form-wide">Kỹ thuật viên bảo trì dự kiến<select name="technicianId" value={form.technicianId} onChange={change}><option value="">Phân công khi đến hạn</option>{options.technicians.map(item=><option key={item.userId} value={item.userId}>{item.fullName || item.userName}</option>)}</select><small>Tự tạo lịch bảo trì 6 tháng/lần. Lần đầu sau 6 tháng kể từ ngày thêm thiết bị.</small></label>}

      <label className="device-form-wide">Căn hộ<input disabled className="ws-readonly" value={selectedOwner?.apartmentName || ""} placeholder={form.ownerId ? "Chủ sở hữu chưa được gắn căn hộ" : "Chọn chủ sở hữu để xem căn hộ"}/><small>Căn hộ được tự động lấy theo chủ sở hữu và không thể sửa tại đây.</small></label>
      <label className="device-form-wide">Mô tả<textarea name="description" rows={4} maxLength={10000} value={form.description} onChange={change} placeholder="Thông tin, đặc điểm hoặc ghi chú về thiết bị"/></label>
    </div>{options.categories.length===0 && !error && <p className="ws-inline-note">Chưa có danh mục đang sử dụng. Cần tạo danh mục trước khi thêm thiết bị.</p>}</> : mode==="status" ? <label className="device-select-label">Trạng thái thiết bị<select name="status" value={form.status} onChange={change}>{Object.entries(statuses).map(([key,label])=><option key={key} value={key}>{label}</option>)}</select></label> : mode==="transfer" ? <><p className="ws-muted">Vị trí hiện tại: {device.location || "Chưa cập nhật"}</p><label className="device-select-label">Vị trí mới<select name="locationId" required value={form.locationId} onChange={change}><option value="">Chọn vị trí</option>{options.locations.map(item=><option value={item.id} key={item.id}>{item.name}</option>)}</select></label>{!options.locations.length && !error && <p>Chưa có vị trí đang hoạt động.</p>}</> : <><p className="ws-confirm-text">Xóa thiết bị <strong>{device.name}</strong> ({device.code})? Thiết bị sẽ được xóa mềm và ẩn khỏi danh sách.</p><p className="ws-muted">Lịch sử bảo trì vẫn được lưu trong hệ thống.</p></>}
    </fieldset></div><div className="ws-dialog-actions"><button className="ws-button" type="button" disabled={busy} onClick={onClose}>Hủy</button><button className={`ws-button ${mode==="delete" ? "danger" : "primary"}`} disabled={busy || optionError || (["create","edit"].includes(mode) && !options.categories.length) || (mode==="transfer" && !options.locations.length)}>{busy ? "Đang lưu…" : mode==="delete" ? "Xóa thiết bị" : mode==="create" ? "Tạo thiết bị" : "Lưu thay đổi"}</button></div></form>}</Modal>;
}
