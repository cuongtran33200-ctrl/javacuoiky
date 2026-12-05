package vn.edu.dau.bxh.core; // package chua logic nghiep vu trung tam

import vn.edu.dau.bxh.exception.KetQuaKhongHopLeException; // ngoai le khi du lieu tran/doi khong hop le
import vn.edu.dau.bxh.model.Doi; // kieu doi bong
import vn.edu.dau.bxh.model.DongXepHang; // kieu mot dong bang xep hang
import vn.edu.dau.bxh.model.Tran; // kieu mot tran dau

import java.util.ArrayList; // danh sach dong ket qua
import java.util.List; // giao dien danh sach
import java.util.Locale; // chuan hoa chu thuong theo ngon ngu
import java.util.Map; // anh xa ma doi -> thong ke
import java.util.Set; // tap ma doi trong mot nhom dong hang
import java.util.TreeMap; // map sap xep theo ma doi, khong phan biet hoa thuong
import java.util.stream.Collectors; // gom ma doi thanh tap hop

/**
 * Trang thai dung chung cua giai: danh sach doi va lich su tran.
 * Moi thao tac doc/ghi deu synchronized de nhieu trong tai co the gui ket qua
 * cung luc ma bang xep hang van dung va khong trung lap.
 */
public class BangXepHang { // trang thai trung tam cua giai dau

    private final Map<String, Doi> doi = new TreeMap<>(String.CASE_INSENSITIVE_ORDER); // danh sach doi, sap xep va so sanh khong phan biet hoa thuong
    private final List<Tran> tran = new ArrayList<>(); // lich su tat ca tran da nhap

    public synchronized void themDoi(String ma, String ten) { // dang ky mot doi moi
        Doi moi = new Doi(ma, ten); // tao doi de kiem tra du lieu ngay
        if (doi.putIfAbsent(moi.ma(), moi) != null) { // chen neu chua co, tra ve doi cu neu trung ma
            throw new KetQuaKhongHopLeException("Ma doi da ton tai: " + moi.ma()); // bao loi ma doi trung
        } // ket thuc kiem tra trung
    } // ket thuc themDoi

    public synchronized void napDoi(Doi d) { // nap lai doi tu tep khi khoi dong
        themDoi(d.ma(), d.ten()); // tai su dung kiem tra va logic them doi
    } // ket thuc napDoi

    public synchronized void themTran(Tran moi) { // nhap mot tran moi
        if (!doi.containsKey(moi.doiNha()) || !doi.containsKey(moi.doiKhach())) { // ca hai doi phai da dang ky
            throw new KetQuaKhongHopLeException("Can dang ky hai doi truoc khi nhap ket qua"); // bao loi thieu doi
        } // ket thuc kiem tra ton tai doi
        if (tran.stream().anyMatch(t -> cungCapDoi(t, moi))) { // chan nhap lai cung cap dau
            throw new KetQuaKhongHopLeException("Hai doi da co ket qua doi dau"); // bao loi trung cap
        } // ket thuc kiem tra trung cap
        tran.add(moi); // ghi nhan tran hop le
    } // ket thuc themTran

    private boolean cungCapDoi(Tran a, Tran b) { // kiem tra hai tran co cung cap dau khong, ke ca dao doi
        return (a.doiNha().equalsIgnoreCase(b.doiNha()) && a.doiKhach().equalsIgnoreCase(b.doiKhach())) // truong hop cung thu tu doi nha - doi khach
                || (a.doiNha().equalsIgnoreCase(b.doiKhach()) && a.doiKhach().equalsIgnoreCase(b.doiNha())); // truong hop dao vi tri hai doi
    } // ket thuc cungCapDoi

    public synchronized List<Tran> lichSu(String a, String b) { // tim cac tran giua hai doi
        return tran.stream() // duyet lich su tran
                .filter(t -> t.coDoi(a) && t.coDoi(b)) // giu tran co ca hai doi
                .toList(); // tra ve danh sach bat bien
    } // ket thuc lichSu

    public synchronized List<Tran> cacTran() { return List.copyOf(tran); } // tra ve ban sao bat bien cua lich su tran

    public synchronized List<Doi> cacDoi() { return List.copyOf(doi.values()); } // tra ve ban sao bat bien cua danh sach doi

