import { useEffect, useRef, useState } from "react";
import jsQR from "jsqr";
import "../../pages/Devices/Devices.css";

export async function readQrImage(file) {
  const url=URL.createObjectURL(file);
  try {
    const image=new Image();image.src=url;await image.decode();
    const scale=Math.min(1,2400/Math.max(image.naturalWidth,image.naturalHeight));
    const canvas=document.createElement("canvas");
    canvas.width=Math.max(1,Math.round(image.naturalWidth*scale));canvas.height=Math.max(1,Math.round(image.naturalHeight*scale));
    const context=canvas.getContext("2d",{willReadFrequently:true});
    if(!context)throw new Error("UNSUPPORTED");
    context.drawImage(image,0,0,canvas.width,canvas.height);
    const pixels=context.getImageData(0,0,canvas.width,canvas.height),result=jsQR(pixels.data,pixels.width,pixels.height);
    if(!result?.data)throw new Error("NO_QR");
    return result.data;
  }finally{URL.revokeObjectURL(url);}
}

function cameraError(failure) {
  if(window.isSecureContext===false)return "Camera trực tiếp cần HTTPS. Nếu mở bằng địa chỉ IP nội bộ trên điện thoại, hãy dùng đường dẫn HTTPS của website.";
  if(failure.name==="NotAllowedError" || failure.name==="SecurityError")return "Camera đang bị chặn. Mở cài đặt quyền của trang bên cạnh thanh địa chỉ → Camera → Cho phép, kiểm tra quyền camera của trình duyệt trong cài đặt máy, rồi bấm Thử lại camera.";
  if(failure.name==="NotFoundError")return "Không tìm thấy camera trên thiết bị. Hãy kết nối camera hoặc chọn ảnh QR.";
  if(failure.name==="NotReadableError" || failure.name==="AbortError")return "Không mở được camera. Hãy đóng ứng dụng khác đang dùng camera rồi thử lại.";
  return "Trình duyệt không mở được camera. Hãy dùng Chrome hoặc Safari, hoặc chọn ảnh QR để tra cứu.";
}

export function CameraScanner({onDetected,onClose}) {
  const videoRef=useRef(null),detectedRef=useRef(onDetected);
  detectedRef.current=onDetected;
  const [error,setError]=useState(""),[ready,setReady]=useState(false),[attempt,setAttempt]=useState(0);
  useEffect(()=>{
    let active=true,stream,frame,last=0;
    async function start(){
      setError("");setReady(false);
      try {
        if(window.isSecureContext===false || !navigator.mediaDevices?.getUserMedia)throw new Error("UNSUPPORTED");
        stream=await navigator.mediaDevices.getUserMedia({video:{facingMode:{ideal:"environment"},width:{ideal:1280}},audio:false});
        if(!active){stream.getTracks().forEach(track=>track.stop());return;}
        videoRef.current.srcObject=stream;await videoRef.current.play();if(!active)return;setReady(true);
        const canvas=document.createElement("canvas"),context=canvas.getContext("2d",{willReadFrequently:true});
        if(!context)throw new Error("UNSUPPORTED");
        function scan(time){
          if(!active)return;
          const video=videoRef.current;
          if(video?.readyState>=2 && video.videoWidth>0 && time-last>180){
            last=time;const scale=Math.min(1,960/video.videoWidth);canvas.width=Math.floor(video.videoWidth*scale);canvas.height=Math.floor(video.videoHeight*scale);
            context.drawImage(video,0,0,canvas.width,canvas.height);
            const image=context.getImageData(0,0,canvas.width,canvas.height),code=jsQR(image.data,image.width,image.height);
            if(code?.data){active=false;stream.getTracks().forEach(track=>track.stop());detectedRef.current(code.data);return;}
          }
          frame=requestAnimationFrame(scan);
        }
        frame=requestAnimationFrame(scan);
      }catch(failure){stream?.getTracks().forEach(track=>track.stop());if(active)setError(cameraError(failure));}
    }
    start();return()=>{active=false;cancelAnimationFrame(frame);stream?.getTracks().forEach(track=>track.stop());};
  },[attempt]);
  return <div className="device-camera"><div className="device-camera-header"><strong>Quét QR thiết bị</strong><button type="button" className="ws-button" onClick={onClose}>Dừng camera</button></div><div className="device-video-wrap" hidden={Boolean(error)}><video ref={videoRef} autoPlay muted playsInline aria-label="Camera quét mã QR"/><span className="device-scan-frame"/></div>{error ? <><p className="ws-alert error" role="alert">{error}</p><button type="button" className="ws-button primary" onClick={()=>setAttempt(value=>value+1)}>Thử lại camera</button></> : <p role="status">{ready ? "Đặt mã QR vào giữa khung hình." : "Đang mở camera… Hãy chọn Cho phép khi trình duyệt hỏi quyền camera."}</p>}</div>;
}
