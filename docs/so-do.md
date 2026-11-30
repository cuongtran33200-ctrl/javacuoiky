# Sơ đồ thiết kế Đ11

Các sơ đồ Mermaid dưới đây là nguồn văn bản để nhóm thống nhất và chuyển sang
draw.io PNG trước khi chèn vào báo cáo.

## Phân rã chức năng

```mermaid
mindmap
  root((Bảng xếp hạng giải đấu))
    Quản lý đội
      Đăng ký đội
      Lưu đội
    Quản lý kết quả
      Kiểm tra kết quả
      Ghi kết quả một lần
      Lưu trận
    Bảng xếp hạng
      Tính điểm và hiệu số
      Phá hòa đối đầu
      Phát cập nhật
    Tra cứu và xuất
      Lịch sử đối đầu
      Xuất CSV
      Sinh lịch vòng tròn
    Giao tiếp TCP
      Trọng tài
      Khách xem
```

## Kiến trúc tầng

```mermaid
flowchart TB
  subgraph Clients[Máy khách]
    Ref[TrongTai]
    View[KhachXem]
  end
  subgraph Network[Tầng mạng / giao diện]
    Server[MayChuBXH]
    Session[PhienKhach]
    Protocol[GiaoThuc]
  end
  subgraph Domain[Tầng nghiệp vụ]
    Standings[BangXepHang]
    Ranking[QuyTacXepHang]
    Schedule[SinhLichVongTron]
    Model[Doi / Tran / DongXepHang]
  end
  subgraph Storage[Tầng lưu trữ]
    Csv[LuuTruCsv]
    Files[(CSV)]
  end
  Ref <-->|TCP| Session
  View <-->|TCP / WATCH| Session
  Session --> Protocol
  Protocol --> Standings
  Standings --> Ranking
  Standings --> Model
  Session --> Schedule
  Server --> Csv
  Csv --> Files
```

## Sơ đồ lớp

```mermaid
classDiagram
  class MayChuBXH {
    -BangXepHang bxh
    -CopyOnWriteArrayList clients
    +batDau(port)
    +phatBang()
    +close()
  }
  class PhienKhach {
    -Socket socket
    +run()
    +guiBang()
  }
  class BangXepHang {
    -Map doi
    -List tran
    +themDoi(ma, ten)
    +themTran(tran)
    +tinhBang() List
    +lichSu(a, b) List
  }
  class Doi {
    <<record>>
    +String ma
    +String ten
  }
  class Tran {
    <<record>>
    +String doiNha
    +String doiKhach
    +int banNha
    +int banKhach
  }
  class DongXepHang {
    <<record>>
    +int hang
    +int diem
    +int hieuSo
  }
  class LuuTruCsv {
    +doc() List
    +ghi(tran)
    +docDoi(file) List
    +ghiDoi(file, doi)
  }
  MayChuBXH --> BangXepHang
  MayChuBXH --> LuuTruCsv
  MayChuBXH o--> PhienKhach
  BangXepHang o--> Doi
  BangXepHang o--> Tran
  BangXepHang ..> DongXepHang : tính
```

## Tuần tự: nhập kết quả và phát bảng

```mermaid
sequenceDiagram
  participant R as TrongTai
  participant S as MayChuBXH
  participant P as PhienKhach
  participant B as BangXepHang
  participant C as LuuTruCsv
  participant W as KhachXem WATCH
  R->>S: TCP SUBMIT home away goalsHome goalsAway
  S->>P: tạo phiên xử lý
  P->>B: themTran(Tran)
  B-->>P: chấp nhận hoặc ngoại lệ
  P->>S: lưu kết quả
  S->>C: ghi(cacTran)
  P-->>R: OK RESULT
  S->>W: phát STANDINGS và các dòng
  W-->>W: cập nhật bảng đang xem
```

## Lưu đồ ghi kết quả

```mermaid
flowchart TD
  Start([Nhận lệnh SUBMIT]) --> Parse{Đủ 4 tham số?}
  Parse -- Không --> Bad[Trả ERR]
  Parse -- Có --> Validate{Mã đội hợp lệ và tỷ số không âm?}
  Validate -- Không --> Bad
  Validate -- Có --> Registered{Hai đội đã đăng ký?}
  Registered -- Không --> Bad
  Registered -- Có --> Exists{Cặp đội đã có kết quả?}
  Exists -- Có --> Bad
  Exists -- Không --> Add[Thêm trận đồng bộ]
  Add --> Save[Lưu CSV]
  Save --> Ack[Trả OK RESULT]
  Ack --> Broadcast[Phát bảng mới cho WATCH]
  Broadcast --> End([Hoàn tất])
```
