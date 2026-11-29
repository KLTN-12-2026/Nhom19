import { act, fireEvent, render, screen } from "@testing-library/react";
import { MemoryRouter, Outlet, Route, Routes } from "react-router-dom";
import Profile from ".";
import authApi from "../../api/authApi";
import { clearSession, getSession, saveSession } from "../../utils/authSession";

jest.mock("../../api/authApi",()=>({__esModule:true,default:{verifyPassword:jest.fn(),changePassword:jest.fn(),updateMe:jest.fn()}}));
const account={userId:10,userName:"alice",fullName:"Alice",email:"alice@example.com",roleId:1,active:true};
function mount() {
  saveSession({accessToken:"old-token",user:account},true);
  render(<MemoryRouter initialEntries={["/profile"]} future={{v7_startTransition:true,v7_relativeSplatPath:true}}><Routes>
    <Route element={<Outlet context={{account,setAccount:jest.fn()}}/>}><Route path="/profile" element={<Profile/>}/></Route>
    <Route path="/login" element={<h1>Trang đăng nhập</h1>}/>
  </Routes></MemoryRouter>);
  fireEvent.click(screen.getByRole("button",{name:"Đổi mật khẩu"}));
}
function fillCurrent(value="OldPassword123") {
  const input=screen.getByLabelText("Mật khẩu hiện tại");
  fireEvent.change(input,{target:{value}});fireEvent.blur(input);
}
async function validCurrent() {
  fillCurrent();await screen.findByText("✓ Mật khẩu hiện tại chính xác.");
}
beforeEach(()=>{jest.clearAllMocks();authApi.verifyPassword.mockResolvedValue({data:{data:{valid:true}}});});
afterEach(()=>{clearSession();jest.useRealTimers();});

test("checks current password on blur and blocks new passwords until it is correct",async()=>{
  authApi.verifyPassword.mockResolvedValueOnce({data:{data:{valid:false}}});
  mount();expect(screen.getByLabelText("Mật khẩu mới")).toBeDisabled();
  fireEvent.change(screen.getByLabelText("Mật khẩu hiện tại"),{target:{value:"WrongPassword123"}});
  expect(authApi.verifyPassword).not.toHaveBeenCalled();
  fireEvent.blur(screen.getByLabelText("Mật khẩu hiện tại"));
  await screen.findByText("Mật khẩu hiện tại không đúng.");
  expect(authApi.verifyPassword).toHaveBeenCalledWith("WrongPassword123");
  expect(screen.getByLabelText("Mật khẩu mới")).toBeDisabled();
  await validCurrent();expect(screen.getByLabelText("Mật khẩu mới")).toBeEnabled();
  fireEvent.change(screen.getByLabelText("Mật khẩu mới"),{target:{value:"NewPassword123"}});
  fireEvent.change(screen.getByLabelText("Xác nhận mật khẩu mới"),{target:{value:"Mismatch123"}});
  expect(screen.getByText("Mật khẩu xác nhận chưa khớp.")).toBeInTheDocument();
  expect(screen.getByRole("button",{name:"Lưu mật khẩu mới"})).toBeDisabled();
});

test("ignores a verification result for an edited current password",async()=>{
  let resolve;authApi.verifyPassword.mockImplementationOnce(()=>new Promise(done=>{resolve=done;}));
  mount();fillCurrent();
  fireEvent.change(screen.getByLabelText("Mật khẩu hiện tại"),{target:{value:"AnotherPassword123"}});
  await act(async()=>{resolve({data:{data:{valid:true}}});});
  expect(screen.getByLabelText("Mật khẩu mới")).toBeDisabled();
  expect(screen.queryByText("✓ Mật khẩu hiện tại chính xác.")).not.toBeInTheDocument();
});

test("success clears both token stores, shows popup and automatically redirects to login",async()=>{
  jest.useFakeTimers();authApi.changePassword.mockResolvedValue({data:{}});
  mount();await validCurrent();
  fireEvent.change(screen.getByLabelText("Mật khẩu mới"),{target:{value:"NewPassword123"}});
  fireEvent.change(screen.getByLabelText("Xác nhận mật khẩu mới"),{target:{value:"NewPassword123"}});
  fireEvent.click(screen.getByRole("button",{name:"Lưu mật khẩu mới"}));
  await screen.findByRole("heading",{name:"Đổi mật khẩu thành công"});
  expect(authApi.changePassword).toHaveBeenCalledWith({currentPassword:"OldPassword123",newPassword:"NewPassword123",confirmPassword:"NewPassword123"});
  expect(getSession()).toBeNull();
  expect(localStorage.getItem("nexmaint.session")).toBeNull();
  expect(sessionStorage.getItem("nexmaint.session")).toBeNull();
  expect(screen.queryByLabelText("Mật khẩu hiện tại")).not.toBeInTheDocument();
  act(()=>{jest.advanceTimersByTime(3000);});
  expect(screen.getByRole("heading",{name:"Trang đăng nhập"})).toBeInTheDocument();
});

test("server rejection keeps session and asks for current password again",async()=>{
  authApi.changePassword.mockRejectedValue({response:{status:403}});
  mount();await validCurrent();
  fireEvent.change(screen.getByLabelText("Mật khẩu mới"),{target:{value:"NewPassword123"}});
  fireEvent.change(screen.getByLabelText("Xác nhận mật khẩu mới"),{target:{value:"NewPassword123"}});
  fireEvent.click(screen.getByRole("button",{name:"Lưu mật khẩu mới"}));
  await screen.findByText("Mật khẩu hiện tại không đúng. Vui lòng kiểm tra lại.");
  expect(getSession()?.accessToken).toBe("old-token");
  expect(screen.getByLabelText("Mật khẩu mới")).toBeDisabled();
});
