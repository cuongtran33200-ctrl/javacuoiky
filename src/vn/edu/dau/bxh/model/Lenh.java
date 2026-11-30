package vn.edu.dau.bxh.model;

public enum Lenh {
    TEAM, SUBMIT, STANDINGS, HISTORY, EXPORT, SCHEDULE, WATCH, QUIT;

    public static Lenh tuChuoi(String text) {
        return valueOf(text.toUpperCase());
    }
}
