import { fireEvent, render, screen, within } from "@testing-library/react";
import { MemoryRouter, Outlet, Route, Routes } from "react-router-dom";
import Accounts from ".";
import api from "../../api/accountApi";

jest.mock("../../api/accountApi",()=>({__esModule:true,default:{list:jest.fn(),roles:jest.fn(),detail:jest.fn(),create:jest.fn(),update:jest.fn(),status:jest.fn(),remove:jest.fn()}}));
const account={userId:2,userName:"admin",roleId:2};
const row={userId:10,userName:"alice",fullName:"Alice Nguyen",email:"alice@example.com",phone:null,roleId:1,active:true};
function mount(user=account){return render(<MemoryRouter future={{v7_startTransition:true,v7_relativeSplatPath:true}}><Routes><Route element={<Outlet context={{account:user,setAccount:jest.fn()}}/>}><Route path="/" element={<Accounts/>}/></Route></Routes></MemoryRouter>);}
beforeEach(()=>{
  jest.clearAllMocks();api.list.mockResolvedValue({data:{data:[row],total:1,totalPages:1}});
  api.roles.mockResolvedValue({data:{data:[{roleId:1},{roleId:2},{roleId:3}]}});
  api.detail.mockResolvedValue({data:{data:row}});
});
test("non-admin cannot list accounts",()=>{mount({...account,roleId:1});expect(screen.getByText("Bạn không có quyền truy cập")).toBeInTheDocument();expect(api.list).not.toHaveBeenCalled();});
test("filters are sent to the backend and detail is loaded on demand",async()=>{
  mount();await screen.findByText("Alice Nguyen");
  fireEvent.change(screen.getByLabelText("Tìm kiếm"),{target:{value:"alice"}});
  fireEvent.change(screen.getByLabelText("Vai trò"),{target:{value:"1"}});
  fireEvent.click(screen.getByRole("button",{name:"Áp dụng"}));
  await screen.findByText("Alice Nguyen");
  expect(api.list).toHaveBeenLastCalledWith({page:0,size:10,search:"alice",roleId:"1"},expect.anything());
  fireEvent.click(screen.getByRole("button",{name:"Xem alice"}));
  const dialog=await screen.findByRole("dialog");await within(dialog).findByText("alice@example.com");
  expect(api.detail).toHaveBeenCalledWith(10);
});
test("creation submits roleId and fields matching the backend DTO",async()=>{
  api.create.mockResolvedValue({data:{data:{userId:11}}});mount();await screen.findByText("Alice Nguyen");
  fireEvent.click(screen.getByRole("button",{name:/Thêm tài khoản/}));
  const dialog=screen.getByRole("dialog");
  const name=await within(dialog).findByLabelText(/Họ và tên/);
  fireEvent.change(name,{target:{value:"New Technician"}});
  fireEvent.change(within(dialog).getByLabelText(/Tên đăng nhập/),{target:{value:"newtech"}});
  fireEvent.change(within(dialog).getByLabelText(/Email/),{target:{value:"newtech@example.com"}});
  fireEvent.change(within(dialog).getByLabelText(/Vai trò/),{target:{value:"3"}});
  fireEvent.change(within(dialog).getByLabelText(/Mật khẩu ban đầu/),{target:{value:"long-password"}});
  fireEvent.click(within(dialog).getByRole("button",{name:"Tạo tài khoản"}));
  await screen.findByText("Đã tạo tài khoản mới.");
  expect(api.create).toHaveBeenCalledWith({userName:"newtech",fullName:"New Technician",email:"newtech@example.com",phone:null,roleId:3,password:"long-password"});
});
test("delete requires confirmation before calling the API",async()=>{
  api.remove.mockResolvedValue({data:{}});mount();await screen.findByText("Alice Nguyen");
  fireEvent.click(screen.getByRole("button",{name:"Xóa alice"}));
  const dialog=screen.getByRole("dialog");await within(dialog).findByText("alice@example.com");
  expect(api.remove).not.toHaveBeenCalled();
  fireEvent.click(within(dialog).getByRole("button",{name:"Xóa tài khoản"}));
  await screen.findByText("Đã xóa mềm tài khoản.");expect(api.remove).toHaveBeenCalledWith(10);
});

test("editing preserves the backend contract and locking is confirmed separately",async()=>{
  api.update.mockResolvedValue({data:{data:{...row,fullName:"Alice Updated",roleId:3}}});
  api.status.mockResolvedValue({data:{data:{...row,active:false}}});
  mount();await screen.findByText("Alice Nguyen");
  fireEvent.click(screen.getByRole("button",{name:"Sửa alice"}));
  let dialog=screen.getByRole("dialog");
  fireEvent.change(await within(dialog).findByLabelText(/Họ và tên/),{target:{value:"Alice Updated"}});
  fireEvent.change(within(dialog).getByLabelText(/Vai trò/),{target:{value:"3"}});
  fireEvent.click(within(dialog).getByRole("button",{name:"Lưu thay đổi"}));
  await screen.findByText("Đã cập nhật tài khoản.");
  expect(api.update).toHaveBeenCalledWith(10,{userName:"alice",fullName:"Alice Updated",email:"alice@example.com",phone:null,roleId:3});
  fireEvent.click(screen.getByRole("button",{name:"Khóa alice"}));
  dialog=screen.getByRole("dialog");await within(dialog).findByText("alice@example.com");
  expect(api.status).not.toHaveBeenCalled();
  fireEvent.click(within(dialog).getByRole("button",{name:"Khóa tài khoản"}));
  await screen.findByText("Đã cập nhật trạng thái tài khoản.");expect(api.status).toHaveBeenCalledWith(10,false);
});
