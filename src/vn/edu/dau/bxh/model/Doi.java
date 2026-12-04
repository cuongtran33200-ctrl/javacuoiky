package vn.edu.dau.bxh.model;

import vn.edu.dau.bxh.exception.KetQuaKhongHopLeException;

public record Doi(String ma, String ten) {

    public Doi {
        ma = kiemTra(ma, "ma doi");
        ten = kiemTra(ten, "ten doi");
        if (ma.chars().anyMatch(Character::isWhitespace)) {
            throw new KetQuaKhongHopLeException("Ma doi khong duoc chua khoang trang: " + ma);
        }
    }

    private static String kiemTra(String giaTri, String nhan) {
        String s = giaTri == null ? "" : giaTri.trim();
        if (s.isEmpty()) {
            throw new KetQuaKhongHopLeException("Thieu " + nhan);
        }
        return s;
    }
}
