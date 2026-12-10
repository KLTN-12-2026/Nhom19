import { useEffect, useState } from "react";
import { Link, useOutletContext } from "react-router-dom";
import accountApi from "../../api/accountApi";
import { Pagination, PAGE_SIZE as size } from "../Devices/shared";
import {
  Avatar,
  Badge,
  Modal,
  PageHeading,
  roleNames,
  errorMessage,
} from "../../components/ui/Workspace";

function AccountDialog({ mode, id, currentId, onClose, onSaved }) {
  const [form, setForm] = useState({
    userName: "",
    fullName: "",
    email: "",
    phone: "",
    password: "",
    roleId: "1",
    apartmentId: "",
  });
  const [apartments, setApartments] = useState([]);
  const [roles, setRoles] = useState([]);
  const [record, setRecord] = useState(null);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [attempt, setAttempt] = useState(0);
  useEffect(() => {
    let active = true;
    setLoading(true);
    setError("");
    Promise.all([
      ["create", "edit"].includes(mode) ? accountApi.apartments() : Promise.resolve(null),
      mode === "create" ? Promise.resolve(null) : accountApi.detail(id),
      ["create", "edit"].includes(mode)
        ? accountApi.roles()
        : Promise.resolve(null),
    ])
      .then(([apartmentsResponse, detail, rolesResponse]) => {
        if (!active) return;
        if (apartmentsResponse) setApartments(apartmentsResponse.data.data);
        if (detail) {
          const row = detail.data.data;
          setRecord(row);
          setForm({
            userName: row.userName,
            fullName: row.fullName || "",
            email: row.email,
            phone: row.phone || "",
            password: "",
            roleId: String(row.roleId),
            apartmentId: row.apartmentId ? String(row.apartmentId) : "",
          });
        }
        if (rolesResponse) setRoles(rolesResponse.data.data);
      })
      .catch((failure) => {
        if (active) setError(errorMessage(failure));
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [id, mode, attempt]);
  const titles = {
    create: "Thêm tài khoản",
    edit: "Chỉnh sửa tài khoản",
    detail: "Chi tiết tài khoản",
    status: record?.active ? "Khóa tài khoản" : "Mở khóa tài khoản",
    delete: "Xóa tài khoản",
  };
  function change(event) {
    setForm({ ...form, [event.target.name]: event.target.value });
  }
  async function submit(event) {
    event.preventDefault();
    setError("");
    if (["create", "edit"].includes(mode)) {
      if (
        !form.userName.trim() ||
        !form.fullName.trim() ||
        !form.email.trim()
      ) {
        setError("Vui lòng nhập đầy đủ các trường bắt buộc.");
        return;
      }
      if (!/^[A-Za-z0-9._]{1,64}$/.test(form.userName)) {
        setError("Tên đăng nhập chỉ được chứa chữ không dấu (A-Z, a-z), số, dấu chấm và gạch dưới; không có khoảng trắng.");
        return;
      }
      if (form.phone && !/^0[0-9]{9}$/.test(form.phone)) {
        setError("Số điện thoại phải có đúng 10 chữ số và bắt đầu bằng 0.");
        return;
      }
      if (
        mode === "create" &&
        (form.password.length < 8 || new Blob([form.password]).size > 72)
      ) {
        setError("Mật khẩu cần ít nhất 8 ký tự và tối đa 72 byte UTF-8.");
        return;
      }
    }
    setBusy(true);
    try {
      const payload = {
        userName: form.userName,
        fullName: form.fullName.trim(),
        email: form.email.trim(),
        phone: form.phone || null,
        roleId: Number(form.roleId),
        apartmentId: form.roleId === "1" && form.apartmentId ? Number(form.apartmentId) : null,
      };
      let response;
      if (mode === "create")
        response = await accountApi.create({
          ...payload,
          password: form.password,
          available: payload.roleId === 3,
        });
      else if (mode === "edit") response = await accountApi.update(id, payload);
      else if (mode === "status")
        response = await accountApi.status(id, !record.active);
      else await accountApi.remove(id);
      onSaved(mode, response?.data?.data);
    } catch (failure) {
      setError(errorMessage(failure));
    } finally {
      setBusy(false);
    }
  }
  return (
    <Modal title={titles[mode]} onClose={onClose} busy={busy}>
      {loading ? (
        <div className="ws-dialog-body" role="status">
          Đang tải thông tin…
        </div>
      ) : error && !record && mode !== "create" ? (
        <div className="ws-dialog-body">
          <p className="ws-alert error" role="alert">
            {error}
          </p>
          <button className="ws-button" onClick={() => setAttempt(attempt + 1)}>
            Thử lại
          </button>
        </div>
      ) : mode === "detail" ? (
        <div className="ws-dialog-body">
          <div className="ws-detail-person">
            <Avatar
              name={record.fullName || record.userName}
              src={record.avatarUrl}
              large
            />
            <div>
              <h3>{record.fullName}</h3>
              <p>@{record.userName}</p>
              <Badge active={record.active} />
            </div>
          </div>
          <dl className="ws-detail-list">
            <div>
              <dt>Email</dt>
              <dd>{record.email}</dd>
            </div>
            <div>
              <dt>Số điện thoại</dt>
              <dd>{record.phone || "Chưa cập nhật"}</dd>
            </div>
            <div>
              <dt>Vai trò</dt>
              <dd>{roleNames[record.roleId]}</dd>
            </div>
            {record.roleId === 1 && <div><dt>Căn hộ</dt><dd>{record.apartmentName || "Chưa gắn căn hộ"}</dd></div>}
            {record.roleId === 3 && (
              <div>
                <dt>Khả năng nhận việc</dt>
                <dd>{record.available ? "Sẵn sàng" : "Chưa sẵn sàng"}</dd>
              </div>
            )}
          </dl>
          <div className="ws-dialog-actions">
            <button className="ws-button" onClick={onClose}>
              Đóng
            </button>
          </div>
        </div>
      ) : (
        <form onSubmit={submit}>
          <div className="ws-dialog-body">
            {error && (
              <p className="ws-alert error" role="alert">
                {error}
              </p>
            )}
            {["create", "edit"].includes(mode) ? (
              <fieldset disabled={busy} className="ws-fields">
                <div className="ws-form-grid">
                  <label>
                    Họ và tên <span className="ws-required">*</span>
                    <input
                      name="fullName"
                      required
                      maxLength={150}
                      value={form.fullName}
                      onChange={change}
                      autoComplete="off"
                    />
                  </label>
                  <label>
                    Tên đăng nhập <span className="ws-required">*</span>
                    <input
                      name="userName"
                      required
                      maxLength={64}
                      pattern="[A-Za-z0-9._]+"
                      title="Tên đăng nhập chỉ được chứa chữ không dấu (A-Z, a-z), số, dấu chấm và gạch dưới; không có khoảng trắng"
                      value={form.userName}
                      onChange={change}
                      autoComplete="off"
                    />
                  </label>
                  <label>
                    Email <span className="ws-required">*</span>
                    <input
                      name="email"
                      type="email"
                      required
                      maxLength={254}
                      value={form.email}
                      onChange={change}
                      autoComplete="off"
                    />
                  </label>
                  <label>
                    Số điện thoại
                    <input
                      name="phone"
                      type="tel"
                      maxLength={10}
                      pattern="0[0-9]{9}"
                      inputMode="numeric"
                      title="Số điện thoại phải có đúng 10 chữ số và bắt đầu bằng 0"
                      value={form.phone}
                      onChange={change}
                      autoComplete="off"
                    />
                  </label>
                  <label>
                    Vai trò <span className="ws-required">*</span>
                    <select
                      name="roleId"
                      required
                      value={form.roleId}
                      onChange={change}
                      disabled={id === currentId && mode === "edit"}
                    >
                      {roles.map((role) => (
                        <option key={role.roleId} value={role.roleId}>
                          {roleNames[role.roleId] || role.description}
                        </option>
                      ))}
                    </select>
                    {id === currentId && (
                      <small>
                        Bạn không thể tự thay đổi vai trò Admin của mình.
                      </small>
                    )}
                  </label>
                  {form.roleId === "1" && (
                    <label>
                      Căn hộ <span className="ws-required">*</span>
                      <select name="apartmentId" required value={form.apartmentId} onChange={change}>
                        <option value="">Chọn căn hộ còn trống</option>
                        {record?.apartmentId && !apartments.some(item => item.id === record.apartmentId) && (
                          <option value={record.apartmentId}>{record.apartmentName}</option>
                        )}
                        {apartments.map(item => <option key={item.id} value={item.id}>{item.name}</option>)}
                      </select>
                      {!apartments.length && !record?.apartmentId && <small>Hiện không còn căn hộ trống.</small>}
                    </label>
                  )}
                  {mode === "create" && (
                    <label>
                      Mật khẩu ban đầu <span className="ws-required">*</span>
                      <input
                        name="password"
                        type="password"
                        minLength={8}
                        required
                        autoComplete="new-password"
                        value={form.password}
                        onChange={change}
                      />
                      <small>Ít nhất 8 ký tự, tối đa 72 byte UTF-8.</small>
                    </label>
                  )}
                </div>
                {mode === "edit" && (
                  <p className="ws-inline-note">
                    Thay đổi vai trò sẽ thu hồi các phiên đăng nhập hiện có của
                    tài khoản.
                  </p>
                )}
              </fieldset>
            ) : (
              <>
                <p className="ws-confirm-text">
                  {mode === "delete" ? (
                    <>
                      Bạn muốn xóa tài khoản{" "}
                      <strong>{record.fullName || record.userName}</strong>? Tài
                      khoản sẽ bị ngừng truy cập và ẩn khỏi danh sách.
                    </>
                  ) : record.active ? (
                    <>
                      Khóa tài khoản{" "}
                      <strong>{record.fullName || record.userName}</strong>? Các
                      phiên đăng nhập của tài khoản sẽ bị thu hồi.
                    </>
                  ) : (
                    <>
                      Mở khóa tài khoản{" "}
                      <strong>{record.fullName || record.userName}</strong> để
                      cho phép đăng nhập trở lại?
                    </>
                  )}
                </p>
                <p className="ws-muted">{record.email}</p>
              </>
            )}
          </div>
          <div className="ws-dialog-actions">
            <button
              type="button"
              className="ws-button"
              disabled={busy}
              onClick={onClose}
            >
              Hủy
            </button>
            <button
              type="submit"
              className={`ws-button ${mode === "delete" || (mode === "status" && record?.active) ? "danger" : "primary"}`}
              disabled={
                busy ||
                (["create", "edit"].includes(mode) && roles.length === 0)
              }
            >
              {busy
                ? "Đang xử lý…"
                : mode === "create"
                  ? "Tạo tài khoản"
                  : mode === "edit"
                    ? "Lưu thay đổi"
                    : titles[mode]}
            </button>
          </div>
        </form>
      )}
    </Modal>
  );
}

export default function Accounts() {
  const { account, setAccount } = useOutletContext();
  const [filters, setFilters] = useState({
    search: "",
    roleId: "",
    active: "",
    available: "",
  });
  const [query, setQuery] = useState({
    search: "",
    roleId: "",
    active: "",
    available: "",
  });
  const [page, setPage] = useState(0);
  const [result, setResult] = useState({ data: [], total: 0, totalPages: 0 });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [refresh, setRefresh] = useState(0);
  const [dialog, setDialog] = useState(null);
  useEffect(() => {
    if (account.roleId !== 2) return;
    let active = true;
    const controller = new AbortController();
    setLoading(true);
    setError("");
    const params = { page, size };
    Object.entries(query).forEach(([key, value]) => {
      if (value !== "") params[key] = value;
    });
    accountApi
      .list(params, controller.signal)
      .then((response) => {
        if (!active) return;
        if (page > 0 && page >= response.data.totalPages) {
          setPage(Math.max(0, response.data.totalPages - 1));
          return;
        }
        setResult(response.data);
      })
      .catch((failure) => {
        if (active) setError(errorMessage(failure));
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
      controller.abort();
    };
  }, [account.roleId, page, query, refresh]);
  if (account.roleId !== 2)
    return (
      <section className="ws-card ws-empty">
        <h1>Bạn không có quyền truy cập</h1>
        <p>Chỉ quản trị viên được quản lý tài khoản.</p>
        <Link to="/profile" className="ws-button">
          Về hồ sơ cá nhân
        </Link>
      </section>
    );
  function apply(event) {
    event.preventDefault();
    setPage(0);
    setQuery({ ...filters, search: filters.search.trim() });
  }
  function reset() {
    const empty = { search: "", roleId: "", active: "", available: "" };
    setFilters(empty);
    setQuery(empty);
    setPage(0);
  }
  function saved(mode, updated) {
    if (mode === "edit" && updated?.userId === account.userId)
      setAccount(updated);
    setDialog(null);
    setRefresh((value) => value + 1);
    setNotice(
      {
        create: "Đã tạo tài khoản mới.",
        edit: "Đã cập nhật tài khoản.",
        status: "Đã cập nhật trạng thái tài khoản.",
        delete: "Đã xóa mềm tài khoản.",
      }[mode],
    );
  }
  return (
    <>
      <PageHeading
        eyebrow="QUẢN TRỊ HỆ THỐNG"
        title="Quản lý tài khoản"
        description="Quản lý người dùng, vai trò và quyền truy cập trong hệ thống."
      >
        <button
          className="ws-button primary"
          onClick={() => {
            setNotice("");
            setDialog({ mode: "create" });
          }}
        >
          <span aria-hidden="true">＋</span> Thêm tài khoản
        </button>
      </PageHeading>
      {notice && (
        <div className="ws-alert success ws-notice" role="status">
          {notice}
          <button aria-label="Đóng thông báo" onClick={() => setNotice("")}>
            ×
          </button>
        </div>
      )}
      <section className="ws-card ws-account-card">
        <header className="ws-list-heading">
          <div>
            <h2>
              Danh sách tài khoản{" "}
              <span className="ws-count">{loading ? "…" : result.total}</span>
            </h2>
            <p>Tìm kiếm và quản lý tài khoản theo vai trò, trạng thái.</p>
          </div>
        </header>
        <form className="ws-filters" onSubmit={apply}>
          <label className="ws-search">
            Tìm kiếm
            <input
              value={filters.search}
              maxLength={254}
              onChange={(event) =>
                setFilters({ ...filters, search: event.target.value })
              }
              placeholder="Nhập A để tìm An, Anh…"
            />
          </label>
          <label>
            Vai trò
            <select
              value={filters.roleId}
              onChange={(event) =>
                setFilters({ ...filters, roleId: event.target.value })
              }
            >
              <option value="">Tất cả vai trò</option>
              {Object.entries(roleNames).map(([id, name]) => (
                <option value={id} key={id}>
                  {name}
                </option>
              ))}
            </select>
          </label>
          <label>
            Trạng thái
            <select
              value={filters.active}
              onChange={(event) =>
                setFilters({ ...filters, active: event.target.value })
              }
            >
              <option value="">Tất cả trạng thái</option>
              <option value="true">Đang hoạt động</option>
              <option value="false">Đã khóa</option>
            </select>
          </label>
          <label>
            Nhận việc
            <select
              value={filters.available}
              onChange={(event) =>
                setFilters({ ...filters, available: event.target.value })
              }
            >
              <option value="">Tất cả</option>
              <option value="true">Sẵn sàng</option>
              <option value="false">Chưa sẵn sàng</option>
            </select>
          </label>
          <button className="ws-button primary" type="submit">
            Áp dụng
          </button>
          <button className="ws-button" type="button" onClick={reset}>
            Đặt lại
          </button>
        </form>
        {error ? (
          <div className="ws-empty" role="alert">
            <p>{error}</p>
            <button
              className="ws-button"
              onClick={() => setRefresh(refresh + 1)}
            >
              Thử lại
            </button>
          </div>
        ) : loading ? (
          <div className="ws-empty" role="status">
            Đang tải danh sách tài khoản…
          </div>
        ) : result.data.length === 0 ? (
          <div className="ws-empty">
            <span className="ws-empty-icon">♙</span>
            <h3>Không tìm thấy tài khoản</h3>
            <p>Thử thay đổi từ khóa hoặc bộ lọc để tìm tài khoản phù hợp.</p>
            <button className="ws-button" onClick={reset}>
              Xóa bộ lọc
            </button>
          </div>
        ) : (
          <>
            <div className="ws-table-scroll">
              <table className="ws-table">
                <thead>
                  <tr>
                    <th>Tài khoản</th>
                    <th>Liên hệ</th>
                    <th>Vai trò</th>
                    <th>Căn hộ</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  {result.data.map((row) => (
                    <tr key={row.userId}>
                      <td>
                        <div className="ws-table-person">
                          <Avatar
                            name={row.fullName || row.userName}
                            src={row.avatarUrl}
                          />
                          <div>
                            <button
                              className="ws-name-button"
                              onClick={() =>
                                setDialog({ mode: "detail", id: row.userId })
                              }
                            >
                              {row.fullName || row.userName}
                            </button>
                            <span>
                              @{row.userName}
                              {row.userId === account.userId && " · Bạn"}
                            </span>
                          </div>
                        </div>
                      </td>
                      <td>
                        <div className="ws-contact">
                          <span>{row.email}</span>
                          <small>{row.phone || "Chưa cập nhật SĐT"}</small>
                        </div>
                      </td>
                      <td>
                        <span className={`ws-role role-${row.roleId}`}>
                          {roleNames[row.roleId]}
                        </span>
                      </td>
                      <td>
                        {row.apartmentName || "—"}
                      </td>
                      <td>
                        <Badge active={row.active} />
                      </td>
                      <td>
                        <div className="ws-row-actions">
                          <button
                            onClick={() =>
                              setDialog({ mode: "detail", id: row.userId })
                            }
                            aria-label={`Xem ${row.userName}`}
                          >
                            Xem
                          </button>
                          <button
                            onClick={() =>
                              setDialog({ mode: "edit", id: row.userId })
                            }
                            aria-label={`Sửa ${row.userName}`}
                          >
                            Sửa
                          </button>
                          <button
                            disabled={row.userId === account.userId}
                            onClick={() =>
                              setDialog({ mode: "status", id: row.userId })
                            }
                            aria-label={`${row.active ? "Khóa" : "Mở khóa"} ${row.userName}`}
                          >
                            {row.active ? "Khóa" : "Mở khóa"}
                          </button>
                          <button
                            className="destructive"
                            disabled={row.userId === account.userId}
                            onClick={() =>
                              setDialog({ mode: "delete", id: row.userId })
                            }
                            aria-label={`Xóa ${row.userName}`}
                          >
                            Xóa
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </>
        )}
        {!error && result.data.length > 0 && (
          <Pagination
            page={page}
            size={size}
            total={result.total}
            totalPages={result.totalPages}
            disabled={loading}
            onPage={setPage}
          />
        )}
      </section>
      {dialog && (
        <AccountDialog
          key={`${dialog.mode}-${dialog.id}`}
          {...dialog}
          currentId={account.userId}
          onClose={() => setDialog(null)}
          onSaved={saved}
        />
      )}
    </>
  );
}
