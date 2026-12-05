package vn.edu.dau.bxh.core; // package chua logic nghiep vu trung tam

import vn.edu.dau.bxh.model.DongXepHang; // kieu du lieu cua mot dong bang xep hang

import java.util.Comparator; // bo so sanh de sap xep dong
import java.util.Map; // anh xa ma doi -> mang chi so doi dau

/**
 * Quy tac xep hang:
 * 1) diem, hieu so, ban thang giam dan -- ghep bang thenComparing;
 * 2) con dong hang thi pha bang ket qua doi dau (mini-table).
 */
public final class QuyTacXepHang { // lop tien ich, khong the khoi tao

    private QuyTacXepHang() {} // ham tao rieng tu de chan tao doi tuong

    public static final Comparator<DongXepHang> CO_BAN = // bo so sanh co ban dung cho toan bang
            Comparator.comparingInt(DongXepHang::diem).reversed() // tieu chi 1: diem giam dan
                    .thenComparing(Comparator.comparingInt(DongXepHang::hieuSo).reversed()) // tieu chi 2: hieu so giam dan
                    .thenComparing(Comparator.comparingInt(DongXepHang::banThang).reversed()) // tieu chi 3: ban thang giam dan
                    .thenComparing(DongXepHang::maDoi, String.CASE_INSENSITIVE_ORDER); // tieu chi 4: ma doi tang dan, khong phan biet hoa thuong

    /**
     * Bo sung tieu chi doi dau cho nhom dang dong hang. Mang int[3] theo thu tu
     * diem doi dau, hieu so doi dau, ban thang doi dau.
     */
    static Comparator<DongXepHang> theoDoiDau(Map<String, int[]> mini) { // tao bo so sanh rieng cho mot nhom dong hang
        return Comparator.comparingInt((DongXepHang s) -> mini.get(s.maDoi())[0]).reversed() // tieu chi 1: diem doi dau giam dan
                .thenComparing(Comparator.comparingInt((DongXepHang s) -> mini.get(s.maDoi())[1]).reversed()) // tieu chi 2: hieu so doi dau giam dan
                .thenComparing(Comparator.comparingInt((DongXepHang s) -> mini.get(s.maDoi())[2]).reversed()) // tieu chi 3: ban thang doi dau giam dan
                .thenComparing(DongXepHang::maDoi, String.CASE_INSENSITIVE_ORDER); // tieu chi 4: ma doi tang dan de ket qua on dinh
    } // ket thuc theoDoiDau
} // ket thuc QuyTacXepHang
