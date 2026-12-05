package vn.edu.dau.bxh.server; // package chua may chu va phien lam viec

import vn.edu.dau.bxh.core.SinhLichVongTron; // sinh lich khi nhan lenh SCHEDULE
import vn.edu.dau.bxh.model.Lenh; // enum cac lenh giao thuc
import vn.edu.dau.bxh.model.Tran; // kieu tran dau khi nhan SUBMIT
import vn.edu.dau.bxh.protocol.GiaoThuc; // dinh dang khung phan hoi
import java.io.*; // cac lop doc/ghi luong va IOException
import java.net.Socket; // ket noi cua mot khach
import java.nio.charset.StandardCharsets; // dung UTF-8 cho van ban
import java.nio.file.Files; // ghi tep khi EXPORT
import java.nio.file.Path; // duong dan tep xuat
import java.util.Arrays; // doi mang lenh thanh danh sach

// Mot phien lam viec voi mot khach: doc lenh, xu ly, gui phan hoi
public class PhienKhach implements Runnable { // chay trong pool luong cua may chu
    private final Socket socket; // ket noi TCP cua khach
    private final MayChuBXH server; // may chu de truy cap trang thai va phat bang
    private PrintWriter out; // luong ghi phan hoi, gan khi run()
    private volatile boolean watcher; // danh dau phien da dang ky WATCH

    public PhienKhach(Socket socket, MayChuBXH server) { this.socket = socket; this.server = server; } // luu ket noi va may chu

    @Override public void run() { // vong doi cua phien
        try (socket; // tu dong dong socket khi ket thuc
             var in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)); // doc lenh UTF-8
             var writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) { // ghi phan hoi UTF-8, auto-flush
            out = writer; // luu luong ghi de cac phuong thuc khac dung
            String line; // bien giu tung dong lenh
            while ((line = in.readLine()) != null) { // doc cho den khi khach dong ket noi
                boolean keep = xuLy(line.trim()); // xu ly lenh, tra ve false neu can thoat
                if (!keep) break; // lenh QUIT hoac loi yeu cau thoat
            } // ket thuc vong doc lenh
        } catch (IOException e) { // loi khi doc/ghi hoac mat ket noi
            System.err.println("Client disconnected: " + e.getMessage()); // ghi log ngat ket noi
        } finally { // luon don dep phien
            server.ketThucPhien(this); // xoa phien khoi danh sach cua may chu
        } // ket thuc finally
    } // ket thuc run

    private boolean xuLy(String line) { // xu ly mot dong lenh, tra ve co tiep tuc khong
        if (line.isEmpty()) { gui("ERR Empty command"); return true; } // lenh rong thi bao loi va tiep tuc
        String[] p = line.split("\\s+"); // tach lenh va tham so theo khoang trang
        Lenh lenh = docLenh(p[0]); // doi tu khoa dau tien thanh enum
        if (lenh == null) { gui("ERR Unknown command"); return true; } // lenh khong hop le thi bao loi
        try { // bat moi loi nghiep vu de tra ve ERR thay vi ngat ket noi
            switch (lenh) { // phan nhanh theo tung lenh
                case TEAM -> { can(p, 3); server.bang().themDoi(p[1], p[2]); server.luuDoi(); gui("OK TEAM " + p[1]); } // dang ky doi va luu
                case SUBMIT -> { // nhap ket qua mot tran
                    can(p, 5); // dung 5 thanh phan: SUBMIT doiNha doiKhach banNha banKhach
                    server.bang().themTran(new Tran(p[1], p[2], Integer.parseInt(p[3]), Integer.parseInt(p[4]))); // tao va them tran
                    server.luu(); gui("OK RESULT"); server.phatBang(); // luu, phan hoi, roi phat bang moi
                } // ket thuc SUBMIT
                case STANDINGS -> { for (String s : GiaoThuc.bang(server.bang())) gui(s); } // gui toan bo khung bang hien tai
                case HISTORY -> { can(p, 3); for (String s : GiaoThuc.lichSu(server.bang().lichSu(p[1], p[2]))) gui(s); } // gui lich su giua hai doi
                case WATCH -> { // dang ky lam khan gia
                    if (p.length != 1) throw new IllegalArgumentException("Usage: WATCH"); // WATCH khong co tham so
                    watcher = true; server.dangKy(this); gui("OK WATCH"); guiBangNoiBo(); // danh dau, dang ky, gui xac nhan va bang dau tien
                } // ket thuc WATCH
                case SCHEDULE -> { // sinh lich vong tron cho cac doi duoc liet ke
                    if (p.length < 3) throw new IllegalArgumentException("Usage: SCHEDULE team1 team2 ..."); // can it nhat hai doi
                    for (String s : GiaoThuc.lich(SinhLichVongTron.sinh(Arrays.asList(p).subList(1, p.length)))) gui(s); // sinh va gui tung dong lich
                } // ket thuc SCHEDULE
                case EXPORT -> { // xuat bang xep hang ra CSV
                    Path file = server.tepXuatBang(); // lay duong dan tep xuat
                    Files.createDirectories(file.getParent()); // dam bao thu muc ton tai
                    Files.writeString(file, GiaoThuc.csvBang(server.bang()), StandardCharsets.UTF_8); // ghi noi dung CSV
                    gui("OK EXPORTED " + file); // bao duong dan tep da ghi
                } // ket thuc EXPORT
                case QUIT -> { gui("BYE"); return false; } // chao tam biet va yeu cau thoat vong lap
            } // ket thuc switch
        } catch (Exception e) { // bat loi nghiep vu, so hoc, IO, tham so
            gui("ERR " + safe(e.getMessage())); // gui thong diep loi da lam sach
        } // ket thuc bat loi
        return true; // mac dinh tiep tuc phien
    } // ket thuc xuLy

    private void can(String[] p, int n) { if (p.length != n) throw new IllegalArgumentException("Wrong number of arguments"); } // kiem tra so tham so dung
    private Lenh docLenh(String token) { // doi tu khoa thanh enum, khong nem loi
        try { return Lenh.tuChuoi(token); } // thu tra cuu enum
        catch (IllegalArgumentException e) { return null; } // khong co thi tra null
    } // ket thuc docLenh
    private String safe(String s) { return s == null ? "Invalid input" : s.replace('\n', ' ').replace('\r', ' '); } // lam sach thong diep loi mot dong
    private synchronized void gui(String line) { if (out != null) out.println(line); } // gui mot dong, dong bo giua cac luong
    private void guiBangNoiBo() { for (String s : GiaoThuc.bang(server.bang())) gui(s); } // tinh va gui khung bang cho phien nay

    public boolean guiBang() { // may chu goi de day bang moi cho khan gia
        if (!watcher || socket.isClosed()) return false; // bo qua phien khong theo doi hoac da dong
        guiBangNoiBo(); // gui khung bang
        return !out.checkError(); // tra ve false neu ghi that bai
    } // ket thuc guiBang

    public void dong() { try { socket.close(); } catch (IOException ignored) { } } // dong socket, bo qua loi khi dang dong
} // ket thuc PhienKhach
