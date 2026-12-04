import { useEffect, useState } from "react";
import { Link, useOutletContext } from "react-router-dom";
import api from "../../api/aiSessionApi";
import { PageHeading } from "../../components/ui/Workspace";
import { ErrorBox, Loading, Pagination, dateText } from "../Devices/shared";
import { aiError, sessionLabel, sessionStatuses } from "./shared";
import "./AiSessions.css";
import NewAiConversationButton from "./NewAiConversationButton";

export default function AiSessions() {
  const { account } = useOutletContext();
  if (![1, 3].includes(account.roleId)) return <section className="ws-card"><p role="alert">Bạn không có quyền sử dụng chức năng AI.</p></section>;
  return <SessionList account={account}/>;
}

function SessionList({ account }) {
  const [status, setStatus] = useState("");
  const [page, setPage] = useState(0);
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [retry, setRetry] = useState(0);
  useEffect(() => {
    const controller = new AbortController();
    setLoading(true); setError("");
    api.list({ page, size: 10, ...(status ? { status } : {}) }, controller.signal).then(response => {
      if (!controller.signal.aborted) {
        if (page > 0 && page >= response.data.totalPages) setPage(Math.max(0, response.data.totalPages - 1));
        else setData(response.data);
      }
    }).catch(failure => { if (!controller.signal.aborted) setError(aiError(failure)); })
      .finally(() => { if (!controller.signal.aborted) setLoading(false); });
    return () => controller.abort();
  }, [page, status, retry]);

  return <>
    <PageHeading eyebrow="TRỢ LÝ AI" title="Cuộc trò chuyện AI" description="Trò chuyện về nhiều chủ đề hoặc tiếp tục chẩn đoán thiết bị.">
      <NewAiConversationButton/>
      <Link className="ws-button primary" to={account.roleId === 1 ? "/maintenance-requests/new" : "/devices/lookup"}>Chọn thiết bị</Link>
    </PageHeading>
    <section className="ws-card ai-session-list">
      <div className="ai-list-heading"><h2>Phiên của tôi</h2><label>Trạng thái<select value={status} onChange={event => { setStatus(event.target.value); setPage(0); }}>
        <option value="">Tất cả</option>{Object.entries(sessionStatuses).map(([key, label]) => <option key={key} value={key}>{label}</option>)}
      </select></label></div>
      {loading ? <Loading/> : error ? <ErrorBox message={error} onRetry={() => setRetry(value => value + 1)}/>
        : !data?.data.length ? <div className="ws-empty"><h3>Chưa có phiên phù hợp</h3><p>Bắt đầu cuộc trò chuyện mới hoặc chọn thiết bị để chẩn đoán bằng AI.</p></div>
          : <div className="ws-table-scroll"><table className="ws-table"><thead><tr><th>Cuộc trò chuyện</th><th>Thiết bị</th><th>Trạng thái</th><th>Kết quả tự khắc phục</th><th>Ngày tạo</th></tr></thead>
            <tbody>{data.data.map(session => <tr key={session.sessionId}>
              <td><Link to={`/ai/sessions/${session.sessionId}`}>{sessionLabel(session)}</Link></td>
              <td>{session.equipmentName || "Trò chuyện chung"}</td>
              <td>{sessionStatuses[session.status]}</td><td>{session.equipmentId == null ? "—" : session.selfResolved === true ? "Đã tự khắc phục" : session.selfResolved === false ? "Chưa khắc phục được" : "Chưa ghi nhận"}</td>
              <td>{dateText(session.createdAt)}</td>
            </tr>)}</tbody></table></div>}
      {!error && data && <Pagination page={page} size={10} total={data.total} totalPages={data.totalPages} onPage={setPage} disabled={loading}/>}
    </section>
  </>;
}
