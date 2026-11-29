import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import ImageUpload from "./ImageUpload";
import ProtectedImage from "./ProtectedImage";
import client from "../../api/axiosClient";

jest.mock("../../api/axiosClient", () => ({__esModule:true,default:{get:jest.fn()}}));
const originalCreate = URL.createObjectURL, originalRevoke = URL.revokeObjectURL;
beforeEach(() => {
  jest.clearAllMocks();
  URL.createObjectURL = jest.fn(() => "blob:photo");
  URL.revokeObjectURL = jest.fn();
});
afterEach(() => { URL.createObjectURL = originalCreate; URL.revokeObjectURL = originalRevoke; });

test("image upload sends the selected file and applies returned profile data", async () => {
  const upload = jest.fn().mockResolvedValue({data:{data:{avatarUrl:"/api/v1/accounts/1/avatar?v=new"}}});
  const saved = jest.fn();
  render(<ImageUpload label="Đổi ảnh" upload={upload} onUploaded={saved}/>);
  const file = new File(["png"], "photo.png", {type:"image/png"});
  fireEvent.change(screen.getByLabelText("Đổi ảnh"), {target:{files:[file]}});
  await screen.findByText("Đã cập nhật ảnh.");
  expect(upload).toHaveBeenCalledWith(file);
  expect(saved).toHaveBeenCalledWith({avatarUrl:"/api/v1/accounts/1/avatar?v=new"});
});

test("invalid images are rejected before uploading and server errors are visible", async () => {
  const upload = jest.fn().mockRejectedValue({response:{status:403}});
  render(<ImageUpload label="Đổi ảnh" upload={upload} onUploaded={jest.fn()}/>);
  fireEvent.change(screen.getByLabelText("Đổi ảnh"), {target:{files:[new File(["<svg/>"],"file.svg",{type:"image/svg+xml"})]}});
  expect(screen.getByRole("alert")).toHaveTextContent("Chọn ảnh PNG/JPEG");
  expect(upload).not.toHaveBeenCalled();
  fireEvent.change(screen.getByLabelText("Đổi ảnh"), {target:{files:[new File(["png"],"photo.png",{type:"image/png"})]}});
  await screen.findByText("Bạn không có quyền cập nhật ảnh.");
});

test("protected images load through authenticated client, refresh with URL changes, and release blobs", async () => {
  client.get.mockResolvedValue({data:new Blob(["png"],{type:"image/png"})});
  const view = render(<ProtectedImage src="/api/v1/accounts/1/avatar?v=1" alt="Avatar" fallback="Chưa có ảnh"/>);
  expect(await screen.findByRole("img",{name:"Avatar"})).toHaveAttribute("src","blob:photo");
  expect(client.get).toHaveBeenCalledWith("/api/v1/accounts/1/avatar?v=1",expect.objectContaining({responseType:"blob"}));
  view.rerender(<ProtectedImage src="/api/v1/accounts/1/avatar?v=2" alt="Avatar"/>);
  await waitFor(() => expect(client.get).toHaveBeenLastCalledWith("/api/v1/accounts/1/avatar?v=2",expect.anything()));
  view.unmount();
  expect(URL.revokeObjectURL).toHaveBeenCalledWith("blob:photo");
});
