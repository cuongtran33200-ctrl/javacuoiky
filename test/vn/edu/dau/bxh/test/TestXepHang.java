package vn.edu.dau.bxh.test; // package chua cac chuong trinh kiem thu

import vn.edu.dau.bxh.core.BangXepHang; // lop can kiem thu
import vn.edu.dau.bxh.core.SinhLichVongTron; // lop sinh lich can kiem thu
import vn.edu.dau.bxh.exception.KetQuaKhongHopLeException; // ngoai le mong doi khi du lieu sai
import vn.edu.dau.bxh.luutru.LuuTruCsv; // lop luu tru can kiem thu
import vn.edu.dau.bxh.model.Tran; // kieu tran dau

import java.nio.file.Files; // tao thu muc tam
import java.nio.file.Path; // duong dan tep tam
import java.util.List; // danh sach

/**
 * Kiem thu tang du lieu va quy tac xep hang, khong can mang.
 * Moi phep kiem tra duoc dem vao soDung de bao cao so ca chinh xac.
 */
public class TestXepHang { // bo kiem thu khong phu thuoc mang

    private static int soCa; // dem so phep kiem tra da chay

    public static void main(String[] args) throws Exception { // chay tat ca nhom kiem thu
        kiemThuBangCoBan(); // kiem tra tinh bang co ban
        kiemThuTieuChiPhu(); // kiem tra hieu so va ban thang
        kiemThuPhaDongHang(); // kiem tra pha dong hang bang doi dau
        kiemThuLichSu(); // kiem tra tra cuu lich su
        kiemThuChanDuLieuVoLy(); // kiem tra chan du lieu sai
        kiemThuSinhLich(); // kiem tra sinh lich vong tron
        kiemThuLuuTruCsv(); // kiem tra doc/ghi CSV
        System.out.println("TestXepHang: PASS (" + soCa + " checks)"); // bao ket qua va so ca
    } // ket thuc main

    private static void kiemThuBangCoBan() { // kiem tra tinh bang voi bon doi
        BangXepHang b = bang("HaNoi", "HaiPhong", "DaNang", "Hue"); // tao bang voi bon doi
        b.themTran(new Tran("HaNoi", "HaiPhong", 2, 1)); // HaNoi thang 2-1
        b.themTran(new Tran("DaNang", "Hue", 0, 0)); // DaNang hoa Hue 0-0
        b.themTran(new Tran("HaNoi", "DaNang", 3, 1)); // HaNoi thang DaNang 3-1
        b.themTran(new Tran("Hue", "HaiPhong", 1, 1)); // Hue hoa HaiPhong 1-1
        var rows = b.tinhBang(); // tinh bang xep hang
        dung(rows.size() == 4, "co du bon dong xep hang"); // phai co dung bon dong
        dung(rows.get(0).maDoi().equals("HaNoi"), "HaNoi dan dau"); // HaNoi dung dau
        dung(rows.get(0).diem() == 6, "HaNoi duoc 6 diem"); // HaNoi co 6 diem
        dung(rows.get(0).soTran() == 2, "HaNoi da dau 2 tran"); // HaNoi da dau hai tran
        dung(rows.get(0).hieuSo() == 3, "HaNoi hieu so +3"); // HaNoi hieu so +3
        dung(rows.get(1).maDoi().equals("Hue"), "Hue nhi voi 2 diem"); // Hue dung nhi
        dung(rows.get(2).maDoi().equals("HaiPhong"), "HaiPhong ba nho hieu so -1"); // HaiPhong dung ba
        dung(rows.get(3).maDoi().equals("DaNang"), "DaNang cuoi bang voi hieu so -2"); // DaNang cuoi bang
    } // ket thuc kiemThuBangCoBan