    public synchronized List<DongXepHang> tinhBang() { // tinh bang xep hang tu du lieu hien co
        Map<String, ThongKe> tk = new TreeMap<>(String.CASE_INSENSITIVE_ORDER); // thong ke tam cho tung doi
        doi.values().forEach(d -> tk.put(d.ma(), new ThongKe(d))); // khoi tao dong thong ke cho moi doi
        tran.forEach(t -> { // cong don ket qua cua tung tran
            ThongKe n = tk.get(t.doiNha()), k = tk.get(t.doiKhach()); // lay thong ke doi nha va doi khach
            n.ghi(t.banNha(), t.banKhach()); // cong ban thang/ban thua cho doi nha
            k.ghi(t.banKhach(), t.banNha()); // cong ban thang/ban thua cho doi khach
            if (t.banNha() > t.banKhach()) { n.diem += 3; n.thang++; k.thua++; } // doi nha thang: 3 diem
            else if (t.banNha() < t.banKhach()) { k.diem += 3; k.thang++; n.thua++; } // doi khach thang: 3 diem
            else { n.diem++; k.diem++; n.hoa++; k.hoa++; } // hoa: moi doi 1 diem
        }); // ket thuc cong don tran

        List<DongXepHang> rows = tk.values().stream() // chuyen thong ke thanh dong bang
                .map(ThongKe::dong) // moi doi thanh mot dong
                .sorted(QuyTacXepHang.CO_BAN) // sap xep theo diem, hieu so, ban thang
                .toList(); // thu duoc danh sach da sap xep

        int i = 0; // vi tri bat dau cua nhom dong hang
        List<DongXepHang> result = new ArrayList<>(); // ket qua cuoi cung
        while (i < rows.size()) { // duyet tung nhom dong hang
            int j = i + 1; // tim cuoi nhom
            while (j < rows.size() && bangNgoai(rows.get(i), rows.get(j))) j++; // mo rong khi cac chi so ngoai van bang nhau
            List<DongXepHang> group = new ArrayList<>(rows.subList(i, j)); // tach nhom dong hang
            Map<String, int[]> mini = tinhDoiDau(group.stream().map(DongXepHang::maDoi).toList()); // tinh bang thu nho chi giua cac doi trong nhom
            group.sort(QuyTacXepHang.theoDoiDau(mini)); // pha dong hang bang ket qua doi dau
            for (DongXepHang s : group) { // gan lai thu hang sau khi pha dong hang
                result.add(new DongXepHang(result.size() + 1, s.maDoi(), s.tenDoi(), // hang tang dan theo vi tri chen
                        s.soTran(), s.thang(), s.hoa(), s.thua(), // giu nguyen cac chi so
                        s.banThang(), s.banThua(), s.diem())); // giu nguyen ban thang, ban thua, diem
            } // ket thuc gan thu hang
            i = j; // chuyen sang nhom tiep theo
        } // ket thuc duyet nhom
        return List.copyOf(result); // tra ve bang bat bien
    } // ket thuc tinhBang

    private boolean bangNgoai(DongXepHang a, DongXepHang b) { // kiem tra hai dong co con dong hang o cac chi so ngoai
        return a.diem() == b.diem() && a.hieuSo() == b.hieuSo() && a.banThang() == b.banThang(); // bang nhau ca diem, hieu so, ban thang
    } // ket thuc bangNgoai

    private Map<String, int[]> tinhDoiDau(List<String> group) { // tinh chi so doi dau giua cac doi trong nhom
        Set<String> ids = group.stream().map(s -> s.toLowerCase(Locale.ROOT)).collect(Collectors.toSet()); // tap ma doi viet thuong de so khop
        Map<String, int[]> totals = new TreeMap<>(String.CASE_INSENSITIVE_ORDER); // chi so doi dau cua tung doi
        group.forEach(ma -> totals.put(ma, new int[3])); // mang [diem, hieu so, ban thang] khoi tao 0
        tran.stream() // duyet lich su tran
                .filter(t -> ids.contains(t.doiNha().toLowerCase(Locale.ROOT)) // chi lay tran co doi nha thuoc nhom
                        && ids.contains(t.doiKhach().toLowerCase(Locale.ROOT))) // va doi khach cung thuoc nhom
                .forEach(t -> { // cong don chi so cho tung tran
                    int[] n = totals.get(t.doiNha()), k = totals.get(t.doiKhach()); // lay mang chi so hai doi
                    n[1] += t.banNha() - t.banKhach(); // hieu so doi nha
                    k[1] += t.banKhach() - t.banNha(); // hieu so doi khach
                    n[2] += t.banNha(); // ban thang doi nha
                    k[2] += t.banKhach(); // ban thang doi khach
                    if (t.banNha() > t.banKhach()) n[0] += 3; // doi nha thang duoc 3 diem doi dau
                    else if (t.banNha() < t.banKhach()) k[0] += 3; // doi khach thang duoc 3 diem doi dau
                    else { n[0]++; k[0]++; } // hoa moi doi 1 diem doi dau
                }); // ket thuc cong don
        return totals; // tra ve bang chi so doi dau
    } // ket thuc tinhDoiDau

    private static final class ThongKe { // lop noi bo cong don so lieu cho mot doi
        final Doi doi; // doi duoc thong ke
        int soTran, thang, hoa, thua, banThang, banThua, diem; // cac bo dem

        ThongKe(Doi doi) { this.doi = doi; } // gan doi khi tao

        void ghi(int banTa, int banDoiPhuong) { // cong mot tran vao so ban thang/ban thua
            soTran++; // tang so tran da dau
            banThang += banTa; // cong ban thang
            banThua += banDoiPhuong; // cong ban thua
        } // ket thuc ghi

        DongXepHang dong() { // chuyen thong ke thanh dong bang xep hang
            return new DongXepHang(0, doi.ma(), doi.ten(), soTran, thang, hoa, thua, // hang tam = 0, se gan lai sau
                    banThang, banThua, diem); // cac chi so con lai
        } // ket thuc dong
    } // ket thuc lop ThongKe
} // ket thuc BangXepHang
