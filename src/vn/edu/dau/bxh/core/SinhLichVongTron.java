package vn.edu.dau.bxh.core;

import vn.edu.dau.bxh.exception.KetQuaKhongHopLeException;

import java.util.ArrayList;
import java.util.List;

/**
 * Sinh lich vong tron mot luot bang phuong phap vong tron (circle method):
 * co dinh doi dau, xoay cac doi con lai moi vong. So doi le thi them mot
 * doi nghi (BYE) de moi vong co du cap.
 */
public final class SinhLichVongTron {

    private static final String BYE = "BYE";

    private SinhLichVongTron() {}

    public record CapDau(int vong, String doiNha, String doiKhach) {
        public String toDong() {
            return vong + " " + doiNha + " " + doiKhach;
        }
    }

    public static List<CapDau> sinh(List<String> maDoi) {
        List<String> vong = chuanHoa(maDoi);
        if (vong.size() % 2 != 0) vong.add(BYE);
        int n = vong.size();
        List<CapDau> lich = new ArrayList<>();
        for (int r = 1; r < n; r++) {
            for (int i = 0; i < n / 2; i++) {
                String a = vong.get(i), b = vong.get(n - 1 - i);
                if (!BYE.equals(a) && !BYE.equals(b)) lich.add(new CapDau(r, a, b));
            }
            vong.add(1, vong.remove(n - 1));
        }
        return List.copyOf(lich);
    }

    private static List<String> chuanHoa(List<String> dauVao) {
        if (dauVao == null || dauVao.size() < 2) {
            throw new KetQuaKhongHopLeException("Can it nhat hai doi de sinh lich");
        }
        List<String> ketQua = new ArrayList<>();
        for (String ma : dauVao) {
            String s = ma == null ? "" : ma.trim();
            if (s.isEmpty()) throw new KetQuaKhongHopLeException("Ten doi rong");
            if (s.chars().anyMatch(Character::isWhitespace)) {
                throw new KetQuaKhongHopLeException("Ten doi khong duoc chua khoang trang: " + s);
            }
            if (ketQua.stream().anyMatch(d -> d.equalsIgnoreCase(s))) {
                throw new KetQuaKhongHopLeException("Ten doi bi trung: " + s);
            }
            ketQua.add(s);
        }
        return ketQua;
    }
}
