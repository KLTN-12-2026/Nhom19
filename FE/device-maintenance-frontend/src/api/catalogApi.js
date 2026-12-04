import client from "./axiosClient";
const catalogApi={
  list:(type,params,signal)=>client.get(`/api/v1/${type}`,{params,signal}),
  detail:(type,id)=>client.get(`/api/v1/${type}/${id}`),
  create:(type,payload)=>client.post(`/api/v1/${type}`,payload),
  update:(type,id,payload)=>client.put(`/api/v1/${type}/${id}`,payload),
  deactivate:(type,id)=>client.delete(`/api/v1/${type}/${id}`),
};
export default catalogApi;
