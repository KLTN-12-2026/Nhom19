import client from "./axiosClient";
import api from "./maintenanceApi";
test("completion and detailed feedback use one POST",async()=>{
  const previous=client.defaults.adapter,requests=[];
  client.defaults.adapter=async config=>{requests.push(config);return {status:200,data:{},headers:{},statusText:"OK",config};};
  const payload={quality:5,timeliness:4,attitude:5,expertise:4,comment:null};
  try{await api.completeWithFeedback(10,payload);expect(requests).toHaveLength(1);expect(requests[0].method).toBe("post");expect(requests[0].url).toBe("/api/v1/maintenance-requests/10/confirm-with-feedback");expect(JSON.parse(requests[0].data)).toEqual(payload);}finally{client.defaults.adapter=previous;}
});
test("maintenance actions use the correct routes, verbs and DTOs",async()=>{
  const previous=client.defaults.adapter,requests=[];client.defaults.adapter=async config=>{requests.push(config);return {status:200,data:{},headers:{},statusText:"OK",config};};
  try{await api.action(10,"assign",{technicianId:3,note:null});await api.progress(10,{status:"IN_PROGRESS",note:null});await api.saveChecklist(10,[{id:5,result:"PASS",note:null}]);await api.editComment(9,{content:"Updated"});await api.saveFeedback(10,{rating:4,comment:null},true);expect(requests.map(config=>[config.method,config.url])).toEqual([["post","/api/v1/maintenance-requests/10/assign"],["patch","/api/v1/maintenance-requests/10/status"],["put","/api/v1/maintenance-requests/10/checklist"],["put","/api/v1/maintenance-comments/9"],["put","/api/v1/maintenance-requests/10/feedback"]]);expect(JSON.parse(requests[2].data)).toEqual({items:[{id:5,result:"PASS",note:null}]});}finally{client.defaults.adapter=previous;}
});
