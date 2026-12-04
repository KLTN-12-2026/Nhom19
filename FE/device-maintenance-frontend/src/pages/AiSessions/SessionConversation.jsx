import { useCallback, useEffect, useRef, useState } from "react";
import { Link } from "react-router-dom";
import api from "../../api/aiSessionApi";
import { ErrorBox, Loading, Pagination, PAGE_SIZE, dateText } from "../Devices/shared";
import { aiError, aiMessageError } from "./shared";
import ProtectedImage from "../../components/common/ProtectedImage";
import AiImageInput from "./AiImageInput";
import NewAiConversationButton from "./NewAiConversationButton";

const MESSAGE_LIMIT = 4000;

export default function SessionConversation({ id, status, equipmentId, onRefreshSession }) {
  const [data, setData] = useState(null);
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [historyError, setHistoryError] = useState("");
  const [image, setImage] = useState(null);
  const [draft, setDraft] = useState("");
  const [phase, setPhase] = useState("");
  const [sendError, setSendError] = useState("");
  const [turn, setTurn] = useState(null);
  const [needsRefresh, setNeedsRefresh] = useState(false);
  const [accessLost, setAccessLost] = useState(false);
  const [ended, setEnded] = useState(false);
  const mounted = useRef(true);
  const sendLock = useRef(false);
  const readController = useRef(null);
  const expectedAssistantId = useRef(null);
  const transcript = useRef(null);
  const input = useRef(null);
  const followBottom = useRef(true);
  const restoreFocus = useRef(false);
  const open = status === "OPEN" && !ended;
  const busy = phase !== "";

  const loadHistory = useCallback(async (target = "latest") => {
    readController.current?.abort();
    const controller = new AbortController();
    readController.current = controller;
    setLoading(true); setHistoryError("");
    try {
      let targetPage = target === "latest" ? 0 : target;
      let response = await api.messages(id, { page: targetPage, size: PAGE_SIZE }, controller.signal);
      let lastPage = Math.max(0, response.data.totalPages - 1);
      const resolvedPage = target === "latest" ? lastPage : Math.min(targetPage, lastPage);
      if (resolvedPage !== targetPage) {
        targetPage = resolvedPage;
        response = await api.messages(id, { page: targetPage, size: PAGE_SIZE }, controller.signal);
      }
      if (!mounted.current || controller.signal.aborted) return;
      lastPage = Math.max(0, response.data.totalPages - 1);
      setData(response.data); setPage(targetPage);
      followBottom.current = targetPage === lastPage;
      if (expectedAssistantId.current != null) {
        if (!response.data.data.some(message => message.messageId === expectedAssistantId.current)) {
          setHistoryError("Tin nhắn đã gửi thành công nhưng lịch sử chưa cập nhật. Vui lòng tải lại hội thoại.");
          setNeedsRefresh(true);
          return;
        }
        expectedAssistantId.current = null;
        setTurn(null);
      } else if (!sendLock.current) setTurn(null);
      setNeedsRefresh(false); setSendError("");
    } catch (failure) {
      if (mounted.current && !controller.signal.aborted) {
        setHistoryError(aiError(failure)); setNeedsRefresh(true);
        if ([401, 403, 404].includes(failure.response?.status)) setAccessLost(true);
      }
    } finally {
      if (mounted.current && !controller.signal.aborted) setLoading(false);
    }
  }, [id]);

  useEffect(() => {
    mounted.current = true;
    loadHistory();
    return () => { mounted.current = false; readController.current?.abort(); };
  }, [loadHistory]);

  useEffect(() => {
    if (!transcript.current) return;
    if (followBottom.current || turn) transcript.current.scrollTop = transcript.current.scrollHeight;
    else transcript.current.scrollTop = 0;
  }, [data, turn, phase]);

  useEffect(() => {
    if (restoreFocus.current && !busy && !loading && open && !accessLost) {
      input.current?.focus({ preventScroll: true });
      restoreFocus.current = false;
    }
  }, [busy, loading, open, accessLost]);

  async function send(event) {
    event.preventDefault();
    if (sendLock.current || !open || accessLost || loading || needsRefresh || !data) return;
    const message = draft.trim();
    if ((!message && !image) || draft.length > MESSAGE_LIMIT) {
      setSendError("Vui lòng nhập tin nhắn từ 1 đến 4.000 ký tự."); return;
    }
    const userMessage = { messageId: "sending-user", sender: "USER", content: message || "[Hình ảnh]", createdAt: new Date().toISOString() };
    sendLock.current = true;
    followBottom.current = true;
    setSendError(""); setPhase("waiting"); setTurn({ user: userMessage, assistant: null });
    try {
      const response = await (image ? api.sendImage(id, image, message) : api.sendMessage(id, message));
      if (!mounted.current) return;
      const reply = response.data.data;
      if (Number(reply.sessionId) !== Number(id) || reply.role !== "ASSISTANT" || !reply.messageId || typeof reply.content !== "string" || !reply.content.trim()) {
        throw new Error("Invalid conversation response");
      }
      expectedAssistantId.current = reply.messageId;
      setDraft(""); setImage(null); setPhase("syncing"); setNeedsRefresh(true);
      // Display the real acknowledged response while the canonical database history reloads.
      setTurn({ user: userMessage, assistant: { ...reply, sender: reply.role } });
      restoreFocus.current = true;
      await loadHistory();
    } catch (failure) {
      if (!mounted.current) return;
      setTurn(null); setSendError(aiMessageError(failure));
      const errorStatus = failure.response?.status;
      if (!errorStatus || errorStatus === 409 || (errorStatus >= 500 && ![502, 503, 504].includes(errorStatus))) setNeedsRefresh(true);
      if ([401, 403, 404].includes(errorStatus)) setAccessLost(true);
      if (errorStatus === 409) {
        if (failure.response?.data?.message?.includes("no longer open")) setEnded(true);
        onRefreshSession?.();
      }
      restoreFocus.current = true;
    } finally {
      sendLock.current = false;
      if (mounted.current) setPhase("");
    }
  }

  const messages = data?.data || [];
  // If a reload already contains the acknowledged reply, never render the temporary pair twice.
  const showTurn = turn && !messages.some(message => message.messageId === turn.assistant?.messageId);
  return <section className="ws-card ai-history" aria-busy={busy}>
    <div className="ai-conversation-heading"><div><h2>Trò chuyện với AI</h2><p>{equipmentId == null ? "Đặt câu hỏi về chủ đề bạn quan tâm và tiếp tục trao đổi trong cùng cuộc trò chuyện." : "Mô tả sự cố, trả lời câu hỏi của AI và tiếp tục trong cùng phiên."}</p></div>
      <button type="button" className="ws-button" disabled={busy || loading} onClick={() => loadHistory()}>Tải lại hội thoại</button>
    </div>
    {historyError && <ErrorBox message={historyError} onRetry={() => loadHistory()}/>}
    <div className="ai-transcript" ref={transcript} role="log" aria-label="Nội dung hội thoại" aria-live="polite"
      onScroll={event => { const element = event.currentTarget; followBottom.current = element.scrollHeight - element.scrollTop - element.clientHeight < 80; }}>
      {loading && !data ? <Loading/> : !messages.length && !showTurn && !historyError
        ? <div className="ws-empty"><h3>Chưa có tin nhắn</h3><p>{equipmentId == null ? "Bạn muốn tìm hiểu điều gì hôm nay? Hãy nhập câu hỏi để bắt đầu." : "Mô tả hiện tượng của thiết bị để bắt đầu trao đổi với AI."}</p></div> : null}
      <ol className="ai-message-list">
        {messages.map(message => <ConversationMessage key={message.messageId} message={message}/>)}
        {showTurn && <ConversationMessage message={turn.user} delivery={phase === "waiting" ? "Đang gửi" : "Đã gửi"}/>}
        {showTurn && turn.assistant && <ConversationMessage message={turn.assistant}/>}
      </ol>
      {phase === "waiting" && <p className="ai-waiting" role="status"><span className="ai-waiting-dots" aria-hidden="true">● ● ●</span> AI đang phản hồi…</p>}
    </div>
    {data && <Pagination page={page} size={PAGE_SIZE} total={data.total} totalPages={data.totalPages} onPage={value => loadHistory(value)} disabled={busy || loading || needsRefresh}/>}
    {sendError && <p className="ws-alert error" role="alert">{sendError}</p>}
    {!open ? <div className="ai-readonly"><p role="status">Phiên này đã kết thúc. Bạn có thể xem lại lịch sử hoặc bắt đầu cuộc trò chuyện mới.</p><NewAiConversationButton/><Link className="ws-button" to="/devices/lookup">Chọn thiết bị</Link></div>
      : <form className="ai-composer" aria-label="Gửi tin nhắn AI" onSubmit={send}>
        <label htmlFor="ai-message">Tin nhắn của bạn</label>
        <div className="ai-composer-frame">
        <textarea id="ai-message" ref={input} rows={3} value={draft} maxLength={MESSAGE_LIMIT} disabled={busy || loading || !data || accessLost}
          aria-describedby="ai-message-help ai-message-count" aria-invalid={draft.length > MESSAGE_LIMIT} placeholder={equipmentId == null ? "Nhập câu hỏi hoặc điều bạn muốn trao đổi…" : "Ví dụ: Thiết bị không khởi động, tôi nên kiểm tra gì trước?"}
          onChange={event => setDraft(event.target.value)} onKeyDown={event => {
            if (event.key === "Enter" && !event.shiftKey && !event.nativeEvent.isComposing && event.keyCode !== 229) send(event);
          }}/>
        <AiImageInput compact file={image} onChange={setImage} disabled={busy || loading || accessLost || !data}>
          <button type="submit" className="ai-composer-icon ai-send-button" aria-label={phase === "waiting" ? "Đang chờ AI…" : phase === "syncing" ? "Đang cập nhật…" : "Gửi tin nhắn"} title="Gửi tin nhắn" disabled={busy || loading || !data || needsRefresh || accessLost || (!draft.trim() && !image) || draft.length > MESSAGE_LIMIT}>
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d="m22 2-7 20-4-9-9-4 20-7ZM22 2 11 13"/></svg>
          </button>
        </AiImageInput>
        </div>
        <div className="ai-composer-footer"><div><small id="ai-message-help">Enter để gửi · Shift+Enter để xuống dòng</small><small id="ai-message-count">{draft.length.toLocaleString("vi-VN")} / 4.000 ký tự</small></div></div>
        {needsRefresh && !busy && <p className="ai-sync-note">Tải lại hội thoại để kiểm tra lịch sử trước khi gửi tiếp.</p>}
        {accessLost && <p className="ai-sync-note">Bạn hiện không thể gửi tin nhắn trong phiên này. Kiểm tra lại quyền truy cập hoặc đăng nhập.</p>}
      </form>}
  </section>;
}

function ConversationMessage({ message, delivery }) {
  return <li className={`ai-message ${message.sender === "USER" ? "from-user" : "from-ai"}`}>
    <header><strong>{message.sender === "USER" ? "Bạn" : "Trợ lý AI"}</strong><time dateTime={message.createdAt}>{dateText(message.createdAt)}</time></header>
    {message.attachments?.map(attachment => <ProtectedImage key={attachment.attachmentId} src={attachment.url} alt={attachment.fileName}
      className="ai-attachment-image" fallback={<span>Ảnh đính kèm: {attachment.fileName}</span>}/>) }
    <p className="ai-saved-text">{message.content}</p>{delivery && <small className="ai-delivery">{delivery}</small>}
  </li>;
}
