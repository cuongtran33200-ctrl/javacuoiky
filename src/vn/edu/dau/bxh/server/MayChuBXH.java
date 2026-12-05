package vn.edu.dau.bxh.server; // package chua may chu va phien lam viec

import vn.edu.dau.bxh.core.BangXepHang; // trang thai bang xep hang dung chung
import vn.edu.dau.bxh.exception.KetQuaKhongHopLeException; // ngoai le du lieu khi nap tep
import vn.edu.dau.bxh.luutru.LuuTruCsv; // doc/ghi CSV
import vn.edu.dau.bxh.model.Tran; // kieu tran dau
import java.io.IOException; // loi vao/ra khi mo cong hoac ghi tep
import java.net.ServerSocket; // socket lang nghe ket noi
import java.net.Socket; // socket cua tung ket noi
import java.nio.file.Path; // duong dan thu muc du lieu
import java.util.concurrent.CopyOnWriteArrayList; // danh sach an toan khi vua duyet vua xoa
import java.util.concurrent.ExecutorService; // quan ly pool luong
import java.util.concurrent.Executors; // tao pool luong

// May chu TCP da luong: nhan ket noi, tao phien, phat bang cho khan gia
public class MayChuBXH implements AutoCloseable { // dong duoc bang try-with-resources
    private final BangXepHang bxh = new BangXepHang(); // trang thai nghiep vu dung chung
    private final LuuTruCsv luuTru; // bo doc/ghi lich su tran
    private final Path tepDoi; // duong dan tep danh sach doi
    private final Path tepXuatBang; // duong dan tep xuat bang xep hang
    private final CopyOnWriteArrayList<PhienKhach> watchers = new CopyOnWriteArrayList<>(); // cac phien dang theo doi bang
    private final CopyOnWriteArrayList<PhienKhach> clients = new CopyOnWriteArrayList<>(); // tat ca phien dang ket noi
    private final ExecutorService pool = Executors.newCachedThreadPool(); // pool luong cho tung phien
    private final Object broadcastLock = new Object(); // khoa rieng khi phat bang
    private volatile boolean chay = true; // co bao may chu con chay
    private ServerSocket server; // socket lang nghe, can de dong khi tat

    public MayChuBXH() throws IOException, KetQuaKhongHopLeException { this(Path.of("data")); } // mac dinh dung thu muc data

    public MayChuBXH(Path dataDir) throws IOException, KetQuaKhongHopLeException { // khoi tao voi thu muc du lieu tuy chon
        luuTru = new LuuTruCsv(dataDir.resolve("tran-dau.csv")); // tep lich su tran
        tepDoi = dataDir.resolve("doi.csv"); // tep danh sach doi
        tepXuatBang = dataDir.resolve("bang-xep-hang.csv"); // tep xuat bang
        for (var d : luuTru.docDoi(tepDoi)) bxh.napDoi(d); // nap lai cac doi da luu
        for (Tran t : luuTru.doc()) bxh.themTran(t); // nap lai cac tran da luu
    } // ket thuc ham tao

    public BangXepHang bang() { return bxh; } // truy cap trang thai bang xep hang
    public Path tepXuatBang() { return tepXuatBang; } // truy cap duong dan tep xuat
    public synchronized void luu() throws IOException { luuTru.ghi(bxh.cacTran()); } // luu toan bo lich su tran
    public synchronized void luuDoi() throws IOException { luuTru.ghiDoi(tepDoi, bxh.cacDoi()); } // luu danh sach doi

    public void batDau(int port) throws IOException { // mo cong va phuc vu cho den khi tat
        try (ServerSocket listening = new ServerSocket(port)) { // tao socket lang nghe tren cong chi dinh
            server = listening; // luu lai de close() co the dong
            System.out.println("May chu BXH dang nghe cong " + listening.getLocalPort()); // thong bao cong thuc te
            while (chay) { // vong lap chap nhan ket noi
                try {
                    Socket client = listening.accept(); // cho mot ket noi moi
                    PhienKhach session = new PhienKhach(client, this); // tao phien xu ly ket noi
                    clients.add(session); // ghi danh phien
                    pool.execute(session); // giao phien cho pool luong
                } catch (IOException e) { // loi khi chap nhan ket noi
                    if (chay) throw e; // neu van dang chay thi nem loi ra ngoai
                } // ket thuc bat loi
            } // ket thuc vong lap chap nhan
        } // ket thuc try-with-resources, dong socket lang nghe
    } // ket thuc batDau

    public void dangKy(PhienKhach p) { watchers.addIfAbsent(p); } // them phien vao danh sach theo doi
    public void huyDangKy(PhienKhach p) { watchers.remove(p); } // bo phien khoi danh sach theo doi
    public void ketThucPhien(PhienKhach p) { watchers.remove(p); clients.remove(p); } // don phien khi ngat ket noi

    public void phatBang() { // gui bang moi nhat cho tat ca khan gia
        synchronized (broadcastLock) { // chi mot luong phat tai mot thoi diem
            for (PhienKhach p : watchers) if (!p.guiBang()) watchers.remove(p); // gui that bai thi loai phien khoi danh sach
        } // ket thuc khoa phat
    } // ket thuc phatBang

    @Override public void close() throws IOException { // tat may chu va giai phong tai nguyen
        chay = false; // bao vong lap chap nhan dung lai
        if (server != null) server.close(); // dong socket lang nghe de accept() thoat
        for (PhienKhach p : clients) p.dong(); // dong tat ca ket noi khach
        pool.shutdownNow(); // dung pool luong ngay lap tuc
        luu(); // luu lich su tran truoc khi thoat
    } // ket thuc close

    public static void main(String[] args) throws Exception { // diem vao cua may chu
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 5000; // tham so dau tien la cong, mac dinh 5000
        MayChuBXH mayChu = new MayChuBXH(); // tao may chu voi thu muc data
        Runtime.getRuntime().addShutdownHook(new Thread(() -> { // dang ky hook khi tien trinh bi dung
            try { mayChu.close(); } catch (IOException e) { System.err.println(e.getMessage()); } // dong may chu va in loi neu co
        })); // ket thuc dang ky hook
        mayChu.batDau(port); // bat dau lang nghe
    } // ket thuc main
} // ket thuc MayChuBXH