    private static void kiemThuTieuChiPhu() { // kiem tra cac tieu chi phu khi diem bang nhau
        BangXepHang b = bang("A", "B", "C", "D"); // tao bon doi
        b.themTran(new Tran("A", "B", 1, 0)); // A thang 1-0
        b.themTran(new Tran("C", "D", 3, 2)); // C thang 3-2
        var rows = b.tinhBang(); // tinh bang
        dung(rows.get(0).maDoi().equals("C"), "cung diem va hieu so thi ban thang quyet dinh"); // C hon ban thang
        dung(rows.get(2).maDoi().equals("D") && rows.get(3).maDoi().equals("B"), // kiem tra thu tu nua duoi
                "nhom duoi cung xep theo ban thang"); // D tren B nho hon ban thang

        BangXepHang hieuSo = bang("A", "B", "C", "D"); // tao bang thu hai
        hieuSo.themTran(new Tran("A", "B", 5, 0)); // A thang dam 5-0
        hieuSo.themTran(new Tran("C", "D", 1, 0)); // C thang 1-0
        var rows2 = hieuSo.tinhBang(); // tinh bang
        dung(rows2.get(0).maDoi().equals("A"), "hieu so pha diem bang nhau"); // A hon hieu so

        BangXepHang banThang = bang("A", "B", "C", "D"); // tao bang thu ba
        banThang.themTran(new Tran("A", "B", 3, 1)); // A thang 3-1, hieu so +2
        banThang.themTran(new Tran("C", "D", 2, 0)); // C thang 2-0, hieu so +2
        var rows3 = banThang.tinhBang(); // tinh bang
        dung(rows3.get(0).maDoi().equals("A"), "ban thang pha hieu so bang nhau"); // A hon ban thang
    } // ket thuc kiemThuTieuChiPhu

    private static void kiemThuPhaDongHang() { // kiem tra vong tron ba doi dong hang
        BangXepHang b = bang("A", "B", "C"); // tao ba doi
        b.themTran(new Tran("A", "B", 1, 0)); // A thang B
        b.themTran(new Tran("A", "C", 0, 1)); // C thang A
        b.themTran(new Tran("B", "C", 1, 0)); // B thang C
        var rows = b.tinhBang(); // tinh bang
        dung(rows.stream().map(r -> r.maDoi()).toList().equals(List.of("A", "B", "C")), // kiem tra thu tu sau pha dong hang
                "dong hang ba doi pha bang doi dau"); // A, B, C cung diem va cung chi so doi dau
    } // ket thuc kiemThuPhaDongHang

    private static void kiemThuLichSu() { // kiem tra tra cuu lich su doi dau
        BangXepHang b = bang("A", "B", "C"); // tao ba doi
        b.themTran(new Tran("A", "B", 1, 0)); // A thang B
        dung(b.lichSu("A", "B").size() == 1, "lich su A-B co mot tran"); // tim theo dung thu tu
        dung(b.lichSu("B", "A").size() == 1, "lich su B-A van tim thay"); // tim theo thu tu dao
        dung(b.lichSu("B", "C").isEmpty(), "hai doi chua gap tra ve rong"); // hai doi chua dau tra rong
    } // ket thuc kiemThuLichSu

    private static void kiemThuChanDuLieuVoLy() { // kiem tra cac truong hop du lieu sai
        BangXepHang b = bang("A", "B", "C"); // tao ba doi
        b.themTran(new Tran("A", "B", 1, 0)); // nhap mot tran hop le
        chan(() -> b.themTran(new Tran("B", "A", 1, 0)), "chan ket qua trung cap dao"); // chan nhap lai cap dao
        chan(() -> b.themTran(new Tran("A", "missing", 0, 0)), "chan doi chua dang ky"); // chan doi chua dang ky
        chan(() -> new Tran("A", "B", -1, 2), "chan ti so am"); // chan ti so am
        chan(() -> new Tran("A", "A", 1, 0), "chan doi dau chinh minh"); // chan doi dau voi chinh minh
        chan(() -> new Tran("", "B", 1, 0), "chan ten doi rong"); // chan ten rong
        chan(() -> new Tran("Doi A", "B", 1, 0), "chan ten doi co khoang trang"); // chan ten co khoang trang
        chan(() -> b.themDoi("a", "Trung"), "chan ma doi trung khong phan biet hoa thuong"); // chan ma trung
        dung(b.cacDoi().size() == 3, "so doi khong doi sau cac lenh loi"); // cac lenh loi khong lam thay doi du lieu
    } // ket thuc kiemThuChanDuLieuVoLy

