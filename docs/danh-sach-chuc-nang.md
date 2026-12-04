# Danh sách chức năng: Đề 11, Bảng xếp hạng giải đấu

Nguồn: Đ11 trong `đề bài/de-tai-45.pdf`. Trạng thái: đã cài đặt và kiểm thử.

| Mã | Chức năng | Nguồn | Trường hợp biên | Kỹ thuật Java | Kiểm thử | Phụ thuộc |
|---|---|---|---|---|---|---|
| F01 | Đăng ký đội có mã và tên riêng | Phần lõi | Mã trùng không phân biệt hoa thường, mã/tên rỗng, tên có khoảng trắng | `record Doi`, `Map`, ngoại lệ tự định nghĩa | TestXepHang, TestTcpVaLuuTru | — |
| F02 | Nhập kết quả trận và kiểm tra dữ liệu | Phần lõi | Đội chưa đăng ký, tự đấu, tỷ số âm, kết quả trùng | `record Tran` với compact constructor, `synchronized` | TestXepHang, TestTcpVaLuuTru | F01 |
| F03 | Tính bảng theo điểm, hiệu số, bàn thắng và đối đầu | Phải làm | Nhiều đội đồng hạng; mini-table đối đầu vòng tròn | `Comparator.thenComparing`, Streams | TestXepHang | F02 |
| F04 | Tra cứu lịch sử đối đầu giữa hai đội | Phải làm | Chưa gặp, tra theo chiều ngược | List, Streams | TestXepHang, TestTcpVaLuuTru | F02 |
| F05 | Lưu và nạp đội, kết quả trận từ CSV | Phải làm | Tệp chưa tồn tại, dòng lỗi | try-with-resources, `Files` | TestXepHang, TestTcpVaLuuTru | F01, F02 |
| F06 | Phục vụ lệnh qua TCP và xử lý nhiều khách | Phải làm | Ngắt kết nối, lệnh sai, sai số tham số | `ServerSocket`, `ExecutorService`, try-with-resources | TestTcpVaLuuTru | F01–F05 |
| F07 | Phát bảng xếp hạng mới đến mọi khách đang theo dõi | Phải làm | Khách rời giữa lúc phát, nhiều trọng tài đồng thời | `CopyOnWriteArrayList`, `synchronized` | TestTcpVaLuuTru, TestDongThoi | F03, F06 |
| F08 | Xuất bảng xếp hạng ra CSV | Phải làm nhờ "xuất bảng" | Chưa có dữ liệu | Streams, `Files` | TestTcpVaLuuTru | F03 |
| F09 | Sinh lịch vòng tròn tự động | Mở rộng | Số đội lẻ, ít hơn hai đội, tên trùng | Thuật toán vòng tròn, `record CapDau` | TestXepHang | F01 |
| F10 | Bảy lệnh giao thức: `TEAM`, `WATCH`, `SUBMIT`, `STANDINGS`, `HISTORY`, `EXPORT`, `SCHEDULE`, `QUIT` | Phần lõi | Lệnh lạ, thiếu tham số | `enum Lenh`, switch biểu thức | TestTcpVaLuuTru | F01–F09 |

## Quy tắc nghiệp vụ

- Điểm: thắng 3, hòa 1, thua 0.
- Thứ tự: điểm, hiệu số, bàn thắng giảm dần, sau đó mini-table đối đầu của nhóm
  còn đồng hạng (điểm, hiệu số, bàn thắng trong các trận giữa chính nhóm đó),
  cuối cùng là mã đội.
- Mỗi cặp đội chỉ nhận một kết quả; kết quả trùng bị từ chối.
- Tên đội và mã đội không chứa khoảng trắng vì giao thức phân tách bằng khoảng
  trắng.

## Kỹ thuật bắt buộc của đề và vị trí

| Kỹ thuật | Vị trí |
|---|---|
| `Comparator.thenComparing` | `core/QuyTacXepHang.java` (`CO_BAN`, `theoDoiDau`) |
| `record` cho trận | `model/Tran.java` (cùng `Doi`, `DongXepHang`) |
| `Map` cho đội | `core/BangXepHang.java` (`TreeMap<String, Doi>`) |
| `CopyOnWriteArrayList` cho khách xem | `server/MayChuBXH.java` (`watchers`) |
| `synchronized` | `BangXepHang` toàn bộ thao tác, `broadcastLock` khi phát |
| TCP đa luồng | `MayChuBXH` (`ServerSocket` + `ExecutorService`), `PhienKhach` |
| Ngoại lệ tự định nghĩa | `exception/KetQuaKhongHopLeException` |
| `enum` | `model/Lenh.java` |
| try-with-resources | `LuuTruCsv`, `PhienKhach`, `MayChuBXH` |
| Lưu dữ liệu ra tệp | `luutru/LuuTruCsv.java` (`doi.csv`, `tran-dau.csv`) |
