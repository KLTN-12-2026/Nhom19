import { useEffect, useId, useRef, useState } from "react";
export default function AiImageInput({ file, onChange, disabled, compact = false, children }) {
  const id = useId();
  const input = useRef(null);
  const [error, setError] = useState("");
  const [preview, setPreview] = useState(null);
  useEffect(() => {
    if (!file || typeof URL.createObjectURL !== "function") { setPreview(null); return; }
    const url = URL.createObjectURL(file); setPreview(url);
    return () => URL.revokeObjectURL(url);
  }, [file]);
  function select(event) {
    const selected = event.target.files?.[0]; setError("");
    if (!selected) return;
    if (!["image/png", "image/jpeg"].includes(selected.type) || !selected.size || selected.size > 5 * 1024 * 1024) {
      setError("Chọn ảnh JPEG hoặc PNG, không rỗng và tối đa 5 MB."); onChange(null); event.target.value = ""; return;
    }
    onChange(selected); event.target.value = "";
  }
  return <div className={`ai-image-input${compact ? " compact" : ""}`}>
    {compact ? <div className="ai-composer-tools">
      <button type="button" className="ai-composer-icon ai-attach-button" aria-label="Đính kèm ảnh" title="Đính kèm ảnh (JPEG/PNG, tối đa 5 MB)" disabled={disabled} onClick={()=>input.current?.click()}>
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><rect x="3" y="3" width="18" height="18" rx="3"/><circle cx="8" cy="8" r="1.5"/><path d="m21 15-5-5L5 21"/></svg>
      </button>
      {children}
    </div> : <label htmlFor={id}>Đính kèm ảnh (JPEG/PNG, tối đa 5 MB)</label>}
    <input ref={input} id={id} type="file" aria-label="Đính kèm ảnh (JPEG/PNG, tối đa 5 MB)" accept="image/jpeg,image/png" onChange={select} disabled={disabled} hidden={compact}/>
    {error && <p role="alert">{error}</p>}
    {file && <div>{preview && <img className="ai-attachment-image" src={preview} alt="Ảnh chuẩn bị gửi"/>}<span>{file.name}</span>
      <button type="button" className="ws-button" disabled={disabled} onClick={() => onChange(null)}>Bỏ ảnh</button></div>}
  </div>;
}
