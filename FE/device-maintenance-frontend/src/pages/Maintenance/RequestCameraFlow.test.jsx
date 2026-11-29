import { act, fireEvent, render, screen, waitFor } from "@testing-library/react";
import jsQR from "jsqr";
import client from "../../api/axiosClient";
import { clearSession, saveSession } from "../../utils/authSession";
import RequestDialog from "./RequestDialog";

jest.mock("jsqr",()=>({__esModule:true,default:jest.fn()}));

test.each([201,500])("camera lookup followed by create handles HTTP %s using the real API client",async createStatus=>{
  const previousMedia=navigator.mediaDevices,previousAdapter=client.defaults.adapter,requests=[],stop=jest.fn();let scan;
  Object.defineProperty(navigator,"mediaDevices",{configurable:true,value:{getUserMedia:jest.fn().mockResolvedValue({getTracks:()=>[{stop}]})}});
  const play=jest.spyOn(HTMLMediaElement.prototype,"play").mockResolvedValue();
  const frame=jest.spyOn(window,"requestAnimationFrame").mockImplementation(callback=>{scan=callback;return 1;});
  const cancel=jest.spyOn(window,"cancelAnimationFrame").mockImplementation(()=>{});
  const context=jest.spyOn(HTMLCanvasElement.prototype,"getContext").mockReturnValue({drawImage:jest.fn(),getImageData:()=>({data:new Uint8ClampedArray(16),width:2,height:2})});
  jsQR.mockReturnValue({data:"DEMO-NW-002"});saveSession({accessToken:"camera-test-token"},false);
  const created={id:150,equipmentId:50,status:"CREATED"},onSaved=jest.fn();
  client.defaults.adapter=async config=>{
    requests.push(config);
    if(config.url==="/api/v1/maintenance-requests/creation-availability")return {status:200,data:{data:{allowed:true}},headers:{},config};
    if(config.method==="get" && config.url==="/api/v1/equipment/code")return {status:200,data:{data:{id:50,code:"DEMO-NW-002",name:"Router văn phòng",status:"ACTIVE"}},headers:{},config};
    if(config.method==="post" && config.url==="/api/v1/maintenance-requests") {
      if(createStatus===500)throw {response:{status:500}};
      return {status:201,data:{data:created},headers:{},config};
    }
    throw new Error("Unexpected API call: "+config.url);
  };
  try {
    render(<RequestDialog mode="create" onClose={jest.fn()} onSaved={onSaved}/>);
    fireEvent.click(screen.getByRole("button",{name:"Quét mã QR"}));await screen.findByText("Đặt mã QR vào giữa khung hình.");
    const video=screen.getByLabelText("Camera quét mã QR");
    Object.defineProperties(video,{readyState:{value:2},videoWidth:{value:640},videoHeight:{value:480}});
    await act(async()=>{scan(200);});await screen.findByText("Router văn phòng");
    expect(requests).toHaveLength(2);expect(requests.find(config=>config.url==="/api/v1/equipment/code").params).toEqual({code:"DEMO-NW-002"});
    expect(stop).toHaveBeenCalled();expect(onSaved).not.toHaveBeenCalled();
    fireEvent.change(screen.getByLabelText(/Tiêu đề/),{target:{value:"Router mất kết nối"}});
    fireEvent.change(screen.getByLabelText(/Mô tả sự cố/),{target:{value:"Không truy cập được mạng nội bộ"}});
    fireEvent.click(screen.getByRole("button",{name:"Tạo yêu cầu"}));
    if(createStatus===201)await waitFor(()=>expect(onSaved).toHaveBeenCalledWith(created));
    else {await screen.findByRole("alert");expect(onSaved).not.toHaveBeenCalled();expect(screen.getByRole("button",{name:"Tạo yêu cầu"})).toBeEnabled();}
    expect(requests).toHaveLength(3);
    expect(JSON.parse(requests.find(config=>config.method==="post").data)).toEqual({equipmentId:50,title:"Router mất kết nối",description:"Không truy cập được mạng nội bộ"});
    requests.forEach(config=>expect(config.headers.Authorization).toBe("Bearer camera-test-token"));
  }finally{
    client.defaults.adapter=previousAdapter;clearSession();jsQR.mockReset();play.mockRestore();frame.mockRestore();cancel.mockRestore();context.mockRestore();
    Object.defineProperty(navigator,"mediaDevices",{configurable:true,value:previousMedia});
  }
});
