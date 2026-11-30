package vn.edu.dau.bxh.test;

import vn.edu.dau.bxh.core.BangXepHang;
import vn.edu.dau.bxh.core.SinhLichVongTron;
import vn.edu.dau.bxh.exception.KetQuaKhongHopLeException;
import vn.edu.dau.bxh.model.Tran;
import java.util.List;

public class TestXepHang {
    public static void main(String[] args) throws Exception {
        kiemThuBangVaDoiDau(); kiemThuLich(); kiemThuPhaDongDiem();
        System.out.println("TestXepHang: PASS");
    }

    private static void kiemThuBangVaDoiDau() throws Exception {
        BangXepHang b = new BangXepHang();
        for (String id : List.of("A", "B", "C", "D")) b.themDoi(id, id);
        b.themTran(new Tran("A", "B", 1, 0)); b.themTran(new Tran("B", "C", 2, 0));
        b.themTran(new Tran("C", "A", 1, 0)); b.themTran(new Tran("D", "A", 0, 1));
        var standings = b.tinhBang();
        if (!standings.get(0).maDoi().equals("A") || standings.get(0).diem() != 6) throw new AssertionError(standings);
        if (b.lichSu("A", "B").size() != 1 || !b.lichSu("B", "D").isEmpty()) throw new AssertionError("history");
        try { b.themTran(new Tran("B", "A", 1, 0)); throw new AssertionError("duplicate accepted"); }
        catch (KetQuaKhongHopLeException expected) { }
        try { b.themTran(new Tran("A", "missing", 0, 0)); throw new AssertionError("unknown team accepted"); }
        catch (KetQuaKhongHopLeException expected) { }
    }

    private static void kiemThuLich() {
        var schedule = SinhLichVongTron.sinh(List.of("A", "B", "C", "D", "E"));
        if (schedule.size() != 10 || schedule.stream().map(t -> t.doiNha() + t.doiKhach()).distinct().count() != 10)
            throw new AssertionError("round-robin schedule incorrect");
    }

    private static void kiemThuPhaDongDiem() throws Exception {
        BangXepHang b = new BangXepHang();
        for (String id : List.of("A", "B", "C")) b.themDoi(id, id);
        b.themTran(new Tran("A", "B", 1, 0));
        b.themTran(new Tran("A", "C", 0, 1));
        b.themTran(new Tran("B", "C", 1, 0));
        var rows = b.tinhBang();
        if (!rows.get(0).maDoi().equals("A") || !rows.get(1).maDoi().equals("B"))
            throw new AssertionError("head-to-head tie-break not applied: " + rows);
    }
}
