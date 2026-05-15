## Phần 1 - Phân tích logic

### 1. Nguyên nhân gốc rễ
Vấn đề cốt lõi khiến các ứng dụng client không thể phân tích dữ liệu nằm ở việc sử dụng phương thức `products.toString()` làm giá trị trả về cho Controller. Điều này tạo ra một chuỗi văn bản không có cấu trúc chuẩn thay vì định dạng dữ liệu trao đổi phổ biến như JSON.

### 2. Chi tiết các sai lệch
*   **Sai lệch về định dạng dữ liệu:**
    *   Trong Java, phương thức `toString()` của một `List` mặc định sẽ trả về một chuỗi ký tự mô tả danh sách, thường có dạng `[Object@mem1, Object@mem2]`.
    *   Đây là định dạng văn bản đặc thù của ngôn ngữ Java, không tuân thủ quy tắc cú pháp của **JSON** (JavaScript Object Notation). Do đó, các thiết bị di động (Android/iOS) hoặc ứng dụng Web (React/Angular) không thể hiểu và phân tách thành các đối tượng `Product`.

*   **Sai lệch về cơ chế xử lý của Spring Framework:**
    *   Mặc dù lớp được đánh dấu bằng `@RestController`, nhưng do kiểu trả về của phương thức `getHotProducts` được khai báo là `String`, Spring sẽ hiểu rằng lập trình viên muốn trả về một chuỗi văn bản thuần túy (Plain Text).
    *   Vì là `String`, Spring sẽ bỏ qua bước **Marshalling** (quá trình tự động chuyển đổi đối tượng Java sang JSON/XML thông qua thư viện Jackson).
    *   Kết quả là nội dung được ghi trực tiếp vào **HTTP Response Body** mà không qua bất kỳ bộ lọc cấu trúc nào.

### 3. Kết luận
Client nhận được một chuỗi ký tự "lạ" không có cấu trúc rõ ràng. Khi tiến hành phân tích cú pháp (parse), các thư viện ở phía client sẽ báo lỗi vì nội dung nhận được không phải là một mảng đối tượng JSON hợp lệ.