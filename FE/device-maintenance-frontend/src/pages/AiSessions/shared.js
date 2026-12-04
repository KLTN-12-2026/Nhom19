export const sessionStatuses = { OPEN: "Đang mở", CLOSED: "Đã đóng", FAILED: "Không thành công" };
export const sessionLabel = session => session.equipmentId || session.equipmentName || session.equipmentCode
  ? `Chẩn đoán · ${session.equipmentName || session.equipmentCode || "Thiết bị"}` : "Trò chuyện AI";
export function aiError(error) {
  return ({
    400: "Thông tin phiên hoặc tham số chưa hợp lệ. Vui lòng kiểm tra lại.",
    401: "Phiên đăng nhập hết hạn. Vui lòng đăng nhập lại.",
    403: "Bạn không có quyền truy cập phiên chẩn đoán hoặc thiết bị này.",
    404: "Không tìm thấy phiên chẩn đoán hoặc thiết bị.",
    409: "Thiết bị hiện không ở trạng thái cho phép chẩn đoán AI. Vui lòng kiểm tra lại thiết bị.",
  })[error.response?.status] || "Không thể kết nối hệ thống. Vui lòng thử lại.";
}

export function aiMessageError(error) {
  const status = error.response?.status;
  if (!status) return "Chưa xác nhận được kết quả gửi. Hãy tải lại hội thoại và kiểm tra tin nhắn trước khi gửi lại.";
  if (status === 400) return "Tin nhắn hoặc ảnh chưa hợp lệ. Dùng ảnh JPEG/PNG và mô tả tối đa 4.000 ký tự.";
  if (status === 413) return "Ảnh vượt dung lượng cho phép. Chọn ảnh tối đa 5 MB.";
  if (status === 415) return "Định dạng ảnh chưa được hỗ trợ. Chọn ảnh JPEG hoặc PNG.";
  if (status === 409) {
    const reason = error.response?.data?.message || "";
    if (reason.includes("no longer open")) return "Phiên hội thoại đã kết thúc. Vui lòng bắt đầu một phiên mới.";
    if (reason.includes("already being processed")) return "Phiên này đang xử lý một tin nhắn khác. Hãy chờ rồi tải lại hội thoại.";
    if (reason.includes("processing expired")) return "Lượt xử lý đã hết hạn. Hãy tải lại hội thoại trước khi thử lại.";
    return "Trạng thái phiên hoặc thiết bị đã thay đổi. Hãy tải lại hội thoại trước khi tiếp tục.";
  }
  if (status === 429) return "Dịch vụ AI đang vượt hạn mức. Vui lòng chờ và thử lại sau.";
  if (status === 502) return "AI chưa trả về nội dung hợp lệ. Tin nhắn chưa được lưu; bạn có thể thử lại.";
  if (status === 503) return "Dịch vụ AI đang bận hoặc chưa thể kết nối. Tin nhắn chưa được lưu; vui lòng thử lại sau.";
  if (status === 504) return "AI phản hồi quá lâu. Tin nhắn chưa được lưu; bạn có thể thử lại.";
  if (status >= 500) return "Chưa xác nhận được kết quả gửi. Hãy tải lại hội thoại trước khi thử lại.";
  return aiError(error);
}
