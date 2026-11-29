import { act, fireEvent, render, screen, within } from "@testing-library/react";
import jsQR from "jsqr";
import { MemoryRouter, Outlet, Route, Routes } from "react-router-dom";
import Devices from ".";
import DeviceLookup from "./DeviceLookup";
import DeviceDetail from "./DeviceDetail";
import api from "../../api/deviceApi";
import accountApi from "../../api/accountApi";
jest.mock("../../api/accountApi",()=>({__esModule:true,default:{list:jest.fn()}}));
jest.mock("jsqr",()=>({__esModule:true,default:jest.fn()}));

jest.mock("../../api/deviceApi",()=>({__esModule:true,default:{getAll:jest.fn(),getById:jest.fn(),lookup:jest.fn(),categories:jest.fn(),technicians:jest.fn(),locations:jest.fn(),create:jest.fn(),update:jest.fn(),status:jest.fn(),remove:jest.fn(),transfer:jest.fn(),history:jest.fn(),documents:jest.fn(),costs:jest.fn(),qr:jest.fn(),batchQr:jest.fn(),upload:jest.fn(),download:jest.fn(),deleteDocument:jest.fn()}}));
const device={id:50,code:"PC-050",name:"Máy tính kế toán",categoryId:3,categoryName:"Máy tính",technicianId:7,location:"Phòng kế toán",locationId:null,status:"ACTIVE",description:"Máy tính làm việc"};
const paged=rows=>({data:{data:rows,total:rows.length,totalPages:rows.length ? 1 : 0,page:0,size:10}});
const originalCreateObjectURL=URL.createObjectURL,originalRevokeObjectURL=URL.revokeObjectURL;
afterEach(()=>{URL.createObjectURL=originalCreateObjectURL;URL.revokeObjectURL=originalRevokeObjectURL;});
function mount(path="/devices",roleId=2){return render(<MemoryRouter initialEntries={[path]} future={{v7_startTransition:true,v7_relativeSplatPath:true}}><Routes><Route element={<Outlet context={{account:{userId:2,roleId}}}/>}><Route path="/devices" element={<Devices/>}/><Route path="/devices/lookup" element={<DeviceLookup/>}/><Route path="/devices/:id" element={<DeviceDetail/>}/></Route></Routes></MemoryRouter>);}
beforeEach(()=>{
  URL.createObjectURL=jest.fn(()=>"blob:device-qr");URL.revokeObjectURL=jest.fn();
  api.qr.mockResolvedValue({data:new Blob(["QR PNG"],{type:"image/png"})});
  jest.clearAllMocks();accountApi.list.mockResolvedValue(paged([{userId:1,userName:"resident",fullName:"Chủ căn hộ A101"}]));api.getAll.mockResolvedValue(paged([device]));api.getById.mockResolvedValue({data:{data:device}});
  api.categories.mockResolvedValue(paged([{id:3,name:"Máy tính",active:true}]));api.technicians.mockResolvedValue(paged([{userId:7,fullName:"Kỹ thuật viên"}]));
  api.documents.mockResolvedValue(paged([]));api.history.mockResolvedValue(paged([]));
});
test("device list sends search, status and location filters to the API",async()=>{
  mount();await screen.findByRole("link",{name:device.name});
  fireEvent.change(screen.getByLabelText("Tìm kiếm"),{target:{value:"PC-050"}});
  fireEvent.change(screen.getByLabelText("Trạng thái"),{target:{value:"ACTIVE"}});
  fireEvent.change(screen.getByLabelText("Vị trí"),{target:{value:"Phòng kế toán"}});
  fireEvent.click(screen.getByRole("button",{name:"Áp dụng"}));
  await screen.findByRole("link",{name:device.name});
  expect(api.getAll).toHaveBeenLastCalledWith({page:0,size:10,search:"PC-050",status:"ACTIVE",location:"Phòng kế toán"},expect.anything());
});
test("technician cannot browse the device list or request its data",()=>{
  mount("/devices",3);
  expect(screen.getByRole("alert")).toBeInTheDocument();
  expect(api.getAll).not.toHaveBeenCalled();
  expect(api.categories).not.toHaveBeenCalled();
});

