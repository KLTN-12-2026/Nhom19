import { useEffect, useState } from "react";
import client from "../../api/axiosClient";

export default function ProtectedImage({ src, alt, className, fallback = null }) {
  const [loaded, setLoaded] = useState(null);
  useEffect(() => {
    if (!src) return;
    let active = true, objectUrl;
    const controller = new AbortController();
    client.get(src, { responseType: "blob", signal: controller.signal }).then(response => {
      if (active) {
        objectUrl = URL.createObjectURL(response.data);
        setLoaded({ src, url: objectUrl });
      }
    }).catch(() => { if (active) setLoaded(null); });
    return () => { active = false; controller.abort(); if (objectUrl) URL.revokeObjectURL(objectUrl); };
  }, [src]);
  return src && loaded?.src === src
    ? <img src={loaded.url} alt={alt} className={className} onError={() => setLoaded(null)}/>
    : fallback;
}
