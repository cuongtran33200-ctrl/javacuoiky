package vn.edu.dau.bxh.client; // package chua cac chuong trinh phia may khach

import java.io.*; // cac lop doc/ghi luong va IOException
import java.net.Socket; // ket noi TCP toi may chu
import java.nio.charset.StandardCharsets; // dung UTF-8 de giu dung dau tieng Viet
import java.util.Scanner; // doc lenh tu ban phim

// Trong tai: gui lenh nhap ket qua va nhan phan hoi tu may chu
public class TrongTai { // lop chay doc lap cho vai tro trong tai
    public static void main(String[] args) throws IOException { // diem vao cua chuong trinh trong tai
        String host = args.length > 0 ? args[0] : "127.0.0.1"; // tham so 1 la dia chi may chu, mac dinh localhost
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 5000; // tham so 2 la cong, mac dinh 5000
        try (Socket socket = new Socket(host, port); // mo ket noi TCP, tu dong dong khi ket thuc
             var in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)); // luong doc phan hoi
             var out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true); // luong gui lenh, auto-flush
             var console = new Scanner(System.in, StandardCharsets.UTF_8)) { // luong doc ban phim
            while (true) { // vong lap nhap lenh cho den khi thoat
                System.out.print("BXH> "); // in dau nhac lenh
                if (!console.hasNextLine()) break; // het input thi thoat
                String cmd = console.nextLine(); out.println(cmd); // doc mot dong va gui nguyen van sang may chu
                String response; // bien giu tung dong phan hoi
                while ((response = in.readLine()) != null) { // doc phan hoi cho den khi het khung
                    System.out.println(response); // hien thi tung dong phan hoi
                    if (response.equals(".") || response.startsWith("OK ") || response.startsWith("ERR ") || response.equals("BYE")) break; // gap dau khung thi dung
                } // ket thuc vong doc phan hoi
                if (cmd.equalsIgnoreCase("QUIT")) break; // lenh QUIT ket thuc chuong trinh
            } // ket thuc vong lap nhap lenh
        } // ket thuc try-with-resources, dong ket noi
    } // ket thuc main
} // ket thuc TrongTai
