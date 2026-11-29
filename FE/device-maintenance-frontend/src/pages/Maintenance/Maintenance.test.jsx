import { fireEvent, render, screen, waitFor, within } from "@testing-library/react";
import { MemoryRouter, Outlet, Route, Routes } from "react-router-dom";
import Maintenance from ".";
import RequestDetail from "./RequestDetail";
import RequestDialog from "./RequestDialog";
import { Checklist, Comments, Feedback } from "./RequestPanels";
import { availableActions } from "./shared";
import { vnDay } from "../Schedules/shared";
import api from "../../api/maintenanceApi";
import deviceApi from "../../api/deviceApi";
jest.mock("../../api/maintenanceApi",()=>({__esModule:true,default:{creationAvailability:jest.fn(),list:jest.fn(),detail:jest.fn(),create:jest.fn(),update:jest.fn(),action:jest.fn(),progress:jest.fn(),timeline:jest.fn(),comments:jest.fn(),comment:jest.fn(),editComment:jest.fn(),deleteComment:jest.fn(),feedback:jest.fn(),saveFeedback:jest.fn(),checklist:jest.fn(),saveChecklist:jest.fn(),costs:jest.fn(),createCost:jest.fn(),reviewCost:jest.fn()}}));
jest.mock("../../api/deviceApi",()=>({__esModule:true,default:{dailyCapacity:jest.fn(),lookup:jest.fn(),getById:jest.fn(),technicians:jest.fn()}}));
const row={id:10,equipmentId:50,equipmentCode:"PC-050",equipmentName:"Máy tính",requesterId:1,technicianId:3,title:"Máy tính không khởi động",description:"Không lên nguồn",status:"IN_PROGRESS",requestType:"CORRECTIVE",createdAt:"2026-11-25T01:00:00Z"};
const user={userId:1,roleId:1},tech={userId:3,roleId:3,available:true},admin={userId:2,roleId:2};
const paged=data=>({data:{data,total:data.length,totalPages:data.length ? 1 : 0}});
function mount(account=user,path="/maintenance-requests"){render(<MemoryRouter initialEntries={[path]} future={{v7_startTransition:true,v7_relativeSplatPath:true}}><Routes><Route element={<Outlet context={{account}}/>}><Route path="/maintenance-requests" element={<Maintenance/>}/><Route path="/maintenance-requests/:id" element={<RequestDetail/>}/></Route></Routes></MemoryRouter>);}
beforeEach(()=>{jest.clearAllMocks();api.creationAvailability.mockResolvedValue({data:{data:{allowed:true}}});deviceApi.dailyCapacity.mockResolvedValue({data:{data:[{userId:3,used:0,limit:4,remaining:4}]}});api.list.mockResolvedValue(paged([row]));api.detail.mockResolvedValue({data:{data:row}});});

test("dashboard status link initializes the maintenance list filter",async()=>{
  mount(admin,"/maintenance-requests?status=PENDING");
  await screen.findByRole("link",{name:row.title});
  expect(api.list).toHaveBeenCalledWith(expect.objectContaining({status:"PENDING"}),false,expect.anything());
});

test("maintenance day blocks all device repair creation and explains tomorrow",async()=>{
  api.creationAvailability.mockResolvedValue({data:{data:{allowed:false,message:"Hôm nay là lịch bảo trì định kỳ của bạn. Vui lòng trao đổi trực tiếp với kỹ thuật viên hoặc gửi yêu cầu vào ngày hôm sau."}}});
  render(<RequestDialog mode="create" onClose={jest.fn()} onSaved={jest.fn()}/>);
  expect(await screen.findByRole("alert")).toHaveTextContent("ngày hôm sau");
  expect(screen.getByLabelText(/Mã thiết bị/)).toBeDisabled();
  expect(screen.getByRole("button",{name:"Tạo yêu cầu"})).toBeDisabled();
  expect(api.create).not.toHaveBeenCalled();
});

