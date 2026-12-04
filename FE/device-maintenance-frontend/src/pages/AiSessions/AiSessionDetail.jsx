import { useEffect, useRef, useState } from "react";
import { Link, useOutletContext, useParams } from "react-router-dom";
import api from "../../api/aiSessionApi";
import { PageHeading } from "../../components/ui/Workspace";
import { ErrorBox, Loading, dateText } from "../Devices/shared";
import { aiError, sessionLabel, sessionStatuses } from "./shared";
import SessionConversation from "./SessionConversation";
import "./AiSessions.css";

export default function AiSessionDetail() {
  const { account } = useOutletContext();
  const { id } = useParams();
  if (![1, 3].includes(account.roleId)) return <section className="ws-card"><p role="alert">Bạn không có quyền sử dụng chức năng AI.</p></section>;
  if (!/^[1-9]\d*$/.test(id)) return <section className="ws-card"><p role="alert">Mã phiên chẩn đoán không hợp lệ.</p><Link to="/ai/sessions">Danh sách phiên</Link></section>;
  return <SessionDetail key={id} id={id}/>;
}

function SessionDetail({ id }) {
  const [session, setSession] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [retry, setRetry] = useState(0);
  const mounted = useRef(true);
  useEffect(() => {
    mounted.current = true;
    const controller = new AbortController();
    setLoading(true); setError("");
    api.detail(id, controller.signal).then(response => { if (!controller.signal.aborted) setSession(response.data.data); })
      .catch(failure => { if (!controller.signal.aborted) setError(aiError(failure)); })
      .finally(() => { if (!controller.signal.aborted) setLoading(false); });
    return () => { mounted.current = false; controller.abort(); };
  }, [id, retry]);
  async function refreshSession() {
    try {
      const response = await api.detail(id);
      if (mounted.current) setSession(response.data.data);
    } catch {
      // Keep the primary send error and the user's draft visible if this secondary refresh fails.
    }
  }
  if (loading) return <section className="ws-card"><Loading/></section>;
  if (error || !session) return <section className="ws-card"><ErrorBox message={error || "Không tìm thấy phiên chẩn đoán."} onRetry={() => setRetry(value => value + 1)}/><Link to="/ai/sessions" className="ws-button">Danh sách phiên</Link></section>;
  return <>
    <Link className="device-back" to="/ai/sessions">Danh sách phiên</Link>
    <PageHeading eyebrow="TRỢ LÝ AI" title={sessionLabel(session)} description={`${session.equipmentCode ? `${session.equipmentCode} · ` : ""}Bắt đầu ${dateText(session.createdAt)}`}/>
    <div className="ai-detail-layout">
      <section className="ws-card ai-detail-card"><h2>Thông tin phiên</h2>
        <dl className="ws-detail-list"><div><dt>Trạng thái</dt><dd>{sessionStatuses[session.status]}</dd></div><div><dt>Ngày tạo</dt><dd>{dateText(session.createdAt)}</dd></div>
          {session.closedAt && <div><dt>Ngày đóng</dt><dd>{dateText(session.closedAt)}</dd></div>}
          <div><dt>Loại hội thoại</dt><dd>{session.equipmentId == null ? "Trò chuyện chung" : "Chẩn đoán thiết bị"}</dd></div>
          {session.equipmentId != null && <div><dt>Kết quả tự khắc phục</dt><dd>{session.selfResolved === true ? "Đã tự khắc phục" : session.selfResolved === false ? "Chưa khắc phục được" : "Chưa ghi nhận"}</dd></div>}
        </dl>
        {session.requestId && <Link to={`/maintenance-requests/${session.requestId}`} className="ws-button">Xem yêu cầu sửa chữa</Link>}
        {session.safetyWarning && <div className="ws-alert error"><strong>Lưu ý an toàn</strong><p className="ai-saved-text">{session.safetyWarning}</p></div>}
        {[["Nguyên nhân có thể", session.possibleCauses], ["Các bước đề xuất", session.suggestedSteps], ["Kết quả khắc phục", session.resolution]].map(([label, value]) => value && <div key={label}><h3>{label}</h3><p className="ai-saved-text">{value}</p></div>)}
        {session.equipmentId != null && !session.diagnosedAt && <p className="ws-muted">Phiên chưa có kết quả chẩn đoán được lưu.</p>}
      </section>
      <SessionConversation id={id} status={session.status} equipmentId={session.equipmentId} onRefreshSession={refreshSession}/>
    </div>
  </>;
}
