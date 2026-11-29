import { useEffect, useState } from "react";
import { Navigate, Outlet } from "react-router-dom";
import authApi from "../../api/authApi";
import { clearSession, getSession } from "../../utils/authSession";

export default function RequireAuth() {
  const [account, setAccount] = useState(null);
  const [state, setState] = useState("loading");
  const [attempt, setAttempt] = useState(0);
  useEffect(() => {
    if (!getSession()?.accessToken) { setState("unauthorized"); return; }
    let active = true;
    const controller = new AbortController();
    setState("loading");
    authApi.me({ signal: controller.signal }).then(response => {
      if (!active) return;
      if (!response.data?.data?.userId) throw new Error("Invalid account response");
      setAccount(response.data.data);
      setState("ready");
    }).catch(error => {
      if (!active) return;
      if ([401, 403].includes(error.response?.status)) {
        clearSession(); setState("unauthorized");
      } else setState("error");
    });
    return () => { active = false; controller.abort(); };
  }, [attempt]);

  if (state === "unauthorized") return <Navigate to="/login" replace />;
  if (state === "loading") return <p role="status">Đang kiểm tra phiên đăng nhập…</p>;
  if (state === "error") return <div role="alert"><p>Không thể kết nối hệ thống. Vui lòng kiểm tra backend và thử lại.</p><button onClick={() => setAttempt(attempt + 1)}>Thử lại</button></div>;
  return <Outlet context={{ account, setAccount }} />;
}
