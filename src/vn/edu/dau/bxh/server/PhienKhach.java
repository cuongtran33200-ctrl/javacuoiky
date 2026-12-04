package vn.edu.dau.bxh.server;

import vn.edu.dau.bxh.core.SinhLichVongTron;
import vn.edu.dau.bxh.model.Lenh;
import vn.edu.dau.bxh.model.Tran;
import vn.edu.dau.bxh.protocol.GiaoThuc;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class PhienKhach implements Runnable {
    private final Socket socket;
    private final MayChuBXH server;
    private PrintWriter out;
    private volatile boolean watcher;

    public PhienKhach(Socket socket, MayChuBXH server) { this.socket = socket; this.server = server; }

    @Override public void run() {
        try (socket;
             var in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             var writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {
            out = writer;
            String line;
            while ((line = in.readLine()) != null) {
                boolean keep = xuLy(line.trim());
                if (!keep) break;
            }
        } catch (IOException e) {
            System.err.println("Client disconnected: " + e.getMessage());
        } finally {
            server.ketThucPhien(this);
        }
    }

    private boolean xuLy(String line) {
        if (line.isEmpty()) { gui("ERR Empty command"); return true; }
        String[] p = line.split("\\s+");
        Lenh lenh = docLenh(p[0]);
        if (lenh == null) { gui("ERR Unknown command"); return true; }
        try {
            switch (lenh) {
                case TEAM -> { can(p, 3); server.bang().themDoi(p[1], p[2]); server.luuDoi(); gui("OK TEAM " + p[1]); }
                case SUBMIT -> {
                    can(p, 5);
                    server.bang().themTran(new Tran(p[1], p[2], Integer.parseInt(p[3]), Integer.parseInt(p[4])));
                    server.luu(); gui("OK RESULT"); server.phatBang();
                }
                case STANDINGS -> { for (String s : GiaoThuc.bang(server.bang())) gui(s); }
                case HISTORY -> { can(p, 3); for (String s : GiaoThuc.lichSu(server.bang().lichSu(p[1], p[2]))) gui(s); }
                case WATCH -> {
                    if (p.length != 1) throw new IllegalArgumentException("Usage: WATCH");
                    watcher = true; server.dangKy(this); gui("OK WATCH"); guiBangNoiBo();
                }
                case SCHEDULE -> {
                    if (p.length < 3) throw new IllegalArgumentException("Usage: SCHEDULE team1 team2 ...");
                    for (String s : GiaoThuc.lich(SinhLichVongTron.sinh(Arrays.asList(p).subList(1, p.length)))) gui(s);
                }
                case EXPORT -> {
                    Path file = server.tepXuatBang();
                    Files.createDirectories(file.getParent());
                    Files.writeString(file, GiaoThuc.csvBang(server.bang()), StandardCharsets.UTF_8);
                    gui("OK EXPORTED " + file);
                }
                case QUIT -> { gui("BYE"); return false; }
            }
        } catch (Exception e) {
            gui("ERR " + safe(e.getMessage()));
        }
        return true;
    }

    private void can(String[] p, int n) { if (p.length != n) throw new IllegalArgumentException("Wrong number of arguments"); }
    private Lenh docLenh(String token) {
        try { return Lenh.tuChuoi(token); }
        catch (IllegalArgumentException e) { return null; }
    }
    private String safe(String s) { return s == null ? "Invalid input" : s.replace('\n', ' ').replace('\r', ' '); }
    private synchronized void gui(String line) { if (out != null) out.println(line); }
    private void guiBangNoiBo() { for (String s : GiaoThuc.bang(server.bang())) gui(s); }

    public boolean guiBang() {
        if (!watcher || socket.isClosed()) return false;
        guiBangNoiBo();
        return !out.checkError();
    }

    public void dong() { try { socket.close(); } catch (IOException ignored) { } }
}
