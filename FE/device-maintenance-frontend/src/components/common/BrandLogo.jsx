import colorLogo from "../../assets/branding/duy-tan.png";
import whiteLogo from "../../assets/branding/duy-tan-white.png";
import "./BrandLogo.css";

export default function BrandLogo({ light = false, compact = false }) {
  return <img className={`dtu-logo${compact ? " compact" : ""}`} src={light ? whiteLogo : colorLogo}
    alt="Đại học Duy Tân — Duy Tan University" width="179" height="60" decoding="async"/>;
}
