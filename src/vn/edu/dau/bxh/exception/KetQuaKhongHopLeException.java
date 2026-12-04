package vn.edu.dau.bxh.exception;

/**
 * Loi nghiep vu: du lieu tran dau vo ly (ti so am, hai doi trung nhau, ten rong).
 * Ke thua IllegalArgumentException de co the nem ngay trong ham tao compact cua
 * record Tran, dong thoi van la ngoai le tuy chinh cua ung dung.
 */
public class KetQuaKhongHopLeException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    public KetQuaKhongHopLeException(String thongDiep) {
        super(thongDiep);
    }

    public KetQuaKhongHopLeException(String thongDiep, Throwable nguyenNhan) {
        super(thongDiep, nguyenNhan);
    }
}
