import client from "./axiosClient";

const technicianApi={
  availability:(id,available)=>client.patch(`/api/v1/technicians/${id}/availability`,{available}),
};
export default technicianApi;
