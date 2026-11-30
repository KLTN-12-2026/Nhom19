import client from "./axiosClient";

const base = "/api/v1/ai/sessions";
function upload(id, path, file, message) {
  const body = new FormData(); body.append("file", file);
  if (message?.trim()) body.append("message", message.trim());
  return client.post(`${base}/${id}/${path}`, body, { timeout: 120000, headers: { "Content-Type": undefined } });
}
const aiSessionApi = {
  diagnose: (id, description, files) => {
    const body = new FormData(); body.append("description", description);
    for (const file of (Array.isArray(files) ? files : files ? [files] : [])) body.append("file", file);
    return client.post(`${base}/${id}/diagnosis`, body, {timeout:120000,headers:{"Content-Type":undefined}});
  },
  selfResolve: (id, resolution) => client.post(`${base}/${id}/self-resolve`, {resolution}),
  sendRepair: id => client.post(`${base}/${id}/repair-request`, {}),
  analyseImage: (id, file, message) => upload(id, "attachments", file, message),
  sendImage: (id, file, message) => upload(id, "messages", file, message),
  create: equipmentId => client.post(base, equipmentId == null ? {} : { equipmentId }),
  list: (params, signal) => client.get(base, { params, signal }),
  detail: (id, signal) => client.get(`${base}/${id}`, { signal }),
  messages: (id, params, signal) => client.get(`${base}/${id}/messages`, { params, signal }),
  sendMessage: (id, message) => client.post(`${base}/${id}/messages`, { message }, { timeout: 120000 }),
};
export default aiSessionApi;
