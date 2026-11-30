package vn.edu.dau.bxh.model;

public record Tran(String doiNha, String doiKhach, int banNha, int banKhach) {
    public Tran {
        if (doiNha == null || doiKhach == null || doiNha.isBlank() || doiKhach.isBlank()) {
            throw new IllegalArgumentException("Mã đội không được để trống");
        }
        if (doiNha.equalsIgnoreCase(doiKhach) || banNha < 0 || banKhach < 0) {
            throw new IllegalArgumentException("Trận đấu hoặc tỷ số không hợp lệ");
        }
    }
}
