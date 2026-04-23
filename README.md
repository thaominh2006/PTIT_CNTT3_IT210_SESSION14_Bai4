Phần 1 – Phân tích Giỏ hàng tạm (Reserve Stock)
Input / Output
Input:

productId
quantity
userId Output:
Giữ hàng thành công (trong 15 phút)
Hoặc hết hàng
Vấn đề cốt lõi
Không thể giữ transaction 15 phút (deadlock DB 💀)
Phải tách logic: → Reserve (tạm giữ) → Confirm (thanh toán) → Release (hoàn kho)
Giải pháp 1: Transaction + trạng thái PENDING
Ý tưởng:

Khi checkout: → tạo Order status = PENDING → trừ stock ngay
Nếu thanh toán: → chuyển SUCCESS
Nếu timeout: → chuyển CANCELLED + hoàn kho
Giải pháp 2: Scheduled Task (khuyên dùng)
Ý tưởng:

Khi checkout: → tạo bản ghi RESERVE (có expire_time) → trừ stock
Cron job chạy mỗi phút: → quét các đơn hết hạn → hoàn lại stock
So sánh Isolation Level
READ COMMITTED: → đủ dùng (tránh dirty read)
REPEATABLE READ: → an toàn hơn nhưng nặng hơn → Thực tế: dùng READ COMMITTED + locking
So sánh 2 giải pháp
Tiêu chí	Giải pháp 1 (Pending)	Giải pháp 2 (Scheduler)
Tốc độ	Nhanh	Trung bình
An toàn dữ liệu	OK	Rất cao
Tài nguyên	Nhẹ	Tốn hơn (cron job)
Bảo trì	Dễ	Trung bình
Chốt lựa chọn
Chọn: Scheduler Lý do:

Không giữ transaction lâu
Dễ scale hệ thống lớn
Tránh deadlock