test("full technician is disabled and admin can choose the next day",async()=>{
  deviceApi.technicians.mockResolvedValue(paged([{userId:3,fullName:"Technician A",openTasks:4}]));
  deviceApi.dailyCapacity.mockResolvedValue({data:{data:[{userId:3,used:4,limit:4,remaining:0}]}});
  api.action.mockResolvedValue({data:{data:row}});
  render(<RequestDialog mode="assign" row={{...row,technicianId:null}} onClose={jest.fn()} onSaved={jest.fn()}/>);
  expect(await screen.findByRole("option",{name:/Đã kín lịch/})).toBeDisabled();
  const tomorrow=vnDay(new Date(Date.now()+86400000));
  deviceApi.dailyCapacity.mockResolvedValue({data:{data:[{userId:3,used:3,limit:4,remaining:1}]}});
  fireEvent.change(screen.getByLabelText(/Ngày xử lý/),{target:{value:tomorrow}});
  expect(await screen.findByRole("option",{name:/3\/4 việc/})).toBeEnabled();
  fireEvent.change(screen.getByLabelText(/Kỹ thuật viên sẵn sàng/),{target:{value:"3"}});
  fireEvent.click(screen.getByRole("button",{name:"Xác nhận"}));
  await waitFor(()=>expect(api.action).toHaveBeenCalledWith(10,"assign",{technicianId:3,note:null,workDate:tomorrow}));
});

test("user list hides equipment id filter and priority column and displays technician full name",async()=>{
  api.list.mockResolvedValue(paged([{...row,technicianFullName:"Nguyễn Văn Trung"}]));mount();
  await screen.findByText("Nguyễn Văn Trung");expect(screen.queryByLabelText("ID thiết bị")).not.toBeInTheDocument();
  expect(screen.queryByRole("columnheader",{name:"Ưu tiên"})).not.toBeInTheDocument();expect(screen.queryByText("#3")).not.toBeInTheDocument();
});

test("admin retains coordination filters without priority",async()=>{
  mount(admin);await screen.findByRole("link",{name:row.title});
  expect(screen.getByLabelText("ID thiết bị")).toBeInTheDocument();expect(screen.queryByRole("columnheader",{name:"Ưu tiên"})).not.toBeInTheDocument();
});

test.each([user,admin,tech])("request list and actions do not expose priority for role $roleId",async account=>{
  mount(account);await screen.findByRole("link",{name:row.title});
  expect(screen.queryByLabelText("Ưu tiên")).not.toBeInTheDocument();
  expect(screen.queryByRole("columnheader",{name:"Ưu tiên"})).not.toBeInTheDocument();
  expect(availableActions(row,account)).not.toContain("priority");
});

test("request count uses the filtered API total across pages",async()=>{
  api.list.mockResolvedValue({data:{data:[row],total:27,totalPages:3}});mount();
  await screen.findByText("Tìm thấy 27 yêu cầu phù hợp với bộ lọc hiện tại.");
  expect(screen.queryByText("Danh sách được giới hạn theo quyền truy cập của bạn.")).not.toBeInTheDocument();
});

