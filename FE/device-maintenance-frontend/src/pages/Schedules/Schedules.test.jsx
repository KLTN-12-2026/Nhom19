import { fireEvent, render, screen, within } from "@testing-library/react";
import { MemoryRouter, Outlet, Route, Routes } from "react-router-dom";
import Schedules from ".";
import MaintenanceCalendar from "./Calendar";
import api from "../../api/scheduleApi";
import devices from "../../api/deviceApi";
import { canReadRequest, fromVnInput, monthCells, monthRange, vnDay } from "./shared";

jest.mock("../../api/scheduleApi",()=>({__esModule:true,default:{list:jest.fn(),detail:jest.fn(),create:jest.fn(),update:jest.fn(),status:jest.fn(),stop:jest.fn(),generate:jest.fn(),calendar:jest.fn(),upcoming:jest.fn(),overdue:jest.fn(),templates:jest.fn()}}));
jest.mock("../../api/deviceApi",()=>({__esModule:true,default:{lookup:jest.fn(),getById:jest.fn(),technicians:jest.fn()}}));
const plan={id:8,equipmentId:50,equipmentCode:"PC-050",equipmentName:"Máy tính",name:"Bảo trì máy tính",description:"Vệ sinh định kỳ",templateId:null,preferredTechnicianId:3,createdBy:2,intervalValue:1,intervalUnit:"MONTH",nextDueAt:"2026-11-30T02:00:00.123456Z",status:"ACTIVE",createdAt:"2026-11-01T01:00:00Z",updatedAt:"2026-11-01T01:00:00Z"};
const event={scheduleId:8,equipmentId:50,equipmentCode:"PC-050",equipmentName:"Máy tính",name:"Bảo trì máy tính",scheduledFor:"2026-11-25T02:00:00Z",requestId:30,requestStatus:"IN_PROGRESS",technicianId:3};
const paged=rows=>({data:{data:rows,total:rows.length,totalPages:rows.length ? 1 : 0}});
function mount(path="/maintenance-schedules",roleId=2){render(<MemoryRouter initialEntries={[path]} future={{v7_startTransition:true,v7_relativeSplatPath:true}}><Routes><Route element={<Outlet context={{account:{userId:roleId===3 ? 3 : 2,roleId}}}/>}><Route path="/maintenance-schedules" element={<Schedules/>}/><Route path="/maintenance-schedules/calendar" element={<MaintenanceCalendar/>}/></Route></Routes></MemoryRouter>);}
beforeEach(()=>{
  jest.clearAllMocks();api.list.mockResolvedValue(paged([plan]));api.detail.mockResolvedValue({data:{data:plan}});api.upcoming.mockResolvedValue(paged([{schedule:plan,dueAt:plan.nextDueAt,hasOpenRequest:true}]));api.overdue.mockResolvedValue(paged([{schedule:plan,dueAt:plan.nextDueAt,hasOpenRequest:true}]));api.calendar.mockResolvedValue({data:{data:[event]}});
  devices.technicians.mockResolvedValue(paged([{userId:3,fullName:"Kỹ thuật viên"}]));devices.lookup.mockResolvedValue({data:{data:{id:50,code:"PC-050",name:"Máy tính",categoryId:4,status:"ACTIVE"}}});devices.getById.mockResolvedValue({data:{data:{id:50,code:"PC-050",name:"Máy tính",categoryId:4,status:"ACTIVE"}}});api.templates.mockResolvedValue(paged([{id:12,name:"Kiểm tra máy tính",itemCount:5}]));
});
test("upcoming and overdue tabs use their specific APIs and nested schedule response",async()=>{
  mount();await screen.findByRole("button",{name:plan.name});fireEvent.click(screen.getByRole("tab",{name:"Sắp đến hạn"}));await screen.findByText("Có công việc chưa hoàn tất");expect(api.upcoming).toHaveBeenLastCalledWith({page:0,size:10,days:7},expect.anything());
  fireEvent.click(screen.getByRole("tab",{name:"Quá hạn"}));await screen.findByText("Có công việc chưa hoàn tất");expect(api.overdue).toHaveBeenLastCalledWith({page:0,size:10},expect.anything());
});
test("technician can view schedules without admin actions",async()=>{
  mount("/maintenance-schedules",3);await screen.findByRole("button",{name:plan.name});expect(screen.queryByRole("button",{name:/Tạo kế hoạch/})).not.toBeInTheDocument();expect(screen.queryByRole("button",{name:"Sửa"})).not.toBeInTheDocument();expect(screen.queryByRole("button",{name:"Tạo việc"})).not.toBeInTheDocument();
});
test("admin cannot access calendar or call its API",()=>{mount("/maintenance-schedules/calendar",2);expect(screen.getByRole("heading",{name:"Bạn không có quyền truy cập"})).toBeInTheDocument();expect(api.calendar).not.toHaveBeenCalled();});

