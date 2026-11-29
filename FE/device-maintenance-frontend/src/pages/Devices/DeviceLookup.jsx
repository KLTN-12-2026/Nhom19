import { useEffect, useRef, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { CameraScanner, readQrImage } from "../../components/devices/QrScanner";
import api from "../../api/deviceApi";
import { PageHeading } from "../../components/ui/Workspace";
import { DeviceStatus, deviceError } from "./shared";
import "./Devices.css";

export default function DeviceLookup() {
  const [params,setParams]=useSearchParams();const [code,setCode]=useState(params.get("code") || "");
  const [device,setDevice]=useState(null),[loading,setLoading]=useState(false),[error,setError]=useState(""),[camera,setCamera]=useState(false),[reading,setReading]=useState(false);
  const controllerRef=useRef(null),fileRef=useRef(null),mounted=useRef(true),imageSequence=useRef(0);
  useEffect(()=>{mounted.current=true;return()=>{mounted.current=false;controllerRef.current?.abort();};},[]);
  async function lookup(rawCode){
    const value=rawCode.trim();setCamera(false);setError("");setDevice(null);
    controllerRef.current?.abort();
    if(!value || value.length>100){setError("Nhập mã thiết bị hợp lệ, tối đa 100 ký tự.");setLoading(false);return;}
    const controller=new AbortController();controllerRef.current=controller;setLoading(true);setCode(value);setParams({code:value},{replace:true});
    try {const response=await api.lookup(value,controller.signal);if(mounted.current && !controller.signal.aborted)setDevice(response.data.data);}
    catch(failure){if(mounted.current && !controller.signal.aborted)setError(deviceError(failure));}
    finally{if(mounted.current && !controller.signal.aborted)setLoading(false);}
  }
  async function readImage(event){
    const input=event.target,file=input.files[0];if(!file)return;setCamera(false);setError("");
    if(file.size>10*1024*1024){setError("Chọn ảnh QR không quá 10 MB.");event.target.value="";return;}
    const sequence=++imageSequence.current;setReading(true);
    try {
      const value=await readQrImage(file);
      if(!mounted.current || imageSequence.current!==sequence)return;
      await lookup(value);
    }catch(failure){if(mounted.current && imageSequence.current===sequence)setError(failure.message==="NO_QR" ? "Không tìm thấy QR trong ảnh. Chọn ảnh rõ nét, có đầy đủ mã QR." : "Không đọc được ảnh. Vui lòng chọn ảnh PNG, JPEG hoặc WebP hợp lệ.");}
    finally{if(mounted.current && imageSequence.current===sequence){setReading(false);input.value="";}}
  }
  return <><PageHeading eyebrow="TRA CỨU NHANH" title="Tra cứu thiết bị" description="Nhập mã thiết bị hoặc quét QR để xem đúng thông tin tài sản."/>
    <div className="device-lookup-grid"><section className="ws-card device-lookup-form"><span className="device-lookup-icon">▤</span><h2>Tìm thiết bị bằng mã hoặc QR</h2><p>Mã được in trên tem tài sản hoặc mã QR gắn trên thiết bị.</p><form onSubmit={event=>{event.preventDefault();lookup(code);}}><label htmlFor="device-code">Mã thiết bị</label><div className="device-code-input"><input id="device-code" value={code} maxLength={100} required placeholder="Ví dụ: PC-032" onChange={event=>setCode(event.target.value)} disabled={loading || reading}/><button className="ws-button primary" disabled={loading || reading}>{loading ? "Đang tìm…" : "Tra cứu"}</button></div></form><div className="device-lookup-separator"><span>hoặc sử dụng mã QR</span></div><div className="device-qr-actions"><button className="ws-button" onClick={()=>{setCamera(!camera);setError("");}} disabled={loading || reading}>{camera ? "Đóng camera" : "Quét bằng camera"}</button><button className="ws-button" onClick={()=>fileRef.current?.click()} disabled={loading || reading}>{reading ? "Đang đọc ảnh…" : "Chọn ảnh QR"}</button><input ref={fileRef} type="file" accept="image/png,image/jpeg,image/webp" aria-label="Chọn ảnh QR thiết bị" className="device-file-input" onChange={readImage}/></div>{camera && <CameraScanner onClose={()=>setCamera(false)} onDetected={lookup}/>}</section>
      <section className="ws-card device-lookup-result" aria-live="polite">{loading ? <div className="ws-empty" role="status">Đang tra cứu thiết bị…</div> : error ? <div className="ws-empty" role="alert"><h2>Chưa tìm được thiết bị</h2><p>{error}</p></div> : device ? <><div className="device-result-heading"><span className="device-symbol">▤</span><DeviceStatus value={device.status}/></div><span className="device-result-code">{device.code}</span><h2>{device.name}</h2><dl className="ws-detail-list"><div><dt>Danh mục</dt><dd>{device.categoryName}</dd></div><div><dt>Vị trí</dt><dd>{device.location || "Chưa cập nhật"}</dd></div><div><dt>Chủ sở hữu</dt><dd>{device.ownerFullName || "Chưa gán chủ sở hữu"}</dd></div></dl><p className="device-result-description">{device.description || "Chưa có mô tả thiết bị."}</p><Link className="ws-button primary" to={`/devices/${device.id}`}>Xem chi tiết thiết bị</Link></> : <div className="ws-empty"><span className="device-empty-qr" aria-hidden="true">⌗</span><h2>Sẵn sàng tra cứu</h2><p>Thông tin thiết bị sẽ xuất hiện tại đây sau khi nhập mã hoặc quét QR thành công.</p></div>}</section></div>
  </>;
}
