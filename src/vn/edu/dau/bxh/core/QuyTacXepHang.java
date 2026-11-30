package vn.edu.dau.bxh.core;

import vn.edu.dau.bxh.model.DongXepHang;
import java.util.Comparator;

public final class QuyTacXepHang {
    private QuyTacXepHang() {}

    public static final Comparator<DongXepHang> CO_BAN =
            Comparator.comparingInt(DongXepHang::diem).reversed()
                    .thenComparing(Comparator.comparingInt(DongXepHang::hieuSo).reversed())
                    .thenComparing(Comparator.comparingInt(DongXepHang::banThang).reversed())
                    .thenComparing(DongXepHang::maDoi, String.CASE_INSENSITIVE_ORDER);
}
