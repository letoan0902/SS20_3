# Phân tích ngắn

Hệ thống cần module bảo mật JWT cho ứng dụng quản lý kho, gồm đăng nhập, làm mới token, kiểm tra token bằng filter và đăng xuất bằng cách revoke token trong database.

Dữ liệu chính gồm người dùng, refresh token, sản phẩm, đơn hàng và chi tiết đơn hàng. Access token sống 10 phút, refresh token sống 3 ngày và refresh token được lưu trong bảng `user_tokens`.

API thống kê `GET /api/inventory/orders/my-summary` chỉ dành cho user đã đăng nhập. Service lấy user hiện tại từ `SecurityContextHolder`, truy vấn toàn bộ đơn hàng của user, lọc đơn `COMPLETED`, tính tổng tiền và lấy danh sách tên sản phẩm đã mua bằng Java Stream API.

Để kiểm thử, project có dữ liệu mẫu cho user `demo` với mật khẩu `123456`. File `.http` dùng luồng đăng nhập, gọi thống kê, đăng xuất và gọi lại thống kê bằng access token đã bị revoke để mong đợi lỗi `401`.
