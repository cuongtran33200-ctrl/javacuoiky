package vn.edu.dau.bxh.client;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class TrongTai {
    public static void main(String[] args) throws IOException {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 5000;
        try (Socket socket = new Socket(host, port);
             var in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             var out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             var console = new Scanner(System.in, StandardCharsets.UTF_8)) {
            while (true) {
                System.out.print("BXH> ");
                if (!console.hasNextLine()) break;
                String cmd = console.nextLine(); out.println(cmd);
                String response;
                while ((response = in.readLine()) != null) {
                    System.out.println(response);
                    if (response.equals(".") || response.startsWith("OK ") || response.startsWith("ERR ") || response.equals("BYE")) break;
                }
                if (cmd.equalsIgnoreCase("QUIT")) break;
            }
        }
    }
}
