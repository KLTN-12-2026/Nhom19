import { act, fireEvent, render, screen, waitFor, within } from "@testing-library/react";
import { MemoryRouter, Outlet, Route, Routes } from "react-router-dom";
import Dashboard from ".";
import api from "../../api/dashboardApi";
import technicianApi from "../../api/technicianApi";
import { clearSession, getSession, saveSession } from "../../utils/authSession";

jest.mock("../../api/dashboardApi",()=>({__esModule:true,default:{summary:jest.fn()}}));
jest.mock("../../api/technicianApi",()=>({__esModule:true,default:{availability:jest.fn()}}));
const row={id:42,equipmentId:5,equipmentCode:"PC-042",equipmentName:"Máy tính thật",requesterId:101,requesterFullName:"Nguyễn An",technicianId:103,technicianFullName:"Kỹ thuật viên thật",requestType:"CORRECTIVE",title:"Yêu cầu thật từ API",status:"IN_PROGRESS",createdAt:"2026-11-29T03:00:00Z",workDate:"2026-11-29"};
function sample(role=2){
  return {
    generatedAt:"2026-11-29T10:00:00Z",today:"2026-11-29",period:"week",
    equipmentCount:role===2 ? 7 : role===1 ? 2 : 0,
    equipmentStatusCounts:{ACTIVE:role===2 ? 4 : 2,UNDER_MAINTENANCE:role===2 ? 2 : 0,INACTIVE:role===2 ? 1 : 0,RETIRED:0},
    requestStatusCounts:{CREATED:0,PENDING:1,ASSIGNED:1,ACCEPTED:0,IN_PROGRESS:2,ON_HOLD:0,RESOLVED:1,COMPLETED:2,SELF_RESOLVED:0,CANCELLED:1},
    averageRating:role===3 ? 4.5 : null,ratingCount:role===3 ? 2 : 0,
    available:true,dailyCapacity:role===3 ? {used:2,remaining:2,limit:4} : null,completedThisWeek:2,
    trends:Array.from({length:7},(_,i)=>({label:i===6 ? "CN" : "T"+(i+2),from:"2026-11-"+(23+i),to:"2026-11-"+(24+i),created:i===0 ? 3 : 0,completed:i===1 ? 2 : 0})),
    recentRequests:[row],todayJobs:[row],
    upcoming:[{eventId:"plan-1",name:"Bảo trì thật",equipmentCode:"PC-042",equipmentName:"Máy tính thật",scheduledFor:"2026-11-30T02:00:00Z",requestType:"PREVENTIVE",requestId:null}],
    activities:[{id:9,title:"Thông báo thật của tôi",requestId:42,createdAt:"2026-11-29T04:00:00Z"}],
  };
}
function resolve(data){api.summary.mockResolvedValue({data:{data}});}
function mount(roleId){
  const account={userId:100+roleId,roleId,fullName:"Nguyễn An",userName:"an",available:false};
  const setAccount=jest.fn();
  saveSession({accessToken:"dashboard-token",user:account},true);
  const view=render(<MemoryRouter initialEntries={["/dashboard"]} future={{v7_startTransition:true,v7_relativeSplatPath:true}}><Routes><Route element={<Outlet context={{account,setAccount}}/>}><Route path="/dashboard" element={<Dashboard/>}/><Route path="/maintenance-requests/:id" element={<h1>Chi tiết yêu cầu thật</h1>}/></Route></Routes></MemoryRouter>);
  return {...view,setAccount};
}
beforeEach(()=>{jest.clearAllMocks();resolve(sample(2));});
afterEach(()=>{clearSession();jest.useRealTimers();});

test("admin renders API totals, real chart values, and loads a different period",async()=>{
  mount(2);
  await screen.findByRole("heading",{name:"Tình trạng thiết bị"});
  expect(api.summary).toHaveBeenCalledWith({period:"week"});
  expect(screen.getByText("Tổng thiết bị").closest("section")).toHaveTextContent("7");
  expect(screen.getByRole("img",{name:"Biểu đồ tuần: 3 yêu cầu mới, 2 hoàn tất"})).toBeInTheDocument();
  expect(screen.queryByText("Chi phí duyệt tháng này")).not.toBeInTheDocument();
  expect(screen.queryByText("Dữ liệu minh họa")).not.toBeInTheDocument();
  const data={...sample(),period:"month"};resolve(data);
  fireEvent.change(screen.getByLabelText("Khoảng thời gian biểu đồ"),{target:{value:"month"}});
  await screen.findByRole("img",{name:/Biểu đồ tháng/});
  expect(api.summary).toHaveBeenLastCalledWith({period:"month"});
});

