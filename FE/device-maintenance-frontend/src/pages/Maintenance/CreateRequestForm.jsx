import { useEffect, useRef, useState } from "react";
import EquipmentImageDiagnosis from "./EquipmentImageDiagnosis";
import "../AiSessions/AiSessions.css";
import QrCodeInput from "../../components/devices/QrCodeInput";
import api from "../../api/maintenanceApi";
import deviceApi from "../../api/deviceApi";
import { DeviceStatus } from "../Devices/shared";
import { errorText } from "./shared";


export default function CreateRequestForm({ equipmentId, onCancel, onSaved, onStartAi }) {
  const [code, setCode] = useState("");
  const [device, setDevice] = useState(null);
  const [creation, setCreation] = useState(null);
  const [checking, setChecking] = useState(true);
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState("");
  const [readingQr, setReadingQr] = useState(false);
  const [error, setError] = useState("");
  const [retry, setRetry] = useState(0);
  const lookupController = useRef(null);
  const mounted = useRef(true);
  const busy = loading || !!saving || readingQr;

  useEffect(() => {
    mounted.current = true;
    return () => { mounted.current = false; lookupController.current?.abort(); };
  }, []);

  useEffect(() => {
    let active = true;
    setChecking(true);
    api.creationAvailability().then(response => {
      if (active) setCreation(response.data.data);
    }).catch(() => {
      if (active) setCreation({ allowed: false, failed: true, message: "Không thể kiểm tra lịch bảo trì. Vui lòng thử lại." });
    }).finally(() => { if (active) setChecking(false); });
    return () => { active = false; };
  }, [retry]);

  useEffect(() => {
    if (!equipmentId) return;
    const controller = new AbortController();
    lookupController.current?.abort();
    lookupController.current = controller;
    setDevice(null);
    setLoading(true);
    setError("");
    deviceApi.getById(equipmentId, controller.signal).then(response => {
      if (!controller.signal.aborted) { setDevice(response.data.data); setCode(response.data.data.code); }
    }).catch(failure => {
      if (!controller.signal.aborted) setError(errorText(failure));
    }).finally(() => { if (!controller.signal.aborted) setLoading(false); });
    return () => controller.abort();
  }, [equipmentId]);

  async function lookup(rawCode = code) {
    lookupController.current?.abort();
    setDevice(null);
    setError("");
    const value = rawCode.trim();
    if (!value || value.length > 100) { setError("Mã thiết bị không hợp lệ, tối đa 100 ký tự."); return; }
    const controller = new AbortController();
    lookupController.current = controller;
    setCode(value);
    setLoading(true);
    try {
      const response = await deviceApi.lookup(value, controller.signal);
      if (mounted.current && !controller.signal.aborted) setDevice(response.data.data);
    } catch (failure) {
      if (mounted.current && !controller.signal.aborted) setError(failure.response?.status === 403
        ? "Thiết bị này không thuộc sở hữu của bạn nên không thể tạo yêu cầu sửa chữa." : errorText(failure));
    } finally {
      if (mounted.current && !controller.signal.aborted) setLoading(false);
    }
  }

  return <form className="mr-create-form" aria-label="Tạo yêu cầu sửa chữa" onSubmit={event => event.preventDefault()}>
    {error && <p className="ws-alert error" role="alert">{error}</p>}
    <section className="ws-card mr-create-section">
      <h2>Xác nhận thiết bị</h2>
      <p>Nhập mã trên tem thiết bị hoặc quét QR để chọn đúng thiết bị gặp sự cố.</p>
      <fieldset className="ws-fields mr-form" disabled={busy}>
        <div><label htmlFor="mr-device-code">Mã thiết bị <span className="ws-required">*</span></label>
          <div className="mr-code-search"><input id="mr-device-code" value={code} maxLength={100}
            onChange={event => { lookupController.current?.abort(); setCode(event.target.value); setDevice(null); setLoading(false); }} placeholder="Nhập mã thiết bị"/>
            <button type="button" className="ws-button" disabled={!code.trim()} onClick={() => lookup()}>Tra cứu</button></div>
          <QrCodeInput onDetected={lookup} onStart={() => { setDevice(null); setError(""); }} onBusyChange={setReadingQr} disabled={busy}/>
        </div>
      </fieldset>
      {loading && <p role="status">Đang tra cứu thiết bị…</p>}
      {device && <div className="mr-verified-device"><strong>{device.name}</strong><span>{device.code} · {device.location || "Chưa cập nhật vị trí"}</span><DeviceStatus value={device.status}/>
        {device.status === "RETIRED" && <p>Thiết bị đã thanh lý, không thể tạo yêu cầu mới.</p>}
      </div>}
    </section>
    <section className="ws-card mr-create-section mr-ai-option">
      <h2>Hỗ trợ bằng AI</h2>
      <p>Mô tả hiện tượng và đính kèm ảnh nếu có. AI sẽ hỏi thêm nếu chưa đủ thông tin.</p>
      {checking && <p role="status">Đang kiểm tra lịch bảo trì…</p>}
      {creation && !creation.allowed && <p className="ws-alert error" role="alert">{creation.message}
        {creation.failed && <button type="button" className="ws-button" onClick={() => setRetry(value => value + 1)}>Thử lại</button>}
      </p>}
      {!device && <p>Xác nhận thiết bị để bắt đầu.</p>}
      {device && device.status !== "ACTIVE" && <p>Thiết bị hiện không ở trạng thái cho phép chẩn đoán AI.</p>}
      {device?.status === "ACTIVE" && <EquipmentImageDiagnosis key={device.id} device={device} disabled={busy}
        canSend={!checking && creation?.allowed} onSaved={onSaved}
        onBusyChange={value => setSaving(value ? "ai" : "")} onContinue={id => onStartAi?.(device.id, id)}/>}
    </section>
    <div className="mr-create-actions"><button type="button" className="ws-button" disabled={busy} onClick={onCancel}>Hủy</button></div>
  </form>;
}
