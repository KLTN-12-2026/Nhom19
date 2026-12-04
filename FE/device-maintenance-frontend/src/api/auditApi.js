import client from "./axiosClient";
const base="/api/v1/audit-logs";
const auditApi={
  list:(params,signal)=>client.get(base,{params,signal}),
  detail:(id,signal)=>client.get(`${base}/${id}`,{signal}),
  actions:signal=>client.get(`${base}/actions`,{signal}),
  export:(params,signal)=>client.get(`${base}/export`,{params,signal,responseType:"blob",timeout:120000}),
};
export default auditApi;
