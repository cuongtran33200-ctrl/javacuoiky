package vn.edu.dau.bxh.model;

public record DongXepHang(int hang, String maDoi, String tenDoi, int soTran,
                          int thang, int hoa, int thua, int banThang,
                          int banThua, int diem) {
    public int hieuSo() {
        return banThang - banThua;
    }
}
