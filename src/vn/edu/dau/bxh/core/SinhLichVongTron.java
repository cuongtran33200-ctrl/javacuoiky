package vn.edu.dau.bxh.core;

import java.util.ArrayList;
import java.util.List;

public final class SinhLichVongTron {
    private SinhLichVongTron() {}

    public record CapDau(int vong, String doiNha, String doiKhach) {}

    public static List<CapDau> sinh(List<String> maDoi) {
        if (maDoi.size() < 2) throw new IllegalArgumentException("Cần ít nhất hai đội");
        List<String> vong = new ArrayList<>(maDoi);
        if (vong.size() % 2 != 0) vong.add(null);
        int n = vong.size();
        List<CapDau> lich = new ArrayList<>();
        for (int r = 1; r < n; r++) {
            for (int i = 0; i < n / 2; i++) {
                String a = vong.get(i), b = vong.get(n - 1 - i);
                if (a != null && b != null) lich.add(new CapDau(r, a, b));
            }
            vong.add(1, vong.remove(n - 1));
        }
        return List.copyOf(lich);
    }
}
