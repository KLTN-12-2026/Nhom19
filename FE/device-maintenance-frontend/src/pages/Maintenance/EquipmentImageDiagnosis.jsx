import { useEffect, useRef, useState } from "react";
import api from "../../api/aiSessionApi";
import AiImagePicker from "../AiSessions/AiImagePicker";
import { aiMessageError } from "../AiSessions/shared";
import formatAiGuidance from "../AiSessions/formatAiGuidance";
export default function EquipmentImageDiagnosis({ device, disabled, onBusyChange, onContinue, onSaved, canSend }) {
  const [files,setFiles]=useState([]),[description,setDescription]=useState("");
  const [sessionId,setSessionId]=useState(null),[result,setResult]=useState(null);
  const [busy,setBusy]=useState(false),[error,setError]=useState(""),[needsReview,setNeedsReview]=useState(false);
  const [mode,setMode]=useState(""),[resolution,setResolution]=useState(""),[resolved,setResolved]=useState(false);
  const mounted=useRef(true),pending=useRef(false);
  useEffect(()=>{mounted.current=true;return()=>{mounted.current=false;};},[]);
  function changeInput(change){change();setResult(null);setMode("");}
  async function run(action){
    if(pending.current||disabled||resolved)return;
    pending.current=true;setBusy(true);onBusyChange(true);setError("");
    try{await action();}catch(failure){if(mounted.current){setError(aiMessageError(failure));const status=failure.response?.status;if(!status||status===409||(status>=500&&![502,503,504].includes(status)))setNeedsReview(true);}}
    finally{pending.current=false;if(mounted.current){setBusy(false);onBusyChange(false);}}
  }
  function analyse(){
    if(needsReview||(!description.trim()&&!files.length))return;
    run(async()=>{
      let id=sessionId;
      if(!id){const response=await api.create(device.id);id=response.data.data.sessionId;if(mounted.current)setSessionId(id);}
      const response=await api.diagnose(id,description.trim(),files);
      if(mounted.current){setResult(response.data.data);setMode("");}
    });
  }
  return <div className="mr-image-diagnosis">
    <fieldset className="ws-fields mr-form" disabled={disabled||busy||resolved}>

      <label>Mô tả sự cố<textarea value={description} maxLength={3500} rows={4} placeholder="Thiết bị có hiện tượng gì? Bạn đã thử những bước nào?" onChange={event=>changeInput(()=>setDescription(event.target.value))}/></label>
      <AiImagePicker files={files} onChange={value=>changeInput(()=>setFiles(value))} disabled={disabled||busy||resolved}/>
    </fieldset>
    <button type="button" className="ws-button primary" disabled={disabled||busy||resolved||needsReview||(!description.trim()&&!files.length)} onClick={analyse}>{busy?"Đang xử lý…":"Phân tích sự cố bằng AI"}</button>
    {error&&<p className="ws-alert error" role="alert">{error}</p>}
    {needsReview&&sessionId&&<button type="button" className="ws-button" onClick={()=>onContinue(sessionId)}>Kiểm tra lịch sử hội thoại trước khi gửi lại</button>}
    {result&&<section className="mr-image-result"><h3>Hướng dẫn từ AI</h3><p className="ai-saved-text">{formatAiGuidance(result.guidance)}</p>
      {result.question&&<p role="status"><strong>Cần bổ sung thông tin:</strong> {result.question}</p>}
      {resolved?<p role="status">Đã ghi nhận bạn tự khắc phục thành công. Không tạo yêu cầu sửa chữa.</p>:<>
        <div className="mr-create-actions">
          <button type="button" className="ws-button" disabled={busy||disabled} onClick={()=>onContinue(sessionId)}>Bắt đầu trò chuyện với AI</button>
          <button type="button" className="ws-button" disabled={busy||disabled} onClick={()=>setMode("self")}>Đã tự xử lý được</button>
          <button type="button" className="ws-button primary" disabled={busy||disabled||!canSend||!result.ready} onClick={()=>setMode("repair")}>Gửi yêu cầu sửa chữa</button>
        </div>
        {!result.ready&&<p>Hãy bổ sung hiện tượng vào mô tả và phân tích lại trước khi gửi yêu cầu.</p>}
        {mode==="self"&&<div className="mr-outcome-review"><h3>Xác nhận tự khắc phục</h3><label>Bạn đã xử lý như thế nào?<textarea rows={3} value={resolution} maxLength={10000} disabled={busy||disabled} onChange={event=>setResolution(event.target.value)}/></label>
          <button type="button" className="ws-button primary" disabled={busy||disabled||!resolution.trim()} onClick={()=>run(async()=>{await api.selfResolve(sessionId,resolution.trim());if(mounted.current)setResolved(true);})}>Xác nhận đã tự xử lý</button></div>}
        {mode==="repair"&&<div className="mr-outcome-review"><h3>Nội dung gửi Admin</h3><p>Tiêu đề được AI rút gọn từ hướng dẫn. Mô tả sẽ giữ nguyên toàn bộ các bước hướng dẫn bên dưới.</p>
          <dl><dt>Tiêu đề yêu cầu</dt><dd>{result.title}</dd><dt>Mô tả yêu cầu</dt><dd className="ai-saved-text">{formatAiGuidance(result.guidance)}</dd></dl>
          <p>Các bước này là hướng dẫn của AI, không phải xác nhận bạn đã thực hiện.</p>
          <button type="button" className="ws-button primary" disabled={busy||disabled||!canSend||needsReview||!result.title?.trim()||!result.guidance?.trim()} onClick={()=>run(async()=>{const response=await api.sendRepair(sessionId);if(mounted.current)onSaved(response.data.data);})}>Xác nhận gửi yêu cầu</button>
        </div>}
      </>}
    </section>}
  </div>;
}
