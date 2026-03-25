package Bai5;

import Bai5.BenhNhanController;
import java.util.Scanner;

public class LeTanView {
    private BenhNhanController controller = new BenhNhanController();
    private Scanner sc = new Scanner(System.in);
    public void showMenu() {
        while (true) {
            System.out.println("\n===== MENU =====");
            System.out.println("1. Xem giường trống");
            System.out.println("2. Tiếp nhận bệnh nhân");
            System.out.println("3. Thoát");
            System.out.print("Chọn chức năng: ");
            int choice = Integer.parseInt(sc.nextLine());
            switch (choice) {
                case 1:
                    controller.xemGiuongTrong();
                    break;
                case 2:
                    tiepNhanBenhNhan();
                    break;
                case 3:
                    System.out.println("Thoát");
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    private void tiepNhanBenhNhan() {
            System.out.print("Tên: ");
            String ten = sc.nextLine();
            System.out.print("Tuổi: ");
            int tuoi = Integer.parseInt(sc.nextLine());
            System.out.print("Mã giường: ");
            int giuong = Integer.parseInt(sc.nextLine());
            System.out.print("Tiền tạm ứng: ");
            double tien = Double.parseDouble(sc.nextLine());
            controller.tiepNhan(ten, tuoi, giuong, tien);
    }
}