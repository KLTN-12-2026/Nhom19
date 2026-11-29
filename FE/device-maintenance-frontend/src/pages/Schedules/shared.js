export const scheduleStatuses={ACTIVE:"Đang hoạt động",PAUSED:"Tạm dừng",INACTIVE:"Đã ngừng"};
export const units={DAY:"ngày",WEEK:"tuần",MONTH:"tháng",YEAR:"năm"};
const offset=7*60*60*1000;
export function vnDay(value=new Date()){return new Date(new Date(value).getTime()+offset).toISOString().slice(0,10);}
export function vnInput(value){return value ? new Date(new Date(value).getTime()+offset).toISOString().slice(0,16) : "";}
export function fromVnInput(value){return new Date(`${value}:00+07:00`).toISOString();}
export function monthCells(month){
  const [year,m]=month.split("-").map(Number);
  const first=new Date(Date.UTC(year,m-1,1));const start=new Date(first);start.setUTCDate(1-((first.getUTCDay()+6)%7));
  return Array.from({length:42},(_,index)=>{const day=new Date(start);day.setUTCDate(start.getUTCDate()+index);return day.toISOString().slice(0,10);});
}
export function monthRange(month){const [y,m]=month.split("-").map(Number);return {from:new Date(Date.UTC(y,m-1,1)-offset).toISOString(),to:new Date(Date.UTC(y,m,1)-offset).toISOString()};}
export function shiftMonth(month,step){const [year,m]=month.split("-").map(Number);return new Date(Date.UTC(year,m-1+step,1)).toISOString().slice(0,7);}
export function canReadRequest(event,account){return Boolean(event.requestId) && ((account.roleId===1 && event.ownerId===account.userId) || account.roleId===2 || event.technicianId===account.userId || (!event.technicianId && event.requestStatus==="PENDING"));}
export function scheduleError(error){return ({400:"Dữ liệu chưa hợp lệ. Kiểm tra thiết bị, chu kỳ và mẫu checklist cùng danh mục; nếu lịch quá dày hãy lọc theo thiết bị.",401:"Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.",403:"Bạn không có quyền thao tác kế hoạch bảo trì.",404:"Không tìm thấy kế hoạch, thiết bị hoặc mẫu kiểm tra.",409:"Kế hoạch hoặc kỳ bảo trì đã thay đổi. Tải lại dữ liệu; kế hoạch đã ngừng không thể sửa hay kích hoạt lại."})[error.response?.status] || "Không thể kết nối hệ thống. Vui lòng thử lại.";}
