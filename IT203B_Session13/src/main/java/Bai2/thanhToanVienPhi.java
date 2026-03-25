package Bai2;
import common.DBContext;
import java.sql.*;


public class thanhToanVienPhi {
    public void thanhToanVienPhi(int patientId, int invoiceId, double amount) {
        Connection conn = null;
        try {
            conn = DBContext.getConnection();
            conn.setAutoCommit(false);

            String sql1 = "UPDATE Patient_Wallet SET balance = balance - ? WHERE patient_id = ?";
            PreparedStatement ps1 = conn.prepareStatement(sql1);
            ps1.setDouble(1, amount);
            ps1.setInt(2, patientId);
            ps1.executeUpdate();

            String sql2 = "UPDATE Invoicess SET status = 'PAID' WHERE invoice_id = ?";
            PreparedStatement ps2 = conn.prepareStatement(sql2);
            ps2.setInt(1, invoiceId);
            ps2.executeUpdate();

            conn.commit();
            System.out.println("Thanh toán hoàn tất!");

        } catch (SQLException e) {
            System.out.println("Lỗi hệ thống: " + e.getMessage());
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}

//1. Phân tích
//Trong đoạn code, lập trình viên đã tắt autoCommit và sử dụng commit()
//tức là đã bắt đầu sử dụng Transaction
//Tuy nhiên, khi xảy ra lỗi ở bước cập nhật hóa đơn:
//- Chương trình nhảy vào khối catch.
//- Chỉ in lỗi ra bằng System.out.println()
//- Không có rollback() được gọi.

// Kết quả:
//- Giao dịch đang ở trạng thái dở dang (chưa commit, chưa rollback).
//- Kết nối database bị giữ lại, có thể gây lock hoặc chậm hệ thống.

//Nguyên nhân:
//- Thiếu xử lý rollback khi xảy ra lỗi.
//=> Vi phạm nguyên tắc của Transaction:
//Khi có lỗi, phải hủy toàn bộ thay đổi để đưa dữ liệu về trạng thái ban đầu.
//Hành động bắt buộc:
//Gọi conn.rollback() trong khối catch để đảm bảo dữ liệu an toàn.
