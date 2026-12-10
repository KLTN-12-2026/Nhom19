import client from "./axiosClient";

const base = "/api/v1/admin/users";
const accountApi = {
  list: (params, signal) => client.get(base, { params, signal }),
  detail: (id) => client.get(`${base}/${id}`),
  create: (payload) => client.post(base, payload),
  update: (id, payload) => client.put(`${base}/${id}`, payload),
  status: (id, active) => client.patch(`${base}/${id}/status`, { active }),
  remove: (id) => client.delete(`${base}/${id}`),
  apartments: () => client.get(`${base}/apartments`),
  roles: () => client.get("/api/v1/roles"),
};
export default accountApi;
