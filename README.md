# Đề 11: Bảng xếp hạng giải đấu

Ứng dụng Java TCP đa máy khách để trọng tài nhập kết quả giải vòng tròn và người
xem nhận bảng xếp hạng cập nhật. Dữ liệu trận được lưu tại `data/tran-dau.csv`.

## Yêu cầu

- JDK 17 trở lên, chỉ sử dụng thư viện Java chuẩn.
- Có thể biên dịch và chạy trên Windows PowerShell hoặc shell tương thích.

## Cấu trúc

```
src/vn/edu/dau/bxh/
  model/       Doi, Tran (record), DongXepHang (record), Lenh (enum)
  exception/   KetQuaKhongHopLeException
  core/        BangXepHang, QuyTacXepHang, SinhLichVongTron
  luutru/      LuuTruCsv
  protocol/    GiaoThuc
  server/      MayChuBXH, PhienKhach
  client/      TrongTai, KhachXem
test/          kiểm thử nghiệp vụ, đồng thời và TCP/lưu trữ
docs/          chức năng, kết quả kiểm thử, sơ đồ trong so-do.md
data/          dữ liệu CSV được tạo khi chạy
```

## Biên dịch và chạy

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java | ForEach-Object FullName)
java -cp out vn.edu.dau.bxh.server.MayChuBXH 5000
```

Trong terminal khác, mở người xem và trọng tài:

```powershell
java -cp out vn.edu.dau.bxh.client.KhachXem 127.0.0.1 5000
java -cp out vn.edu.dau.bxh.client.TrongTai 127.0.0.1 5000
```

Lệnh của trọng tài: `TEAM <mã> <tênKhôngKhoảngTrắng>`, `SUBMIT <mãNhà> <mãKhách> <bànNhà> <bànKhách>`,
`STANDINGS`, `HISTORY <mãA> <mãB>`, `SCHEDULE <mã1> <mã2> ...`, `EXPORT`, `QUIT`.
Khách xem dùng `WATCH` để nhận bản đầu và cập nhật tiếp theo. Tên đội không chứa
khoảng trắng; dùng dấu gạch dưới nếu cần. Kết quả mỗi cặp đội chỉ được nhập một lần.

## Đóng gói JAR

```powershell
jar --create --file bxh.jar --main-class vn.edu.dau.bxh.server.MayChuBXH -C out .
java -jar bxh.jar 5000
```

## Kiểm thử

Chạy toàn bộ test bằng một lệnh trên Windows:

```cmd
.\kiemthu.bat
```

Script biên dịch sạch, chạy kiểm thử chức năng và TCP/lưu trữ, rồi chạy kiểm thử
đồng thời năm lần. Kết quả được ghi ở `docs/ket-qua-kiem-thu.txt`. Lệnh tương
đương thủ công:

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src,test -Filter *.java | ForEach-Object FullName)
java -cp out vn.edu.dau.bxh.test.TestXepHang
java -cp out vn.edu.dau.bxh.test.TestDongThoi
java -cp out vn.edu.dau.bxh.test.TestTcpVaLuuTru
```

## Tiêu chí xếp hạng

Điểm (thắng 3, hòa 1), hiệu số, bàn thắng, sau đó mini-table đối đầu của nhóm
còn hòa; mã đội là tiêu chí cuối cùng. Mỗi cặp đội chỉ có một kết quả duy nhất.
