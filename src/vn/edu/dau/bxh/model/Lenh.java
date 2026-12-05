package vn.edu.dau.bxh.model; // package chua cac kieu du lieu mien ta nghiep vu

// Danh sach 8 lenh giao thuc ma may chu chap nhan
public enum Lenh { // enum giup gom tap lenh hop le va tranh sai chinh ta
    TEAM, SUBMIT, STANDINGS, HISTORY, EXPORT, SCHEDULE, WATCH, QUIT; // 8 lenh cua giao thuc

    public static Lenh tuChuoi(String text) { // doi chuoi nguoi dung gui thanh enum
        return valueOf(text.toUpperCase()); // chuan hoa hoa/thuong roi tra cuu theo ten
    } // ket thuc tuChuoi
} // ket thuc enum Lenh
