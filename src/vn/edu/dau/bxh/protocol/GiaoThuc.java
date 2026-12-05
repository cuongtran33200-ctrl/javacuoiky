package vn.edu.dau.bxh.protocol; // package dinh nghia dinh dang tra loi cua giao thuc

import vn.edu.dau.bxh.core.BangXepHang; // nguon du lieu bang xep hang
import vn.edu.dau.bxh.core.SinhLichVongTron; // kieu cap dau de xuat lich
import vn.edu.dau.bxh.model.DongXepHang; // kieu mot dong bang xep hang
import vn.edu.dau.bxh.model.Tran; // kieu mot tran dau
import java.util.List; // giao dien danh sach
import java.util.stream.Collectors; // noi cac dong CSV

// Chuyen du lieu nghiep vu thanh cac khung van ban theo giao thuc
public final class GiaoThuc { // lop tien ich dinh dang phan hoi
    private GiaoThuc() {} // ham tao rieng tu de chan tao doi tuong

    public static List<String> bang(BangXepHang bxh) { // tao khung STANDINGS tu bang hien tai
        List<String> rows = bxh.tinhBang().stream().map(GiaoThuc::dong).toList(); // tinh bang va doi tung dong thanh chuoi
        return khung("STANDINGS", rows); // boc cac dong trong khung co header va dau cham
    } // ket thuc bang

    public static String dong(DongXepHang d) { // dinh dang mot dong bang xep hang
        return d.hang() + "\t" + d.maDoi() + "\t" + d.tenDoi() + "\t" + d.soTran() // cac cot cach nhau bang tab
                + "\t" + d.thang() + "\t" + d.hoa() + "\t" + d.thua() + "\t" // tiep tuc cac cot thang, hoa, thua
                + d.banThang() + "\t" + d.banThua() + "\t" + d.hieuSo() + "\t" + d.diem(); // cac cot ban thang, ban thua, hieu so, diem
    } // ket thuc dong

    public static List<String> khung(String header, List<String> rows) { // boc danh sach dong thanh mot khung giao thuc
        var result = new java.util.ArrayList<String>(); // danh sach ket qua
        result.add(header + " " + rows.size()); // dong dau gom ten khung va so dong
        result.addAll(rows); // them toan bo dong noi dung
        result.add("."); // dau cham ket thuc khung
        return result; // tra ve khung hoan chinh
    } // ket thuc khung

    public static List<String> lichSu(List<Tran> tran) { // tao khung HISTORY tu danh sach tran
        return khung("HISTORY", tran.stream().map(t -> t.doiNha() + " " + t.banNha() + "-" + t.banKhach() + " " + t.doiKhach()).toList()); // moi tran thanh "doiNha banNha-banKhach doiKhach"
    } // ket thuc lichSu

    public static List<String> lich(List<SinhLichVongTron.CapDau> lich) { // tao khung SCHEDULE tu lich
        return khung("SCHEDULE", lich.stream().map(t -> t.vong() + " " + t.doiNha() + " " + t.doiKhach()).toList()); // moi cap dau thanh "vong doiNha doiKhach"
    } // ket thuc lich

    public static String csvBang(BangXepHang bxh) { // xuat bang xep hang ra CSV
        return "hang,maDoi,tenDoi,soTran,thang,hoa,thua,banThang,banThua,hieuSo,diem\n" // dong tieu de CSV
                + bxh.tinhBang().stream().map(d -> String.join(",", String.valueOf(d.hang()), d.maDoi(), // noi cac cot cua tung dong bang dau phay
                quoted(d.tenDoi()), String.valueOf(d.soTran()), String.valueOf(d.thang()), String.valueOf(d.hoa()), // ten doi duoc boc ngoac kep
                String.valueOf(d.thua()), String.valueOf(d.banThang()), String.valueOf(d.banThua()), // cac cot con lai
                String.valueOf(d.hieuSo()), String.valueOf(d.diem()))).collect(Collectors.joining("\n")); // noi cac dong bang ky tu xuong dong
    } // ket thuc csvBang

    private static String quoted(String text) { return "\"" + text.replace("\"", "\"\"") + "\""; } // boc truong CSV trong ngoac kep va nhan doi dau ngoac ben trong
} // ket thuc GiaoThuc
