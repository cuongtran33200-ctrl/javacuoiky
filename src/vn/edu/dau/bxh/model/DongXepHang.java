package vn.edu.dau.bxh.model; // package chua cac kieu du lieu mien ta nghiep vu

// Mot dong trong bang xep hang: bat bien, moi truong tuong ung mot cot hien thi
public record DongXepHang(int hang, String maDoi, String tenDoi, int soTran, // thu hang, ma doi, ten doi, so tran da dau
                          int thang, int hoa, int thua, int banThang, // so tran thang, hoa, thua va tong ban thang
                          int banThua, int diem) { // tong ban thua va tong diem
    public int hieuSo() { // tinh hieu so ban thang - ban thua
        return banThang - banThua; // tra ve hieu so de dung lam tieu chi xep hang
    } // ket thuc phuong thuc hieuSo
} // ket thuc record DongXepHang
