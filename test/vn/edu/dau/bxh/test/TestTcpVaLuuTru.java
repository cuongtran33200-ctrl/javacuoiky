package vn.edu.dau.bxh.test;

import vn.edu.dau.bxh.server.MayChuBXH;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TestTcpVaLuuTru {
    public static void main(String[] args) throws Exception {
        Path dataDir = Files.createTempDirectory("bxh-test-");
        int port;
        try (ServerSocket unused = new ServerSocket(0)) { port = unused.getLocalPort(); }
        MayChuBXH server = new MayChuBXH(dataDir);
        Thread serverThread = new Thread(() -> {
            try { server.batDau(port); }
            catch (Exception e) { throw new RuntimeException(e); }
        });
        serverThread.setDaemon(true);
        serverThread.start();

        try {
            try (Client watcher = connect(port)) {
                watcher.send("WATCH");
                require(watcher.read().equals("OK WATCH"), "watch handshake");
                require(watcher.read().equals("STANDINGS 0"), "initial snapshot");
                require(watcher.read().equals("."), "initial snapshot terminator");

                try (Client referee = connect(port)) {
                    referee.send("TEAM A Alpha"); require(referee.read().equals("OK TEAM A"), "register A");
                    referee.send("TEAM B Beta"); require(referee.read().equals("OK TEAM B"), "register B");
                    referee.send("SUBMIT A B 2 1"); require(referee.read().equals("OK RESULT"), "submit result");

                    List<String> update = watcher.readFrame();
                    require(update.get(0).startsWith("STANDINGS 2"), "watcher received standings update");
                    require(update.stream().anyMatch(s -> s.contains("\tA\tAlpha\t1\t1\t0\t0\t2\t1\t1\t3")), "winner row contents");

                    referee.send("SUBMIT B A 1 2");
                    require(referee.read().startsWith("ERR "), "duplicate fixture rejected");
                    referee.send("SUBMIT A B -1 2");
                    require(referee.read().startsWith("ERR "), "negative score rejected");
                    referee.send("NOT_A_COMMAND");
                    require(referee.read().equals("ERR Unknown command"), "unknown command rejected");
                    referee.send("EXPORT");
                    require(referee.read().startsWith("OK EXPORTED "), "export command");
                    require(Files.exists(dataDir.resolve("bang-xep-hang.csv")), "export file created");
                }
            }
        } finally {
            server.close();
            serverThread.join(3000);
        }

        MayChuBXH reloaded = new MayChuBXH(dataDir);
        try {
            require(reloaded.bang().cacDoi().size() == 2, "teams restored");
            require(reloaded.bang().cacTran().size() == 1, "match restored");
            require(Files.readString(dataDir.resolve("bang-xep-hang.csv")).contains("A,\"Alpha\""), "export content");
        } finally {
            reloaded.close();
            try (var paths = Files.walk(dataDir)) {
                for (Path path : paths.sorted(java.util.Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
            }
        }
        System.out.println("TestTcpVaLuuTru: PASS");
    }

    private static void require(boolean condition, String label) { if (!condition) throw new AssertionError(label); }
    private static Client connect(int port) throws Exception {
        for (int i = 0; i < 30; i++) {
            try { return new Client(new Socket("127.0.0.1", port)); }
            catch (java.net.ConnectException e) { Thread.sleep(50); }
        }
        throw new AssertionError("server did not start");
    }

    private static final class Client implements AutoCloseable {
        private final Socket socket;
        private final BufferedReader in;
        private final PrintWriter out;
        Client(Socket socket) throws Exception {
            this.socket = socket;
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
        }
        void send(String line) { out.println(line); }
        String read() throws Exception {
            socket.setSoTimeout(3000);
            String line = in.readLine();
            if (line == null) throw new AssertionError("unexpected end of stream");
            return line;
        }
        List<String> readFrame() throws Exception {
            List<String> lines = new ArrayList<>();
            String line;
            do { line = read(); lines.add(line); } while (!line.equals("."));
            return lines;
        }
        public void close() throws Exception { socket.close(); }
    }
}
