import client from "./axiosClient";
const base="/api/v1/maintenance-schedules";
const scheduleApi={
  list:(params,signal)=>client.get(base,{params,signal}),
  detail:(id,signal)=>client.get(`${base}/${id}`,{signal}),
  create:payload=>client.post(base,payload),
  update:(id,payload)=>client.put(`${base}/${id}`,payload),
  status:(id,status)=>client.patch(`${base}/${id}/status`,{status}),
  stop:id=>client.delete(`${base}/${id}`),
  generate:(id,scheduledFor)=>client.post(`${base}/${id}/generate-request`,{scheduledFor}),
  calendar:(params,signal)=>client.get(`${base}/calendar`,{params,signal}),
  upcoming:(params,signal)=>client.get(`${base}/upcoming`,{params,signal}),
  overdue:(params,signal)=>client.get(`${base}/overdue`,{params,signal}),
  templates:params=>client.get("/api/v1/checklist-templates",{params}),
};
export default scheduleApi;
