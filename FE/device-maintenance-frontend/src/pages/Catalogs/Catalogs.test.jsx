import { fireEvent, render, screen, within } from "@testing-library/react";
import { MemoryRouter, Outlet, Route, Routes } from "react-router-dom";
import Catalogs from ".";
import CategoryDetail from "./CategoryDetail";
import api from "../../api/catalogApi";
jest.mock("../../api/catalogApi",()=>({__esModule:true,default:{list:jest.fn(),detail:jest.fn(),create:jest.fn(),update:jest.fn(),deactivate:jest.fn()}}));
const category={id:3,name:"Máy tính",description:"Thiết bị văn phòng",active:true};
function mount(roleId=2){render(<MemoryRouter future={{v7_startTransition:true,v7_relativeSplatPath:true}}><Routes><Route element={<Outlet context={{account:{roleId}}}/>}><Route path="/" element={<Catalogs/>}/><Route path="/catalogs/categories/:id" element={<CategoryDetail/>}/></Route></Routes></MemoryRouter>);}
beforeEach(()=>{jest.clearAllMocks();api.list.mockResolvedValue({data:{data:[category],total:1,totalPages:1}});api.detail.mockResolvedValue({data:{data:category}});});
test("switching to locations calls the correct API and filters on the server",async()=>{
  mount();await screen.findByRole("button",{name:"Máy tính"});fireEvent.click(screen.getByRole("tab",{name:"Vị trí thiết bị"}));
  await screen.findByRole("button",{name:"Máy tính"});expect(api.list).toHaveBeenLastCalledWith("locations",{page:0,size:10},expect.anything());
  fireEvent.change(screen.getByLabelText("Lọc trạng thái"),{target:{value:"false"}});await screen.findByRole("button",{name:"Máy tính"});
  expect(api.list).toHaveBeenLastCalledWith("locations",{page:0,size:10,active:"false"},expect.anything());
});
test("admin creates a category and confirms deactivation",async()=>{
  api.create.mockResolvedValue({data:{}});api.deactivate.mockResolvedValue({data:{}});mount();await screen.findByRole("button",{name:"Máy tính"});
  fireEvent.click(screen.getByRole("button",{name:/Thêm danh mục/}));let dialog=screen.getByRole("dialog");fireEvent.change(within(dialog).getByLabelText(/Tên danh mục/),{target:{value:" Máy in "}});fireEvent.click(within(dialog).getByRole("button",{name:"Lưu thông tin"}));
  await screen.findByText("Đã lưu thay đổi.");expect(api.create).toHaveBeenCalledWith("categories",{name:"Máy in",description:null,active:true});
  fireEvent.click(screen.getByRole("button",{name:"Ngừng Máy tính"}));dialog=screen.getByRole("dialog");await within(dialog).findByText("Máy tính");expect(api.deactivate).not.toHaveBeenCalled();fireEvent.click(within(dialog).getByRole("button",{name:"Ngừng sử dụng"}));await screen.findByText("Đã lưu thay đổi.");expect(api.deactivate).toHaveBeenCalledWith("categories",3);
});
test("technician cannot read catalogs or request their data",()=>{mount(3);expect(screen.getByRole("alert")).toHaveTextContent("Bạn không có quyền xem danh mục thiết bị.");expect(api.list).not.toHaveBeenCalled();});

test("category opens a full page with devices, filtering and pagination",async()=>{
  const devices=Array.from({length:12},(_,i)=>({id:i+1,code:`PC-${i+1}`,name:`Thiết bị ${i+1}`,status:i===0 ? "INACTIVE" : "ACTIVE",location:"Tầng 1"}));
  api.detail.mockResolvedValue({data:{data:{...category,devices}}});
  mount();fireEvent.click(await screen.findByRole("button",{name:"Máy tính"}));
  await screen.findByRole("heading",{name:"Máy tính"});
  expect(api.detail).toHaveBeenCalledWith("categories","3");
  expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  expect(screen.getByRole("link",{name:"Thiết bị 1"})).toHaveAttribute("href","/devices/1");
  expect(screen.queryByRole("link",{name:"Thiết bị 11"})).not.toBeInTheDocument();
  fireEvent.click(screen.getByRole("button",{name:"Sau"}));
  expect(screen.getByRole("link",{name:"Thiết bị 11"})).toBeInTheDocument();
  fireEvent.change(screen.getByLabelText("Trạng thái"),{target:{value:"INACTIVE"}});
  expect(screen.getByRole("link",{name:"Thiết bị 1"})).toBeInTheDocument();
  expect(screen.queryByRole("link",{name:"Thiết bị 11"})).not.toBeInTheDocument();
  fireEvent.change(screen.getByLabelText("Tìm kiếm thiết bị"),{target:{value:"missing"}});
  expect(screen.getByText("Không tìm thấy thiết bị phù hợp")).toBeInTheDocument();
});
