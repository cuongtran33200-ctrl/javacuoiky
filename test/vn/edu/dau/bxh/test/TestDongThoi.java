package vn.edu.dau.bxh.test;

import vn.edu.dau.bxh.core.BangXepHang;
import vn.edu.dau.bxh.model.Tran;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class TestDongThoi {
    public static void main(String[] args) throws Exception {
        int writers = 8, matchesEach = 100;
        BangXepHang table = new BangXepHang();
        int teamCount = 42;
        for (int i = 0; i < teamCount; i++) table.themDoi("T" + i, "Team " + i);
        List<String[]> pairs = new ArrayList<>();
        for (int a = 0; a < teamCount; a++) for (int b = a + 1; b < teamCount; b++) pairs.add(new String[]{"T" + a, "T" + b});
        ExecutorService pool = Executors.newFixedThreadPool(writers);
        List<Future<?>> tasks = new ArrayList<>();
        for (int i = 0; i < writers; i++) {
            final int writer = i;
            tasks.add(pool.submit(() -> {
                for (int j = 0; j < matchesEach; j++) {
                    try {
                        int index = writer * matchesEach + j;
                        String[] pair = pairs.get(index);
                        table.themTran(new Tran(pair[0], pair[1], index, 0));
                    }
                    catch (Exception e) { throw new RuntimeException(e); }
                }
            }));
        }
        for (Future<?> task : tasks) task.get();
        pool.shutdown();
        if (table.cacTran().size() != writers * matchesEach) throw new AssertionError("lost updates");
        int appearances = table.tinhBang().stream().mapToInt(row -> row.soTran()).sum();
        if (appearances != writers * matchesEach * 2) throw new AssertionError("incorrect totals");
        System.out.println("TestDongThoi: PASS (" + table.cacTran().size() + " matches)");
    }
}
