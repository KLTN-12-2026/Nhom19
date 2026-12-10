import { Link } from "react-router-dom";

export const statuses={ACTIVE:"Đang hoạt động",UNDER_MAINTENANCE:"Đang bảo trì",INACTIVE:"Ngừng hoạt động",RETIRED:"Đã thanh lý"};
export const requestStatuses={CREATED:"Mới tạo",PENDING:"Chờ tiếp nhận",ASSIGNED:"Đã phân công",ACCEPTED:"Đã tiếp nhận",IN_PROGRESS:"Đang xử lý",ON_HOLD:"Tạm dừng",RESOLVED:"Chờ xác nhận",COMPLETED:"Hoàn tất",REOPENED:"Mở lại",CANCELLED:"Đã hủy",SELF_RESOLVED:"Đã tự xử lý"};
export function DeviceStatus({value}) {return <span className={`device-status status-${value}`}>{statuses[value] || value}</span>;}
export function deviceError(error) {
  const status=error.response?.status;
  if(status===400 && error.response?.data?.message?.startsWith("Chủ sở hữu phải"))return error.response.data.message;
  if(status===409 && error.response?.data?.message?.startsWith("Kỹ thuật viên đã kín lịch"))return error.response.data.message;
  return ({400:"Dữ liệu chưa hợp lệ hoặc danh mục/kỹ thuật viên đã ngừng hoạt động. Vui lòng kiểm tra lại.",401:"Phiên đăng nhập hết hạn. Vui lòng đăng nhập lại.",403:"Bạn không có quyền truy cập thiết bị này. Chủ sở hữu mới có thể tra cứu và gửi yêu cầu sửa chữa.",404:"Không tìm thấy thiết bị hoặc tài liệu. Dữ liệu có thể đã bị xóa.",409:"Mã thiết bị đã tồn tại hoặc dữ liệu xung đột. Vui lòng kiểm tra lại.",413:"Tệp vượt quá dung lượng cho phép (10 MB)."})[status] || "Không thể kết nối hệ thống. Vui lòng thử lại.";
}
export function Loading(){return <div className="ws-empty" role="status">Đang tải dữ liệu…</div>;}
export function ErrorBox({message,onRetry}){return <div className="ws-empty" role="alert"><p>{message}</p>{onRetry && <button className="ws-button" onClick={onRetry}>Thử lại</button>}</div>;}
export const PAGE_SIZE = 10;
export function Pagination({page,size=PAGE_SIZE,total,totalPages,onPage,disabled=false}) {
  if(!total || page*size>=total)return null;
  const last=Math.max(1,totalPages || Math.ceil(total/size));
  const current=page+1;
  const start=Math.max(2,Math.min(current,last-2));
  const numbers=[...new Set([1,start,start+1,last].filter(value=>value>=1 && value<=last))].sort((a,b)=>a-b);
  return <footer className="ws-pagination">
    <span>{page*size+1}–{Math.min((page+1)*size,total)} / {total} kết quả</span>
    <nav className="ws-pagination-pages" aria-label="Phân trang">
      <button type="button" className="ws-button ws-pagination-arrow" aria-label="Trang trước" title="Trang trước" disabled={disabled || page===0} onClick={()=>onPage(page-1)}>
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d="m14 6-6 6 6 6"/></svg>
      </button>
      {numbers.map((number,index)=><span className="ws-pagination-item" key={number}>
        {index>0 && number-numbers[index-1]>1 && <span className="ws-pagination-gap" aria-hidden="true">…</span>}
        <button type="button" className={`ws-button ws-pagination-number${number===current ? " is-current" : ""}`} aria-label={`Trang ${number}`} aria-current={number===current ? "page" : undefined} disabled={disabled} onClick={()=>{if(number!==current)onPage(number-1);}}>{number}</button>
      </span>)}
      <button type="button" className="ws-button ws-pagination-arrow" aria-label="Trang sau" title="Trang sau" disabled={disabled || current>=last} onClick={()=>onPage(page+1)}>
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d="m10 6 6 6-6 6"/></svg>
      </button>
    </nav>
  </footer>;
}
export function DeviceIdentity({device}) {return <div className="device-identity"><span className="device-symbol" aria-hidden="true">▤</span><div><Link to={`/devices/${device.id}`}>{device.name}</Link><span>{device.code}</span></div></div>;}
export async function loadOptions(fetcher, params={}) {
  let page=0,rows=[];
  do {const response=await fetcher({...params,page,size:100});rows=rows.concat(response.data.data);if(++page>=response.data.totalPages)break;}while(page<1000);
  return rows;
}
export function downloadBlob(blob,name) {
  const url=URL.createObjectURL(blob),anchor=document.createElement("a");
  anchor.href=url;anchor.download=name.replace(/[\\/]/g,"_");document.body.appendChild(anchor);anchor.click();anchor.remove();
  window.setTimeout(()=>URL.revokeObjectURL(url),1000);
}
export function dateText(value) {return value ? new Date(value).toLocaleString("vi-VN",{timeZone:"Asia/Ho_Chi_Minh"}) : "—";}
