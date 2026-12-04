import { useEffect, useRef, useState } from "react";
import { createPortal } from "react-dom";
import { Modal } from "../../components/ui/Workspace";
import "./AiSessions.css";

function ImagePreview({ file }) {
  const [url,setUrl]=useState("");
  useEffect(()=>{
    if(typeof URL.createObjectURL!=="function")return;
    const preview=URL.createObjectURL(file);setUrl(preview);
    return()=>URL.revokeObjectURL(preview);
  },[file]);
  return url ? <img src={url} alt={file.name}/> : <span>{file.name}</span>;
}

export default function AiImagePicker({ files, onChange, disabled }) {
  const input=useRef(null);
  const [error,setError]=useState("");
  function select(event){
    const selected=Array.from(event.target.files || []);event.target.value="";
    if(!selected.length)return;
    if(files.length+selected.length>5){setError("Bạn chỉ được chọn tối đa 5 ảnh. Vui lòng chọn ít ảnh hơn hoặc xóa bớt ảnh đã chọn.");return;}
    if(selected.some(file=>!["image/png","image/jpeg"].includes(file.type)||!file.size||file.size>5*1024*1024)){
      setError("Vui lòng chọn ảnh JPEG hoặc PNG, dung lượng lớn hơn 0 và tối đa 5 MB mỗi ảnh.");return;
    }
    onChange([...files,...selected]);
  }
  return <div className="ai-image-picker">
    <div className="ai-image-picker-heading"><span>Ảnh sự cố</span><small>{files.length}/5 ảnh</small></div>
    <input ref={input} type="file" aria-label="Chọn ảnh sự cố" accept="image/jpeg,image/png" multiple hidden disabled={disabled} onChange={select}/>
    <div className="ai-image-picker-grid">
      {files.map((file,index)=><figure className="ai-image-picker-item" key={`${file.name}-${file.lastModified}-${index}`}>
        <ImagePreview file={file}/>
        <button type="button" aria-label={`Xóa ảnh ${index+1}: ${file.name}`} title="Xóa ảnh" disabled={disabled} onClick={()=>onChange(files.filter((_,i)=>i!==index))}>×</button>
        <figcaption>{file.name}</figcaption>
      </figure>)}
      <button type="button" className="ai-image-picker-add" disabled={disabled} onClick={()=>input.current?.click()}>
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d="M14 3H6a3 3 0 0 0-3 3v12a3 3 0 0 0 3 3h12a3 3 0 0 0 3-3v-8M17 4h6m-3-3v6M3 17l5-5 4 4 3-3 6 6"/><circle cx="8" cy="8" r="1"/></svg>
        <span>Thêm ảnh</span><small>Tối đa 5 ảnh</small>
      </button>
    </div>
    {error && createPortal(<Modal title="Không thể thêm ảnh" eyebrow="ẢNH SỰ CỐ" onClose={()=>setError("")}>
      <div className="ws-dialog-body"><p role="alert">{error}</p></div>
      <div className="ws-dialog-actions"><button type="button" className="ws-button primary" onClick={()=>setError("")}>Đã hiểu</button></div>
    </Modal>,document.body)}
  </div>;
}
