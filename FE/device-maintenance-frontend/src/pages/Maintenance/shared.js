export const statuses={CREATED:"Mới tạo",AI_DIAGNOSING:"Đang chẩn đoán AI",AI_DIAGNOSED:"Đã chẩn đoán AI",SELF_RESOLVED:"Đã tự xử lý",PENDING:"Chờ tiếp nhận",ASSIGNED:"Đã phân công",ACCEPTED:"Đã tiếp nhận",IN_PROGRESS:"Đang xử lý",ON_HOLD:"Tạm dừng",RESOLVED:"Chờ xác nhận",COMPLETED:"Hoàn tất",REOPENED:"Mở lại",CANCELLED:"Đã hủy"};
export const closed=["COMPLETED","CANCELLED","SELF_RESOLVED"];
export function permissions(row,actor){
  const admin=actor.roleId===2,user=actor.roleId===1 && row.requesterId===actor.userId,assigned=actor.roleId===3 && row.technicianId===actor.userId;
  return {admin,user,assigned,participant:admin || user || assigned,open:!closed.includes(row.status),editable:user && ["CREATED","AI_DIAGNOSED","PENDING"].includes(row.status),working:assigned && ["ACCEPTED","IN_PROGRESS","ON_HOLD"].includes(row.status)};
}
export function availableActions(row,actor){
  const p=permissions(row,actor),state=row.status,actions=[];
  if(p.editable)actions.push("edit");
  if(p.user && ["CREATED","AI_DIAGNOSED"].includes(state))actions.push("escalate","self-resolve");
  if(actor.roleId===3 && ["PENDING","ASSIGNED","REOPENED"].includes(state) && (p.assigned || (!row.technicianId && actor.available)))actions.push("accept");
  if(p.admin && ["PENDING","REOPENED"].includes(state) && !row.technicianId)actions.push("assign");
  if(p.admin && row.technicianId && ["ASSIGNED","ACCEPTED","IN_PROGRESS","ON_HOLD","REOPENED"].includes(state))actions.push("reassign");
  if(p.assigned && ["ACCEPTED","ON_HOLD"].includes(state))actions.push("start");
  if(p.assigned && state==="IN_PROGRESS")actions.push("pause");
  if(p.assigned && ["IN_PROGRESS","ON_HOLD"].includes(state))actions.push("resolve");
  if((p.user || (p.admin && row.requesterId==null)) && state==="RESOLVED")actions.push("confirm");
  if(p.user && state==="RESOLVED")actions.push("reopen");
  if((p.user || (p.admin && row.requesterId==null)) && ["CREATED","AI_DIAGNOSING","AI_DIAGNOSED","PENDING","ASSIGNED","ACCEPTED","REOPENED",...(p.admin ? ["IN_PROGRESS","ON_HOLD"] : [])].includes(state))actions.push("cancel");
  return actions;
}
export const actionLabels={edit:"Sửa nội dung",escalate:"Gửi yêu cầu sửa chữa","self-resolve":"Đã tự xử lý",accept:"Tiếp nhận",assign:"Phân công kỹ thuật viên",reassign:"Đổi kỹ thuật viên",start:"Bắt đầu / tiếp tục",pause:"Tạm dừng",resolve:"Báo sửa xong",confirm:"Xác nhận hoàn tất",reopen:"Mở lại yêu cầu",cancel:"Hủy yêu cầu"};
export function errorText(error){const status=error.response?.status;const message=error.response?.data?.message;if([400,409].includes(status) && typeof message==="string" && /^(Hôm nay là lịch|Kỹ thuật viên đã kín lịch|Không thể phân công|Kỹ thuật viên chưa sẵn sàng)/.test(message))return message;return ({400:"Thông tin chưa hợp lệ hoặc kỹ thuật viên không sẵn sàng. Vui lòng kiểm tra lại.",401:"Phiên đăng nhập hết hạn. Vui lòng đăng nhập lại.",403:"Bạn không có quyền thực hiện thao tác này.",404:"Không tìm thấy yêu cầu hoặc dữ liệu liên quan.",409:"Dữ liệu hoặc trạng thái đã thay đổi. Tải lại yêu cầu; trước khi báo sửa xong cần hoàn tất các mục checklist bắt buộc.",413:"Tệp vượt quá dung lượng tối đa 10 MB."})[status] || "Không thể kết nối hệ thống. Vui lòng thử lại.";}
