Phân tích logic 
Kịch bản phức tạp
Người dùng A thêm sản phẩm X vào giỏ:

stock hiện tại = 5

A thêm 5

Sau đó người dùng B mua mất 3

stock mới còn 2

A quay lại cập nhật giỏ từ 5 → 7

Điểm dễ gây lỗi
1. Không kiểm tra stock mới nhất
   Nếu ShoppingCartService dùng stock cũ lúc thêm giỏ:

stock = 5
thay vì query lại DB:

stock = 2
thì hệ thống sẽ cho phép cập nhật thành công.

Hậu quả:

overselling
(bán vượt tồn kho)

2. Không validate số lượng dương
   Nếu cho:

newQuantity = 0
hoặc:

newQuantity = -5
giỏ hàng sẽ sai logic nghiệp vụ.

3. Product bị xóa khỏi hệ thống
   Product đã bị admin xóa nhưng vẫn còn trong cart.

Nếu service không xử lý:

productRepository.findById(productId)
trả về null

⇒ có thể gây:

NullPointerException
4. Không tạo cart mới
   Nếu user chưa có cart:

findByUserId()
trả về empty

mà service không auto create cart

⇒ add product bị fail.