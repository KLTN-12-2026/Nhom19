import client from "./axiosClient";
import api from "./deviceApi";
import { clearSession, saveSession } from "../utils/authSession";

test("device API sends multipart uploads, safe code queries and authenticated binary requests",async()=>{
  saveSession({accessToken:"device-token"},false);
  const previous=client.defaults.adapter,requests=[];
  client.defaults.adapter=async config=>{requests.push(config);return {data:{},status:200,statusText:"OK",headers:{},config};};
  try {
    await api.lookup("A/B#1");
    await api.upload(50,new File(["PDF content"],"manual.pdf",{type:"application/pdf"}));
    await api.qr(50);await api.batchQr([50,51]);
    expect(requests[0].params).toEqual({code:"A/B#1"});
    expect(requests[1].data).toBeInstanceOf(FormData);expect(requests[1].data.get("file").name).toBe("manual.pdf");
    expect(requests[1].headers["Content-Type"]).not.toBe("application/json");
    expect(requests[2].responseType).toBe("blob");
    expect(requests[3].url).toBe("/api/v1/equipment/qr-codes/batch");expect(JSON.parse(requests[3].data)).toEqual({equipmentIds:[50,51]});
    requests.forEach(config=>expect(config.headers.Authorization).toBe("Bearer device-token"));
  }finally{client.defaults.adapter=previous;clearSession();}
});
