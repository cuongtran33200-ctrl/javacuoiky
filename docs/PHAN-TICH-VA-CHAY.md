# Phân tích mã nguồn và hướng dẫn chạy

Tài liệu này giải thích **hệ thống làm gì**, **mã chia tầng ra sao**, **luồng chạy
của một lệnh** và **cách chạy thử từng chức năng**. Đọc từ trên xuống là đủ để
demo trước lớp.

---

## 1. Bài toán trong một câu

Một **máy chủ TCP** giữ trạng thái giải đấu vòng tròn. Nhiều **trọng tài** gửi
kết quả trận cùng lúc. Mọi **khách xem** đang mở kết nối nhận được bảng xếp hạng
mới ngay sau mỗi trận, không cần hỏi lại.

---

## 2. Cấu trúc mã nguồn

```
src/vn/edu/dau/bxh/
  model/       Doi, Tran, DongXepHang, Lenh          <- dữ liệu bất biến
  exception/   KetQuaKhongHopLeException             <- lỗi nghiệp vụ
  core/        BangXepHang, QuyTacXepHang, SinhLichVongTron
  luutru/      LuuTruCsv                             <- đọc/ghi CSV
  protocol/    GiaoThuc                              <- định dạng dòng trả lời
  server/      MayChuBXH, PhienKhach                 <- TCP đa luồng
  client/      KhachXem, TrongTai                    <- 2 chương trình dòng lệnh
test/vn/edu/dau/bxh/test/
  TestXepHang      -> 32 phép kiểm tra nghiệp vụ
  TestDongThoi     -> 800 trận, 8 luồng
  TestTcpVaLuuTru  -> máy chủ thật + CSV + broadcast
```

Quy ước: **model không biết mạng**, **core không biết socket**, **server là nơi
duy nhất đụng vào cả hai**. Nhờ vậy toàn bộ quy tắc xếp hạng test được mà không
cần mở cổng nào.

---

## 3. Từng lớp làm gì

### 3.1 `model` — dữ liệu bất biến, tự kiểm tra

**`Tran`** là `record`, nên tạo ra là không sửa được. Hàm tạo compact kiểm tra
ngay lúc `new`:

```java
public record Tran(String doiNha, String doiKhach, int banNha, int banKhach) {
    public Tran {
        doiNha = chuanHoa(doiNha, "doi nha");       // rỗng -> lỗi
        doiKhach = chuanHoa(doiKhach, "doi khach"); // có khoảng trắng -> lỗi
        if (doiNha.equalsIgnoreCase(doiKhach))
            throw new KetQuaKhongHopLeException("Mot doi khong the dau voi chinh minh");
        if (banNha < 0 || banKhach < 0)
            throw new KetQuaKhongHopLeException("Ti so khong duoc am");
    }
}
```

Ý nghĩa thiết kế: **không thể tồn tại một `Tran` sai**. Mọi chỗ nhận `Tran` đều
không cần kiểm tra lại. Đây là lý do `KetQuaKhongHopLeException` phải kế thừa
`IllegalArgumentException` — Java chỉ cho phép ném unchecked exception trong
compact constructor.

| File | Vai trò |
|---|---|
| `Doi` | `record(mã, tên)`; mã không chứa khoảng trắng |
| `Tran` | `record` một trận; có `toCsv()`, `tuCsv()`, `coDoi()`, `hoa()` |
| `DongXepHang` | `record` một dòng bảng; `hieuSo()` = bàn thắng − bàn thua |
| `Lenh` | `enum` 8 lệnh giao thức; `tuChuoi()` ném lỗi nếu lệnh lạ |

### 3.2 `core` — toàn bộ nghiệp vụ

**`BangXepHang`** giữ hai cấu trúc:

```java
private final Map<String, Doi> doi = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
private final List<Tran> tran = new ArrayList<>();
```

`TreeMap` + `CASE_INSENSITIVE_ORDER` nghĩa là `"HaNoi"` và `"hanoi"` là **cùng một
đội** — chặn được lỗi gõ hoa thường khi nhập kết quả.

