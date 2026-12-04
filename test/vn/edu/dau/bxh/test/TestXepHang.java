package vn.edu.dau.bxh.test;

import vn.edu.dau.bxh.core.BangXepHang;
import vn.edu.dau.bxh.core.SinhLichVongTron;
import vn.edu.dau.bxh.exception.KetQuaKhongHopLeException;
import vn.edu.dau.bxh.luutru.LuuTruCsv;
import vn.edu.dau.bxh.model.Tran;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Kiem thu tang du lieu va quy tac xep hang, khong can mang.
 * Moi phep kiem tra duoc dem vao soDung de bao cao so ca chinh xac.
 */
public class TestXepHang {

    private static int soCa;

    public static void main(String[] args) throws Exception {
        kiemThuBangCoBan();
        kiemThuTieuChiPhu();
        kiemThuPhaDongHang();
        kiemThuLichSu();
        kiemThuChanDuLieuVoLy();
        kiemThuSinhLich();
        kiemThuLuuTruCsv();
        System.out.println("TestXepHang: PASS (" + soCa + " checks)");
    }

    private static void kiemThuBangCoBan() {
        BangXepHang b = bang("HaNoi", "HaiPhong", "DaNang", "Hue");
        b.themTran(new Tran("HaNoi", "HaiPhong", 2, 1));
        b.themTran(new Tran("DaNang", "Hue", 0, 0));
        b.themTran(new Tran("HaNoi", "DaNang", 3, 1));
        b.themTran(new Tran("Hue", "HaiPhong", 1, 1));
        var rows = b.tinhBang();
        dung(rows.size() == 4, "co du bon dong xep hang");
        dung(rows.get(0).maDoi().equals("HaNoi"), "HaNoi dan dau");
        dung(rows.get(0).diem() == 6, "HaNoi duoc 6 diem");
        dung(rows.get(0).soTran() == 2, "HaNoi da dau 2 tran");
        dung(rows.get(0).hieuSo() == 3, "HaNoi hieu so +3");
        dung(rows.get(1).maDoi().equals("Hue"), "Hue nhi voi 2 diem");
        dung(rows.get(2).maDoi().equals("HaiPhong"), "HaiPhong ba nho hieu so -1");
        dung(rows.get(3).maDoi().equals("DaNang"), "DaNang cuoi bang voi hieu so -2");
    }

    private static void kiemThuTieuChiPhu() {
        BangXepHang b = bang("A", "B", "C", "D");
        b.themTran(new Tran("A", "B", 1, 0));
        b.themTran(new Tran("C", "D", 3, 2));
        var rows = b.tinhBang();
        dung(rows.get(0).maDoi().equals("C"), "cung diem va hieu so thi ban thang quyet dinh");
        dung(rows.get(2).maDoi().equals("D") && rows.get(3).maDoi().equals("B"),
                "nhom duoi cung xep theo ban thang");

        BangXepHang hieuSo = bang("A", "B", "C", "D");
        hieuSo.themTran(new Tran("A", "B", 5, 0));
        hieuSo.themTran(new Tran("C", "D", 1, 0));
        var rows2 = hieuSo.tinhBang();
        dung(rows2.get(0).maDoi().equals("A"), "hieu so pha diem bang nhau");

        BangXepHang banThang = bang("A", "B", "C", "D");
        banThang.themTran(new Tran("A", "B", 3, 1));
        banThang.themTran(new Tran("C", "D", 2, 0));
        var rows3 = banThang.tinhBang();
        dung(rows3.get(0).maDoi().equals("A"), "ban thang pha hieu so bang nhau");
    }

    private static void kiemThuPhaDongHang() {
        BangXepHang b = bang("A", "B", "C");
        b.themTran(new Tran("A", "B", 1, 0));
        b.themTran(new Tran("A", "C", 0, 1));
        b.themTran(new Tran("B", "C", 1, 0));
        var rows = b.tinhBang();
        dung(rows.stream().map(r -> r.maDoi()).toList().equals(List.of("A", "B", "C")),
                "dong hang ba doi pha bang doi dau");
    }

