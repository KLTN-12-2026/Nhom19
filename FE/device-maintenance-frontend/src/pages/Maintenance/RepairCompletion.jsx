import { useEffect, useState } from "react";
import api from "../../api/maintenanceApi";
import deviceApi from "../../api/deviceApi";
import ProtectedImage from "../../components/common/ProtectedImage";
import { Avatar, Modal } from "../../components/ui/Workspace";
import { dateText } from "../Devices/shared";
import { errorText } from "./shared";
import "./RepairCompletion.css";

export const ratingCriteria={quality:"Chất lượng sửa chữa",timeliness:"Thời gian xử lý",attitude:"Thái độ phục vụ",expertise:"Chuyên môn kỹ thuật"};

export function RatingStars({label,value,onChange,disabled}) {
  return <fieldset className="rc-rating-row" disabled={disabled}><legend>{label}</legend><div role="radiogroup" aria-label={label}>{[1,2,3,4,5].map(star=><label key={star} className={star<=value ? "selected" : ""}><input type="radio" name={label} aria-label={`${label}: ${star} sao`} checked={value===star} onChange={()=>onChange(star)}/><span aria-hidden="true">★</span></label>)}</div></fieldset>;
}

function RepairPhoto({requestId,item}) {
  const [url,setUrl]=useState(null),[failed,setFailed]=useState(false);
  useEffect(()=>{let active=true,objectUrl;api.download(requestId,item.id).then(response=>{if(active){objectUrl=URL.createObjectURL(new Blob([response.data],{type:item.mimeType}));setUrl(objectUrl);}}).catch(()=>{if(active)setFailed(true);});return()=>{active=false;if(objectUrl)URL.revokeObjectURL(objectUrl);};},[requestId,item.id,item.mimeType]);
  return <figure>{url ? <a href={url} target="_blank" rel="noreferrer" aria-label={`Xem ảnh ${item.fileName}`}><img src={url} alt={item.fileName} onError={()=>setFailed(true)} hidden={failed}/></a> : null}{(!url || failed) && <div className="rc-photo-placeholder">{failed ? "Không tải được ảnh" : "Đang tải ảnh…"}</div>}<figcaption>{item.fileName}<small>{dateText(item.createdAt)}</small></figcaption></figure>;
}

