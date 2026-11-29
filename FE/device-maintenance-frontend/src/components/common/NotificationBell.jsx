import { useCallback, useEffect, useRef, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import api from "../../api/notificationApi";
import { getSession } from "../../utils/authSession";
import "./NotificationBell.css";

const size=8;
function date(value) {
  return new Date(value).toLocaleString("vi-VN",{day:"2-digit",month:"2-digit",hour:"2-digit",minute:"2-digit"});
}
export default function NotificationBell() {
  const navigate=useNavigate(),location=useLocation();
  const [open,setOpen]=useState(false),[count,setCount]=useState(0),[page,setPage]=useState(0);
  const [data,setData]=useState(null),[loading,setLoading]=useState(false),[error,setError]=useState(""),[busy,setBusy]=useState(false);
  const root=useRef(null),button=useRef(null),sequence=useRef(0);
  const invalidatePending=useCallback(()=>{sequence.current++;},[]);
  const refresh=useCallback(async()=>{
    if (!getSession()?.accessToken) return;
    const current=++sequence.current;
    setLoading(true);
    try {
      const [unread,list]=await Promise.all([api.unreadCount(),open ? api.list({page,size}) : Promise.resolve(null)]);
      if(current!==sequence.current)return;
      setCount(unread.data.data.count);
      if(list) {
        if(page>0 && page>=list.data.totalPages) {setPage(Math.max(0,list.data.totalPages-1));return;}
        setData(list.data);
      }
      setError("");
    } catch(failure) {
      if(current===sequence.current)setError("Không thể tải thông báo. Vui lòng thử lại.");
    } finally {if(current===sequence.current)setLoading(false);}
  },[open,page]);
  useEffect(()=>{
    refresh();
    const update=()=>{if(!document.hidden)refresh();};
    const timer=setInterval(update,20000);
    window.addEventListener("focus",update);
    window.addEventListener("notifications:changed",update);
    document.addEventListener("visibilitychange",update);
    return()=>{invalidatePending();clearInterval(timer);window.removeEventListener("focus",update);window.removeEventListener("notifications:changed",update);document.removeEventListener("visibilitychange",update);};
  },[refresh,location.key,invalidatePending]);
  useEffect(()=>{setOpen(false);},[location.key]);
  useEffect(()=>{
    if(!open)return;
    function outside(event){if(!root.current?.contains(event.target))setOpen(false);}
    function key(event){if(event.key==="Escape"){setOpen(false);button.current?.focus();}}
    document.addEventListener("pointerdown",outside);document.addEventListener("keydown",key);
    return()=>{document.removeEventListener("pointerdown",outside);document.removeEventListener("keydown",key);};
  },[open]);
  async function select(item) {
    if(busy)return;
    setBusy(true);setError("");
    try {
      if(!item.read)await api.read(item.id);
      setData(current=>current ? {...current,data:current.data.map(row=>row.id===item.id ? {...row,read:true} : row)} : current);
      if(!item.read)setCount(value=>Math.max(0,value-1));
      if(item.requestId){setOpen(false);navigate(`/maintenance-requests/${item.requestId}`);}
      else if(item.scheduleId){setOpen(false);navigate(`/maintenance-schedules?view=${item.scheduleId}`);}
      else await refresh();
    }catch(failure){setError("Không thể mở thông báo. Vui lòng thử lại.");}finally{setBusy(false);}
  }
  async function readAll() {
    if(busy)return;
    setBusy(true);setError("");
    try {await api.readAll();await refresh();}
    catch(failure){setError("Không thể đánh dấu đã đọc. Vui lòng thử lại.");}finally{setBusy(false);}
  }
  return <div className="notification-bell" ref={root}>
    <button ref={button} className="notification-toggle" type="button" aria-label={`Thông báo${count ? `, ${count} chưa đọc` : ""}`} aria-expanded={open} aria-controls="notification-panel" onClick={()=>{if(!open){setPage(0);setData(null);}setOpen(!open);}}>
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d="M18 8a6 6 0 0 0-12 0c0 7-3 7-3 9h18c0-2-3-2-3-9M10 21h4"/></svg>
      {count>0 && <span className="notification-count" aria-hidden="true">{count>99 ? "99+" : count}</span>}
    </button>
    {open && <section id="notification-panel" className="notification-panel" aria-label="Danh sách thông báo">
      <header><div><h2>Thông báo</h2><span>{count} chưa đọc</span></div><button type="button" disabled={busy || !count} onClick={readAll}>Đọc tất cả</button></header>
      {error && <div className="notification-error" role="alert"><p>{error}</p><button type="button" disabled={loading || busy} onClick={refresh}>Thử lại</button></div>}
      {!data && loading ? <p className="notification-empty" role="status">Đang tải thông báo…</p> : data && !data.data.length ? <div className="notification-empty"><strong>Bạn chưa có thông báo</strong><p>Các cập nhật về yêu cầu sửa chữa sẽ xuất hiện tại đây.</p></div> : data && <ul className="notification-list">{data.data.map(item=><li key={item.id}><button type="button" disabled={busy} className={`notification-item ${item.read ? "" : "unread"}`} onClick={()=>select(item)}><span className="notification-dot" aria-label={item.read ? "Đã đọc" : "Chưa đọc"}/><span className="notification-copy"><strong>{item.title}</strong><span>{item.content}</span><time dateTime={item.createdAt}>{date(item.createdAt)}</time></span></button></li>)}</ul>}
      {data && data.totalPages>1 && <footer><button type="button" disabled={loading || busy || page===0} onClick={()=>{setData(null);setPage(page-1);}}>Trước</button><span>{page+1} / {data.totalPages}</span><button type="button" disabled={loading || busy || page+1>=data.totalPages} onClick={()=>{setData(null);setPage(page+1);}}>Sau</button></footer>}
    </section>}
  </div>;
}
