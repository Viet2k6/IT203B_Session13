package Bai5;

public class Main {
    public static void main(String[] args) {
        LeTanView view = new LeTanView();
        view.showMenu();
    }
}


//1. Phân tích
//Nếu không sử dụng Transaction và Try-Catch, hệ thống dễ gặp lỗi:
//Nhập sai dữ liệu:
//Nhân viên nhập chữ thay vì số sẽ gây lỗi chương trình,dữ liệu không được xử lý đúng.
//Lỗi giữa chừng (Transaction):
//Đã thu tiền nhưng lỗi khi cập nhật giường
//→ bệnh nhân mất tiền nhưng không có giường (dữ liệu sai lệch).
//Giường không hợp lệ:
//Mã giường không tồn tại hoặc đã có người
//→ nếu không kiểm tra row affected → dữ liệu bị sai.
//Lỗi khi tạo bệnh nhân:
//Nếu insert thất bại nhưng vẫn update giường
//→ giường bị chiếm nhưng không có hồ sơ bệnh nhân.

//2. Thiết kế luồng xử lý (Tiếp nhận bệnh nhân)
//B1: Bắt đầu transaction (setAutoCommit(false))
//B2: Thêm bệnh nhân vào bảng BenhNhan
//B3: Cập nhật trạng thái giường
//B4: Ghi nhận tiền tạm ứng vào bảng TaiChinh
//B5: Nếu tất cả thành công thì commit
//B6: Nếu có lỗi thì rollback và thông báo

//3. Cấu trúc Database
//BenhNhan:maBenhNhan (INT, PK, auto increment), hoTen (VARCHAR), tuoi (INT)
//GiuongBenh:maGiuong (VARCHAR, PK), trangThai (VARCHAR)
//TaiChinh:maGiaoDich (INT, PK, auto increment),maBenhNhan (INT),soTienTamUng (DECIMAL)
