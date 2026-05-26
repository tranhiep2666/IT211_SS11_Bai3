Kịch bản phức tạp trong môi trường concurrent user
User A thêm sản phẩm vào giỏ
User B mua sản phẩm
User A cập nhật giỏ

Các điểm tiềm ẩn gây lỗi
Không validate stock khi update
Không validate quantity > 0
Không xử lý cart chưa tồn tại
Duplicate CartItem