test("user confirmation filter fetches matching requests from the server",async()=>{
  resolve(sample(1));mount(1);await screen.findByRole("heading",{name:"Yêu cầu của tôi"});
  expect(screen.queryByRole("heading",{name:"Tình trạng thiết bị"})).not.toBeInTheDocument();
  expect(screen.queryByText("Chi phí duyệt tháng này")).not.toBeInTheDocument();
  resolve({...sample(1),recentRequests:[{...row,status:"RESOLVED",title:"Yêu cầu cần xác nhận"}]});
  fireEvent.click(screen.getByRole("button",{name:"Xem yêu cầu chờ xác nhận"}));
  await screen.findByRole("link",{name:"Yêu cầu cần xác nhận"});
  expect(api.summary).toHaveBeenLastCalledWith({period:"week",status:"RESOLVED"});
  expect(screen.queryByRole("link",{name:row.title})).not.toBeInTheDocument();
  expect(screen.getByRole("heading",{name:"Lịch 7 ngày tới"})).toBeInTheDocument();
  expect(screen.getByText("Thông báo thật của tôi")).toBeInTheDocument();
});

test("request links navigate to actual details instead of a sample modal",async()=>{
  mount(2);fireEvent.click(await screen.findByRole("link",{name:"Xem yêu cầu #42"}));
  expect(await screen.findByRole("heading",{name:"Chi tiết yêu cầu thật"})).toBeInTheDocument();
  expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
});

test("technician availability is read from server and saved through the real API",async()=>{
  resolve(sample(3));technicianApi.availability.mockResolvedValue({data:{data:{available:false}}});
  const view=mount(3);
  const toggle=await screen.findByRole("switch");
  expect(toggle).toHaveAttribute("aria-checked","true");
  expect(screen.getByText("Công việc hôm nay", {selector:".db-metric-top span"}).closest("section")).toHaveTextContent("2/4");
  fireEvent.click(toggle);
  await waitFor(()=>expect(toggle).toHaveAttribute("aria-checked","false"));
  expect(technicianApi.availability).toHaveBeenCalledWith(103,false);
  expect(view.setAccount).toHaveBeenCalledWith(expect.objectContaining({userId:103,available:false}));
  expect(getSession()).toEqual(expect.objectContaining({accessToken:"dashboard-token",user:expect.objectContaining({available:false})}));
  expect(screen.queryByText(/Tiến độ minh họa/)).not.toBeInTheDocument();
  expect(screen.getByText("Đánh giá trung bình").closest("section")).toHaveTextContent("4,5");
});

test("failed availability mutation keeps server state and reports failure",async()=>{
  resolve(sample(3));technicianApi.availability.mockRejectedValue({response:{status:500}});
  mount(3);const toggle=await screen.findByRole("switch");fireEvent.click(toggle);
  expect(await screen.findByRole("alert")).toHaveTextContent("Không thể cập nhật trạng thái nhận việc");
  expect(toggle).toHaveAttribute("aria-checked","true");
});

test("empty data renders zero, empty lists, and no invented chart values",async()=>{
  const data=sample();data.equipmentCount=0;data.equipmentStatusCounts={};
  data.requestStatusCounts={};data.recentRequests=[];
  data.trends=data.trends.map(point=>({...point,created:0,completed:0}));resolve(data);
  mount(2);await screen.findByText("Chưa có yêu cầu phù hợp.");
  expect(screen.getByRole("img",{name:"Biểu đồ tuần: 0 yêu cầu mới, 0 hoàn tất"})).toBeInTheDocument();
  expect(screen.getByText("Tổng thiết bị").closest("section")).toHaveTextContent("0");
});

test("initial failures show a retry without displaying fake metrics",async()=>{
  api.summary.mockRejectedValueOnce({response:{status:500}});mount(1);
  await screen.findByRole("alert");expect(screen.queryByText("Thiết bị của tôi")).not.toBeInTheDocument();
  resolve(sample(1));fireEvent.click(screen.getByRole("button",{name:"Thử lại"}));
  await screen.findByText("Thiết bị của tôi");
});

test("visible dashboard refreshes totals every thirty seconds",async()=>{
  jest.useFakeTimers();const hidden=Object.getOwnPropertyDescriptor(document,"hidden");
  Object.defineProperty(document,"hidden",{configurable:true,value:false});
  try{
    mount(2);await screen.findByRole("heading",{name:"Tình trạng thiết bị"});
    resolve({...sample(),equipmentCount:9,equipmentStatusCounts:{ACTIVE:9}});
    await act(async()=>{jest.advanceTimersByTime(30000);});
    expect(within(screen.getByText("Tổng thiết bị").closest("section")).getByText("9")).toBeInTheDocument();
  }finally{if(hidden)Object.defineProperty(document,"hidden",hidden);else delete document.hidden;}
});

