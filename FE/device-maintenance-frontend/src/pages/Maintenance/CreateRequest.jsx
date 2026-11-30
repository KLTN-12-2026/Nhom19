import { useEffect, useRef } from "react";
import { Link, useNavigate, useOutletContext, useSearchParams } from "react-router-dom";
import { PageHeading } from "../../components/ui/Workspace";
import aiApi from "../../api/aiSessionApi";
import CreateRequestForm from "./CreateRequestForm";
import "./Maintenance.css";

export default function CreateRequest() {
  const { account } = useOutletContext();
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const mounted = useRef(true);
  useEffect(() => { mounted.current = true; return () => { mounted.current = false; }; }, []);
  if (account.roleId !== 1) return <section className="ws-card"><p role="alert">Chỉ người dùng có thể tạo yêu cầu sửa chữa.</p><Link className="ws-button" to="/maintenance-requests">Danh sách yêu cầu</Link></section>;
  async function startAi(equipmentId, existingSessionId) {
    if (existingSessionId) { navigate(`/ai/sessions/${existingSessionId}`); return; }
    const response = await aiApi.create(equipmentId);
    if (mounted.current) navigate(`/ai/sessions/${response.data.data.sessionId}`);
  }
  return <>
    <Link className="device-back" to="/maintenance-requests">Danh sách yêu cầu</Link>
    <PageHeading eyebrow="HỖ TRỢ THIẾT BỊ" title="Tạo yêu cầu sửa chữa" description="Xác nhận thiết bị, nhận hướng dẫn AI và chọn tự khắc phục hoặc gửi yêu cầu sửa chữa."/>
    <div className="mr-create-layout">
      <CreateRequestForm key={params.get("equipmentId") || "new"} equipmentId={params.get("equipmentId")} onCancel={() => navigate("/maintenance-requests")}
        onSaved={row => navigate(`/maintenance-requests/${row.id}`)} onStartAi={startAi}/>
      <aside className="ws-card mr-create-section"><h2>Theo dõi quá trình xử lý</h2><p>Phiên AI và yêu cầu sửa chữa được lưu riêng. Bạn có thể xem lại các phiên đã tạo bất kỳ lúc nào.</p>
        <Link className="ws-button" to="/ai/sessions">Phiên chẩn đoán của tôi</Link>
      </aside>
    </div>
  </>;
}