test("resident device list calls the API for their own equipment",async()=>{
  mount("/devices",1);await screen.findByRole("link",{name:device.name});
  expect(api.getAll).toHaveBeenCalledWith({page:0,size:10},expect.anything());
  expect(screen.queryByRole("button",{name:/Thêm thiết bị/})).not.toBeInTheDocument();
});
test("lookup supports device codes containing reserved URL characters",async()=>{
  api.lookup.mockResolvedValue({data:{data:{...device,code:"PC/A#1"}}});mount("/devices/lookup",1);
  fireEvent.change(screen.getByLabelText("Mã thiết bị"),{target:{value:"PC/A#1"}});
  fireEvent.click(screen.getByRole("button",{name:"Tra cứu"}));
  expect(await screen.findByRole("link",{name:"Xem chi tiết thiết bị"})).toHaveAttribute("href","/devices/50");
  expect(api.lookup).toHaveBeenCalledWith("PC/A#1",expect.anything());
});
test("lookup does not show stale device data after a failed search",async()=>{
  api.lookup.mockResolvedValueOnce({data:{data:device}}).mockRejectedValueOnce({response:{status:404}});mount("/devices/lookup",1);
  fireEvent.change(screen.getByLabelText("Mã thiết bị"),{target:{value:"PC-050"}});fireEvent.click(screen.getByRole("button",{name:"Tra cứu"}));
  await screen.findByRole("link",{name:"Xem chi tiết thiết bị"});
  fireEvent.change(screen.getByLabelText("Mã thiết bị"),{target:{value:"missing"}});fireEvent.click(screen.getByRole("button",{name:"Tra cứu"}));
  expect(await screen.findByRole("alert")).toHaveTextContent("Không tìm thấy thiết bị");
  expect(screen.queryByRole("link",{name:"Xem chi tiết thiết bị"})).not.toBeInTheDocument();
});
test("device detail displays owner and location without device technician assignment",async()=>{
  api.getById.mockResolvedValue({data:{data:{...device,ownerFullName:"Nguyễn Văn An",technicianFullName:"Nguyễn Văn Trung",locationId:3}}});
  mount("/devices/50",1);await screen.findByRole("heading",{name:device.name});
  expect(screen.getAllByText("Nguyễn Văn An")).toHaveLength(2);
  expect(screen.queryByText("Kỹ thuật viên phụ trách")).not.toBeInTheDocument();
  expect(screen.getAllByText("Phòng kế toán")).toHaveLength(2);
  expect(screen.queryByText("Mã vị trí quản lý")).not.toBeInTheDocument();
  expect(screen.queryByText(/Tài khoản #|^#7$|^#3$/)).not.toBeInTheDocument();
});

test("user detail shows QR and documents but does not fetch restricted history or costs",async()=>{
  mount("/devices/50",1);await screen.findByRole("heading",{name:device.name});
  expect(screen.queryByRole("tab",{name:"Chi phí"})).not.toBeInTheDocument();
  expect(screen.queryByRole("tab",{name:"Lịch sử bảo trì"})).not.toBeInTheDocument();
  expect(screen.queryByRole("button",{name:"Chỉnh sửa"})).not.toBeInTheDocument();
  fireEvent.click(screen.getByRole("tab",{name:"Tài liệu kỹ thuật"}));
  await screen.findByText("Chưa có tài liệu kỹ thuật.");expect(api.documents).toHaveBeenCalledWith("50",{page:0,size:10},expect.anything());
  expect(api.history).not.toHaveBeenCalled();expect(api.costs).not.toHaveBeenCalled();expect(api.qr).toHaveBeenCalledWith(50,expect.anything());
});

test("owner sees the QR on opening device details and can download it",async()=>{
  const click=jest.spyOn(HTMLAnchorElement.prototype,"click").mockImplementation(()=>{});
  try {
    mount("/devices/50",1);expect(await screen.findByRole("img",{name:"Mã QR thiết bị PC-050"})).toHaveAttribute("src","blob:device-qr");
    fireEvent.click(screen.getByRole("button",{name:"Tải mã QR"}));expect(click).toHaveBeenCalledTimes(1);
    expect(click.mock.instances[0]).toHaveAttribute("download","equipment-50.png");
  }finally{click.mockRestore();}
});

test("admin device detail has no actions for changing the resident's equipment",async()=>{
  mount("/devices/50",2);await screen.findByRole("heading",{name:device.name});
  expect(screen.queryByRole("tab",{name:"Chi phí"})).not.toBeInTheDocument();
  expect(api.costs).not.toHaveBeenCalled();
  for(const name of ["Chỉnh sửa","Đổi trạng thái","Điều chuyển vị trí","Xóa thiết bị"])expect(screen.queryByRole("button",{name})).not.toBeInTheDocument();
  expect(screen.getByRole("link",{name:/Danh sách thiết bị/})).toHaveAttribute("href","/devices");
  expect(api.update).not.toHaveBeenCalled();expect(api.status).not.toHaveBeenCalled();expect(api.remove).not.toHaveBeenCalled();
});
test("admin creates a device with the request DTO fields",async()=>{
  api.create.mockResolvedValue({data:{data:device}});mount();await screen.findByRole("link",{name:device.name});
  fireEvent.click(screen.getByRole("button",{name:/Thêm thiết bị/}));const dialog=screen.getByRole("dialog");
  fireEvent.change(await within(dialog).findByLabelText(/Mã thiết bị/),{target:{value:"PC-NEW"}});
  fireEvent.change(within(dialog).getByLabelText(/Tên thiết bị/),{target:{value:"Máy tính mới"}});
  fireEvent.change(within(dialog).getByLabelText(/Danh mục/),{target:{value:"3"}});
  fireEvent.change(within(dialog).getByLabelText(/Chủ sở hữu/),{target:{value:"1"}});
  expect(within(dialog).getByLabelText(/Kỹ thuật viên bảo trì dự kiến/)).toBeInTheDocument();
  fireEvent.click(within(dialog).getByRole("button",{name:"Tạo thiết bị"}));
  await screen.findByText("Đã thêm thiết bị mới.");
  expect(api.create).toHaveBeenCalledWith({code:"PC-NEW",name:"Máy tính mới",description:null,location:null,categoryId:3,ownerId:1});
  expect(api.technicians).toHaveBeenCalledWith(expect.objectContaining({active:true,available:true}));
});

test("admin can assign an existing device to a resident owner",async()=>{
  api.update.mockResolvedValue({data:{data:{...device,ownerId:1,ownerFullName:"Chủ căn hộ A101"}}});
  mount();await screen.findByRole("link",{name:device.name});
  expect(screen.getByRole("columnheader",{name:"Chủ sở hữu"})).toBeInTheDocument();
  fireEvent.click(screen.getByRole("button",{name:"Sửa PC-050"}));const dialog=screen.getByRole("dialog");
  const owner=await within(dialog).findByLabelText(/Chủ sở hữu/);
  fireEvent.change(owner,{target:{value:"1"}});fireEvent.click(within(dialog).getByRole("button",{name:"Lưu thay đổi"}));
  await screen.findByText("Đã cập nhật thiết bị.");
  expect(api.update).toHaveBeenCalledWith(50,expect.objectContaining({ownerId:1}));
  expect(accountApi.list).toHaveBeenCalledWith(expect.objectContaining({roleId:1,active:true}));
});
test("admin deletion is confirmed before calling the API",async()=>{
  api.remove.mockResolvedValue({data:{}});mount();await screen.findByRole("link",{name:device.name});
  fireEvent.click(screen.getByRole("button",{name:"Xóa PC-050"}));const dialog=screen.getByRole("dialog");
  expect(api.remove).not.toHaveBeenCalled();fireEvent.click(within(dialog).getByRole("button",{name:"Xóa thiết bị"}));
  await screen.findByText("Đã xóa mềm thiết bị.");expect(api.remove).toHaveBeenCalledWith(50);
});
test("camera QR detection looks up the decoded device code and stops capture",async()=>{
  const previous=navigator.mediaDevices,stop=jest.fn();let scan;
  const getUserMedia=jest.fn().mockResolvedValue({getTracks:()=>[{stop}]});
  Object.defineProperty(navigator,"mediaDevices",{configurable:true,value:{getUserMedia}});
  const play=jest.spyOn(HTMLMediaElement.prototype,"play").mockResolvedValue();
  const frame=jest.spyOn(window,"requestAnimationFrame").mockImplementation(callback=>{scan=callback;return 1;});
  const cancel=jest.spyOn(window,"cancelAnimationFrame").mockImplementation(()=>{});
  const context=jest.spyOn(HTMLCanvasElement.prototype,"getContext").mockReturnValue({drawImage:jest.fn(),getImageData:()=>({data:new Uint8ClampedArray(16),width:2,height:2})});
  jsQR.mockReturnValue({data:"PC-050"});api.lookup.mockResolvedValue({data:{data:device}});
  try {
    mount("/devices/lookup",1);fireEvent.click(screen.getByRole("button",{name:"Quét bằng camera"}));
    await screen.findByText("Đặt mã QR vào giữa khung hình.");
    const video=screen.getByLabelText("Camera quét mã QR");
    Object.defineProperties(video,{readyState:{value:2},videoWidth:{value:640},videoHeight:{value:480}});
    await act(async()=>{scan(200);});
    expect(await screen.findByRole("link",{name:"Xem chi tiết thiết bị"})).toHaveAttribute("href","/devices/50");
    expect(getUserMedia).toHaveBeenCalledWith(expect.objectContaining({audio:false}));
    expect(api.lookup).toHaveBeenCalledTimes(1);expect(api.lookup).toHaveBeenCalledWith("PC-050",expect.anything());
    expect(stop).toHaveBeenCalled();expect(screen.queryByLabelText("Camera quét mã QR")).not.toBeInTheDocument();
  }finally{
    context.mockRestore();cancel.mockRestore();frame.mockRestore();play.mockRestore();jsQR.mockReset();
    Object.defineProperty(navigator,"mediaDevices",{configurable:true,value:previous});
  }
});

test("camera stops its stream if the scanner is closed while permission is pending",async()=>{
  const stop=jest.fn();let grant;
  const previous=navigator.mediaDevices;
  Object.defineProperty(navigator,"mediaDevices",{configurable:true,value:{getUserMedia:jest.fn(()=>new Promise(resolve=>{grant=resolve;}))}});
  try {
    mount("/devices/lookup",1);fireEvent.click(screen.getByRole("button",{name:"Quét bằng camera"}));
    fireEvent.click(screen.getByRole("button",{name:"Dừng camera"}));
    grant({getTracks:()=>[{stop}]});
    await Promise.resolve();expect(stop).toHaveBeenCalled();
  }finally{Object.defineProperty(navigator,"mediaDevices",{configurable:true,value:previous});}
});

test("blocked camera explains permission settings and can retry after permission changes",async()=>{
  const previous=navigator.mediaDevices,stop=jest.fn();
  const getUserMedia=jest.fn().mockRejectedValueOnce({name:"NotAllowedError"}).mockResolvedValueOnce({getTracks:()=>[{stop}]});
  Object.defineProperty(navigator,"mediaDevices",{configurable:true,value:{getUserMedia}});
  const play=jest.spyOn(HTMLMediaElement.prototype,"play").mockResolvedValue();
  const context=jest.spyOn(HTMLCanvasElement.prototype,"getContext").mockReturnValue({});
  try {
    const view=mount("/devices/lookup",1);fireEvent.click(screen.getByRole("button",{name:"Quét bằng camera"}));
    expect(await screen.findByRole("alert")).toHaveTextContent("Camera đang bị chặn");
    expect(api.lookup).not.toHaveBeenCalled();
    fireEvent.click(screen.getByRole("button",{name:"Thử lại camera"}));
    await screen.findByText("Đặt mã QR vào giữa khung hình.");expect(getUserMedia).toHaveBeenCalledTimes(2);
    view.unmount();expect(stop).toHaveBeenCalled();
  }finally{play.mockRestore();context.mockRestore();Object.defineProperty(navigator,"mediaDevices",{configurable:true,value:previous});}
});

test("insecure phone connection explains HTTPS instead of reporting denied permission",async()=>{
  const previous=Object.getOwnPropertyDescriptor(window,"isSecureContext");
  Object.defineProperty(window,"isSecureContext",{configurable:true,value:false});
  try {
    mount("/devices/lookup",1);fireEvent.click(screen.getByRole("button",{name:"Quét bằng camera"}));
    expect(await screen.findByRole("alert")).toHaveTextContent("Camera trực tiếp cần HTTPS");
    expect(api.lookup).not.toHaveBeenCalled();
  }finally{if(previous)Object.defineProperty(window,"isSecureContext",previous);else delete window.isSecureContext;}
});

test("QR image upload decodes QR and calls the same device lookup API",async()=>{
  const OriginalImage=window.Image,createUrl=URL.createObjectURL,revokeUrl=URL.revokeObjectURL;
  window.Image=class {naturalWidth=2;naturalHeight=2;decode(){return Promise.resolve();}};
  URL.createObjectURL=jest.fn(()=>"blob:qr-photo");URL.revokeObjectURL=jest.fn();
  const context=jest.spyOn(HTMLCanvasElement.prototype,"getContext").mockReturnValue({drawImage:jest.fn(),getImageData:()=>({data:new Uint8ClampedArray(16),width:2,height:2})});
  jsQR.mockReturnValue({data:"PC-050"});api.lookup.mockResolvedValue({data:{data:device}});
  try {
    mount("/devices/lookup",1);const input=screen.getByLabelText("Chọn ảnh QR thiết bị");
    expect(input).not.toHaveAttribute("capture");
    const click=jest.spyOn(input,"click");fireEvent.click(screen.getByRole("button",{name:"Chọn ảnh QR"}));expect(click).toHaveBeenCalled();click.mockRestore();
    fireEvent.change(input,{target:{files:[new File(["qr photo"],"qr.jpg",{type:"image/jpeg"})]}});
    expect(await screen.findByRole("link",{name:"Xem chi tiết thiết bị"})).toHaveAttribute("href","/devices/50");
    expect(api.lookup).toHaveBeenCalledWith("PC-050",expect.anything());expect(URL.revokeObjectURL).toHaveBeenCalledWith("blob:qr-photo");
  }finally{window.Image=OriginalImage;URL.createObjectURL=createUrl;URL.revokeObjectURL=revokeUrl;context.mockRestore();jsQR.mockReset();}
});
