package Bai1;
import common.DBContext;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class capPhatThuoc {
    public void capPhatThuoc(int medicineId, int patientId) {
        Connection conn = null;
        try {
            conn = DBContext.getConnection();
            conn.setAutoCommit(false);

            String sqlUpdate = "UPDATE Medicine_Inventory SET quantity = quantity - 1 WHERE medicine_id = ?";
            PreparedStatement ps1 = conn.prepareStatement(sqlUpdate);
            ps1.setInt(1, medicineId);
            ps1.executeUpdate();

            int x = 10 / 0;

            String sqlInsert = "INSERT INTO Prescription_History (patient_id, medicine_id, date) VALUES (?, ?, NOW())";
            PreparedStatement ps2 = conn.prepareStatement(sqlInsert);
            ps2.setInt(1, patientId);
            ps2.setInt(2, medicineId);
            ps2.executeUpdate();
            conn.commit();
            System.out.println("Cấp phát thuốc thành công!");
        } catch (Exception e) {
            System.out.println("Có lỗi xảy ra: " + e.getMessage());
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
//Trong JDBC, mặc định Connection có autoCommit = true.
//Điều này khiến mỗi câu lệnh SQL được thực thi sẽ tự động lưu ngay vào database.
//Trong đoạn code:
//- ps1.executeUpdate() (trừ thuốc) được thực hiện, dữ liệu bị commit ngay.
//- Sau đó xảy ra lỗi, chương trình bị gián đoạn.
//- Câu lệnh insert lịch sử không được chạy.
//=> Kết quả:
//- Kho thuốc đã bị trừ.
//- Không có bản ghi lịch sử tương ứng.

//Nguyên nhân:
//- Hai thao tác không nằm trong cùng một transaction.
//- Không có cơ chế rollback khi xảy ra lỗi.
