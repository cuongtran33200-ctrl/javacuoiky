package vn.edu.dau.bxh.luutru; // package chua cac lop doc/ghi du lieu

import vn.edu.dau.bxh.model.Tran; // kieu tran dau can luu
import vn.edu.dau.bxh.model.Doi; // kieu doi bong can luu
import java.io.IOException; // loi vao/ra khi doc ghi tep
import java.nio.charset.StandardCharsets; // dung UTF-8 cho tep CSV
import java.nio.file.*; // Path, Files va cac tuy chon ghi tep
import java.util.ArrayList; // danh sach dong de ghi
import java.util.List; // giao dien danh sach

// Doc va ghi du lieu CSV: lich su tran, danh sach doi, bang xep hang
public class LuuTruCsv { // lop luu tru don gian dua tren tep van ban
    private final Path tep; // duong dan tep lich su tran
    public LuuTruCsv(Path tep) { this.tep = tep; } // luu duong dan de dung cho cac lan doc/ghi

    public List<Tran> doc() throws IOException { // doc toan bo tran tu tep CSV
        if (!Files.exists(tep)) return List.of(); // tep chua ton tai thi tra ve danh sach rong
        List<Tran> result = new ArrayList<>(); // noi chua cac tran doc duoc
        try (var lines = Files.lines(tep, StandardCharsets.UTF_8)) { // mo luong dong UTF-8, tu dong dong
            lines.filter(s -> !s.isBlank()).filter(s -> !s.startsWith("#")).forEach(line -> { // bo qua dong trong va dong chu thich
                String[] p = line.split(",", -1); // tach thanh 4 truong, giu ca truong rong
                if (p.length != 4) throw new IllegalArgumentException("Dòng CSV không hợp lệ: " + line); // sai so truong thi bao loi
                result.add(new Tran(p[0], p[1], Integer.parseInt(p[2]), Integer.parseInt(p[3]))); // tao tran tu bon truong
            }); // ket thuc xu ly tung dong
        } // ket thuc try-with-resources
        return List.copyOf(result); // tra ve danh sach bat bien
    } // ket thuc doc

    public void ghi(List<Tran> tran) throws IOException { // ghi danh sach tran ra tep CSV
        Path parent = tep.toAbsolutePath().getParent(); // lay thu muc cha cua tep
        if (parent != null) Files.createDirectories(parent); // tao thu muc neu chua co
        List<String> lines = new ArrayList<>(); // cac dong se ghi
        lines.add("#doiNha,doiKhach,banNha,banKhach"); // dong chu thich mo ta cot
        tran.forEach(t -> lines.add(t.doiNha() + "," + t.doiKhach() + "," + t.banNha() + "," + t.banKhach())); // moi tran thanh mot dong CSV
        Files.write(tep, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING); // ghi de toan bo tep
    } // ket thuc ghi

    public List<Doi> docDoi(Path file) throws IOException { // doc danh sach doi tu tep CSV
        if (!Files.exists(file)) return List.of(); // tep chua ton tai thi tra ve rong
        List<Doi> result = new ArrayList<>(); // noi chua cac doi doc duoc
        try (var lines = Files.lines(file, StandardCharsets.UTF_8)) { // mo luong dong UTF-8
            lines.filter(s -> !s.isBlank()).filter(s -> !s.startsWith("#")).forEach(line -> { // bo qua dong trong va chu thich
                int sep = line.indexOf(','); // tim dau phay ngan cach ma va ten
                if (sep <= 0) throw new IllegalArgumentException("Dòng đội CSV không hợp lệ: " + line); // thieu ma hoac thieu dau phay thi bao loi
                result.add(new Doi(line.substring(0, sep), line.substring(sep + 1))); // tach ma va ten roi tao doi
            }); // ket thuc xu ly tung dong
        } // ket thuc try-with-resources
        return List.copyOf(result); // tra ve danh sach bat bien
    } // ket thuc docDoi

    public void ghiDoi(Path file, List<Doi> doi) throws IOException { // ghi danh sach doi ra tep CSV
        Path parent = file.toAbsolutePath().getParent(); // lay thu muc cha cua tep
        if (parent != null) Files.createDirectories(parent); // tao thu muc neu chua co
        List<String> lines = new ArrayList<>(); // cac dong se ghi
        lines.add("#maDoi,tenDoi"); // dong chu thich mo ta cot
        doi.forEach(d -> lines.add(d.ma() + "," + d.ten().replace("\n", " ").replace("\r", " "))); // thay xuong dong trong ten bang khoang trang
        Files.write(file, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING); // ghi de toan bo tep
    } // ket thuc ghiDoi
} // ket thuc LuuTruCsv
