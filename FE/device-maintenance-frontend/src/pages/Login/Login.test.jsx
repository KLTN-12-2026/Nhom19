import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import Login from ".";
import authApi from "../../api/authApi";

jest.mock("../../api/authApi", () => ({ __esModule: true, default: { login: jest.fn() } }));

function renderLogin() {
  return render(<MemoryRouter initialEntries={["/login"]} future={{ v7_startTransition: true, v7_relativeSplatPath: true }}><Routes>
    <Route path="/login" element={<Login />} />
    <Route path="/dashboard" element={<h1>Dashboard</h1>} />
  </Routes></MemoryRouter>);
}
function fillCredentials() {
  fireEvent.change(screen.getByLabelText("Tên đăng nhập hoặc email"), { target: { value: "  technician  " } });
  fireEvent.change(screen.getByLabelText("Mật khẩu"), { target: { value: "test-password" } });
}
beforeEach(() => { jest.clearAllMocks(); window.localStorage.clear(); window.sessionStorage.clear(); });

test("submits the backend contract, stores a tab session and navigates on success", async () => {
  authApi.login.mockResolvedValue({ data: { data: { accessToken: "test-token", userId: 3, roleId: 3 } } });
  renderLogin(); fillCredentials();
  fireEvent.click(screen.getByRole("button", { name: "Đăng nhập", exact: true }));
  expect(await screen.findByRole("heading", { name: "Dashboard" })).toBeInTheDocument();
  expect(authApi.login).toHaveBeenCalledWith({ identifier: "technician", password: "test-password" });
  expect(JSON.parse(window.sessionStorage.getItem("nexmaint.session"))).toEqual({ accessToken: "test-token", user: { userId: 3, roleId: 3 } });
  expect(window.localStorage.getItem("nexmaint.session")).toBeNull();
});

test("remember me persists only token and profile and clears the previous tab session", async () => {
  window.sessionStorage.setItem("nexmaint.session", JSON.stringify({ accessToken: "old" }));
  authApi.login.mockResolvedValue({ data: { data: { accessToken: "remembered-token", userId: 3 } } });
  renderLogin(); fillCredentials();
  fireEvent.click(screen.getByLabelText("Ghi nhớ đăng nhập"));
  fireEvent.click(screen.getByRole("button", { name: "Đăng nhập", exact: true }));
  await screen.findByRole("heading", { name: "Dashboard" });
  expect(JSON.parse(window.localStorage.getItem("nexmaint.session"))).toEqual({ accessToken: "remembered-token", user: { userId: 3 } });
  expect(window.sessionStorage.getItem("nexmaint.session")).toBeNull();
});

test("disables repeated submissions while loading and reports invalid credentials", async () => {
  let rejectLogin;
  authApi.login.mockImplementation(() => new Promise((resolve, reject) => { rejectLogin = reject; }));
  renderLogin(); fillCredentials();
  fireEvent.click(screen.getByRole("button", { name: "Đăng nhập", exact: true }));
  expect(screen.getByRole("button", { name: "Đang đăng nhập…" })).toBeDisabled();
  expect(screen.getByLabelText("Tên đăng nhập hoặc email")).toBeDisabled();
  rejectLogin({ response: { status: 401 } });
  expect(await screen.findByRole("alert")).toHaveTextContent("Tên đăng nhập/email hoặc mật khẩu không chính xác.");
  expect(screen.getByRole("button", { name: "Đăng nhập", exact: true })).toBeEnabled();
  expect(authApi.login).toHaveBeenCalledTimes(1);
  expect(window.sessionStorage.getItem("nexmaint.session")).toBeNull();
});

test("does not enter the app when the backend response lacks a token", async () => {
  authApi.login.mockResolvedValue({ data: { data: {} } });
  renderLogin(); fillCredentials();
  fireEvent.click(screen.getByRole("button", { name: "Đăng nhập", exact: true }));
  expect(await screen.findByRole("alert")).toHaveTextContent("Chưa thể đăng nhập");
  expect(screen.queryByRole("heading", { name: "Dashboard" })).not.toBeInTheDocument();
});

test("password visibility and password recovery assistance work without submitting", () => {
  renderLogin();
  const password = screen.getByLabelText("Mật khẩu");
  expect(password).toHaveAttribute("type", "password");
  fireEvent.click(screen.getByRole("button", { name: "Hiện mật khẩu" }));
  expect(password).toHaveAttribute("type", "text");
  fireEvent.click(screen.getByRole("button", { name: "Ẩn mật khẩu" }));
  expect(password).toHaveAttribute("type", "password");
  expect(screen.getByRole("link", { name: "Quên mật khẩu?" })).toHaveAttribute("href","/forgot-password");
  expect(authApi.login).not.toHaveBeenCalled();
});

test("rejects a whitespace-only identifier without making a request", async () => {
  renderLogin(); fillCredentials();
  fireEvent.change(screen.getByLabelText("Tên đăng nhập hoặc email"), { target: { value: "   " } });
  fireEvent.click(screen.getByRole("button", { name: "Đăng nhập", exact: true }));
  await waitFor(() => expect(screen.getByRole("alert")).toHaveTextContent("Vui lòng nhập"));
  expect(authApi.login).not.toHaveBeenCalled();
});
