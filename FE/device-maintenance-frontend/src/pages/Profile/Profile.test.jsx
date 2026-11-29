import { fireEvent, render, screen } from "@testing-library/react";
import { MemoryRouter, Outlet, Route, Routes } from "react-router-dom";
import Profile from ".";
import authApi from "../../api/authApi";
import technicianApi from "../../api/technicianApi";
import { clearSession, getSession, saveSession } from "../../utils/authSession";

jest.mock("../../api/authApi",()=>({__esModule:true,default:{updateMe:jest.fn()}}));
jest.mock("../../api/technicianApi",()=>({__esModule:true,default:{availability:jest.fn()}}));
afterEach(()=>{clearSession();jest.clearAllMocks();});

test.each([false,true])("technician can change availability from %s without losing identity or draft edits",async available=>{
  const account={userId:3,userName:"trungml",fullName:"Trung",email:"trung@example.com",roleId:3,active:true,available};
  const setAccount=jest.fn();saveSession({accessToken:"profile-token",user:account},true);
  technicianApi.availability.mockResolvedValue({data:{data:{userId:3,available:!available}}});
  render(<MemoryRouter><Routes><Route element={<Outlet context={{account,setAccount}}/>}><Route path="/" element={<Profile/>}/></Route></Routes></MemoryRouter>);
  fireEvent.change(screen.getByLabelText(/Họ và tên/),{target:{value:"Draft name"}});
  fireEvent.click(screen.getByRole("button",{name:available ? "Tạm ngừng nhận việc" : "Bật sẵn sàng nhận việc"}));
  await screen.findByRole("status");expect(technicianApi.availability).toHaveBeenCalledWith(3,!available);
  expect(setAccount).toHaveBeenCalledWith({...account,available:!available});
  expect(getSession()).toEqual({accessToken:"profile-token",user:{...account,available:!available}});
  expect(screen.getByLabelText(/Họ và tên/)).toHaveValue("Draft name");expect(authApi.updateMe).not.toHaveBeenCalled();
});
test("profile updates contact fields and preserves server-managed identity",async()=>{
  const account={userId:10,userName:"alice",fullName:"Alice",email:"alice@example.com",phone:null,roleId:1,active:true};
  const setAccount=jest.fn();authApi.updateMe.mockResolvedValue({data:{data:{...account,fullName:"New Alice"}}});
  render(<MemoryRouter future={{v7_startTransition:true,v7_relativeSplatPath:true}}><Routes><Route element={<Outlet context={{account,setAccount}}/>}><Route path="/" element={<Profile/>}/></Route></Routes></MemoryRouter>);
  expect(screen.getByLabelText("Tên đăng nhập")).toHaveAttribute("readonly");
  expect(screen.getByRole("button",{name:"Lưu thay đổi"})).toBeDisabled();
  fireEvent.change(screen.getByLabelText(/Họ và tên/),{target:{value:"New Alice"}});
  fireEvent.click(screen.getByRole("button",{name:"Lưu thay đổi"}));
  await screen.findByText("Đã cập nhật hồ sơ cá nhân.");
  expect(authApi.updateMe).toHaveBeenCalledWith({fullName:"New Alice",email:"alice@example.com",phone:null});
  expect(setAccount).toHaveBeenCalledWith({...account,fullName:"New Alice"});
});
