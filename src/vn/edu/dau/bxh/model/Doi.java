package vn.edu.dau.bxh.model;

public record Doi(String ma, String ten) {
    public Doi {
        if (ma == null || ma.isBlank() || ten == null || ten.isBlank()) {
            throw new IllegalArgumentException("Mã đội và tên đội không được để trống");
        }
    }
}