test("resident calendar combines maintenance and repair and links to their work",async()=>{
  const repair={...event,eventId:"request-31",scheduleId:null,requestId:31,ownerId:2,name:"Máy in bị lỗi",requestType:"CORRECTIVE",equipmentCode:"PR-031"};
  api.calendar.mockResolvedValue({data:{data:[{...event,eventId:"request-30",ownerId:2,requestType:"PREVENTIVE"},repair]}});
  mount("/maintenance-schedules/calendar?month=2026-11",1);
  const calendar=await screen.findByRole("group",{name:"Lịch tháng 2026-11"});
  expect(within(calendar).getByRole("button",{name:/Bảo trì máy tính/})).toBeInTheDocument();
  fireEvent.click(within(calendar).getByRole("button",{name:/Máy in bị lỗi/}));
  expect(within(screen.getByRole("dialog")).getByRole("link",{name:"Xem công việc"})).toHaveAttribute("href","/maintenance-requests/31");
  fireEvent.click(within(screen.getByRole("dialog")).getByRole("button",{name:"Đóng"}));
  fireEvent.change(screen.getByLabelText("Loại công việc"),{target:{value:"CORRECTIVE"}});
  expect(within(calendar).queryByRole("button",{name:/Bảo trì máy tính/})).not.toBeInTheDocument();
});
test("create converts Vietnam wall time to UTC and filters templates by device category",async()=>{
  api.create.mockResolvedValue({data:{data:plan}});mount();await screen.findByRole("button",{name:plan.name});fireEvent.click(screen.getByRole("button",{name:/Tạo kế hoạch/}));const dialog=screen.getByRole("dialog");
  fireEvent.change(await within(dialog).findByLabelText(/Mã thiết bị/),{target:{value:"PC-050"}});fireEvent.click(within(dialog).getByRole("button",{name:"Tra cứu"}));await within(dialog).findByText("Máy tính");
  await within(dialog).findByRole("option",{name:"Kiểm tra máy tính · 5 hạng mục"});expect(api.templates).toHaveBeenCalledWith({active:true,categoryId:4,page:0,size:100});
  fireEvent.change(within(dialog).getByLabelText(/Tên kế hoạch/),{target:{value:"Vệ sinh máy tính"}});fireEvent.change(within(dialog).getByLabelText(/Lần đến hạn tiếp theo/),{target:{value:"2026-12-01T09:30"}});fireEvent.change(within(dialog).getByLabelText(/Mẫu checklist/),{target:{value:"12"}});
  fireEvent.click(within(dialog).getByRole("button",{name:"Lưu kế hoạch"}));await screen.findByText("Đã lưu kế hoạch bảo trì.");expect(api.create).toHaveBeenCalledWith({equipmentId:50,name:"Vệ sinh máy tính",description:null,templateId:12,preferredTechnicianId:null,intervalValue:1,intervalUnit:"MONTH",nextDueAt:"2026-12-01T02:30:00.000Z"});
});
test("editing preserves unchanged timestamp microseconds and immutable device",async()=>{
  api.update.mockResolvedValue({data:{data:plan}});mount();await screen.findByRole("button",{name:plan.name});fireEvent.click(screen.getByRole("button",{name:"Sửa"}));const dialog=screen.getByRole("dialog");const input=await within(dialog).findByLabelText(/Tên kế hoạch/);await within(dialog).findByRole("option",{name:"Kiểm tra máy tính · 5 hạng mục"});
  expect(within(dialog).getByLabelText(/Mã thiết bị/)).toHaveAttribute("readonly");fireEvent.change(input,{target:{value:"Tên mới"}});fireEvent.click(within(dialog).getByRole("button",{name:"Lưu kế hoạch"}));await screen.findByText("Đã lưu kế hoạch bảo trì.");expect(api.update).toHaveBeenCalledWith(8,expect.objectContaining({equipmentId:50,nextDueAt:plan.nextDueAt,name:"Tên mới"}));
});
test("generate uses the exact displayed occurrence and handles existing request",async()=>{
  api.generate.mockResolvedValue({status:200,data:{data:{id:30,title:"Bảo trì máy tính"}}});mount();await screen.findByRole("button",{name:plan.name});fireEvent.click(screen.getByRole("button",{name:"Tạo việc"}));const dialog=screen.getByRole("dialog");const confirm=await within(dialog).findByRole("button",{name:"Tạo công việc"});expect(api.generate).not.toHaveBeenCalled();fireEvent.click(confirm);expect(await within(dialog).findByRole("link",{name:"Mở chi tiết công việc"})).toHaveAttribute("href","/maintenance-requests/30");expect(api.generate).toHaveBeenCalledWith(8,plan.nextDueAt);
});
test("stopped schedules have no edit, resume or generate actions",async()=>{
  api.list.mockResolvedValue(paged([{...plan,status:"INACTIVE"}]));mount();await screen.findByRole("button",{name:plan.name});expect(screen.queryByRole("button",{name:"Sửa"})).not.toBeInTheDocument();expect(screen.queryByRole("button",{name:"Kích hoạt"})).not.toBeInTheDocument();expect(screen.queryByRole("button",{name:"Tạo việc"})).not.toBeInTheDocument();
});
test("calendar requests correct UTC bounds and opens generated work",async()=>{
  mount("/maintenance-schedules/calendar?month=2026-11",3);const calendar=await screen.findByRole("group",{name:"Lịch tháng 2026-11"});expect(api.calendar).toHaveBeenLastCalledWith({from:"2026-10-31T17:00:00.000Z",to:"2026-11-30T17:00:00.000Z"},expect.anything());
  fireEvent.click(within(calendar).getByRole("button",{name:/Bảo trì máy tính/}));const dialog=screen.getByRole("dialog");expect(within(dialog).getByRole("link",{name:"Xem công việc"})).toHaveAttribute("href","/maintenance-requests/30");fireEvent.click(within(dialog).getByRole("button",{name:"Đóng"}));fireEvent.click(screen.getByRole("button",{name:"Tháng sau"}));await screen.findByRole("group",{name:"Lịch tháng 2026-12"});expect(api.calendar).toHaveBeenLastCalledWith(monthRange("2026-12"),expect.anything());
});
test("calendar groups UTC evening occurrence into the next Vietnam date",async()=>{
  api.calendar.mockResolvedValue({data:{data:[{...event,scheduledFor:"2026-11-01T18:00:00Z",requestId:null}]}});mount("/maintenance-schedules/calendar?month=2026-11",3);await screen.findByRole("group",{name:"Lịch tháng 2026-11"});const day=screen.getByRole("button",{name:"Xem ngày 2026-11-02"});expect(within(day.parentElement).getByRole("button",{name:/Bảo trì máy tính/})).toBeInTheDocument();
});
test("Vietnam date helpers and calendar request visibility are independent of host timezone",()=>{
  expect(vnDay("2026-11-01T18:00:00Z")).toBe("2026-11-02");expect(fromVnInput("2026-12-01T09:30")).toBe("2026-12-01T02:30:00.000Z");expect(monthCells("2026-11")).toHaveLength(42);expect(monthCells("2026-11")[0]).toBe("2026-10-26");expect(canReadRequest(event,{roleId:3,userId:4})).toBe(false);expect(canReadRequest(event,{roleId:3,userId:3})).toBe(true);expect(canReadRequest({...event,technicianId:null,requestStatus:"PENDING"},{roleId:3,userId:4})).toBe(true);
});
