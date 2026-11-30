package vn.edu.dau.bxh.luutru;

import vn.edu.dau.bxh.model.Tran;
import vn.edu.dau.bxh.model.Doi;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class LuuTruCsv {
    private final Path tep;
    public LuuTruCsv(Path tep) { this.tep = tep; }

    public List<Tran> doc() throws IOException {
        if (!Files.exists(tep)) return List.of();
        List<Tran> result = new ArrayList<>();
        try (var lines = Files.lines(tep, StandardCharsets.UTF_8)) {
            lines.filter(s -> !s.isBlank()).filter(s -> !s.startsWith("#")).forEach(line -> {
                String[] p = line.split(",", -1);
                if (p.length != 4) throw new IllegalArgumentException("Dòng CSV không hợp lệ: " + line);
                result.add(new Tran(p[0], p[1], Integer.parseInt(p[2]), Integer.parseInt(p[3])));
            });
        }
        return List.copyOf(result);
    }

    public void ghi(List<Tran> tran) throws IOException {
        Path parent = tep.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        List<String> lines = new ArrayList<>();
        lines.add("#doiNha,doiKhach,banNha,banKhach");
        tran.forEach(t -> lines.add(t.doiNha() + "," + t.doiKhach() + "," + t.banNha() + "," + t.banKhach()));
        Files.write(tep, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    public List<Doi> docDoi(Path file) throws IOException {
        if (!Files.exists(file)) return List.of();
        List<Doi> result = new ArrayList<>();
        try (var lines = Files.lines(file, StandardCharsets.UTF_8)) {
            lines.filter(s -> !s.isBlank()).filter(s -> !s.startsWith("#")).forEach(line -> {
                int sep = line.indexOf(',');
                if (sep <= 0) throw new IllegalArgumentException("Dòng đội CSV không hợp lệ: " + line);
                result.add(new Doi(line.substring(0, sep), line.substring(sep + 1)));
            });
        }
        return List.copyOf(result);
    }

    public void ghiDoi(Path file, List<Doi> doi) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        List<String> lines = new ArrayList<>();
        lines.add("#maDoi,tenDoi");
        doi.forEach(d -> lines.add(d.ma() + "," + d.ten().replace("\n", " ").replace("\r", " ")));
        Files.write(file, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
}
