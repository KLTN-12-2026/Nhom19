import { act, fireEvent, render, screen, waitFor, within } from "@testing-library/react";
import { MemoryRouter, Outlet, Route, Routes } from "react-router-dom";
import MainLayout from "../../layouts/MainLayout";
import api from "../../api/notificationApi";
import { clearSession, saveSession } from "../../utils/authSession";

jest.mock("../../api/notificationApi",()=>({__esModule:true,default:{list:jest.fn(),unreadCount:jest.fn(),read:jest.fn(),readAll:jest.fn()}}));
const row={id:1,title:"Bạn được phân công sửa chữa · PC-500",content:"Yêu cầu #42 · Computer",requestId:42,read:false,createdAt:"2026-11-29T09:00:00Z"};
const page=(rows=[row],totalPages=1)=>({data:{data:rows,total:rows.length,totalPages}});
function mount(roleId=1){
  const account={userId:100+roleId,roleId,fullName:"Test User"};
  saveSession({accessToken:"token",user:account},false);
  return render(<MemoryRouter initialEntries={["/profile"]} future={{v7_startTransition:true,v7_relativeSplatPath:true}}><Routes><Route element={<Outlet context={{account}}/>}><Route element={<MainLayout/>}><Route path="/profile" element={<h1>Hồ sơ</h1>}/><Route path="/maintenance-requests/:id" element={<h1>Chi tiết yêu cầu 42</h1>}/></Route></Route></Routes></MemoryRouter>);
}
beforeEach(()=>{jest.clearAllMocks();api.unreadCount.mockResolvedValue({data:{data:{count:1}}});api.list.mockResolvedValue(page());api.read.mockResolvedValue({data:{data:{...row,read:true}}});api.readAll.mockResolvedValue({data:{}});});
afterEach(()=>{clearSession();jest.useRealTimers();});
test.each([1,2,3])("role %s has a notification bell beside the profile and can open its notifications",async role=>{
  mount(role);const bell=await screen.findByRole("button",{name:"Thông báo, 1 chưa đọc"});
  expect(api.list).not.toHaveBeenCalled();fireEvent.click(bell);
  expect(await screen.findByText(row.title)).toBeInTheDocument();
  expect(api.list).toHaveBeenCalledWith({page:0,size:8});
  expect(screen.getByRole("region",{name:"Danh sách thông báo"})).toBeInTheDocument();
  await act(async()=>{fireEvent.keyDown(document,{key:"Escape"});});expect(screen.queryByText(row.title)).not.toBeInTheDocument();expect(bell).toHaveFocus();
});
test("opening a notification marks it read and navigates to its request",async()=>{
  mount();fireEvent.click(await screen.findByRole("button",{name:"Thông báo, 1 chưa đọc"}));
  fireEvent.click(await screen.findByRole("button",{name:new RegExp(row.title)}));
  await screen.findByRole("heading",{name:"Chi tiết yêu cầu 42"});expect(api.read).toHaveBeenCalledWith(1);
  expect(screen.queryByRole("region",{name:"Danh sách thông báo"})).not.toBeInTheDocument();
});
test("mark all read refreshes the unread count and notification state",async()=>{
  mount();fireEvent.click(await screen.findByRole("button",{name:"Thông báo, 1 chưa đọc"}));await screen.findByText(row.title);
  api.unreadCount.mockResolvedValue({data:{data:{count:0}}});api.list.mockResolvedValue(page([{...row,read:true}]));
  fireEvent.click(screen.getByRole("button",{name:"Đọc tất cả"}));
  await screen.findByText("0 chưa đọc");expect(api.readAll).toHaveBeenCalledTimes(1);
  expect(within(screen.getByRole("region",{name:"Danh sách thông báo"})).getByLabelText("Đã đọc")).toBeInTheDocument();
});
test("load failures can be retried and empty notifications have an explanation",async()=>{
  api.list.mockRejectedValueOnce(new Error("offline"));mount();fireEvent.click(await screen.findByRole("button",{name:"Thông báo, 1 chưa đọc"}));
  await screen.findByRole("alert");api.list.mockResolvedValue(page([]));fireEvent.click(screen.getByRole("button",{name:"Thử lại"}));await screen.findByText("Bạn chưa có thông báo");
});
test("periodic updates and successful-action events refresh the badge",async()=>{
  jest.useFakeTimers();const hidden=Object.getOwnPropertyDescriptor(document,"hidden");Object.defineProperty(document,"hidden",{configurable:true,value:false});
  try {
    mount();await screen.findByRole("button",{name:"Thông báo, 1 chưa đọc"});
    api.unreadCount.mockResolvedValue({data:{data:{count:2}}});
    await act(async()=>{jest.advanceTimersByTime(20000);});expect(screen.getByRole("button",{name:"Thông báo, 2 chưa đọc"})).toBeInTheDocument();
    api.unreadCount.mockResolvedValue({data:{data:{count:3}}});
    await act(async()=>{window.dispatchEvent(new Event("notifications:changed"));});
    await waitFor(()=>expect(screen.getByRole("button",{name:"Thông báo, 3 chưa đọc"})).toBeInTheDocument());
  }finally{if(hidden)Object.defineProperty(document,"hidden",hidden);else delete document.hidden;}
});
