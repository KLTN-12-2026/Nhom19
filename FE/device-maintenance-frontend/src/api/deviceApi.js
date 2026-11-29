// File này chứa các hàm gọi API thiết bị (danh sách, chi tiết, bảo trì).

import axiosClient from "./axiosClient";

const deviceApi = {
  getAll: (params, signal) => axiosClient.get("/api/v1/devices", { params, signal }),
  getById: (id, signal) => axiosClient.get(`/api/v1/devices/${id}`, { signal }),
  uploadImage: (id, file) => {
    const body = new FormData(); body.append("file", file);
    return axiosClient.post(`/api/v1/devices/${id}/image`, body, { headers: { "Content-Type": undefined }, timeout: 60000 });
  },
  lookup: (code, signal) => axiosClient.get("/api/v1/equipment/code", { params: { code }, signal }),
  create: (payload) => axiosClient.post("/api/v1/devices", payload),
  update: (id, payload) => axiosClient.put(`/api/v1/devices/${id}`, payload),
  status: (id, status) => axiosClient.patch(`/api/v1/devices/${id}/status`, { status }),
  remove: (id) => axiosClient.delete(`/api/v1/devices/${id}`),
  transfer: (id, locationId) => axiosClient.patch(`/api/v1/equipment/${id}/location`, { locationId }),
  categories: (params) => axiosClient.get("/api/v1/categories", { params }),
  locations: (params) => axiosClient.get("/api/v1/locations", { params }),
  technicians: (params) => axiosClient.get("/api/v1/technicians", { params }),
  dailyCapacity: (date) => axiosClient.get("/api/v1/technicians/daily-capacity",{params:{date}}),
  history: (id, params, signal) => axiosClient.get(`/api/v1/devices/${id}/maintenance-history`, { params, signal }),
  documents: (id, params, signal) => axiosClient.get(`/api/v1/devices/${id}/documents`, { params, signal }),
  upload: (id, file) => {
    const body = new FormData(); body.append("file", file);
    return axiosClient.post(`/api/v1/devices/${id}/documents`, body, { headers: { "Content-Type": undefined }, timeout: 60000 });
  },
  download: (id, documentId) => axiosClient.get(`/api/v1/devices/${id}/documents/${documentId}/download`, { responseType: "blob" }),
  deleteDocument: (id, documentId) => axiosClient.delete(`/api/v1/devices/${id}/documents/${documentId}`),
  qr: (id, signal) => axiosClient.get(`/api/v1/equipment/${id}/qr-code`, { responseType: "blob", signal }),
  batchQr: (equipmentIds) => axiosClient.post("/api/v1/equipment/qr-codes/batch", { equipmentIds }, { responseType: "blob" }),
};

export default deviceApi;
