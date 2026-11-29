import client from "./axiosClient";

const notificationApi={
  list:(params,signal)=>client.get("/api/v1/notifications",{params,signal}),
  unreadCount:(signal)=>client.get("/api/v1/notifications/unread-count",{signal}),
  read:(id)=>client.patch(`/api/v1/notifications/${id}/read`),
  readAll:()=>client.patch("/api/v1/notifications/read-all"),
};
export default notificationApi;
