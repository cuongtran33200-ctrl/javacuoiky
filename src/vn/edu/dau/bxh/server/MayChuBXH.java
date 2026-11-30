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
    private final LuuTruCsv luuTru = new LuuTruCsv(Path.of("data", "tran-dau.csv"));
    private final Path tepDoi = Path.of("data", "doi.csv");
    private final CopyOnWriteArrayList<PhienKhach> watchers = new CopyOnWriteArrayList<>();
    private final ExecutorService pool = Executors.newCachedThreadPool();
    private final Object broadcastLock = new Object();
    private volatile boolean chay = true;
    private ServerSocket server;

    public MayChuBXH() throws IOException, KetQuaKhongHopLeException {
        for (var d : luuTru.docDoi(tepDoi)) bxh.napDoi(d);
        for (Tran t : luuTru.doc()) bxh.themTran(t);
    }

    public BangXepHang bang() { return bxh; }
    public synchronized void luu() throws IOException { luuTru.ghi(bxh.cacTran()); }
    public synchronized void luuDoi() throws IOException { luuTru.ghiDoi(tepDoi, bxh.cacDoi()); }

    public void batDau(int port) throws IOException {
        server = new ServerSocket(port);
        System.out.println("May chu BXH dang nghe cong " + port);
        while (chay) {
            try {
                Socket client = server.accept();
                pool.execute(new PhienKhach(client, this));
            } catch (IOException e) {
                if (chay) throw e;
            }
        }
    }

    public void dangKy(PhienKhach p) { watchers.addIfAbsent(p); }
    public void huyDangKy(PhienKhach p) { watchers.remove(p); }

    public void phatBang() {
        synchronized (broadcastLock) {
            for (PhienKhach p : watchers) if (!p.guiBang()) watchers.remove(p);
        }
    }

    @Override public void close() throws IOException {
        chay = false;
        if (server != null) server.close();
        for (PhienKhach p : watchers) p.dong();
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
