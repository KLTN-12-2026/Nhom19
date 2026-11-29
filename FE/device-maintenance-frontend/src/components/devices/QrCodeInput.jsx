import { useEffect, useRef, useState } from "react";
import { CameraScanner, readQrImage } from "./QrScanner";

export default function QrCodeInput({onDetected,onStart,onBusyChange,disabled=false}) {
  const [camera,setCamera]=useState(false),[reading,setReading]=useState(false),[error,setError]=useState("");
  const fileRef=useRef(null),mounted=useRef(true);
  useEffect(()=>{mounted.current=true;return()=>{mounted.current=false;};},[]);
  function start(){setError("");onStart();}
  async function detect(value){
    setCamera(false);
    await onDetected(value);
  }
  async function readImage(event){
    const input=event.target,file=input.files[0];if(!file)return;
    setCamera(false);start();
    if(file.size>10*1024*1024){setError("Chọn ảnh QR không quá 10 MB.");input.value="";return;}
    setReading(true);onBusyChange(true);
    try {
      const value=await readQrImage(file);
      if(mounted.current)await detect(value);
    }catch(failure){
      if(mounted.current)setError(failure.message==="NO_QR" ? "Không tìm thấy QR trong ảnh. Chọn ảnh rõ nét, có đầy đủ mã QR." : "Không đọc được ảnh. Vui lòng chọn ảnh PNG, JPEG hoặc WebP hợp lệ.");
    }finally{
      input.value="";
      if(mounted.current){setReading(false);onBusyChange(false);}
    }
  }
  return <div className="mr-qr-picker"><div className="device-qr-actions">
    <button type="button" className="ws-button" disabled={disabled || reading} onClick={()=>{start();setCamera(value=>!value);}}>{camera ? "Đóng camera" : "Quét mã QR"}</button>
    <button type="button" className="ws-button" disabled={disabled || reading} onClick={()=>fileRef.current?.click()}>{reading ? "Đang đọc ảnh…" : "Tải ảnh QR lên"}</button>
    <input ref={fileRef} type="file" accept="image/png,image/jpeg,image/webp" aria-label="Tải ảnh QR thiết bị" className="device-file-input" onChange={readImage}/>
  </div>{error && <p className="ws-alert error" role="alert">{error}</p>}{camera && <CameraScanner onDetected={detect} onClose={()=>setCamera(false)}/>}
  <p className="ws-inline-note">Quét QR trên tem thiết bị hoặc tải ảnh QR để tự động tìm thiết bị.</p></div>;
}
