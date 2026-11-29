import { useEffect, useState } from "react";
import { Link, useOutletContext, useParams } from "react-router-dom";
import api from "../../api/catalogApi";
import { PageHeading } from "../../components/ui/Workspace";
import { DeviceIdentity, DeviceStatus, ErrorBox, Loading, Pagination, statuses } from "../Devices/shared";
import "../Devices/Devices.css";
import "./Catalogs.css";

export default function CategoryDetail() {
  const { account } = useOutletContext();
  const { id } = useParams();
  return [1, 2].includes(account.roleId)
    ? <CategoryContent key={id} id={id} admin={account.roleId === 2}/>
    : <ErrorBox message="Bạn không có quyền xem danh mục thiết bị."/>;
}

function CategoryContent({ id, admin }) {
  const [category, setCategory] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [retry, setRetry] = useState(0);
  const [search, setSearch] = useState("");
  const [status, setStatus] = useState("");
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(10);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError("");
    if (!/^[1-9]\d*$/.test(id)) {
      setError("Mã danh mục không hợp lệ.");
      setLoading(false);
      return;
    }
    api.detail("categories", id).then(response => {
      if (active) setCategory(response.data.data);
    }).catch(failure => {
      if (active) setError(({403: "Bạn không có quyền xem danh mục này.", 404: "Không tìm thấy danh mục."})[failure.response?.status] || "Không thể tải danh mục. Vui lòng thử lại.");
    }).finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [id, retry]);

  const back = <Link className="ws-button" to="/catalogs?tab=categories">Danh mục thiết bị</Link>;
  if (loading) return <section className="ws-card"><Loading/></section>;
  if (error) return <section className="ws-card"><ErrorBox message={error} onRetry={() => setRetry(retry + 1)}/>{back}</section>;

  const devices = category.devices || [];
  const term = search.trim().toLocaleLowerCase("vi-VN");
  const filtered = devices.filter(device => (!status || device.status === status) &&
    [device.code, device.name, device.location, device.ownerFullName].some(value => (value || "").toLocaleLowerCase("vi-VN").includes(term)));
  const totalPages = Math.ceil(filtered.length / size);
  const rows = filtered.slice(page * size, (page + 1) * size);

  return <>
    <PageHeading eyebrow="CHI TIẾT DANH MỤC" title={category.name} description={`Danh mục #${category.id} · ${devices.length} thiết bị`}>{back}</PageHeading>
    <section className="ws-card category-summary">
      <h2>Thông tin danh mục</h2>
      <span className={`ws-badge ${category.active ? "positive" : "neutral"}`}>{category.active ? "Đang sử dụng" : "Ngừng sử dụng"}</span>
      <p className="catalog-description">{category.description || "Chưa có mô tả."}</p>
    </section>
    <section className="ws-card">
      <header className="ws-list-heading"><h2>Thiết bị thuộc danh mục <span className="ws-count">{devices.length}</span></h2><p>{admin ? "Toàn bộ thiết bị hiện có trong danh mục này." : "Các thiết bị của bạn thuộc danh mục này."}</p></header>
      <div className="ws-filters category-device-filters">
        <label className="ws-search">Tìm kiếm thiết bị<input maxLength={200} placeholder="Mã, tên, vị trí hoặc chủ sở hữu…" value={search} onChange={event => { setSearch(event.target.value); setPage(0); }}/></label>
        <label>Trạng thái<select value={status} onChange={event => { setStatus(event.target.value); setPage(0); }}><option value="">Tất cả trạng thái</option>{Object.entries(statuses).map(([value, label]) => <option key={value} value={value}>{label}</option>)}</select></label>
        <button className="ws-button" onClick={() => { setSearch(""); setStatus(""); setPage(0); }}>Đặt lại</button>
      </div>
      {!rows.length ? <div className="ws-empty"><h3>{devices.length ? "Không tìm thấy thiết bị phù hợp" : "Danh mục chưa có thiết bị"}</h3><p>{devices.length ? "Thử thay đổi từ khóa hoặc trạng thái." : "Các thiết bị được gán vào danh mục sẽ xuất hiện tại đây."}</p></div> :
        <div className="ws-table-scroll"><table className="ws-table device-table"><thead><tr><th>Thiết bị</th>{admin && <th>Chủ sở hữu</th>}<th>Vị trí</th><th>Trạng thái</th><th>Thao tác</th></tr></thead><tbody>{rows.map(device => <tr key={device.id}><td><DeviceIdentity device={device}/></td>{admin && <td>{device.ownerFullName || "Chưa gán chủ sở hữu"}</td>}<td>{device.location || "Chưa cập nhật"}</td><td><DeviceStatus value={device.status}/></td><td><Link className="device-row-link" to={`/devices/${device.id}`}>Chi tiết</Link></td></tr>)}</tbody></table></div>}
      <Pagination page={page} size={size} total={filtered.length} totalPages={totalPages} onPage={setPage} onSize={value => { setSize(value); setPage(0); }}/>
    </section>
  </>;
}
