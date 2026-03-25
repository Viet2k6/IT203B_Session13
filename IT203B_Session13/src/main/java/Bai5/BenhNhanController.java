package Bai5;

import common.DBContext;
import java.sql.*;

public class BenhNhanController {
    public void tiepNhan(String ten, int tuoi, int giuongId, double tien) {
        Connection conn = null;
        try {
            conn = DBContext.getConnection();
            conn.setAutoCommit(false);

            // Thêm bệnh nhân
            String sql1 = "INSERT INTO Patient(name, age) VALUES (?, ?)";
            PreparedStatement ps1 = conn.prepareStatement(sql1, Statement.RETURN_GENERATED_KEYS);
            ps1.setString(1, ten);
            ps1.setInt(2, tuoi);
            ps1.executeUpdate();
            ResultSet rs = ps1.getGeneratedKeys();
            int patientId = 0;
            if (rs.next()) {
                patientId = rs.getInt(1);
            } else {
                throw new Exception("Không tạo được bệnh nhân");
            }

            // Cập nhật giường
            String sql2 = "UPDATE Bed SET status = 'DA_CO_NGUOI', patient_id = ? WHERE id = ? AND status = 'TRONG'";
            PreparedStatement ps2 = conn.prepareStatement(sql2);
            ps2.setInt(1, patientId);
            ps2.setInt(2, giuongId);
            int row2 = ps2.executeUpdate();
            if (row2 == 0) {
                throw new Exception("Giường không hợp lệ hoặc đã có người");
            }

            // Thu tiền
            String sql3 = "INSERT INTO Finance(patient_id, amount) VALUES (?, ?)";
            PreparedStatement ps3 = conn.prepareStatement(sql3);
            ps3.setInt(1, patientId);
            ps3.setDouble(2, tien);
            ps3.executeUpdate();

            conn.commit();
            System.out.println("Tiếp nhận thành công!");
        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
            try {
                if (conn != null) conn.rollback();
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

    // Xem giường trống
    public void xemGiuongTrong() {
        try (Connection conn = DBContext.getConnection()) {
            String sql = "SELECT * FROM Bed WHERE status = 'TRONG'";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            System.out.println("Danh sách giường trống:");
            while (rs.next()) {
                System.out.println("Giường ID: " + rs.getInt("id"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}