Mọi phương thức đều `synchronized`. Đây là điểm mấu chốt: hai trọng tài gửi hai
trận khác nhau cùng lúc thì một người phải chờ, nên không có chuyện cùng đọc
`tran` rồi cùng ghi đè.

**`themTran`** kiểm tra hai điều kiện trước khi thêm:

1. Hai đội đã đăng ký chưa.
2. Cặp đội này đã có kết quả chưa (so cả hai chiều sân nhà/khách).

**`tinhBang`** chạy ba bước:

```java
// Bước 1: cộng dồn điểm, hiệu số, bàn thắng cho từng đội
tran.forEach(t -> { ... thắng +3 / hòa +1 ... });

// Bước 2: sắp xếp toàn bảng bằng comparator chung
List<DongXepHang> rows = tk.values().stream()
        .map(ThongKe::dong)
        .sorted(QuyTacXepHang.CO_BAN)
        .toList();

// Bước 3: nhóm còn đồng hạng -> tính lại mini-table đối đầu -> sắp lại trong nhóm
```

**`QuyTacXepHang.CO_BAN`** là chỗ thể hiện kỹ thuật bắt buộc
`Comparator.thenComparing`:

```java
Comparator.comparingInt(DongXepHang::diem).reversed()
        .thenComparing(Comparator.comparingInt(DongXepHang::hieuSo).reversed())
        .thenComparing(Comparator.comparingInt(DongXepHang::banThang).reversed())
        .thenComparing(DongXepHang::maDoi, String.CASE_INSENSITIVE_ORDER);
```

Ba tiêu chí đầu theo đề. Tiêu chí thứ tư (mã đội) chỉ để thứ tự **ổn định** —
nếu hai đội giống nhau mọi chỉ số, bảng vẫn ra cùng một thứ tự mỗi lần tính.

`theoDoiDau(mini)` là comparator thứ hai, cùng cấu trúc `thenComparing`, nhưng
số liệu lấy từ **các trận giữa chính nhóm đồng hạng**. Ví dụ ba đội A, B, C đều
3 điểm, hiệu số 0, 1 bàn thắng; mini-table chỉ xét A–B, B–C, C–A nên phá được
vòng hòa.

**`SinhLichVongTron`** dùng *circle method*: cố định phần tử đầu, xoay phần còn
lại mỗi vòng, chèn `BYE` khi số đội lẻ. 5 đội → 10 trận, mỗi đội 4 trận.

### 3.3 `luutru` — CSV

`LuuTruCsv` đọc/ghi hai tệp trong thư mục dữ liệu:

| Tệp | Nội dung |
|---|---|
| `data/doi.csv` | `#maDoi,tenDoi` rồi từng đội |
| `data/tran-dau.csv` | `#doiNha,doiKhach,banNha,banKhach` rồi từng trận |
| `data/bang-xep-hang.csv` | chỉ tạo khi gọi `EXPORT` |

Mọi lần mở tệp đều dùng `try-with-resources`, nên tệp đóng kể cả khi ném ngoại
lệ. Khi máy chủ khởi động, `MayChuBXH` nạp lại đội rồi nạp lại trận — dữ liệu
không mất giữa các lần chạy.

### 3.4 `server` — TCP đa luồng và broadcast

`MayChuBXH` giữ:

```java
private final CopyOnWriteArrayList<PhienKhach> watchers = new CopyOnWriteArrayList<>();
private final CopyOnWriteArrayList<PhienKhach> clients  = new CopyOnWriteArrayList<>();
private final ExecutorService pool = Executors.newCachedThreadPool();
private final Object broadcastLock = new Object();
```

- `ServerSocket` nằm trong `try-with-resources` của `batDau()`.
- Mỗi kết nối được giao cho một `PhienKhach` chạy trên pool → nhiều trọng tài
  phục vụ song song.
- `CopyOnWriteArrayList` cho `watchers` vì **đọc nhiều hơn ghi**: mỗi trận phát
  một lần cho tất cả, còn thêm/xóa khách rất ít.
- `broadcastLock` bảo vệ riêng việc phát, để hai trận đến cùng lúc không làm
  hai khung `STANDINGS` xen dòng vào nhau.

