import client from "./axiosClient";
import api from "./scheduleApi";
test("schedule API preserves occurrence timestamp and uses PATCH and DELETE for status and stopping",async()=>{
  const previous=client.defaults.adapter,requests=[];client.defaults.adapter=async config=>{requests.push(config);return {data:{},status:200,statusText:"OK",headers:{},config};};
  try{await api.generate(8,"2026-11-30T02:00:00.123456Z");await api.status(8,"PAUSED");await api.stop(8);await api.calendar({from:"2026-10-31T17:00:00Z",to:"2026-11-30T17:00:00Z"});expect(requests.map(config=>[config.method,config.url])).toEqual([["post","/api/v1/maintenance-schedules/8/generate-request"],["patch","/api/v1/maintenance-schedules/8/status"],["delete","/api/v1/maintenance-schedules/8"],["get","/api/v1/maintenance-schedules/calendar"]]);expect(JSON.parse(requests[0].data)).toEqual({scheduledFor:"2026-11-30T02:00:00.123456Z"});expect(JSON.parse(requests[1].data)).toEqual({status:"PAUSED"});}finally{client.defaults.adapter=previous;}
});