test("request information displays people's names instead of account ids",async()=>{
  api.detail.mockResolvedValue({data:{data:{...row,requesterFullName:"Nguyễn Văn An",technicianFullName:"Nguyễn Văn Trung"}}});
  mount(user,"/maintenance-requests/10");await screen.findByRole("heading",{name:row.title});
  expect(screen.getByText("Nguyễn Văn An")).toBeInTheDocument();expect(screen.getByText("Nguyễn Văn Trung")).toBeInTheDocument();
  expect(screen.queryByText(/Tài khoản #/)).not.toBeInTheDocument();
});

test.each([admin,tech])("staff request detail omits all cost controls for role $roleId",async account=>{
  mount(account,"/maintenance-requests/10");await screen.findByRole("heading",{name:row.title});
  expect(screen.queryByRole("tab",{name:"Chi phí"})).not.toBeInTheDocument();
  expect(screen.queryByRole("button",{name:"Khai báo chi phí"})).not.toBeInTheDocument();
  expect(api.costs).not.toHaveBeenCalled();
});

test("QR lookup forbidden by ownership prevents creating a repair request",async()=>{
  deviceApi.lookup.mockRejectedValue({response:{status:403}});
  render(<RequestDialog mode="create" onClose={jest.fn()} onSaved={jest.fn()}/>);
  fireEvent.change(screen.getByLabelText(/Mã thiết bị/),{target:{value:"APT-B202-HEATER"}});
  fireEvent.click(screen.getByRole("button",{name:"Tra cứu"}));
  expect(await screen.findByRole("alert")).toHaveTextContent("không thuộc sở hữu của bạn");
  expect(screen.getByRole("button",{name:"Tạo yêu cầu"})).toBeDisabled();expect(api.create).not.toHaveBeenCalled();
});
test("technician list can switch between own tasks and accessible queue",async()=>{mount(tech);await screen.findByRole("link",{name:row.title});expect(api.list).toHaveBeenLastCalledWith({page:0,size:10},true,expect.anything());fireEvent.click(screen.getByRole("button",{name:"Của tôi & hàng đợi tiếp nhận"}));await screen.findByRole("link",{name:row.title});expect(api.list).toHaveBeenLastCalledWith({page:0,size:10},false,expect.anything());});
test("request creation requires lookup and sends the correct DTO",async()=>{
  deviceApi.lookup.mockResolvedValue({data:{data:{id:50,code:"PC-050",name:"Máy tính",status:"ACTIVE"}}});api.create.mockResolvedValue({data:{data:{...row,status:"CREATED",technicianId:null}}});mount();await screen.findByRole("link",{name:row.title});fireEvent.click(screen.getByRole("button",{name:/Tạo yêu cầu/}));const dialog=screen.getByRole("dialog");
  expect(within(dialog).queryByLabelText("Mức độ ưu tiên")).not.toBeInTheDocument();
  expect(within(dialog).getByRole("button",{name:"Tạo yêu cầu"})).toBeDisabled();fireEvent.change(within(dialog).getByLabelText(/Mã thiết bị/),{target:{value:"PC-050"}});fireEvent.click(within(dialog).getByRole("button",{name:"Tra cứu"}));await within(dialog).findByText("Máy tính");
  fireEvent.change(within(dialog).getByLabelText(/Tiêu đề/),{target:{value:"Sự cố mới"}});fireEvent.change(within(dialog).getByLabelText(/Mô tả sự cố/),{target:{value:"Không lên nguồn"}});fireEvent.click(within(dialog).getByRole("button",{name:"Tạo yêu cầu"}));await screen.findByRole("heading",{name:row.title});expect(api.create).toHaveBeenCalledWith({equipmentId:50,title:"Sự cố mới",description:"Không lên nguồn"});
});
test("actions match role, assignment and state",()=>{
  expect(availableActions(row,user)).not.toContain("cancel");expect(availableActions(row,admin)).toEqual(["reassign"]);expect(availableActions(row,tech)).toEqual(expect.arrayContaining(["pause","resolve"]));expect(availableActions(row,{userId:4,roleId:3})).not.toContain("resolve");expect(availableActions({...row,status:"PENDING",technicianId:null},{userId:4,roleId:3,available:false})).not.toContain("accept");expect(availableActions({...row,status:"COMPLETED"},user)).toEqual([]);
});

test("admin dispatches resident repairs but only the requester can confirm completion",async()=>{
  expect(availableActions({...row,status:"PENDING",technicianId:null},admin)).toEqual(["assign"]);
  api.detail.mockResolvedValue({data:{data:{...row,status:"RESOLVED"}}});mount(admin,"/maintenance-requests/10");
  await screen.findByRole("heading",{name:row.title});
  expect(screen.queryByRole("button",{name:"Xác nhận hoàn tất"})).not.toBeInTheDocument();
  expect(screen.queryByRole("button",{name:"Hủy yêu cầu"})).not.toBeInTheDocument();
  expect(availableActions({...row,status:"RESOLVED"},user)).toEqual(["confirm","reopen"]);
});

test.each([user,admin,tech])("completed request cannot be reopened by role $roleId",async account=>{
  api.detail.mockResolvedValue({data:{data:{...row,status:"COMPLETED"}}});mount(account,"/maintenance-requests/10");
  await screen.findByRole("heading",{name:row.title});
  expect(screen.queryByRole("button",{name:"Mở lại yêu cầu"})).not.toBeInTheDocument();
  expect(availableActions({...row,status:"COMPLETED"},account)).not.toContain("reopen");
});

test.each(["Máy tính","PC-050","Đang xử lý","Chưa phân công"])("clicking request cell %s opens request details",async text=>{
  api.list.mockResolvedValue(paged([{...row,technicianId:null}]));mount();
  const title=await screen.findByRole("link",{name:row.title});
  fireEvent.click(within(title.closest("tr")).getByText(text));await screen.findByRole("heading",{name:row.title});
  expect(api.detail).toHaveBeenCalledWith("10",expect.anything());
});

test("request row supports keyboard navigation and links never open equipment details",async()=>{
  mount();const title=await screen.findByRole("link",{name:row.title});
  expect(screen.getByRole("link",{name:row.equipmentName})).toHaveAttribute("href","/maintenance-requests/10");
  fireEvent.keyDown(title.closest("tr"),{key:"Enter"});await screen.findByRole("heading",{name:row.title});
});

test.each(["escalate","accept","confirm","reopen","cancel"])("%s dialog submits the corresponding API action",async mode=>{
  const onSaved=jest.fn();api.action.mockResolvedValue({data:{data:row}});
  render(<RequestDialog mode={mode} row={row} onClose={jest.fn()} onSaved={onSaved}/>);
  fireEvent.click(within(screen.getByRole("dialog")).getByRole("button",{name:"Xác nhận"}));
  await waitFor(()=>expect(onSaved).toHaveBeenCalledWith(row));
  expect(api.action).toHaveBeenCalledWith(10,mode,{note:null});
});

test.each([["start","IN_PROGRESS"],["pause","ON_HOLD"]])("%s dialog patches the backend progress state",async(mode,status)=>{
  api.progress.mockResolvedValue({data:{data:row}});const onSaved=jest.fn();
  render(<RequestDialog mode={mode} row={row} onClose={jest.fn()} onSaved={onSaved}/>);
  fireEvent.click(within(screen.getByRole("dialog")).getByRole("button",{name:"Xác nhận"}));
  await waitFor(()=>expect(onSaved).toHaveBeenCalledWith(row));expect(api.progress).toHaveBeenCalledWith(10,{status,note:null});
});

test("admin assignment loads available technicians and sends a numeric technician id",async()=>{
  deviceApi.technicians.mockResolvedValue(paged([{userId:3,fullName:"Audit technician",openTasks:0}]));
  api.action.mockResolvedValue({data:{data:row}});
  const onSaved=jest.fn();render(<RequestDialog mode="assign" row={{...row,technicianId:null,status:"PENDING"}} onClose={jest.fn()} onSaved={onSaved}/>);
  await screen.findByRole("option",{name:/Audit technician/});
  fireEvent.change(screen.getByRole("combobox"),{target:{value:"3"}});
  fireEvent.click(within(screen.getByRole("dialog")).getByRole("button",{name:"Xác nhận"}));
  await waitFor(()=>expect(onSaved).toHaveBeenCalledWith(row));expect(api.action).toHaveBeenCalledWith(10,"assign",expect.objectContaining({technicianId:3,note:null,workDate:expect.any(String)}));
  expect(deviceApi.technicians).toHaveBeenCalledWith(expect.objectContaining({active:true,available:true}));
});

test("admin assigns a pending resident request from request details",async()=>{
  const pending={...row,status:"PENDING",technicianId:null},assigned={...row,status:"ASSIGNED",technicianFullName:"Nguyễn Văn Trung"};
  api.detail.mockResolvedValueOnce({data:{data:pending}}).mockResolvedValue({data:{data:assigned}});
  deviceApi.technicians.mockResolvedValue(paged([{userId:3,fullName:"Nguyễn Văn Trung",openTasks:0}]));
  api.action.mockResolvedValue({data:{data:assigned}});
  mount(admin,"/maintenance-requests/10");
  fireEvent.click(await screen.findByRole("button",{name:"Phân công kỹ thuật viên"}));
  await screen.findByRole("option",{name:/Nguyễn Văn Trung/});
  fireEvent.change(screen.getByLabelText(/Kỹ thuật viên sẵn sàng/),{target:{value:"3"}});
  fireEvent.click(within(screen.getByRole("dialog")).getByRole("button",{name:"Xác nhận"}));
  await screen.findByText("Đã cập nhật yêu cầu.");
  expect(api.action).toHaveBeenCalledWith(10,"assign",expect.objectContaining({technicianId:3,note:null,workDate:expect.stringMatching(/^\d{4}-\d{2}-\d{2}$/)}));
  expect(screen.getByText("Nguyễn Văn Trung")).toBeInTheDocument();
});

test("technician resolution sends actual cause and repair result",async()=>{
  api.action.mockResolvedValue({data:{data:{...row,status:"RESOLVED"}}});
  const onSaved=jest.fn();render(<RequestDialog mode="resolve" row={row} onClose={jest.fn()} onSaved={onSaved}/>);
  fireEvent.change(screen.getByLabelText(/Nguyên nhân thực tế/),{target:{value:"Loose cable"}});
  fireEvent.change(screen.getByLabelText(/Kết quả \/ cách xử lý/),{target:{value:"Reconnected and tested"}});
  fireEvent.click(within(screen.getByRole("dialog")).getByRole("button",{name:"Xác nhận"}));
  await waitFor(()=>expect(onSaved).toHaveBeenCalledWith({...row,status:"RESOLVED"}));expect(api.action).toHaveBeenCalledWith(10,"resolve",{actualCause:"Loose cable",resolution:"Reconnected and tested",note:null});
});
test("user completion opens the result and rating page before submitting",async()=>{
  api.detail.mockResolvedValue({data:{data:{...row,status:"RESOLVED"}}});api.attachments=jest.fn().mockResolvedValue(paged([]));deviceApi.getById.mockResolvedValue({data:{data:{}}});
  mount(user,"/maintenance-requests/10");await screen.findByRole("heading",{name:row.title});
  expect(screen.queryByRole("tab",{name:"Chi phí"})).not.toBeInTheDocument();expect(screen.queryByRole("tab",{name:"Checklist"})).not.toBeInTheDocument();
  fireEvent.click(screen.getByRole("button",{name:"Xác nhận hoàn tất"}));
  await screen.findByRole("heading",{name:"Kết quả sửa chữa thiết bị"});
  expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  expect(screen.queryByText("Mức độ ưu tiên")).not.toBeInTheDocument();
  expect(api.action).not.toHaveBeenCalled();
  fireEvent.click(screen.getByRole("button",{name:"Quay lại kiểm tra"}));
  await screen.findByRole("heading",{name:row.title});
});
test("candidate technician cannot access private conversations or costs",async()=>{api.detail.mockResolvedValue({data:{data:{...row,status:"PENDING",technicianId:null}}});mount(tech,"/maintenance-requests/10");await screen.findByRole("heading",{name:row.title});expect(screen.queryByRole("tab",{name:"Trao đổi"})).not.toBeInTheDocument();expect(screen.queryByRole("tab",{name:"Chi phí"})).not.toBeInTheDocument();expect(screen.getByRole("button",{name:"Tiếp nhận"})).toBeInTheDocument();});
test("comment edits belong to their author while admin may delete",async()=>{
  api.comments.mockResolvedValue(paged([{id:9,userId:1,content:"Nội dung của User",createdAt:row.createdAt,updatedAt:row.createdAt}]));render(<Comments row={row} account={admin} onChanged={jest.fn()}/>);await screen.findByText("Nội dung của User");expect(screen.queryByRole("button",{name:"Sửa nội dung"})).not.toBeInTheDocument();expect(screen.getByRole("button",{name:"Xóa"})).toBeInTheDocument();
});
test("checklist marks failure notes required and sends only result fields",async()=>{
  const data={items:[{id:7,instruction:"Kiểm tra nguồn",required:true,result:"PENDING",note:null}],total:1,completedTotal:0,blockingRequiredCount:1};api.checklist.mockResolvedValue({data:{data}});api.saveChecklist.mockResolvedValue({data:{data:{...data,completedTotal:1}}});render(<Checklist row={row} account={tech} onChanged={jest.fn()}/>);await screen.findByText("Kiểm tra nguồn");fireEvent.change(screen.getByLabelText("Kết quả 7"),{target:{value:"FAIL"}});expect(screen.getByLabelText("Ghi chú 7")).toBeRequired();fireEvent.change(screen.getByLabelText("Ghi chú 7"),{target:{value:"Nguồn hỏng"}});fireEvent.click(screen.getByRole("button",{name:"Lưu kết quả kiểm tra"}));await screen.findByText("Đã lưu kết quả kiểm tra.");expect(api.saveChecklist).toHaveBeenCalledWith(10,[{id:7,result:"FAIL",note:"Nguồn hỏng"}]);
});
test("feedback uses POST semantics for missing feedback and requires completed owner request",async()=>{api.feedback.mockRejectedValue({response:{status:404}});api.saveFeedback.mockResolvedValue({data:{data:{rating:5,comment:null,userId:1,technicianId:3}}});render(<Feedback row={{...row,status:"COMPLETED"}} account={user} onChanged={jest.fn()}/>);fireEvent.click(await screen.findByRole("button",{name:"Gửi đánh giá"}));await screen.findByText("Đã lưu đánh giá sửa chữa.");expect(api.saveFeedback).toHaveBeenCalledWith(10,{rating:5,comment:null},false);});
test("editing a detailed review retains all four criteria and displays the exact average",async()=>{
  const feedback={rating:5,averageRating:4.5,comment:"Tốt",userId:1,technicianId:3,criteria:{quality:5,timeliness:4,attitude:5,expertise:4}};
  api.feedback.mockResolvedValue({data:{data:feedback}});api.saveFeedback.mockResolvedValue({data:{data:feedback}});
  render(<Feedback row={{...row,status:"COMPLETED"}} account={user} onChanged={jest.fn()}/>);
  await screen.findByText("4.5/5 ★");fireEvent.click(screen.getByRole("radio",{name:"Thời gian xử lý: 3 sao"}));
  fireEvent.click(screen.getByRole("button",{name:"Cập nhật đánh giá"}));await screen.findByText("Đã lưu đánh giá sửa chữa.");
  expect(api.saveFeedback).toHaveBeenCalledWith(10,{rating:4,comment:"Tốt",criteria:{quality:5,timeliness:3,attitude:5,expertise:4}},true);
});