`phatBang()`:

```java
public void phatBang() {
    synchronized (broadcastLock) {
        for (PhienKhach p : watchers) if (!p.guiBang()) watchers.remove(p);
    }
}
```

Khách chết (`checkError()`) bị loại khỏi danh sách ngay trong lần phát kế tiếp.

`PhienKhach` là nơi duy nhất nhận chuỗi từ mạng. Nó:

1. Tách dòng theo khoảng trắng.
2. Đổi token đầu thành `Lenh` qua `enum`.
3. `switch` trên enum để gọi đúng hàm nghiệp vụ.
4. Bắt `KetQuaKhongHopLeException` và trả `ERR <lý do>` thay vì làm sập server.

### 3.5 `protocol` — định dạng trả lời

Trả lời nhiều dòng luôn có khung:

```
STANDINGS 4          <- tiêu đề kèm số dòng
1  HaNoi  ...  6     <- mỗi dòng một đội, phân tách bằng TAB
...
.                    <- dấu kết thúc
```

Client đọc đến dòng `.` là biết khung đã hết. Nhờ vậy client không phải "đoán"
khi nào server nói xong.

---

## 4. Luồng chạy của một lệnh `SUBMIT`

```
TrongTai                    MayChuBXH / PhienKhach              BangXepHang
   |  SUBMIT A B 2 1  ------------->  |
   |                                  |-- themTran(new Tran(...)) -->|  synchronized
   |                                  |                             |  kiểm tra đội, trùng cặp
   |                                  |<-- OK hoặc ném lỗi ---------|
   |  <-- OK RESULT ------------------|
   |                                  |-- luu() (ghi CSV)
   |                                  |-- phatBang() --> mọi watcher nhận STANDINGS
```

Thứ tự cố ý: **kiểm tra → ghi nhớ → lưu tệp → xác nhận → phát**. Nếu phát trước
khi lưu, khách xem thấy bảng mới nhưng tệp chưa có, tắt máy là mất trận.

---

## 5. Chạy thử toàn bộ chức năng

### 5.1 Chuẩn bị

Cần JDK 17 trở lên. Kiểm tra:

```powershell
java -version
javac -version
```

