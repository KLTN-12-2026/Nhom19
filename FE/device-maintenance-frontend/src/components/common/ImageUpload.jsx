import { useState } from "react";

export default function ImageUpload({ label, upload, onUploaded, disabled = false }) {
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  async function change(event) {
    const file = event.target.files?.[0];
    event.target.value = "";
    if (!file) return;
    setError(""); setNotice("");
    if (!["image/png", "image/jpeg"].includes(file.type) || !file.size || file.size > 5 * 1024 * 1024) {
      setError("Chọn ảnh PNG/JPEG có dung lượng lớn hơn 0 và tối đa 5 MB."); return;
    }
    setBusy(true);
    try {
      const response = await upload(file);
      onUploaded(response.data.data);
      setNotice("Đã cập nhật ảnh.");
    } catch (failure) {
      setError(({400: "Ảnh không hợp lệ. Chọn PNG/JPEG tối đa 4096 px mỗi chiều.", 413: "Ảnh vượt quá 5 MB.", 403: "Bạn không có quyền cập nhật ảnh."})[failure.response?.status] || "Không thể tải ảnh lên. Vui lòng thử lại.");
    } finally { setBusy(false); }
  }
  return <div className="ws-image-upload"><label>{busy ? "Đang tải ảnh…" : label}<input type="file" aria-label={label} accept="image/png,image/jpeg" disabled={disabled || busy} onChange={change}/></label><p>PNG/JPEG · tối đa 5 MB · tối đa 4096 px mỗi chiều</p>{error && <p role="alert">{error}</p>}{notice && <p role="status">{notice}</p>}</div>;
}
