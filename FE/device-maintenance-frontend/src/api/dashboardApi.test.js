import client from "./axiosClient";
import api from "./dashboardApi";
import { clearSession,saveSession } from "../utils/authSession";

test("dashboard request sends bearer auth and only period/status filters",async()=>{
  const previous=client.defaults.adapter;
  const adapter=jest.fn(async config=>({data:{},status:200,statusText:"OK",headers:{},config}));
  client.defaults.adapter=adapter;saveSession({accessToken:"dashboard-token"},false);
  try{
    await api.summary({period:"month",status:"RESOLVED"});
    const config=adapter.mock.calls[0][0];
    expect(config.url).toBe("/api/v1/dashboard");expect(config.method).toBe("get");
    expect(config.params).toEqual({period:"month",status:"RESOLVED"});expect(config.headers.Authorization).toBe("Bearer dashboard-token");
  }finally{client.defaults.adapter=previous;clearSession();}
});
