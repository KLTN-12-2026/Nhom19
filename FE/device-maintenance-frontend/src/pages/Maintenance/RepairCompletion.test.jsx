import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import RepairCompletion from "./RepairCompletion";
import api from "../../api/maintenanceApi";
import deviceApi from "../../api/deviceApi";
jest.mock("../../api/maintenanceApi",()=>({__esModule:true,default:{attachments:jest.fn(),download:jest.fn(),completeWithFeedback:jest.fn(),action:jest.fn()}}));
jest.mock("../../api/deviceApi",()=>({__esModule:true,default:{getById:jest.fn()}}));
const row={id:10,equipmentId:50,equipmentName:"Máy điều hòa",equipmentCode:"AC-050",technicianFullName:"Nguyễn Văn An",status:"RESOLVED",description:"Không làm lạnh",actualCause:"Bộ lọc bẩn",resolution:"Vệ sinh và kiểm tra",createdAt:"2026-11-29T01:00:00Z"};
beforeEach(()=>{jest.clearAllMocks();api.attachments.mockResolvedValue({data:{data:[],totalPages:0}});deviceApi.getById.mockResolvedValue({data:{data:{location:"Phòng 201"}}});});
function mount(){const onSaved=jest.fn();render(<RepairCompletion row={row} onClose={jest.fn()} onSaved={onSaved}/>);return onSaved;}
function rate(){for(const [label,value] of [["Chất lượng sửa chữa",5],["Thời gian xử lý",4],["Thái độ phục vụ",5],["Chuyên môn kỹ thuật",4]])fireEvent.click(screen.getByRole("radio",{name:`${label}: ${value} sao`}));}
test("requires all criteria, shows real results, then saves completion and feedback together",async()=>{
  api.completeWithFeedback.mockResolvedValue({data:{data:{...row,status:"COMPLETED"}}});const onSaved=mount();
  await screen.findByText("Phòng 201");expect(screen.getByText(row.resolution)).toBeInTheDocument();
  fireEvent.click(screen.getByRole("button",{name:"Xác nhận hoàn tất và gửi đánh giá"}));
  expect(screen.getByRole("alert")).toHaveTextContent("đủ 4 tiêu chí");expect(api.completeWithFeedback).not.toHaveBeenCalled();
  rate();expect(screen.getByText("4.5")).toBeInTheDocument();
  fireEvent.change(screen.getByRole("textbox"),{target:{value:"  Dịch vụ tốt  "}});
  fireEvent.click(screen.getByRole("button",{name:"Xác nhận hoàn tất và gửi đánh giá"}));
  await screen.findByRole("dialog",{name:"Hoàn tất sửa chữa thành công"});
  expect(api.completeWithFeedback).toHaveBeenCalledWith(10,{quality:5,timeliness:4,attitude:5,expertise:4,comment:"Dịch vụ tốt"});
  expect(onSaved).not.toHaveBeenCalled();fireEvent.click(screen.getByRole("button",{name:"Về chi tiết yêu cầu"}));
  expect(onSaved).toHaveBeenCalledWith({...row,status:"COMPLETED"},false);
});
test("faulty equipment requires a reason and reopens without posting a rating",async()=>{
  api.action.mockResolvedValue({data:{data:{...row,status:"REOPENED"}}});mount();await screen.findByText("Phòng 201");
  fireEvent.click(screen.getByRole("radio",{name:"Thiết bị vẫn còn lỗi / chưa xử lý xong"}));
  expect(screen.queryByRole("radiogroup",{name:"Thái độ phục vụ"})).not.toBeInTheDocument();
  fireEvent.click(screen.getByRole("button",{name:"Gửi phản hồi và mở lại yêu cầu"}));expect(screen.getByRole("alert")).toHaveTextContent("mô tả lỗi");
  fireEvent.change(screen.getByRole("textbox"),{target:{value:"Vẫn không làm lạnh"}});
  fireEvent.click(screen.getByRole("button",{name:"Gửi phản hồi và mở lại yêu cầu"}));await screen.findByRole("dialog",{name:"Đã mở lại yêu cầu"});
  expect(api.action).toHaveBeenCalledWith(10,"reopen",{note:"Vẫn không làm lạnh"});expect(api.completeWithFeedback).not.toHaveBeenCalled();
});
test("a failed save retains entered feedback and offers no false success",async()=>{
  api.completeWithFeedback.mockRejectedValue({response:{status:409}});mount();await screen.findByText("Phòng 201");rate();
  fireEvent.change(screen.getByRole("textbox"),{target:{value:"Nhận xét của tôi"}});fireEvent.click(screen.getByRole("button",{name:"Xác nhận hoàn tất và gửi đánh giá"}));
  expect(await screen.findByRole("alert")).toHaveTextContent("đã thay đổi trạng thái");expect(screen.getByRole("textbox")).toHaveValue("Nhận xét của tôi");expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
});
test("a pending save cannot be submitted twice",async()=>{
  api.completeWithFeedback.mockImplementation(()=>new Promise(()=>{}));mount();await screen.findByText("Phòng 201");rate();fireEvent.click(screen.getByRole("button",{name:"Xác nhận hoàn tất và gửi đánh giá"}));
  await waitFor(()=>expect(screen.getByRole("button",{name:"Đang gửi…"})).toBeDisabled());expect(api.completeWithFeedback).toHaveBeenCalledTimes(1);
});
test("resident may complete now and leave feedback later",async()=>{
  api.action.mockResolvedValue({data:{data:{...row,status:"COMPLETED"}}});const onSaved=mount();await screen.findByText("Phòng 201");
  fireEvent.click(screen.getByRole("button",{name:"Xác nhận hoàn tất · Đánh giá sau"}));
  await screen.findByRole("dialog",{name:"Hoàn tất sửa chữa thành công"});
  expect(screen.getByText(/Bạn có thể gửi đánh giá sau tại mục/)).toBeInTheDocument();
  expect(api.action).toHaveBeenCalledWith(10,"confirm",{note:null});expect(api.completeWithFeedback).not.toHaveBeenCalled();
  fireEvent.click(screen.getByRole("button",{name:"Về chi tiết yêu cầu"}));expect(onSaved).toHaveBeenCalledWith({...row,status:"COMPLETED"},false,false);
});
