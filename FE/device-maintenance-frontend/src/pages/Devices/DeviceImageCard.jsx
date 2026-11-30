import { useState } from "react";
import { createPortal } from "react-dom";
import ImageUpload from "../../components/common/ImageUpload";
import ProtectedImage from "../../components/common/ProtectedImage";
import { Modal } from "../../components/ui/Workspace";
import api from "../../api/deviceApi";
import "./DeviceImageCard.css";

function ImageIcon({ camera = false }) {
  return <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    {camera ? <><path d="M8 5 9.5 3h5L16 5h4a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2h4Z"/><circle cx="12" cy="13" r="4"/></>
      : <><rect x="3" y="3" width="18" height="18" rx="3"/><circle cx="8" cy="8" r="1.5"/><path d="m21 15-5-5L5 21"/></>}
  </svg>;
}

export default function DeviceImageCard({ device, admin, onUploaded }) {
  const [expanded,setExpanded]=useState(false);
  const hasImage=Boolean(device.imageUrl);
  const alt=`Ảnh thiết bị ${device.name}`;
  return <>
    <section className={`device-image-card${hasImage ? "" : " is-empty"}`} aria-label="Ảnh thiết bị">
      <div className="device-image-frame">
        {hasImage ? <button type="button" className="device-image-view" aria-label={`Xem ảnh lớn của ${device.name}`} title="Xem ảnh lớn" onClick={()=>setExpanded(true)}>
          <ProtectedImage src={device.imageUrl} alt={alt} fallback={<span className="device-image-placeholder"><ImageIcon/><span>Chưa tải được ảnh</span></span>}/>
          <span className="device-image-zoom" aria-hidden="true">Xem ảnh lớn</span>
        </button> : !admin && <div className="device-image-placeholder"><ImageIcon/><span>Chưa có ảnh thiết bị</span></div>}
      </div>
      {admin && <ImageUpload variant="device" label={hasImage ? "Đổi ảnh thiết bị" : "Thêm ảnh thiết bị"} upload={file=>api.uploadImage(device.id,file)} onUploaded={onUploaded}>
        <ImageIcon camera={hasImage}/>{!hasImage && <span>Thêm ảnh thiết bị</span>}
      </ImageUpload>}
    </section>
    {expanded && createPortal(<Modal title={device.name} eyebrow="ẢNH THIẾT BỊ" onClose={()=>setExpanded(false)}>
      <div className="device-image-lightbox"><ProtectedImage src={device.imageUrl} alt={alt} fallback={<p role="status">Chưa tải được ảnh thiết bị.</p>}/></div>
    </Modal>,document.body)}
  </>;
}
