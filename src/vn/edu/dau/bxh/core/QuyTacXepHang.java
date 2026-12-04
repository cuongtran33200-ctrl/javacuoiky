package vn.edu.dau.bxh.core;

import vn.edu.dau.bxh.model.DongXepHang;

import java.util.Comparator;
import java.util.Map;

/**
 * Quy tac xep hang:
 * 1) diem, hieu so, ban thang giam dan -- ghep bang thenComparing;
 * 2) con dong hang thi pha bang ket qua doi dau (mini-table).
 */
public final class QuyTacXepHang {

    private QuyTacXepHang() {}

    public static final Comparator<DongXepHang> CO_BAN =
            Comparator.comparingInt(DongXepHang::diem).reversed()
                    .thenComparing(Comparator.comparingInt(DongXepHang::hieuSo).reversed())
                    .thenComparing(Comparator.comparingInt(DongXepHang::banThang).reversed())
                    .thenComparing(DongXepHang::maDoi, String.CASE_INSENSITIVE_ORDER);

    /**
     * Bo sung tieu chi doi dau cho nhom dang dong hang. Mang int[3] theo thu tu
     * diem doi dau, hieu so doi dau, ban thang doi dau.
     */
    static Comparator<DongXepHang> theoDoiDau(Map<String, int[]> mini) {
        return Comparator.comparingInt((DongXepHang s) -> mini.get(s.maDoi())[0]).reversed()
                .thenComparing(Comparator.comparingInt((DongXepHang s) -> mini.get(s.maDoi())[1]).reversed())
                .thenComparing(Comparator.comparingInt((DongXepHang s) -> mini.get(s.maDoi())[2]).reversed())
                .thenComparing(DongXepHang::maDoi, String.CASE_INSENSITIVE_ORDER);
    }
}
