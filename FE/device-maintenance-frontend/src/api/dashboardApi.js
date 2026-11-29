import client from "./axiosClient";

const dashboardApi={
  summary:(params,signal)=>client.get("/api/v1/dashboard",{params,signal}),
};
export default dashboardApi;
