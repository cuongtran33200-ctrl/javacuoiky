package vn.edu.dau.bxh.test; // package chua cac chuong trinh kiem thu

import vn.edu.dau.bxh.server.MayChuBXH; // may chu can kiem thu qua TCP
import java.io.BufferedReader; // doc phan hoi tu socket
import java.io.InputStreamReader; // boc luong byte thanh ky tu
import java.io.PrintWriter; // gui lenh qua socket
import java.net.ServerSocket; // tim cong trong
import java.net.Socket; // ket noi TCP
import java.nio.charset.StandardCharsets; // dung UTF-8
import java.nio.file.Files; // tao va don thu muc tam
import java.nio.file.Path; // duong dan thu muc tam
import java.util.ArrayList; // danh sach dong phan hoi
import java.util.List; // giao dien danh sach

// Kiem thu tich hop: giao thuc TCP, phat bang, luu tru va nap lai
public class TestTcpVaLuuTru { // bo kiem thu dau-cuoi
    public static void main(String[] args) throws Exception { // chay kiem thu
        Path dataDir = Files.createTempDirectory("bxh-test-"); // thu muc du lieu tam
        int port; // cong se dung cho may chu
        try (ServerSocket unused = new ServerSocket(0)) { port = unused.getLocalPort(); } // lay mot cong trong tu he dieu hanh
        MayChuBXH server = new MayChuBXH(dataDir); // tao may chu tren thu muc tam
        Thread serverThread = new Thread(() -> { // chay may chu o luong rieng
            try { server.batDau(port); } // mo cong va phuc vu
            catch (Exception e) { throw new RuntimeException(e); } // dua loi ra khoi luong
        }); // ket thuc tao luong
        serverThread.setDaemon(true); // luong nen, khong giu JVM song
        serverThread.start(); // khoi dong may chu

        try {
            try (Client watcher = connect(port)) { // mo mot khach theo doi bang
                watcher.send("WATCH"); // dang ky nhan bang
                require(watcher.read().equals("OK WATCH"), "watch handshake"); // kiem tra xac nhan
                require(watcher.read().equals("STANDINGS 0"), "initial snapshot"); // bang ban dau rong
                require(watcher.read().equals("."), "initial snapshot terminator"); // dau khung ket thuc

                try (Client referee = connect(port)) { // mo them mot trong tai
                    referee.send("TEAM A Alpha"); require(referee.read().equals("OK TEAM A"), "register A"); // dang ky doi A
                    referee.send("TEAM B Beta"); require(referee.read().equals("OK TEAM B"), "register B"); // dang ky doi B
                    referee.send("SUBMIT A B 2 1"); require(referee.read().equals("OK RESULT"), "submit result"); // nhap tran A thang B

                    List<String> update = watcher.readFrame(); // doc khung bang duoc day sang khan gia
                    require(update.get(0).startsWith("STANDINGS 2"), "watcher received standings update"); // khan gia nhan bang moi
                    require(update.stream().anyMatch(s -> s.contains("\tA\tAlpha\t1\t1\t0\t0\t2\t1\t1\t3")), "winner row contents"); // kiem tra dong doi thang

                    referee.send("SUBMIT B A 1 2"); // thu nhap lai cap dao
                    require(referee.read().startsWith("ERR "), "duplicate fixture rejected"); // phai bi tu choi
                    referee.send("SUBMIT A B -1 2"); // thu nhap ti so am
                    require(referee.read().startsWith("ERR "), "negative score rejected"); // phai bi tu choi
                    referee.send("NOT_A_COMMAND"); // gui lenh khong ton tai
                    require(referee.read().equals("ERR Unknown command"), "unknown command rejected"); // phai bao lenh la
                    referee.send("EXPORT"); // xuat bang ra CSV
                    require(referee.read().startsWith("OK EXPORTED "), "export command"); // phai xac nhan xuat
                    require(Files.exists(dataDir.resolve("bang-xep-hang.csv")), "export file created"); // tep xuat phai ton tai
                } // ket thuc phien trong tai
            } // ket thuc phien khan gia
        } finally { // luon tat may chu
            server.close(); // dong may chu va luu du lieu
            serverThread.join(3000); // cho luong may chu ket thuc
        } // ket thuc finally

        MayChuBXH reloaded = new MayChuBXH(dataDir); // tao lai may chu tu cung thu muc
        try {
            require(reloaded.bang().cacDoi().size() == 2, "teams restored"); // hai doi phai duoc nap lai
            require(reloaded.bang().cacTran().size() == 1, "match restored"); // tran da nhap phai duoc nap lai
            require(Files.readString(dataDir.resolve("bang-xep-hang.csv")).contains("A,\"Alpha\""), "export content"); // noi dung CSV dung
        } finally { // don dep sau khi kiem tra
            reloaded.close(); // dong may chu nap lai
            try (var paths = Files.walk(dataDir)) { // duyet cay thu muc tam
                for (Path path : paths.sorted(java.util.Comparator.reverseOrder()).toList()) Files.deleteIfExists(path); // xoa con truoc cha
            } // ket thuc try-with-resources
        } // ket thuc finally
        System.out.println("TestTcpVaLuuTru: PASS"); // bao ket qua
    } // ket thuc main

    private static void require(boolean condition, String label) { if (!condition) throw new AssertionError(label); } // ham kiem tra dieu kien
    private static Client connect(int port) throws Exception { // thu ket noi toi may chu dang khoi dong
        for (int i = 0; i < 30; i++) { // thu toi da 30 lan
            try { return new Client(new Socket("127.0.0.1", port)); } // ket noi thanh cong thi tra ve client
            catch (java.net.ConnectException e) { Thread.sleep(50); } // chua san sang thi cho 50 ms
        } // ket thuc vong thu
        throw new AssertionError("server did not start"); // het luot ma chua ket noi duoc
    } // ket thuc connect

    private static final class Client implements AutoCloseable { // client toi gian cho kiem thu
        private final Socket socket; // ket noi TCP
        private final BufferedReader in; // luong doc phan hoi
        private final PrintWriter out; // luong gui lenh
        Client(Socket socket) throws Exception { // tao client tu socket da ket noi
            this.socket = socket; // luu socket
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)); // tao luong doc UTF-8
            out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8); // tao luong ghi auto-flush
        } // ket thuc ham tao
        void send(String line) { out.println(line); } // gui mot dong lenh
        String read() throws Exception { // doc mot dong phan hoi
            socket.setSoTimeout(3000); // dat timeout 3 giay
            String line = in.readLine(); // doc dong
            if (line == null) throw new AssertionError("unexpected end of stream"); // ket noi dong bat ngo
            return line; // tra ve dong da doc
        } // ket thuc read
        List<String> readFrame() throws Exception { // doc tron mot khung den dau cham
            List<String> lines = new ArrayList<>(); // cac dong cua khung
            String line; // bien giu tung dong
            do { line = read(); lines.add(line); } while (!line.equals(".")); // doc den khi gap dau cham
            return lines; // tra ve ca khung
        } // ket thuc readFrame
        public void close() throws Exception { socket.close(); } // dong ket noi
    } // ket thuc Client
} // ket thuc TestTcpVaLuuTru
