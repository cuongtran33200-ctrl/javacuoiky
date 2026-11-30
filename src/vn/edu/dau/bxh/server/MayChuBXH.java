package vn.edu.dau.bxh.server;

import vn.edu.dau.bxh.core.BangXepHang;
import vn.edu.dau.bxh.exception.KetQuaKhongHopLeException;
import vn.edu.dau.bxh.luutru.LuuTruCsv;
import vn.edu.dau.bxh.model.Tran;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Path;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MayChuBXH implements AutoCloseable {
    private final BangXepHang bxh = new BangXepHang();
    private final LuuTruCsv luuTru;
    private final Path tepDoi;
    private final Path tepXuatBang;
    private final CopyOnWriteArrayList<PhienKhach> watchers = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<PhienKhach> clients = new CopyOnWriteArrayList<>();
    private final ExecutorService pool = Executors.newCachedThreadPool();
    private final Object broadcastLock = new Object();
    private volatile boolean chay = true;
    private ServerSocket server;

    public MayChuBXH() throws IOException, KetQuaKhongHopLeException { this(Path.of("data")); }

    public MayChuBXH(Path dataDir) throws IOException, KetQuaKhongHopLeException {
        luuTru = new LuuTruCsv(dataDir.resolve("tran-dau.csv"));
        tepDoi = dataDir.resolve("doi.csv");
        tepXuatBang = dataDir.resolve("bang-xep-hang.csv");
        for (var d : luuTru.docDoi(tepDoi)) bxh.napDoi(d);
        for (Tran t : luuTru.doc()) bxh.themTran(t);
    }

    public BangXepHang bang() { return bxh; }
    public Path tepXuatBang() { return tepXuatBang; }
    public synchronized void luu() throws IOException { luuTru.ghi(bxh.cacTran()); }
    public synchronized void luuDoi() throws IOException { luuTru.ghiDoi(tepDoi, bxh.cacDoi()); }

    public void batDau(int port) throws IOException {
        try (ServerSocket listening = new ServerSocket(port)) {
            server = listening;
            System.out.println("May chu BXH dang nghe cong " + listening.getLocalPort());
            while (chay) {
                try {
                    Socket client = listening.accept();
                    PhienKhach session = new PhienKhach(client, this);
                    clients.add(session);
                    pool.execute(session);
                } catch (IOException e) {
                    if (chay) throw e;
                }
            }
        }
    }

    public void dangKy(PhienKhach p) { watchers.addIfAbsent(p); }
    public void huyDangKy(PhienKhach p) { watchers.remove(p); }
    public void ketThucPhien(PhienKhach p) { watchers.remove(p); clients.remove(p); }

    public void phatBang() {
        synchronized (broadcastLock) {
            for (PhienKhach p : watchers) if (!p.guiBang()) watchers.remove(p);
        }
    }

    @Override public void close() throws IOException {
        chay = false;
        if (server != null) server.close();
        for (PhienKhach p : clients) p.dong();
        pool.shutdownNow();
        luu();
    }

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 5000;
        MayChuBXH mayChu = new MayChuBXH();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try { mayChu.close(); } catch (IOException e) { System.err.println(e.getMessage()); }
        }));
        mayChu.batDau(port);
    }
}
