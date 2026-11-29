import { act, fireEvent, render, screen, within } from "@testing-library/react";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import ForgotPassword from "./ForgotPassword";
import authApi from "../../api/authApi";
import { clearSession, getSession, saveSession } from "../../utils/authSession";
jest.mock("../../api/authApi",()=>({__esModule:true,default:{requestPasswordReset:jest.fn(),verifyResetOtp:jest.fn(),resetPassword:jest.fn()}}));
beforeEach(()=>{jest.clearAllMocks();authApi.requestPasswordReset.mockResolvedValue({data:{data:{challengeId:"challenge"}}});authApi.verifyResetOtp.mockResolvedValue({data:{data:{resetToken:"reset"}}});authApi.resetPassword.mockResolvedValue({data:{}});});
afterEach(()=>{clearSession();jest.useRealTimers();});
function mount(){render(<MemoryRouter initialEntries={["/forgot-password"]} future={{v7_startTransition:true,v7_relativeSplatPath:true}}><Routes><Route path="/forgot-password" element={<ForgotPassword/>}/><Route path="/login" element={<h1>Trang đăng nhập</h1>}/></Routes></MemoryRouter>);}
async function account(){fireEvent.change(screen.getByLabelText("Tên đăng nhập hoặc email"),{target:{value:" alice@example.com "}});fireEvent.click(screen.getByRole("button",{name:"Tiếp tục"}));await screen.findByLabelText("Mã OTP");}
async function otp(){fireEvent.change(screen.getByLabelText("Mã OTP"),{target:{value:"1 2 3 4 5 6"}});fireEvent.click(screen.getByRole("button",{name:"Xác nhận OTP"}));await screen.findByLabelText("Mật khẩu mới");}
test("password mismatch shows failure popup on submit and can be corrected",async()=>{
  mount();await account();await otp();
  expect(authApi.requestPasswordReset).toHaveBeenCalledWith("alice@example.com");expect(authApi.verifyResetOtp).toHaveBeenCalledWith({challengeId:"challenge",otp:"123456"});
  fireEvent.change(screen.getByLabelText("Mật khẩu mới"),{target:{value:"NewPassword123"}});fireEvent.change(screen.getByLabelText("Xác nhận mật khẩu mới"),{target:{value:"Mismatch123"}});
  fireEvent.click(screen.getByRole("button",{name:"Đặt lại mật khẩu"}));
  expect(screen.getByRole("dialog")).toHaveTextContent("không trùng nhau");expect(authApi.resetPassword).not.toHaveBeenCalled();
  fireEvent.click(within(screen.getByRole("dialog")).getByRole("button",{name:"Thử lại"}));expect(screen.getByLabelText("Mật khẩu mới")).toHaveValue("NewPassword123");
});
test("successful reset displays success, clears old session, and returns to login",async()=>{
  jest.useFakeTimers();saveSession({accessToken:"old-token"},true);mount();await account();await otp();
  for(const label of ["Mật khẩu mới","Xác nhận mật khẩu mới"])fireEvent.change(screen.getByLabelText(label),{target:{value:"NewPassword123"}});
  fireEvent.click(screen.getByRole("button",{name:"Đặt lại mật khẩu"}));await screen.findByRole("heading",{name:"Đặt lại mật khẩu thành công"});
  expect(authApi.resetPassword).toHaveBeenCalledWith({challengeId:"challenge",resetToken:"reset",newPassword:"NewPassword123",confirmPassword:"NewPassword123"});expect(getSession()).toBeNull();
  act(()=>{jest.advanceTimersByTime(3000);});expect(screen.getByRole("heading",{name:"Trang đăng nhập"})).toBeInTheDocument();
});
test("wrong OTP and backend reset errors show failure popup without navigating",async()=>{
  authApi.verifyResetOtp.mockRejectedValueOnce({response:{status:400}});mount();await account();
  fireEvent.change(screen.getByLabelText("Mã OTP"),{target:{value:"000000"}});fireEvent.click(screen.getByRole("button",{name:"Xác nhận OTP"}));await screen.findByRole("dialog");
  expect(screen.getByRole("alert")).toHaveTextContent("Mã OTP không đúng");fireEvent.click(screen.getByRole("button",{name:"Thử lại"}));await otp();
  authApi.resetPassword.mockRejectedValueOnce({response:{status:409}});for(const label of ["Mật khẩu mới","Xác nhận mật khẩu mới"])fireEvent.change(screen.getByLabelText(label),{target:{value:"NewPassword123"}});
  fireEvent.click(screen.getByRole("button",{name:"Đặt lại mật khẩu"}));await screen.findByRole("dialog");expect(screen.getByRole("alert")).toHaveTextContent("Mật khẩu mới phải khác mật khẩu cũ.");
});
