import { useEffect, useState } from "react";
import { Link, useOutletContext, useSearchParams } from "react-router-dom";
import api from "../../api/deviceApi";
import accountApi from "../../api/accountApi";
import { PageHeading } from "../../components/ui/Workspace";
import DeviceDialog from "./DeviceDialog";
import { DeviceIdentity, DeviceStatus, ErrorBox, Loading, Pagination, PAGE_SIZE as size, deviceError, downloadBlob, loadOptions, statuses } from "./shared";
import "./Devices.css";

const empty={search:"",categoryId:"",status:"",location:"",ownerId:""};
export default function Devices() {
  const {account}=useOutletContext();
  return [1,2].includes(account.roleId) ? <DeviceList/> : <ErrorBox message="Bạn không có quyền xem danh sách thiết bị."/>;
}
function DeviceList() {
  const {account}=useOutletContext();const admin=account.roleId===2;
  const [searchParams,setSearchParams]=useSearchParams();
  const initial=Object.fromEntries(Object.keys(empty).map(key=>[key,searchParams.get(key)||""]));
  const [filters,setFilters]=useState(initial);
  const [page,setPage]=useState(0),[refresh,setRefresh]=useState(0);
  const [result,setResult]=useState({data:[],total:0,totalPages:0}),[loading,setLoading]=useState(true),[error,setError]=useState("");
  const [categories,setCategories]=useState([]),[optionsError,setOptionsError]=useState("");
  const [owners,setOwners]=useState([]),[ownersLoading,setOwnersLoading]=useState(false),[ownersError,setOwnersError]=useState(""),[ownersRetry,setOwnersRetry]=useState(0);
  const [dialog,setDialog]=useState(null),[notice,setNotice]=useState(""),[selected,setSelected]=useState([]),[exporting,setExporting]=useState(false);
  const query=searchParams.toString();
  useEffect(()=>{let active=true;loadOptions(api.categories).then(rows=>{if(active)setCategories(rows);}).catch(()=>{if(active)setOptionsError("Không thể tải danh mục. Bạn vẫn có thể tìm theo tên, mã, vị trí hoặc trạng thái.");});return()=>{active=false;};},[]);
  useEffect(()=>{
    let active=true;setOwners([]);setOwnersError("");
    if(!admin){setOwnersLoading(false);return;}
    setOwnersLoading(true);
    loadOptions(accountApi.list,{roleId:1}).then(rows=>{if(active)setOwners(rows);})
      .catch(()=>{if(active)setOwnersError("Không thể tải danh sách chủ sở hữu.");})
      .finally(()=>{if(active)setOwnersLoading(false);});
    return()=>{active=false;};
  },[admin,ownersRetry]);
  useEffect(()=>{
    const values=Object.fromEntries(Object.keys(empty).map(key=>[key,new URLSearchParams(query).get(key)||""]));setFilters(values);
    let active=true;const controller=new AbortController();setLoading(true);setError("");
    const params={page,size};Object.entries(values).forEach(([key,value])=>{if(value)params[key]=value;});
    api.getAll(params,controller.signal).then(response=>{if(!active)return;const data=response.data;if(page>0 && page>=data.totalPages){setPage(Math.max(0,data.totalPages-1));return;}setResult(data);})
      .catch(failure=>{if(active)setError(deviceError(failure));}).finally(()=>{if(active)setLoading(false);});
    return()=>{active=false;controller.abort();};
  },[query,page,refresh,account.roleId]);

  function apply(event){event.preventDefault();setPage(0);setSelected([]);setSearchParams(Object.fromEntries(Object.entries(filters).map(([key,value])=>[key,value.trim()]).filter(([,value])=>value)));}
  function reset(){setFilters(empty);setSearchParams({});setPage(0);setSelected([]);}
  function saved(mode){setDialog(null);setSelected([]);setRefresh(value=>value+1);setNotice(({create:"Đã thêm thiết bị mới.",edit:"Đã cập nhật thiết bị.",status:"Đã cập nhật trạng thái.",transfer:"Đã điều chuyển vị trí thiết bị.",delete:"Đã xóa mềm thiết bị."})[mode]);}
  function toggle(id){setSelected(rows=>rows.includes(id) ? rows.filter(value=>value!==id) : rows.length<100 ? [...rows,id] : rows);}
  async function exportQr(){setExporting(true);setNotice("");try{const response=await api.batchQr(selected);downloadBlob(response.data,"equipment-qr-codes.zip");setNotice("Đã tải tệp ZIP mã QR.");}catch(failure){setError(deviceError(failure));}finally{setExporting(false);}}
  return <><PageHeading eyebrow="QUẢN LÝ TÀI SẢN" title={account.roleId===1 ? "Thiết bị của tôi" : "Danh sách thiết bị"} description="Theo dõi thông tin, tình trạng và vị trí thiết bị trong hệ thống."><div className="device-heading-actions"><Link className="ws-button" to="/devices/lookup">Tra cứu mã / QR</Link>{admin && <button className="ws-button primary" onClick={()=>setDialog({mode:"create"})}>＋ Thêm thiết bị</button>}</div></PageHeading>
    {notice && <div className="ws-alert success" role="status">{notice}</div>}{optionsError && <p className="ws-alert error" role="alert">{optionsError}</p>}
    {admin && ownersError && <p className="ws-alert error" role="alert">{ownersError} <button type="button" className="ws-button" onClick={()=>setOwnersRetry(value=>value+1)}>Tải lại chủ sở hữu</button></p>}
    <section className="ws-card"><header className="ws-list-heading"><h2>Thiết bị trong hệ thống <span className="ws-count">{loading ? "…" : result.total}</span></h2><p>Tìm kiếm theo mã, tên thiết bị và các thông tin liên quan.</p></header>
      <form className="ws-filters device-filters" onSubmit={apply}><label className="ws-search">Tìm kiếm<input maxLength={200} placeholder="Mã, tên hoặc mô tả thiết bị…" value={filters.search} onChange={event=>setFilters({...filters,search:event.target.value})}/></label><label>Danh mục<select value={filters.categoryId} onChange={event=>setFilters({...filters,categoryId:event.target.value})}><option value="">Tất cả danh mục</option>{categories.map(item=><option key={item.id} value={item.id}>{item.name}{!item.active ? " (ngừng sử dụng)" : ""}</option>)}</select></label><label>Trạng thái<select value={filters.status} onChange={event=>setFilters({...filters,status:event.target.value})}><option value="">Tất cả trạng thái</option>{Object.entries(statuses).map(([key,label])=><option key={key} value={key}>{label}</option>)}</select></label>{admin && <label>Chủ sở hữu<select value={filters.ownerId} disabled={ownersLoading || Boolean(ownersError)} onChange={event=>setFilters({...filters,ownerId:event.target.value})}><option value="">{ownersLoading ? "Đang tải chủ sở hữu…" : "Tất cả chủ sở hữu"}</option>{owners.map(owner=><option key={owner.userId} value={owner.userId}>{owner.fullName || owner.userName}</option>)}</select></label>}<label>Vị trí<input maxLength={255} value={filters.location} placeholder="Phòng, tầng, khu vực…" onChange={event=>setFilters({...filters,location:event.target.value})}/></label><button className="ws-button primary">Áp dụng</button><button type="button" className="ws-button" onClick={reset}>Đặt lại</button></form>
      {admin && <div className="device-bulk"><span>{selected.length ? `Đã chọn ${selected.length} thiết bị` : "Chọn thiết bị để xuất mã QR hàng loạt (tối đa 100)."}</span><button className="ws-button" disabled={!selected.length || exporting} onClick={exportQr}>{exporting ? "Đang xuất…" : "Tải QR đã chọn"}</button></div>}
      {loading ? <Loading/> : error ? <ErrorBox message={error} onRetry={()=>{setError("");setRefresh(refresh+1);}}/> : !result.data.length ? <div className="ws-empty"><h3>Không tìm thấy thiết bị</h3><p>Thử thay đổi từ khóa hoặc bộ lọc.</p><button className="ws-button" onClick={reset}>Xóa bộ lọc</button></div> : <div className="ws-table-scroll"><table className="ws-table device-table"><thead><tr>{admin && <th><input type="checkbox" aria-label="Chọn tất cả thiết bị trên trang" checked={result.data.length>0 && result.data.every(row=>selected.includes(row.id))} onChange={event=>setSelected(event.target.checked ? [...new Set([...selected,...result.data.map(row=>row.id)])].slice(0,100) : selected.filter(id=>!result.data.some(row=>row.id===id)))}/></th>}<th>Thiết bị</th>{admin && <th>Chủ sở hữu</th>}<th>Danh mục</th><th>Vị trí</th><th>Trạng thái</th><th>Thao tác</th></tr></thead><tbody>{result.data.map(device=><tr key={device.id}>{admin && <td><input type="checkbox" aria-label={`Chọn ${device.code}`} checked={selected.includes(device.id)} disabled={!selected.includes(device.id) && selected.length>=100} onChange={()=>toggle(device.id)}/></td>}<td><DeviceIdentity device={device}/></td>{admin && <td>{device.ownerFullName || "Chưa gán chủ sở hữu"}</td>}<td>{device.categoryName}</td><td>{device.location || "Chưa cập nhật"}</td><td><DeviceStatus value={device.status}/></td><td><div className="ws-row-actions"><Link className="device-row-link" to={`/devices/${device.id}`}>Chi tiết</Link>{admin && <><button onClick={()=>setDialog({mode:"edit",device})} aria-label={`Sửa ${device.code}`}>Sửa</button><button onClick={()=>setDialog({mode:"status",device})} aria-label={`Trạng thái ${device.code}`}>Trạng thái</button><button onClick={()=>setDialog({mode:"transfer",device})}>Điều chuyển</button><button className="destructive" onClick={()=>setDialog({mode:"delete",device})} aria-label={`Xóa ${device.code}`}>Xóa</button></>}</div></td></tr>)}</tbody></table></div>}
      {!error && result.data.length>0 && <Pagination page={page} size={size} total={result.total} totalPages={result.totalPages} disabled={loading} onPage={setPage}/>}
    </section>{dialog && <DeviceDialog {...dialog} onClose={()=>setDialog(null)} onSaved={saved}/>}</>;
}
