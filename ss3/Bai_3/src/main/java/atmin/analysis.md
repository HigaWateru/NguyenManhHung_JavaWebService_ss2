### 1. Vai trò của HTTP Status Codes trong Robust API
HTTP Status Codes đóng vai trò là "ngôn ngữ chung" giữa Server và Client. Một API vững chắc (Robust) sử dụng Status Code để:
*   **Thông báo trạng thái nhanh:** Client không cần đọc nội dung Body vẫn biết được yêu cầu thành công (2xx), lỗi phía Client (4xx) hay lỗi phía Server (5xx).
*   **Tiêu chuẩn hóa việc xử lý:** Giúp các thư viện phía Client (như Axios, Fetch) tự động kích hoạt các khối lệnh `catch` hoặc `retry` một cách chính xác.

### 2. Tác hại của việc trả về `null` thay vì `ResponseEntity` với `404 NOT_FOUND`
*   **Gây hiểu lầm cho Client:** Nếu Server trả về `null` hoặc `{}` kèm mã `200 OK`, Client sẽ hiểu rằng yêu cầu thành công và tiếp tục truy cập vào các thuộc tính của đối tượng. Điều này dẫn đến lỗi `NullPointerException` hoặc hiển thị dữ liệu trống trên giao diện người dùng.
*   **Khó khăn trong gỡ lỗi:** Client không thể phân biệt được giữa việc "Tìm thấy nhưng dữ liệu rỗng" và "Tài nguyên không hề tồn tại trong hệ thống".
*   **Thiếu chuyên nghiệp:** Trả về `404` giúp Client biết chính xác ID họ gửi lên là sai, từ đó có logic điều hướng hoặc thông báo lỗi phù hợp.

### 3. Tại sao Jackson Dataformat XML là cần thiết cho Content Negotiation?
*   **Cơ chế mặc định:** Spring MVC mặc định sử dụng Jackson để chuyển đổi đối tượng sang JSON. Tuy nhiên, định dạng XML có cấu trúc phức tạp hơn (cần thẻ root, đóng mở thẻ).
*   **Marshalling XML:** Thư viện `jackson-dataformat-xml` cung cấp các `HttpMessageConverter` cần thiết để Spring có thể "dịch" đối tượng Java sang XML dựa trên Header `Accept` của Request. Nếu thiếu thư viện này, dù Client yêu cầu `application/xml`, Server vẫn sẽ trả về JSON hoặc lỗi `406 Not Acceptable`.