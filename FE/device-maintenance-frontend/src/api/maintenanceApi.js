import client from "./axiosClient";
const base="/api/v1/maintenance-requests";
const maintenanceApi={
  creationAvailability:()=>client.get(`${base}/creation-availability`),
  list:(params,mine,signal)=>client.get(base+(mine ? "/my" : ""),{params,signal}),
  detail:(id,signal)=>client.get(`${base}/${id}`,{signal}),
  create:payload=>client.post(base,payload),
  update:(id,payload)=>client.put(`${base}/${id}`,payload),
  action:(id,action,payload)=>client.post(`${base}/${id}/${action}`,payload),
  completeWithFeedback:(id,payload)=>client.post(`${base}/${id}/confirm-with-feedback`,payload),
  progress:(id,payload)=>client.patch(`${base}/${id}/status`,payload),
  timeline:(id,params,signal)=>client.get(`${base}/${id}/timeline`,{params,signal}),
  comments:(id,params,signal)=>client.get(`${base}/${id}/comments`,{params,signal}),
  comment:(id,payload)=>client.post(`${base}/${id}/comments`,payload),
  editComment:(id,payload)=>client.put(`/api/v1/maintenance-comments/${id}`,payload),
  deleteComment:id=>client.delete(`/api/v1/maintenance-comments/${id}`),
  feedback:(id,signal)=>client.get(`${base}/${id}/feedback`,{signal}),
  saveFeedback:(id,payload,exists)=>client[exists ? "put" : "post"](`${base}/${id}/feedback`,payload),
  checklist:(id,signal)=>client.get(`${base}/${id}/checklist`,{signal}),
  saveChecklist:(id,items)=>client.put(`${base}/${id}/checklist`,{items}),
  attachments:(id,params,signal)=>client.get(`${base}/${id}/attachments`,{params,signal}),
  upload:(id,file)=>{const data=new FormData();data.append("file",file);return client.post(`${base}/${id}/attachments`,data,{headers:{"Content-Type":undefined},timeout:60000});},
  download:(id,fileId)=>client.get(`${base}/${id}/attachments/${fileId}/download`,{responseType:"blob"}),
  deleteAttachment:(id,fileId)=>client.delete(`${base}/${id}/attachments/${fileId}`),
};
export default maintenanceApi;
