// Format older single-paragraph answers for display without changing stored content.
export default function formatAiGuidance(text = "") {
  return text
    .replace(/\s*(Hướng dẫn kiểm tra và xử lý an toàn:)\s*/gi, "\n\n$1\n")
    .replace(/(^|\s+)(?:Bước\s+)?([1-9]\d?)[.):]\s+(?=\p{L})/giu, "\n\nBước $2: ")
    .trim();
}
