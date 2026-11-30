import { useEffect, useRef, useState } from "react";
import { Link, useLocation } from "react-router-dom";
import api from "../../api/aiSessionApi";
import { aiError, sessionLabel, sessionStatuses } from "../../pages/AiSessions/shared";
import { dateText, Pagination, PAGE_SIZE } from "../../pages/Devices/shared";
import NewAiConversationButton from "../../pages/AiSessions/NewAiConversationButton";
import "./AiAssistantLauncher.css";

export default function AiAssistantLauncher({ account }) {
  const location = useLocation();
  const [open, setOpen] = useState(false);
  const root = useRef(null);
  const trigger = useRef(null);
  const heading = useRef(null);
  const allowed = [1, 3].includes(account.roleId);

  useEffect(() => { setOpen(false); }, [location.key, account.userId, account.roleId]);
  useEffect(() => {
    if (!open) return;
    heading.current?.focus();
    function outside(event) {
      if (!root.current?.contains(event.target)) setOpen(false);
    }
    function escape(event) {
      if (event.key === "Escape") { setOpen(false); trigger.current?.focus(); }
    }
    document.addEventListener("pointerdown", outside);
    document.addEventListener("keydown", escape);
    return () => {
      document.removeEventListener("pointerdown", outside);
      document.removeEventListener("keydown", escape);
    };
  }, [open]);

  if (!allowed) return null;
  return <div className="ai-launcher" ref={root}>
    <button ref={trigger} type="button" className="ai-launcher-toggle" aria-label="Trợ lý AI"
      aria-expanded={open} aria-controls="ai-assistant-panel" aria-haspopup="dialog" onClick={() => setOpen(value => !value)}>
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
        <path d="M20 11.5a7.5 7.5 0 0 1-7.5 7.5H8l-5 3V11.5A7.5 7.5 0 0 1 10.5 4h2A7.5 7.5 0 0 1 20 11.5Z"/>
        <path d="m18 2 1 2 2 1-2 1-1 2-1-2-2-1 2-1Z"/>
      </svg><span>AI</span>
    </button>
    {open && <section id="ai-assistant-panel" className="ai-assistant-panel" role="dialog" aria-labelledby="ai-assistant-heading">
      <header><div><span className="ai-assistant-eyebrow">NEXMAINT AI</span><h2 ref={heading} tabIndex={-1} id="ai-assistant-heading">Cuộc trò chuyện của bạn</h2><p>Hỏi đáp, tìm ý tưởng và tiếp tục trao đổi cùng AI.</p></div>
        <button type="button" className="ai-assistant-close" aria-label="Đóng trợ lý AI" onClick={() => { setOpen(false); trigger.current?.focus(); }}>×</button>
      </header>
      <div className="ai-assistant-actions"><NewAiConversationButton/><span>Bắt đầu ngay, không cần chọn thiết bị.</span></div>
      <RecentConversations key={account.userId} pathname={location.pathname}/>
      <footer><Link to="/ai/sessions">Xem tất cả cuộc trò chuyện →</Link></footer>
    </section>}
  </div>;
}

function RecentConversations({ pathname }) {
  const [page, setPage] = useState(0);
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [retry, setRetry] = useState(0);
  useEffect(() => {
    const controller = new AbortController();
    setLoading(true); setError("");
    api.list({ page, size: PAGE_SIZE }, controller.signal).then(response => {
      if (controller.signal.aborted) return;
      if (page > 0 && page >= response.data.totalPages) setPage(Math.max(0, response.data.totalPages - 1));
      else setData(response.data);
    }).catch(failure => {
      if (!controller.signal.aborted) setError(aiError(failure));
    }).finally(() => { if (!controller.signal.aborted) setLoading(false); });
    return () => controller.abort();
  }, [page, retry]);

  return <div className="ai-assistant-history" aria-busy={loading}>
    {loading ? <p className="ai-assistant-empty" role="status">Đang tải cuộc trò chuyện…</p>
      : error ? <div className="ai-assistant-empty" role="alert"><p>{error}</p><button type="button" className="ws-button" onClick={() => setRetry(value => value + 1)}>Thử lại</button></div>
        : !data?.data.length ? <div className="ai-assistant-empty"><strong>Chưa có cuộc trò chuyện</strong><p>Bắt đầu cuộc trò chuyện mới để trao đổi cùng AI. Lịch sử sẽ được lưu tại đây.</p></div>
          : <ul>{data.data.map(session => {
            const href = `/ai/sessions/${session.sessionId}`;
            return <li key={session.sessionId}><Link to={href} aria-current={pathname === href ? "page" : undefined}>
              <span className="ai-assistant-session-icon" aria-hidden="true">◈</span><div><strong>{sessionLabel(session)}</strong>
                <span>{session.equipmentCode ? `${session.equipmentCode} · ` : ""}{dateText(session.createdAt)}</span><small>{sessionStatuses[session.status]}</small>
              </div><span aria-hidden="true">›</span>
            </Link></li>;
          })}</ul>}
    {!error && data?.data?.length>0 && <Pagination page={page} size={PAGE_SIZE} total={data.total} totalPages={data.totalPages} onPage={setPage} disabled={loading}/>}
  </div>;
}
