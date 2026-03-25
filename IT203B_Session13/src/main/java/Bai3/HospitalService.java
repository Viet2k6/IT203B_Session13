package Bai3;

import common.DBContext;
import java.sql.*;

public class HospitalService {
    public void xuatVienVaThanhToan(int maBenhNhan, double tienVienPhi) {
        Connection conn = null;
        try {
            conn = DBContext.getConnection();
            conn.setAutoCommit(false);

            String sqlSelect = "SELECT balance FROM Patient WHERE patient_id = ?";
            PreparedStatement psSelect = conn.prepareStatement(sqlSelect);
            psSelect.setInt(1, maBenhNhan);
            ResultSet rs = psSelect.executeQuery();
            if (!rs.next()) {
                throw new Exception("Không tìm thấy bệnh nhân");
            }
            double balance = rs.getDouble("balance");

            // Bẫy 1: Kiểm tra thiếu tiền
            if (balance < tienVienPhi) {
                throw new Exception("Không đủ tiền để thanh toán");
            }


            String sqlUpdateBalance = "UPDATE Patient SET balance = balance - ? WHERE patient_id = ?";
            PreparedStatement ps1 = conn.prepareStatement(sqlUpdateBalance);
            ps1.setDouble(1, tienVienPhi);
            ps1.setInt(2, maBenhNhan);
            int rows1 = ps1.executeUpdate();


            String sqlUpdateBed = "UPDATE Bed SET status = 'TRONG' WHERE patient_id = ?";
            PreparedStatement ps2 = conn.prepareStatement(sqlUpdateBed);
            ps2.setInt(1, maBenhNhan);
            int rows2 = ps2.executeUpdate();

            String sqlUpdatePatient = "UPDATE Patient SET status = 'DA_XUAT_VIEN' WHERE patient_id = ?";
            PreparedStatement ps3 = conn.prepareStatement(sqlUpdatePatient);
            ps3.setInt(1, maBenhNhan);
            int rows3 = ps3.executeUpdate();


            // Bẫy 2: Kiểm tra row affected
            if (rows1 == 0 || rows2 == 0 || rows3 == 0) {
                throw new Exception("Cập nhật thất bại.");
            }
            conn.commit();
            System.out.println("Xuất viện và thanh toán thành công!");

        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}

//1. Phân tích
//Bài toán gồm 3 thao tác: trừ tiền, giải phóng giường, cập nhật trạng thái bệnh nhân.
//Yêu cầu: phải thực hiện trong cùng một transaction (All or Nothing).
//Input:
//  maBenhNhan, tienVienPhi
//Output:
//  Thành công: thông báo OK
//  Thất bại: báo lỗi và rollback dữ liệu

//2. Giải pháp
//Dùng Transaction:
//- Tắt autoCommit
//- Commit khi thành công
//- Rollback khi lỗi
//Bẫy 1 (thiếu tiền):
//- Kiểm tra số dư trước khi trừ
//- Nếu không đủ,throw Exception
//Bẫy 2 (row = 0):
//- Sau UPDATE, nếu không có dòng nào bị ảnh hưởng,throw Exception


//3. Luồng xử lý
//SELECT số dư → kiểm tra
//UPDATE trừ tiền → UPDATE giường → UPDATE bệnh nhân
//Nếu OK → commit
//Nếu lỗi → rollback