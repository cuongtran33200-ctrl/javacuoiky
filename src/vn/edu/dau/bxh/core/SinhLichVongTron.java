package vn.edu.dau.bxh.core; // package chua logic nghiep vu trung tam

import vn.edu.dau.bxh.exception.KetQuaKhongHopLeException; // ngoai le khi danh sach doi khong hop le

import java.util.ArrayList; // danh sach dong de them va xoay vong
import java.util.List; // giao dien danh sach

/**
 * Sinh lich vong tron mot luot bang phuong phap vong tron (circle method):
 * co dinh doi dau, xoay cac doi con lai moi vong. So doi le thi them mot
 * doi nghi (BYE) de moi vong co du cap.
 */
public final class SinhLichVongTron { // lop tien ich sinh lich

    private static final String BYE = "BYE"; // ten gia cua doi nghi khi so doi le

    private SinhLichVongTron() {} // ham tao rieng tu de chan tao doi tuong

    public record CapDau(int vong, String doiNha, String doiKhach) { // mot cap dau trong mot vong
        public String toDong() { // dinh dang cap dau de gui qua giao thuc
            return vong + " " + doiNha + " " + doiKhach; // vong, doi nha, doi khach cach nhau boi khoang trang
        } // ket thuc toDong
    } // ket thuc record CapDau

    public static List<CapDau> sinh(List<String> maDoi) { // sinh lich tu danh sach ma doi
        List<String> vong = chuanHoa(maDoi); // kiem tra va sao chep danh sach dau vao
        if (vong.size() % 2 != 0) vong.add(BYE); // so doi le thi them doi nghi cho du cap
        int n = vong.size(); // tong so phan tu sau khi them BYE
        List<CapDau> lich = new ArrayList<>(); // ket qua lich dau
        for (int r = 1; r < n; r++) { // moi vong xoay, can n-1 vong
            for (int i = 0; i < n / 2; i++) { // ghep cap tu hai dau danh sach
                String a = vong.get(i), b = vong.get(n - 1 - i); // lay doi o dau va doi o cuoi
                if (!BYE.equals(a) && !BYE.equals(b)) lich.add(new CapDau(r, a, b)); // bo qua cap co doi nghi
            } // ket thuc ghep cap trong mot vong
            vong.add(1, vong.remove(n - 1)); // co dinh phan tu dau, xoay phan tu cuoi ve vi tri 1
        } // ket thuc sinh cac vong
        return List.copyOf(lich); // tra ve danh sach bat bien
    } // ket thuc sinh

    private static List<String> chuanHoa(List<String> dauVao) { // kiem tra va chuan hoa danh sach ma doi
        if (dauVao == null || dauVao.size() < 2) { // can it nhat hai doi moi sinh duoc lich
            throw new KetQuaKhongHopLeException("Can it nhat hai doi de sinh lich"); // bao loi thieu doi
        } // ket thuc kiem tra so luong
        List<String> ketQua = new ArrayList<>(); // danh sach ket qua da chuan hoa
        for (String ma : dauVao) { // duyet tung ma doi
            String s = ma == null ? "" : ma.trim(); // null coi nhu rong, con lai cat khoang trang
            if (s.isEmpty()) throw new KetQuaKhongHopLeException("Ten doi rong"); // chan ma rong
            if (s.chars().anyMatch(Character::isWhitespace)) { // chan ma chua khoang trang
                throw new KetQuaKhongHopLeException("Ten doi khong duoc chua khoang trang: " + s); // bao loi vi tri sai
            } // ket thuc kiem tra khoang trang
            if (ketQua.stream().anyMatch(d -> d.equalsIgnoreCase(s))) { // chan ma trung, khong phan biet hoa thuong
                throw new KetQuaKhongHopLeException("Ten doi bi trung: " + s); // bao loi trung ma
            } // ket thuc kiem tra trung
            ketQua.add(s); // them ma hop le vao ket qua
        } // ket thuc duyet danh sach
        return ketQua; // tra ve danh sach da chuan hoa
    } // ket thuc chuanHoa
} // ket thuc SinhLichVongTron
