package vn.edu.dau.bxh.test;

import vn.edu.dau.bxh.core.BangXepHang;
import vn.edu.dau.bxh.model.Tran;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Do bang xep hang khi nhieu trong tai gui ket qua cung luc.
 * In so do: so tran, so tran thang/hoa, tong ban thang, thoi gian, va kiem tra
 * cac tong thuc can bang de phat hien mat tran hoac race condition.
 */
public class TestDongThoi {

    public static void main(String[] args) throws Exception {
        int writers = 8, matchesEach = 100;
        int total = writers * matchesEach;
        BangXepHang table = new BangXepHang();

        int teamCount = 42;
        for (int i = 0; i < teamCount; i++) table.themDoi("T" + i, "Team " + i);
        List<String[]> pairs = new ArrayList<>();
        for (int a = 0; a < teamCount; a++) {
            for (int b = a + 1; b < teamCount; b++) pairs.add(new String[]{"T" + a, "T" + b});
        }
        if (pairs.size() < total) throw new AssertionError("not enough distinct fixtures");

        ExecutorService pool = Executors.newFixedThreadPool(writers);
        List<Future<?>> tasks = new ArrayList<>();
        long batDau = System.nanoTime();
        for (int i = 0; i < writers; i++) {
            final int writer = i;
            tasks.add(pool.submit(() -> {
                for (int j = 0; j < matchesEach; j++) {
                    int index = writer * matchesEach + j;
                    String[] pair = pairs.get(index);
                    try {
                        table.themTran(new Tran(pair[0], pair[1], index % 4, (index / 4) % 3));
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
            }));
        }
        for (Future<?> task : tasks) task.get();
        pool.shutdown();
        long miliGiay = (System.nanoTime() - batDau) / 1_000_000;

        if (table.cacTran().size() != total) throw new AssertionError("lost updates");

        int tranThang = 0, tranHoa = 0, banThang = 0;
        for (Tran tran : table.cacTran()) {
            banThang += tran.banNha() + tran.banKhach();
            if (tran.hoa()) tranHoa++;
            else tranThang++;
        }
        int appearances = table.tinhBang().stream().mapToInt(row -> row.soTran()).sum();
        if (appearances != total * 2) throw new AssertionError("incorrect totals");
        if (tranThang + tranHoa != total) throw new AssertionError("status totals mismatch");

        System.out.printf("TestDongThoi: PASS (%d matches, %d wins, %d draws, %d goals, %d ms)%n",
                total, tranThang, tranHoa, banThang, miliGiay);
    }
}