    private static void kiemThuSinhLich() { // kiem tra thuat toan sinh lich vong tron
        var bonDoi = SinhLichVongTron.sinh(List.of("A", "B", "C", "D")); // sinh lich cho bon doi
        dung(bonDoi.size() == 6, "bon doi sinh sau tran"); // bon doi co sau tran
        dung(bonDoi.stream().map(c -> Set2.of(c.doiNha(), c.doiKhach())).distinct().count() == 6, // kiem tra khong lap cap
                "moi cap dau xuat hien dung mot lan"); // moi cap chi xuat hien mot lan
        dung(bonDoi.stream().flatMap(c -> java.util.stream.Stream.of(c.doiNha(), c.doiKhach())) // dua tat ca doi ra mot luong
                .collect(java.util.stream.Collectors.groupingBy(s -> s, java.util.stream.Collectors.counting())) // dem so tran cua tung doi
                .values().stream().allMatch(v -> v == 3), "moi doi da ba tran"); // moi doi dau dung ba tran

        var namDoi = SinhLichVongTron.sinh(List.of("A", "B", "C", "D", "E")); // sinh lich cho nam doi
        dung(namDoi.size() == 10, "nam doi sinh muoi tran"); // nam doi co muoi tran
        chan(() -> SinhLichVongTron.sinh(List.of("A")), "chan lich it hon hai doi"); // chan danh sach qua ngan
        chan(() -> SinhLichVongTron.sinh(List.of("A", "a")), "chan lich trung ten doi"); // chan danh sach trung ten
    } // ket thuc kiemThuSinhLich

    private static void kiemThuLuuTruCsv() throws Exception { // kiem tra ghi va doc lai CSV
        Path thuMuc = Files.createTempDirectory("bxh-csv-"); // tao thu muc tam rieng
        try {
            Path tep = thuMuc.resolve("lich-su.csv"); // duong dan tep CSV tam
            LuuTruCsv luuTru = new LuuTruCsv(tep); // tao bo luu tru
            var goc = List.of(new Tran("A", "B", 2, 1), new Tran("C", "D", 0, 0)); // du lieu goc
            luuTru.ghi(goc); // ghi ra tep
            dung(luuTru.doc().equals(goc), "ghi va doc lai CSV khop du lieu"); // doc lai phai khop
            dung(Files.exists(tep), "tep CSV duoc tao"); // tep phai ton tai
        } finally { // luon don dep thu muc tam
            try (var paths = Files.walk(thuMuc)) { // duyet toan bo cay thu muc
                for (Path p : paths.sorted(java.util.Comparator.reverseOrder()).toList()) Files.deleteIfExists(p); // xoa con truoc cha
            } // ket thuc try-with-resources
        } // ket thuc finally
    } // ket thuc kiemThuLuuTruCsv

    private static BangXepHang bang(String... ma) { // tao bang va dang ky cac doi theo ma
        BangXepHang b = new BangXepHang(); // bang rong
        for (String id : ma) b.themDoi(id, id); // ten doi tam bang ma doi
        return b; // tra ve bang da nap
    } // ket thuc bang

    private static void dung(boolean dieuKien, String moTa) { // kiem tra dieu kien dung
        soCa++; // tang so ca
        if (!dieuKien) throw new AssertionError("SAI: " + moTa); // nem loi kem mo ta neu sai
    } // ket thuc dung

    private static void chan(Runnable hanhDong, String moTa) { // kiem tra hanh dong phai nem ngoai le
        soCa++; // tang so ca
        try {
            hanhDong.run(); // chay hanh dong dang le phai loi
        } catch (KetQuaKhongHopLeException expected) { // bat dung ngoai le nghiep vu
            return; // dat yeu cau
        } // ket thuc bat ngoai le
        throw new AssertionError("SAI: " + moTa + " (khong nem ngoai le)"); // khong nem loi thi bao sai
    } // ket thuc chan

    private static final class Set2 { // tien ich tao cap khong phan biet thu tu
        static List<String> of(String a, String b) { // tra ve cap da sap xep
            return a.compareToIgnoreCase(b) <= 0 ? List.of(a.toLowerCase(), b.toLowerCase()) // a dung truoc
                    : List.of(b.toLowerCase(), a.toLowerCase()); // b dung truoc
        } // ket thuc of
    } // ket thuc Set2
} // ket thuc TestXepHang