### 5.2 Biên dịch

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java | ForEach-Object FullName)
```

### 5.3 Mở 3 cửa sổ terminal

**Terminal 1 — máy chủ:**

```powershell
java -cp out vn.edu.dau.bxh.server.MayChuBXH 5000
```

Thấy dòng `May chu BXH dang nghe cong 5000` là chạy.

**Terminal 2 — khách xem:**

```powershell
java -cp out vn.edu.dau.bxh.client.KhachXem 127.0.0.1 5000
```

**Terminal 3 — trọng tài:**

```powershell
java -cp out vn.edu.dau.bxh.client.TrongTai 127.0.0.1 5000
```

### 5.4 Gõ lệnh trong terminal trọng tài

```
TEAM HaNoi HaNoi
TEAM HaiPhong HaiPhong
TEAM DaNang DaNang
TEAM Hue Hue
SUBMIT HaNoi HaiPhong 2 1
SUBMIT DaNang Hue 0 0
SUBMIT HaNoi DaNang 3 1
SUBMIT Hue HaiPhong 1 1
STANDINGS
HISTORY HaNoi HaiPhong
SCHEDULE HaNoi HaiPhong DaNang Hue NgheAn
EXPORT
QUIT
```

---

## 6. Kết quả chạy thật (đã kiểm chứng)

### 6.1 `WATCH` nhận bảng rỗng

```
[viewer] >> WATCH
[viewer] << OK WATCH
[viewer] << STANDINGS 0
[viewer] << .
```

### 6.2 `TEAM` đăng ký đội có tên riêng

```
[referee] >> TEAM HaNoi HaNoi
[referee] << OK TEAM HaNoi
```

### 6.3 `SUBMIT` phát bảng mới ngay lập tức

```
[referee] >> SUBMIT HaNoi HaiPhong 2 1
[referee] << OK RESULT
[viewer]  << STANDINGS 4
[viewer]  << 1  HaNoi     HaNoi     1 1 0 0  2 1  1  3
[viewer]  << 2  DaNang    DaNang    0 0 0 0  0 0  0  0
[viewer]  << 3  Hue       Hue       0 0 0 0  0 0  0  0
[viewer]  << 4  HaiPhong  HaiPhong  1 0 0 1  1 2 -1  0
[viewer]  << .
```

### 6.4 `STANDINGS` sau 4 trận

```
1  HaNoi     2 trận  2 thắng 0 hòa 0 thua  5-2   +3  6 điểm
2  Hue       2 trận  0 thắng 2 hòa 0 thua  1-1    0  2 điểm
3  HaiPhong  2 trận  0 thắng 1 hòa 1 thua  2-3   -1  1 điểm
4  DaNang    2 trận  0 thắng 1 hòa 1 thua  1-3   -2  1 điểm
```

Hai đội cùng 1 điểm: HaiPhong hiệu số −1 đứng trên DaNang −2. Đúng quy tắc.

### 6.5 `HISTORY`

```
HISTORY HaNoi HaiPhong   ->  HISTORY 1   (đã gặp 1 trận)
HISTORY HaNoi Hue        ->  HISTORY 0   (chưa gặp)
```

### 6.6 `SCHEDULE` với 5 đội (số lẻ)

```
SCHEDULE HaNoi HaiPhong DaNang Hue NgheAn  ->  SCHEDULE 10
```

5 đội, vòng tròn một lượt: 5×4/2 = 10 trận. Đúng.

### 6.7 `EXPORT`

```
OK EXPORTED data\bang-xep-hang.csv
```

Nội dung tệp:

```csv
hang,maDoi,tenDoi,soTran,thang,hoa,thua,banThang,banThua,hieuSo,diem
1,HaNoi,"HaNoi",2,2,0,0,5,2,3,6
2,Hue,"Hue",2,0,2,0,1,1,0,2
3,HaiPhong,"HaiPhong",2,0,1,1,2,3,-1,1
4,DaNang,"DaNang",2,0,1,1,1,3,-2,1
```

### 6.8 Các lệnh sai đều bị chặn, server không sập

| Lệnh gửi | Trả về |
|---|---|
| `SUBMIT HaiPhong HaNoi 1 0` | `ERR Hai doi da co ket qua doi dau` |
| `SUBMIT HaNoi Hue -1 0` | `ERR Ti so khong duoc am: -1-0` |
| `SUBMIT HaNoi SaiGon 1 0` | `ERR Can dang ky hai doi truoc khi nhap ket qua` |
| `TEAM HaNoi HaNoi2` | `ERR Ma doi da ton tai: HaNoi` |
| `KHONGLENH` | `ERR Unknown command` |
| `SUBMIT HaNoi` | `ERR Wrong number of arguments` |
| `HISTORY HaNoi` | `ERR Wrong number of arguments` |
| `QUIT` | `BYE` |

### 6.9 Dữ liệu còn nguyên sau khi khởi động lại

Tắt máy chủ, chạy lại, mở `WATCH` ngay:

```
[viewer] << STANDINGS 4
[viewer] << 1  HaNoi  HaNoi  2 2 0 0  5 2  3  6
...
```

Đội và 4 trận được nạp lại từ `data/doi.csv` và `data/tran-dau.csv`. `TEAM` lại
cùng mã sẽ báo trùng — đúng, vì đội đã tồn tại.

---

## 7. Chạy kiểm thử tự động

```cmd
kiemthu.bat
```

Script xóa `out/`, biên dịch lại từ đầu, chạy 3 lớp test, lặp test đồng thời 5
lần, ghi kết quả vào `docs/ket-qua-kiem-thu.txt`.

Kết quả lần chạy thật:

```
TestXepHang: PASS (32 checks)
May chu BXH dang nghe cong 55652
TestTcpVaLuuTru: PASS
Concurrent run 1..5
TestDongThoi: PASS (800 matches, 600 wins, 200 draws, 1996 goals, 20-25 ms)
RESULT: PASS
```

`TestTcpVaLuuTru` dựng máy chủ thật trên **cổng ngẫu nhiên**, dùng thư mục dữ
liệu tạm, nên chạy được cả khi cổng 5000 đang bận và không làm bẩn `data/` thật.
Nhờ constructor `MayChuBXH(Path dataDir)` mà test cô lập được.

---

## 8. Bảng đối chiếu yêu cầu đề → mã nguồn

| Yêu cầu Đ11 | Nơi cài đặt |
|---|---|
| `Comparator.thenComparing` | `core/QuyTacXepHang.java:17-21`, `theoDoiDau()` |
| `record` cho trận | `model/Tran.java` |
| `Map` cho đội | `core/BangXepHang.java:23` |
| `CopyOnWriteArrayList` khách xem | `server/MayChuBXH.java:20` |
| `synchronized` | `BangXepHang` toàn bộ, `broadcastLock` |
| Socket đa luồng | `MayChuBXH.batDau()`, `PhienKhach.run()` |
| Nhập kết quả | lệnh `SUBMIT` |
| Xếp hạng điểm/hiệu số/bàn thắng/đối đầu | `BangXepHang.tinhBang()` |
| Lịch sử đối đầu | `BangXepHang.lichSu()` + lệnh `HISTORY` |
| Xuất bảng | lệnh `EXPORT` |
| Phát bảng cho khách xem | `WATCH` + `MayChuBXH.phatBang()` |
| Sinh lịch vòng tròn (mở rộng) | `SinhLichVongTron` + lệnh `SCHEDULE` |
| Ngoại lệ tự định nghĩa | `exception/KetQuaKhongHopLeException` |
| `try-with-resources` | `LuuTruCsv`, `PhienKhach`, `MayChuBXH.batDau()` |
| Lưu dữ liệu ra tệp | `LuuTruCsv` ghi `data/*.csv` |

---

## 9. Những điểm cần biết khi bảo vệ

**Vì sao `KetQuaKhongHopLeException` kế thừa `IllegalArgumentException`?**
Vì `record` chỉ cho ném unchecked exception trong compact constructor. Kế thừa
như vậy vẫn là ngoại lệ tự định nghĩa, vẫn bắt riêng được, mà dùng được ngay
trong `Tran`/`Doi`.

**Vì sao `synchronized` ở mức phương thức chứ không phải mức biến?**
Một trận cập nhật **hai** đội. Nếu khóa từng đội riêng, hai luồng có thể cùng
sửa hai đội của cùng một trận mà không thấy nhau, làm lệch bảng.

**Vì sao `CopyOnWriteArrayList` mà không `ArrayList`?**
Mỗi trận phát cho tất cả khách (đọc nhiều). Khách vào/ra rất ít (ghi ít). Đây
đúng là trường hợp `CopyOnWriteArrayList` có lợi: vòng lặp phát không cần khóa,
không bị `ConcurrentModificationException` khi có khách rời giữa lúc phát.

**Vì sao có `broadcastLock` riêng?**
`CopyOnWriteArrayList` chỉ an toàn cho **cấu trúc danh sách**, không đảm bảo
nhiều dòng của hai khung không xen nhau. Khóa riêng bảo vệ tính nguyên vẹn của
từng khung `STANDINGS ... .`.

**Giới hạn đã biết:**
- Mỗi cặp đội chỉ nhập một kết quả, không có lệnh sửa/xóa.
- Chỉ vòng tròn một lượt.
- Không phân quyền: mọi kết nối đều gửi được `TEAM`/`SUBMIT`.
- Tên đội không chứa khoảng trắng vì giao thức tách bằng khoảng trắng.
- Chỉ có client dòng lệnh, không có GUI.

---

## 10. Đóng gói JAR

```powershell
jar --create --file bxh.jar --main-class vn.edu.dau.bxh.server.MayChuBXH -C out .
java -jar bxh.jar 5000
```

Lưu ý: JAR chỉ chứa `out/`, nên phải biên dịch trước. Client vẫn chạy bằng
`-cp bxh.jar`.
