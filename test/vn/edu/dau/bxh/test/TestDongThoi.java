package vn.edu.dau.bxh.test; // package chua cac chuong trinh kiem thu

import vn.edu.dau.bxh.core.BangXepHang; // lop can kiem thu tinh an toan luong
import vn.edu.dau.bxh.model.Tran; // kieu tran dau

import java.util.ArrayList; // danh sach cap dau va future
import java.util.List; // giao dien danh sach
import java.util.concurrent.ExecutorService; // pool luong
import java.util.concurrent.Executors; // tao pool luong
import java.util.concurrent.Future; // ket qua cua tac vu bat dong bo

/**
 * Do bang xep hang khi nhieu trong tai gui ket qua cung luc.
 * In so do: so tran, so tran thang/hoa, tong ban thang, thoi gian, va kiem tra
 * cac tong thuc can bang de phat hien mat tran hoac race condition.
 */
public class TestDongThoi { // kiem thu dong thoi

    public static void main(String[] args) throws Exception { // chay kiem thu
        int writers = 8, matchesEach = 100; // 8 luong, moi luong gui 100 tran
        int total = writers * matchesEach; // tong so tran can gui
        BangXepHang table = new BangXepHang(); // bang xep hang dung chung

        int teamCount = 42; // tao 42 doi
        for (int i = 0; i < teamCount; i++) table.themDoi("T" + i, "Team " + i); // dang ky tung doi
        List<String[]> pairs = new ArrayList<>(); // danh sach cap dau khac nhau
        for (int a = 0; a < teamCount; a++) { // chon doi thu nhat
            for (int b = a + 1; b < teamCount; b++) pairs.add(new String[]{"T" + a, "T" + b}); // chon doi thu hai, tranh lap cap
        } // ket thuc sinh cap
        if (pairs.size() < total) throw new AssertionError("not enough distinct fixtures"); // phai du cap cho tong so tran

        ExecutorService pool = Executors.newFixedThreadPool(writers); // pool dung so luong writer
        List<Future<?>> tasks = new ArrayList<>(); // giu future de cho cac tac vu
        long batDau = System.nanoTime(); // moc thoi gian bat dau
        for (int i = 0; i < writers; i++) { // tao tung tac vu ghi
            final int writer = i; // bien final de dung trong lambda
            tasks.add(pool.submit(() -> { // gui tac vu vao pool
                for (int j = 0; j < matchesEach; j++) { // moi writer gui 100 tran
                    int index = writer * matchesEach + j; // chi so cap dau duy nhat
                    String[] pair = pairs.get(index); // lay cap dau tuong ung
                    try {
                        table.themTran(new Tran(pair[0], pair[1], index % 4, (index / 4) % 3)); // ti so sinh de khac nhau
                    } catch (Exception e) { // bat loi de dua ra ngoai qua Future
                        throw new RuntimeException(e); // boc lai thanh runtime
                    } // ket thuc bat loi
                } // ket thuc vong gui tran
            })); // ket thuc tac vu
        } // ket thuc tao tac vu
        for (Future<?> task : tasks) task.get(); // cho tat ca tac vu hoan tat, nem loi neu co
        pool.shutdown(); // dong pool
        long miliGiay = (System.nanoTime() - batDau) / 1_000_000; // tinh thoi gian chay bang ms

        if (table.cacTran().size() != total) throw new AssertionError("lost updates"); // khong duoc mat tran

        int tranThang = 0, tranHoa = 0, banThang = 0; // bo dem thang, hoa, ban thang
        for (Tran tran : table.cacTran()) { // duyet lai toan bo tran da luu
            banThang += tran.banNha() + tran.banKhach(); // cong tong ban thang
            if (tran.hoa()) tranHoa++; // dem tran hoa
            else tranThang++; // dem tran co ket qua thang
        } // ket thuc duyet
        int appearances = table.tinhBang().stream().mapToInt(row -> row.soTran()).sum(); // tong so lan ra san theo bang
        if (appearances != total * 2) throw new AssertionError("incorrect totals"); // moi tran phai dem cho hai doi
        if (tranThang + tranHoa != total) throw new AssertionError("status totals mismatch"); // thang + hoa phai bang tong

        System.out.printf("TestDongThoi: PASS (%d matches, %d wins, %d draws, %d goals, %d ms)%n", // in ket qua do
                total, tranThang, tranHoa, banThang, miliGiay); // cac so lieu do duoc
    } // ket thuc main
} // ket thuc TestDongThoi
