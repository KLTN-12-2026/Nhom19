import { useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../../api/aiSessionApi";
import { aiError } from "./shared";

export default function NewAiConversationButton() {
  const navigate = useNavigate();
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const pending = useRef(false);
  const mounted = useRef(true);
  useEffect(() => { mounted.current = true; return () => { mounted.current = false; }; }, []);
  async function start() {
    if (pending.current) return;
    pending.current = true; setBusy(true); setError("");
    try {
      const response = await api.create();
      if (mounted.current) navigate(`/ai/sessions/${response.data.data.sessionId}`);
    } catch (failure) {
      if (mounted.current) setError(aiError(failure));
    } finally {
      pending.current = false;
      if (mounted.current) setBusy(false);
    }
  }
  return <div className="ai-new-conversation"><button type="button" className="ws-button primary" disabled={busy} onClick={start}>
    {busy ? "Đang tạo cuộc trò chuyện…" : "+ Cuộc trò chuyện mới"}
  </button>{error && <p role="alert" className="ws-alert error">{error}</p>}</div>;
}
