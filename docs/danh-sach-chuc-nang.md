# Danh sách chức năng: Đề 11, Bảng xếp hạng giải đấu

Nguồn: Đ11 trong `đề bài/de-tai-45.pdf`. Bảng nháp theo cấu trúc project mẫu Đ05.

| Mã | Chức năng | Nguồn | Trường hợp biên | Kỹ thuật Java | Phụ thuộc |
|---|---|---|---|---|---|
| F01 | Đăng ký đội, nhận kết quả trận và kiểm tra dữ liệu | Phần lõi | Đội không tồn tại, tự đấu, điểm âm, kết quả trùng | Map, record, custom exception | — |
| F02 | Tính bảng theo điểm, hiệu số, bàn thắng và đối đầu | Phải làm | Nhiều đội hòa; đối đầu vòng tròn trong nhóm hòa | Comparator.thenComparing, Streams | F01 |
| F03 | Tra cứu lịch sử đối đầu giữa hai đội | Phải làm | Chưa gặp, nhiều lần gặp | List, Streams | F01 |
| F04 | Lưu và nạp kết quả trận từ CSV | Phải làm | Tệp chưa tồn tại, dòng lỗi | try-with-resources, Files | F01 |
| F05 | Phục vụ lệnh qua TCP và xử lý nhiều khách | Phải làm | Ngắt kết nối, lệnh sai | ServerSocket, ExecutorService, try-with-resources | F01-F04 |
| F06 | Phát bảng xếp hạng mới đến mọi khách đang theo dõi | Phải làm | Khách rời giữa lúc phát, nhiều trọng tài đồng thời | CopyOnWriteArrayList, synchronized | F02, F05 |
| F07 | Xuất bảng xếp hạng và sinh lịch vòng tròn | Mở rộng | Số đội lẻ, ít hơn hai đội | Streams, thuật toán vòng tròn | F02 |

Quy tắc điểm: thắng 3, hòa 1, thua 0. Đối đầu là tổng điểm/hiệu số/bàn thắng
