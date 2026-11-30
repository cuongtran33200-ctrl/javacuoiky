package vn.edu.dau.bxh.protocol;

import vn.edu.dau.bxh.core.BangXepHang;
import vn.edu.dau.bxh.core.SinhLichVongTron;
import vn.edu.dau.bxh.model.DongXepHang;
import vn.edu.dau.bxh.model.Tran;
import java.util.List;
import java.util.stream.Collectors;

public final class GiaoThuc {
    private GiaoThuc() {}

    public static List<String> bang(BangXepHang bxh) {
        List<String> rows = bxh.tinhBang().stream().map(GiaoThuc::dong).toList();
        return khung("STANDINGS", rows);
    }

    public static String dong(DongXepHang d) {
        return d.hang() + "\t" + d.maDoi() + "\t" + d.tenDoi() + "\t" + d.soTran()
                + "\t" + d.thang() + "\t" + d.hoa() + "\t" + d.thua() + "\t"
                + d.banThang() + "\t" + d.banThua() + "\t" + d.hieuSo() + "\t" + d.diem();
    }

    public static List<String> khung(String header, List<String> rows) {
        var result = new java.util.ArrayList<String>();
        result.add(header + " " + rows.size());
        result.addAll(rows);
        result.add(".");
        return result;
    }

    public static List<String> lichSu(List<Tran> tran) {
        return khung("HISTORY", tran.stream().map(t -> t.doiNha() + " " + t.banNha() + "-" + t.banKhach() + " " + t.doiKhach()).toList());
    }

    public static List<String> lich(List<SinhLichVongTron.CapDau> lich) {
        return khung("SCHEDULE", lich.stream().map(t -> t.vong() + " " + t.doiNha() + " " + t.doiKhach()).toList());
    }

    public static String csvBang(BangXepHang bxh) {
        return "hang,maDoi,tenDoi,soTran,thang,hoa,thua,banThang,banThua,hieuSo,diem\n"
                + bxh.tinhBang().stream().map(d -> String.join(",", String.valueOf(d.hang()), d.maDoi(),
                quoted(d.tenDoi()), String.valueOf(d.soTran()), String.valueOf(d.thang()), String.valueOf(d.hoa()),
                String.valueOf(d.thua()), String.valueOf(d.banThang()), String.valueOf(d.banThua()),
                String.valueOf(d.hieuSo()), String.valueOf(d.diem()))).collect(Collectors.joining("\n"));
    }

    private static String quoted(String text) { return "\"" + text.replace("\"", "\"\"") + "\""; }
}
