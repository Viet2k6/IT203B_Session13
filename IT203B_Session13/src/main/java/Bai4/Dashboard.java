package Bai4;
import common.DBContext;
import java.sql.*;
import java.util.*;

public class Dashboard {
    public List<BenhNhanDTO> getDashboard() {
        List<BenhNhanDTO> result = new ArrayList<>();
        Map<Integer, BenhNhanDTO> map = new HashMap<>();
        String sql = "SELECT bn.id AS bn_id, bn.name AS bn_name, " + "dv.id AS dv_id, dv.name AS dv_name " + "FROM BenhNhan bn "
                + "LEFT JOIN DichVuSuDung dv ON bn.id = dv.patient_id";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int bnId = rs.getInt("bn_id");
                if (!map.containsKey(bnId)) {
                    BenhNhanDTO bn = new BenhNhanDTO();
                    bn.setId(bnId);
                    bn.setName(rs.getString("bn_name"));
                    bn.setDsDichVu(new ArrayList<>());
                    map.put(bnId, bn);
                }

                // Bẫy 2: xử lý bệnh nhân không có dịch vụ
                int dvId = rs.getInt("dv_id");
                if (!rs.wasNull()) {
                    DichVu dv = new DichVu();
                    dv.setId(dvId);
                    dv.setName(rs.getString("dv_name"));

                    map.get(bnId).getDsDichVu().add(dv);
                }
            }
            result.addAll(map.values());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }
}

//1. Phân tích
//Input:
// Không có tham số, dữ liệu lấy từ database
//Output:
// List<BenhNhanDTO>, mỗi bệnh nhân có danh sách dịch vụ (List<DichVu>)

//2. Giải pháp
//Cách 1:
// Lấy danh sách bệnh nhân, sau đó mỗi bệnh nhân query thêm dịch vụ
// gây N+1 query, làm hệ thống chậm khi dữ liệu lớn
//Cách 2:
// Dùng 1 query LEFT JOIN để lấy cả bệnh nhân và dịch vụ
// sau đó dùng Map để gom dữ liệu theo mã bệnh nhân
//=> Chọn cách 2 vì:
// Giảm số lượng query (chỉ còn 1) → tăng hiệu năng
// Vẫn hiển thị bệnh nhân chưa có dịch vụ

//3. Luồng xử lý
//Thực thi query LEFT JOIN
//Duyệt ResultSet:
// Nếu chưa có bệnh nhân → tạo mới
// Nếu có dịch vụ → thêm vào danh sách
//Nếu dịch vụ NULL → bỏ qua, danh sách vẫn rỗng
//Trả về List từ Map