    private static void kiemThuLichSu() {
        BangXepHang b = bang("A", "B", "C");
        b.themTran(new Tran("A", "B", 1, 0));
        dung(b.lichSu("A", "B").size() == 1, "lich su A-B co mot tran");
        dung(b.lichSu("B", "A").size() == 1, "lich su B-A van tim thay");
        dung(b.lichSu("B", "C").isEmpty(), "hai doi chua gap tra ve rong");
    }

    private static void kiemThuChanDuLieuVoLy() {
        BangXepHang b = bang("A", "B", "C");
        b.themTran(new Tran("A", "B", 1, 0));
        chan(() -> b.themTran(new Tran("B", "A", 1, 0)), "chan ket qua trung cap dao");
        chan(() -> b.themTran(new Tran("A", "missing", 0, 0)), "chan doi chua dang ky");
        chan(() -> new Tran("A", "B", -1, 2), "chan ti so am");
        chan(() -> new Tran("A", "A", 1, 0), "chan doi dau chinh minh");
        chan(() -> new Tran("", "B", 1, 0), "chan ten doi rong");
        chan(() -> new Tran("Doi A", "B", 1, 0), "chan ten doi co khoang trang");
        chan(() -> b.themDoi("a", "Trung"), "chan ma doi trung khong phan biet hoa thuong");
        dung(b.cacDoi().size() == 3, "so doi khong doi sau cac lenh loi");
    }

    private static void kiemThuSinhLich() {
        var bonDoi = SinhLichVongTron.sinh(List.of("A", "B", "C", "D"));
        dung(bonDoi.size() == 6, "bon doi sinh sau tran");
        dung(bonDoi.stream().map(c -> Set2.of(c.doiNha(), c.doiKhach())).distinct().count() == 6,
                "moi cap dau xuat hien dung mot lan");
        dung(bonDoi.stream().flatMap(c -> java.util.stream.Stream.of(c.doiNha(), c.doiKhach()))
                .collect(java.util.stream.Collectors.groupingBy(s -> s, java.util.stream.Collectors.counting()))
                .values().stream().allMatch(v -> v == 3), "moi doi da ba tran");

        var namDoi = SinhLichVongTron.sinh(List.of("A", "B", "C", "D", "E"));
        dung(namDoi.size() == 10, "nam doi sinh muoi tran");
        chan(() -> SinhLichVongTron.sinh(List.of("A")), "chan lich it hon hai doi");
        chan(() -> SinhLichVongTron.sinh(List.of("A", "a")), "chan lich trung ten doi");
    }

    private static void kiemThuLuuTruCsv() throws Exception {
        Path thuMuc = Files.createTempDirectory("bxh-csv-");
        try {
            Path tep = thuMuc.resolve("lich-su.csv");
            LuuTruCsv luuTru = new LuuTruCsv(tep);
            var goc = List.of(new Tran("A", "B", 2, 1), new Tran("C", "D", 0, 0));
            luuTru.ghi(goc);
            dung(luuTru.doc().equals(goc), "ghi va doc lai CSV khop du lieu");
            dung(Files.exists(tep), "tep CSV duoc tao");
        } finally {
            try (var paths = Files.walk(thuMuc)) {
                for (Path p : paths.sorted(java.util.Comparator.reverseOrder()).toList()) Files.deleteIfExists(p);
            }
        }
    }

    private static BangXepHang bang(String... ma) {
        BangXepHang b = new BangXepHang();
        for (String id : ma) b.themDoi(id, id);
        return b;
    }

    private static void dung(boolean dieuKien, String moTa) {
        soCa++;
        if (!dieuKien) throw new AssertionError("SAI: " + moTa);
    }

    private static void chan(Runnable hanhDong, String moTa) {
        soCa++;
        try {
            hanhDong.run();
        } catch (KetQuaKhongHopLeException expected) {
            return;
        }
        throw new AssertionError("SAI: " + moTa + " (khong nem ngoai le)");
    }

    private static final class Set2 {
        static List<String> of(String a, String b) {
            return a.compareToIgnoreCase(b) <= 0 ? List.of(a.toLowerCase(), b.toLowerCase())
                    : List.of(b.toLowerCase(), a.toLowerCase());
        }
    }
}
