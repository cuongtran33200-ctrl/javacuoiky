package vn.edu.dau.bxh.exception; // package chua cac ngoai le cua ung dung

/**
 * Loi nghiep vu: du lieu tran dau vo ly (ti so am, hai doi trung nhau, ten rong).
 * Ke thua IllegalArgumentException de co the nem ngay trong ham tao compact cua
 * record Tran, dong thoi van la ngoai le tuy chinh cua ung dung.
 */
public class KetQuaKhongHopLeException extends IllegalArgumentException { // ngoai le unchecked cua ung dung

    private static final long serialVersionUID = 1L; // ma phien ban de tranh canh bao tuan tu hoa

    public KetQuaKhongHopLeException(String thongDiep) { // ham tao chi co thong diep loi
        super(thongDiep); // chuyen thong diep len lop cha
    } // ket thuc ham tao mot tham so

    public KetQuaKhongHopLeException(String thongDiep, Throwable nguyenNhan) { // ham tao co them nguyen nhan
        super(thongDiep, nguyenNhan); // chuyen ca thong diep va nguyen nhan len lop cha
    } // ket thuc ham tao hai tham so
} // ket thuc lop ngoai le
