import { useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../../api/aiSessionApi";
import { aiError } from "./shared";

export default function StartAiSessionButton({ device }) {
  const navigate = useNavigate();
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const pending = useRef(false);
  const mounted = useRef(true);
  useEffect(() => { mounted.current = true; return () => { mounted.current = false; }; }, []);
  async function start() {
    if (pending.current || device.status !== "ACTIVE") return;
    pending.current = true; setBusy(true); setError("");
    try {
      const response = await api.create(device.id);
      if (mounted.current) navigate(`/ai/sessions/${response.data.data.sessionId}`);
    } catch (failure) {
      if (mounted.current) setError(aiError(failure));
    } finally {
      pending.current = false;
      if (mounted.current) setBusy(false);
    }
  }
  return <div><button className="ws-button primary" disabled={busy || device.status !== "ACTIVE"} onClick={start}
    title={device.status === "ACTIVE" ? undefined : "Chỉ thiết bị đang hoạt động mới có thể bắt đầu phiên AI"}>
    {busy ? "Đang tạo phiên…" : "Bắt đầu chẩn đoán bằng AI"}
  </button>{error && <p className="ws-alert error" role="alert">{error}</p>}</div>;
}
