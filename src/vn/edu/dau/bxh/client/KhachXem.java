package vn.edu.dau.bxh.client; // package chua cac chuong trinh phia may khach

import java.io.*; // cac lop doc/ghi luong va IOException
import java.net.Socket; // ket noi TCP toi may chu
import java.nio.charset.StandardCharsets; // dung UTF-8 de giu dung dau tieng Viet
import java.util.Scanner; // doc lenh tu ban phim

// Khach xem: chi nhan bang xep hang tu may chu, khong gui ket qua
public class KhachXem { // lop chay doc lap cho vai tro khan gia
    public static void main(String[] args) throws IOException { // diem vao cua chuong trinh khach
        String host = args.length > 0 ? args[0] : "127.0.0.1"; // tham so 1 la dia chi may chu, mac dinh localhost
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 5000; // tham so 2 la cong, mac dinh 5000
        try (Socket socket = new Socket(host, port); // mo ket noi TCP, tu dong dong khi ket thuc
             var in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)); // luong doc tu may chu
             var out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true); // luong ghi co auto-flush
             var console = new Scanner(System.in, StandardCharsets.UTF_8)) { // luong doc ban phim
            out.println("WATCH"); // dang ky nhan ban tin bang xep hang
            Thread reader = new Thread(() -> { try { String s; while ((s = in.readLine()) != null) System.out.println(s); } // luong nen in moi dong may chu gui
                catch (IOException e) { System.err.println(e.getMessage()); } }); // in loi ket noi ra stderr
            reader.start(); // khoi dong luong doc nen
            while (console.hasNextLine()) if (console.nextLine().equalsIgnoreCase("QUIT")) break; // go QUIT de thoat
        } // ket thuc try-with-resources, dong ket noi
    } // ket thuc main
} // ket thuc KhachXem
