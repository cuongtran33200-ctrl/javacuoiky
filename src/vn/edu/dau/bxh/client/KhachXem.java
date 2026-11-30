package vn.edu.dau.bxh.client;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class KhachXem {
    public static void main(String[] args) throws IOException {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 5000;
        try (Socket socket = new Socket(host, port);
             var in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             var out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             var console = new Scanner(System.in, StandardCharsets.UTF_8)) {
            out.println("WATCH");
            Thread reader = new Thread(() -> { try { String s; while ((s = in.readLine()) != null) System.out.println(s); }
                catch (IOException e) { System.err.println(e.getMessage()); } });
            reader.start();
            while (console.hasNextLine()) if (console.nextLine().equalsIgnoreCase("QUIT")) break;
        }
    }
}
