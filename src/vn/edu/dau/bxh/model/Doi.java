package vn.edu.dau.bxh.model; // package chua cac kieu du lieu mien ta nghiep vu

import vn.edu.dau.bxh.exception.KetQuaKhongHopLeException; // ngoai le nghiep vu dung khi du lieu sai

// Mot doi bong: ma doi va ten doi, ca hai deu bat bien sau khi tao
public record Doi(String ma, String ten) { // record tu sinh ham tao, getter va equals/hashCode

    public Doi { // ham tao compact: chay truoc khi gan gia tri vao record
        ma = kiemTra(ma, "ma doi"); // cat khoang trang va chan ma rong
        ten = kiemTra(ten, "ten doi"); // cat khoang trang va chan ten rong
        if (ma.chars().anyMatch(Character::isWhitespace)) { // ma doi khong duoc chua khoang trang
            throw new KetQuaKhongHopLeException("Ma doi khong duoc chua khoang trang: " + ma); // bao loi du lieu sai
        } // ket thuc kiem tra khoang trang
    } // ket thuc ham tao compact

    private static String kiemTra(String giaTri, String nhan) { // ham dung chung de kiem tra mot truong
        String s = giaTri == null ? "" : giaTri.trim(); // null coi nhu rong, con lai thi cat khoang trang
        if (s.isEmpty()) { // neu sau khi cat ma rong
            throw new KetQuaKhongHopLeException("Thieu " + nhan); // bao loi thieu du lieu
        } // ket thuc kiem tra rong
        return s; // tra ve gia tri da chuan hoa
    } // ket thuc kiemTra
} // ket thuc record Doi