export default function RepairCompletion({row,onClose,onSaved}) {
  const [ratings,setRatings]=useState({quality:0,timeliness:0,attitude:0,expertise:0}),[comment,setComment]=useState(""),[condition,setCondition]=useState("working"),[busy,setBusy]=useState(false),[error,setError]=useState(""),[result,setResult]=useState(null);
  const [device,setDevice]=useState(null),[photos,setPhotos]=useState([]),[loading,setLoading]=useState(true),[loadError,setLoadError]=useState(false),[retry,setRetry]=useState(0);
  useEffect(()=>{
    let active=true;const controller=new AbortController();setLoading(true);setLoadError(false);
    async function loadPhotos(){let items=[],page=0,totalPages=1;while(page<totalPages){const response=await api.attachments(row.id,{page,size:100},controller.signal);items.push(...response.data.data);totalPages=response.data.totalPages || 0;page++;}return items.filter(item=>/^image\/(jpeg|png)$/.test(item.mimeType));}
    Promise.allSettled([deviceApi.getById(row.equipmentId,controller.signal),loadPhotos()]).then(([equipment,images])=>{if(!active)return;if(equipment.status==="fulfilled")setDevice(equipment.value.data.data);if(images.status==="fulfilled")setPhotos(images.value);setLoadError(equipment.status==="rejected" || images.status==="rejected");setLoading(false);});
    return()=>{active=false;controller.abort();};
  },[row.id,row.equipmentId,retry]);
  const average=Object.values(ratings).reduce((sum,value)=>sum+value,0)/4,ready=Object.values(ratings).every(Boolean);
  function finish(){if(result.skipped)onSaved(result.row,false,false);else onSaved(result.row,result.reopened);}
  async function submit(event,skip=false){
    event.preventDefault();if(busy || result)return;setError("");
    if(condition==="working" && !skip && !ready){setError("Vui lòng đánh giá đủ 4 tiêu chí trước khi gửi đánh giá.");return;}
    if(condition==="faulty" && !comment.trim()){setError("Vui lòng mô tả lỗi còn gặp để kỹ thuật viên kiểm tra lại.");return;}
    if(condition==="faulty" && comment.length>2000){setError("Mô tả lỗi tối đa 2000 ký tự. Vui lòng rút gọn nội dung.");return;}
    setBusy(true);
    try{const response=condition==="working" ? skip ? await api.action(row.id,"confirm",{note:null}) : await api.completeWithFeedback(row.id,{...ratings,comment:comment.trim() || null}) : await api.action(row.id,"reopen",{note:comment.trim()});setResult({row:response.data.data,reopened:condition==="faulty",skipped:skip});}
    catch(failure){setError(failure.response?.status===409 ? "Yêu cầu đã thay đổi trạng thái. Vui lòng quay lại và tải lại yêu cầu trước khi xác nhận." : errorText(failure));}
    finally{setBusy(false);}
  }
  return <main className="rc-page"><button type="button" className="rc-back" onClick={onClose} disabled={busy || Boolean(result)}>‹ Quay lại chi tiết yêu cầu</button><article className="rc-card"><header className="rc-heading"><div><span className="ws-eyebrow">YÊU CẦU #{row.id} · XÁC NHẬN KẾT QUẢ</span><h1>Kết quả sửa chữa thiết bị</h1><p>Kiểm tra kết quả và đánh giá chất lượng dịch vụ.</p></div><span className="mr-status state-RESOLVED">Chờ xác nhận</span></header>
    <section className="rc-device"><div className="rc-device-identity"><ProtectedImage src={device?.imageUrl} alt={row.equipmentName} className="rc-device-image" fallback={<span className="rc-device-placeholder" aria-hidden="true">▧</span>}/><div><h2>{row.equipmentName}</h2><p>Mã thiết bị: {row.equipmentCode}</p><p>{device?.location || "Vị trí chưa cập nhật"}</p></div></div><dl><div><dt>Loại yêu cầu</dt><dd>{row.requestType==="PREVENTIVE" ? "Bảo trì định kỳ" : "Sửa chữa sự cố"}</dd></div><div><dt>Ngày hẹn xử lý</dt><dd>{row.workDate ? row.workDate.split("-").reverse().join("/") : "Chưa cập nhật"}</dd></div><div><dt>Thời gian tiếp nhận</dt><dd>{dateText(row.acceptedAt)}</dd></div><div><dt>Thời gian sửa xong</dt><dd>{dateText(row.resolvedAt)}</dd></div></dl></section>
    <div className="rc-technician"><Avatar name={row.technicianFullName}/><div><strong>{row.technicianFullName || "Kỹ thuật viên phụ trách"}</strong><span>Kỹ thuật viên thực hiện</span></div></div>
    <section className="rc-section"><h2>Báo cáo kết quả sửa chữa</h2>{[["Sự cố ban đầu",row.description],["Nguyên nhân thực tế",row.actualCause],["Phương án xử lý",row.resolution]].map(([label,value])=><div className="rc-report" key={label}><h3>{label}</h3><p>{value || "Chưa cập nhật"}</p></div>)}<p className="rc-result-note">✓ Kỹ thuật viên đã báo sửa xong. Vui lòng kiểm tra lại thiết bị.</p><h3>Hình ảnh sửa chữa</h3>{loading ? <p role="status" className="ws-muted">Đang tải thông tin và ảnh…</p> : <>{loadError && <p className="rc-load-error" role="alert">Một số thông tin chưa tải được. <button type="button" onClick={()=>setRetry(value=>value+1)}>Thử lại</button></p>}{photos.length ? <div className="rc-photos">{photos.map(item=><RepairPhoto key={item.id} requestId={row.id} item={item}/>)}</div> : !loadError && <p className="ws-muted">Chưa có ảnh được đính kèm.</p>}</>}</section>
    <section className="rc-section"><h2>Tiến trình xử lý</h2><ol className="rc-timeline">{[["Gửi yêu cầu",row.createdAt],["Tiếp nhận yêu cầu",row.acceptedAt],["Bắt đầu sửa chữa",row.startedAt],["Hoàn thành sửa chữa",row.resolvedAt],["Chờ bạn xác nhận",null]].map(([label,date],index)=><li key={label} className={index===4 ? "pending" : date ? "done" : ""}><span aria-hidden="true">{index===4 ? "○" : date ? "✓" : "·"}</span><strong>{label}</strong><time>{index===4 ? "Hiện tại" : date ? dateText(date) : "Chưa ghi nhận"}</time></li>)}</ol></section>
    <form onSubmit={submit}><fieldset disabled={busy || Boolean(result)} className="rc-form-fields"><section className="rc-section"><h2>Xác nhận tình trạng thiết bị</h2><label className="rc-condition"><input type="radio" name="condition" value="working" checked={condition==="working"} onChange={()=>{setCondition("working");setError("");}}/>Thiết bị hoạt động bình thường</label><label className="rc-condition"><input type="radio" name="condition" value="faulty" checked={condition==="faulty"} onChange={()=>{setCondition("faulty");setError("");}}/>Thiết bị vẫn còn lỗi / chưa xử lý xong</label></section>
    {condition==="working" && <section className="rc-section"><h2>Đánh giá chất lượng dịch vụ</h2><div className="rc-score" aria-live="polite"><strong>{average.toFixed(1)}<small>/5</small></strong><p>{ready ? "Điểm trung bình từ 4 tiêu chí" : "Chọn số sao cho từng tiêu chí bên dưới"}</p></div>{Object.entries(ratingCriteria).map(([key,label])=><RatingStars key={key} label={label} value={ratings[key]} onChange={value=>setRatings({...ratings,[key]:value})} disabled={busy || Boolean(result)}/>)}</section>}
    <label className="rc-comment">{condition==="working" ? "Nhận xét và góp ý (không bắt buộc)" : "Mô tả lỗi còn gặp"}<textarea rows={4} maxLength={condition==="working" ? 5000 : 2000} value={comment} onChange={event=>setComment(event.target.value)} placeholder={condition==="working" ? "Chia sẻ trải nghiệm của bạn về chất lượng sửa chữa và kỹ thuật viên…" : "Mô tả hiện tượng thiết bị vẫn còn gặp sau khi sửa chữa…"}/><small>{comment.length}/{condition==="working" ? 5000 : 2000} ký tự</small></label>
    {error && <p className="ws-alert error" role="alert">{error}</p>}<div className="rc-actions"><button type="submit" className="ws-button primary" disabled={busy || Boolean(result)}>{busy ? "Đang gửi…" : condition==="working" ? "Xác nhận hoàn tất và gửi đánh giá" : "Gửi phản hồi và mở lại yêu cầu"}</button>{condition==="working" && <button type="button" className="ws-button" onClick={event=>submit(event,true)} disabled={busy || Boolean(result)}>Xác nhận hoàn tất · Đánh giá sau</button>}<button type="button" className="rc-back" onClick={onClose} disabled={busy || Boolean(result)}>Quay lại kiểm tra</button></div></fieldset></form>
  </article>{result && <Modal title={result.reopened ? "Đã mở lại yêu cầu" : "Hoàn tất sửa chữa thành công"} eyebrow="XÁC NHẬN KẾT QUẢ" onClose={finish}><div className="ws-dialog-body rc-success"><span aria-hidden="true">✓</span><p>{result.reopened ? "Phản hồi đã được gửi để kỹ thuật viên tiếp tục kiểm tra thiết bị." : result.skipped ? "Yêu cầu đã hoàn tất. Bạn có thể gửi đánh giá sau tại mục Đánh giá trong chi tiết yêu cầu." : "Cảm ơn bạn! Đánh giá đã được lưu và yêu cầu đã hoàn tất."}</p></div><div className="ws-dialog-actions"><button type="button" className="ws-button primary" onClick={finish}>Về chi tiết yêu cầu</button></div></Modal>}</main>;
}
