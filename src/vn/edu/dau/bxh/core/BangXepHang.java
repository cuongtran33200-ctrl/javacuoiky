package vn.edu.dau.bxh.core;

import vn.edu.dau.bxh.exception.KetQuaKhongHopLeException;
import vn.edu.dau.bxh.model.Doi;
import vn.edu.dau.bxh.model.DongXepHang;
import vn.edu.dau.bxh.model.Tran;
import java.util.*;
import java.util.stream.Collectors;

public class BangXepHang {
    private final Map<String, Doi> doi = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    private final List<Tran> tran = new ArrayList<>();

    public synchronized void themDoi(String ma, String ten) throws KetQuaKhongHopLeException {
        Doi moi = new Doi(ma.trim(), ten.trim());
        if (doi.putIfAbsent(moi.ma(), moi) != null) throw new KetQuaKhongHopLeException("Mã đội đã tồn tại: " + ma);
    }

    public synchronized void napDoi(Doi d) throws KetQuaKhongHopLeException { themDoi(d.ma(), d.ten()); }

    public synchronized void themTran(Tran moi) throws KetQuaKhongHopLeException {
        if (!doi.containsKey(moi.doiNha()) || !doi.containsKey(moi.doiKhach())) {
            throw new KetQuaKhongHopLeException("Cần đăng ký hai đội trước khi nhập kết quả");
        }
        if (tran.stream().anyMatch(t -> cungCapDoi(t, moi))) {
            throw new KetQuaKhongHopLeException("Hai đội đã có kết quả đối đầu");
        }
        tran.add(moi);
    }

    private boolean cungCapDoi(Tran a, Tran b) {
        return (a.doiNha().equalsIgnoreCase(b.doiNha()) && a.doiKhach().equalsIgnoreCase(b.doiKhach()))
                || (a.doiNha().equalsIgnoreCase(b.doiKhach()) && a.doiKhach().equalsIgnoreCase(b.doiNha()));
    }

    public synchronized List<Tran> lichSu(String a, String b) {
        return tran.stream().filter(t -> cungCapDoi(t, new Tran(a, b, 0, 0))).toList();
    }

    public synchronized List<Tran> cacTran() { return List.copyOf(tran); }
    public synchronized List<Doi> cacDoi() { return List.copyOf(doi.values()); }

    public synchronized List<DongXepHang> tinhBang() {
        Map<String, ThongKe> tk = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        doi.values().forEach(d -> tk.put(d.ma(), new ThongKe(d)));
        tran.forEach(t -> {
            ThongKe n = tk.get(t.doiNha()), k = tk.get(t.doiKhach());
            n.ghi(t.banNha(), t.banKhach()); k.ghi(t.banKhach(), t.banNha());
            if (t.banNha() > t.banKhach()) { n.diem += 3; n.thang++; k.thua++; }
            else if (t.banNha() < t.banKhach()) { k.diem += 3; k.thang++; n.thua++; }
            else { n.diem++; k.diem++; n.hoa++; k.hoa++; }
        });
        List<DongXepHang> rows = tk.values().stream()
                .map(s -> new DongXepHang(0, s.doi.ma(), s.doi.ten(),
                        s.soTran, s.thang, s.hoa, s.thua, s.banThang, s.banThua, s.diem))
                .sorted(QuyTacXepHang.CO_BAN)
                .toList();
        int i = 0;
        List<DongXepHang> result = new ArrayList<>();
        while (i < rows.size()) {
            int j = i + 1;
            while (j < rows.size() && bangNgoai(rows.get(i), rows.get(j))) j++;
            List<DongXepHang> group = new ArrayList<>(rows.subList(i, j));
            Map<String, int[]> mini = tinhDoiDau(group.stream().map(DongXepHang::maDoi).toList());
            group.sort(Comparator.comparingInt((DongXepHang s) -> mini.get(s.maDoi())[0]).reversed()
                    .thenComparing(Comparator.comparingInt((DongXepHang s) -> mini.get(s.maDoi())[1]).reversed())
                    .thenComparing(Comparator.comparingInt((DongXepHang s) -> mini.get(s.maDoi())[2]).reversed())
                    .thenComparing(DongXepHang::maDoi, String.CASE_INSENSITIVE_ORDER));
            for (DongXepHang s : group) result.add(new DongXepHang(result.size() + 1, s.maDoi(), s.tenDoi(),
                    s.soTran(), s.thang(), s.hoa(), s.thua(), s.banThang(), s.banThua(), s.diem()));
            i = j;
        }
        return List.copyOf(result);
    }

    private boolean bangNgoai(DongXepHang a, DongXepHang b) {
        return a.diem() == b.diem() && a.hieuSo() == b.hieuSo() && a.banThang() == b.banThang();
    }

    private Map<String, int[]> tinhDoiDau(List<String> group) {
        Set<String> ids = group.stream().map(s -> s.toLowerCase(Locale.ROOT)).collect(Collectors.toSet());
        Map<String, int[]> totals = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        group.forEach(ma -> totals.put(ma, new int[3]));
        tran.stream().filter(t -> ids.contains(t.doiNha().toLowerCase(Locale.ROOT))
                && ids.contains(t.doiKhach().toLowerCase(Locale.ROOT))).forEach(t -> {
            int[] n = totals.get(t.doiNha()), k = totals.get(t.doiKhach());
            n[1] += t.banNha() - t.banKhach(); k[1] += t.banKhach() - t.banNha();
            n[2] += t.banNha(); k[2] += t.banKhach();
            if (t.banNha() > t.banKhach()) n[0] += 3;
            else if (t.banNha() < t.banKhach()) k[0] += 3;
            else { n[0]++; k[0]++; }
        });
        return totals;
    }

    private static final class ThongKe {
        final Doi doi; int soTran, thang, hoa, thua, banThang, banThua, diem;
        ThongKe(Doi doi) { this.doi = doi; }
        void ghi(int f, int a) { soTran++; banThang += f; banThua += a; }
    }
}
