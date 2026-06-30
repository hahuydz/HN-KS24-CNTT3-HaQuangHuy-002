# HACKATHON MÔN AI APPLICATION IN ACTION - ĐỀ 002

## Thông tin sinh viên

- Họ tên: Hà Quang Huy
- Lớp: HN-K24-CNTT3
- Mã đề: 002
- Repository: `HN-K24-CNTT3_HaQuangHuy_002`

---

## 1. Mục tiêu kỹ thuật

Bài làm tập trung vào 3 mục tiêu chính:

1. Tái cấu trúc hệ thống tính phí và thanh toán phòng khám để dễ mở rộng, tuân thủ **Open/Closed Principle**.
2. Phân tích và sửa lỗi bảo mật JWT khiến hệ thống trả **HTTP 500** khi token sai định dạng.
3. Phân tích hệ thống **Rikkei Care**, đề xuất Tech Stack, xác định Entity và thiết kế ERD.

---

## 2. Phần 1 - Tái cấu trúc ClinicBillingService

### 2.1 Vấn đề của code cũ

Code cũ dùng nhiều câu lệnh `if/else` để xử lý:

- Loại bảo hiểm: `BHYT`, `BaoViet`, ...
- Cổng thanh toán: `VNPay`, `Cash`, ...
- Hình thức thông báo: SMS.

Điều này làm hệ thống vi phạm **Open/Closed Principle** vì mỗi lần thêm loại bảo hiểm hoặc cổng thanh toán mới, lập trình viên phải sửa trực tiếp vào hàm tính toán cốt lõi.

Ngoài ra, một hàm đang đảm nhiệm quá nhiều trách nhiệm:

- Kiểm tra bệnh nhân.
- Tính phí khám.
- Áp dụng bảo hiểm.
- Gọi cổng thanh toán.
- Gửi thông báo.

Điều này làm code khó bảo trì, khó test và dễ phát sinh lỗi khi mở rộng.

### 2.2 Giải pháp

Em sử dụng **Strategy Pattern** để tách các phần dễ thay đổi ra khỏi luồng xử lý chính:

- `InsurancePolicy`: xử lý chính sách bảo hiểm.
- `PaymentGateway`: xử lý cổng thanh toán.
- `NotificationSender`: xử lý hình thức gửi thông báo.

Sau khi refactor, `ClinicBillingService` chỉ giữ workflow chính:

```text
validate bệnh nhân -> tính tổng phí -> áp dụng bảo hiểm -> tạo hóa đơn -> thanh toán -> gửi thông báo
```

Code chính:

```java
public Invoice calculateAndPay(
        Patient patient,
        VisitRecord visit,
        InsurancePolicy insurancePolicy,
        PaymentGateway paymentGateway
) {
    if (!patient.isActive()) {
        throw new IllegalStateException("Patient record locked");
    }

    double totalFee = visit.getBaseFee();
    for (ServiceItem item : visit.getExtraServices()) {
        totalFee += item.getFee();
    }

    double finalFee = insurancePolicy.apply(totalFee);
    Invoice invoice = new Invoice(patient, finalFee, "PAID");

    paymentGateway.pay(invoice);
    notificationSender.send(patient, invoice);

    return invoice;
}
```

### 2.3 Khả năng mở rộng

Nếu muốn thêm bảo hiểm mới, chỉ cần tạo class mới implements `InsurancePolicy`.

Ví dụ:

```java
public class ManulifeInsurancePolicy implements InsurancePolicy {
    @Override
    public double apply(double totalFee) {
        return totalFee * 0.7;
    }

    @Override
    public String getName() {
        return "Manulife";
    }
}
```

Nếu muốn thêm cổng thanh toán mới, chỉ cần tạo class mới implements `PaymentGateway`.

Nếu muốn đổi SMS sang Zalo ZNS, chỉ cần thay implementation của `NotificationSender`.

---

## 3. Phần 2 - Debugging JWT Security Filter

### 3.1 Root Cause

Lỗi xảy ra khi hệ thống nhận token sai định dạng. JWT hợp lệ phải có cấu trúc gồm 3 phần:

```text
header.payload.signature
```

Tức là token phải có đúng 2 dấu chấm. Khi token không đúng định dạng, thư viện JJWT ném ra `MalformedJwtException`.

Vì lỗi này xảy ra trong tầng **Security Filter**, trước khi request đi vào Controller, nên nếu không xử lý đúng, server có thể trả về **HTTP 500 Internal Server Error**.

### 3.2 Giải pháp

Em tách trách nhiệm xử lý thành các thành phần:

- `JwtService`: parse và validate token.
- `JwtAuthenticationFilter`: đọc Authorization header và xác thực token.
- `SecurityExceptionHandlerFilter`: bắt lỗi tập trung ở tầng filter.
- `JwtAuthenticationEntryPoint`: chuẩn hóa response khi người dùng chưa xác thực.
- `ErrorResponse`: định dạng JSON lỗi.

Khi token sai định dạng, hệ thống trả về HTTP 401 với JSON thống nhất:

```json
{
  "error": "INVALID_TOKEN",
  "message": "JWT token is invalid or malformed",
  "status": 401,
  "timestamp": "2026-06-30T10:00:00",
  "path": "/api/patients"
}
```

### 3.3 Vì sao `@ControllerAdvice` thường không bắt được lỗi này?

`@ControllerAdvice` thường xử lý lỗi phát sinh trong tầng Controller. Trong khi đó, lỗi JWT xảy ra ở **Security Filter Chain**, tức là trước khi request được chuyển vào Controller. Vì vậy nếu chỉ dùng `@ControllerAdvice`, lỗi từ filter có thể không được bắt và dẫn đến HTTP 500.

### 3.4 Vì sao không chỉ try-catch trong JwtAuthenticationFilter?

Không nên chỉ đặt try-catch trực tiếp trong `JwtAuthenticationFilter` vì:

1. Làm filter bị trộn trách nhiệm xác thực và xử lý lỗi.
2. Vi phạm **Single Responsibility Principle**.
3. Nếu có nhiều filter khác, code xử lý lỗi bị lặp lại.
4. Khó đảm bảo format JSON lỗi đồng nhất toàn hệ thống.

Giải pháp tốt hơn là dùng `SecurityExceptionHandlerFilter` để xử lý exception tập trung.

---

## 4. Phần 3 - Phân tích hệ thống Rikkei Care

### 4.1 Bối cảnh nghiệp vụ

Hệ thống Rikkei Care là nền tảng y tế cho chuỗi phòng khám tư nhân, gồm các nghiệp vụ:

- Có 3 role: Bệnh nhân, Bác sĩ, Quản trị viên.
- Khám tổng quát: 200.000 VNĐ.
- Khám chuyên khoa: cộng thêm 150.000 VNĐ.
- Khám sau 17h hoặc cuối tuần: cộng thêm 30% tổng phí.
- Thành viên Gold: miễn phụ phí ngoài giờ và giảm 10% phí chuyên khoa.
- Bệnh nhân xem số thứ tự gọi khám real-time trên app.

### 4.2 Tech Stack đề xuất

| Thành phần | Công nghệ đề xuất | Lý do |
|---|---|---|
| Backend | Java 17, Spring Boot 3 | Phù hợp hệ thống enterprise, dễ mở rộng |
| Security | Spring Security JWT | Phân quyền Patient, Doctor, Admin |
| Database | MySQL hoặc PostgreSQL | Lưu dữ liệu người dùng, lịch khám, hóa đơn |
| ORM | Spring Data JPA/Hibernate | Giảm code truy vấn thủ công |
| Real-time | WebSocket/STOMP | Cập nhật số thứ tự khám liên tục |
| Cache | Redis | Hỗ trợ tracking queue khi hệ thống lớn |
| Admin Web | ReactJS hoặc Thymeleaf | Quản trị người dùng, bác sĩ, lịch khám |
| Mobile | Flutter hoặc React Native | App cho bệnh nhân |
| API Docs | Swagger/OpenAPI | Dễ test API |
| Deploy | Docker | Dễ triển khai |
| Testing | JUnit5, Mockito | Kiểm thử service và security |

### 4.3 Phản biện Tech Stack

Em đồng ý với Spring Boot vì hệ thống y tế cần backend ổn định, bảo mật và dễ tích hợp database. WebSocket phù hợp với yêu cầu tracking số thứ tự khám real-time.

Redis chưa bắt buộc ở phiên bản MVP nhỏ, nhưng nên chuẩn bị nếu hệ thống mở rộng nhiều chi nhánh. Microservices chưa cần thiết ở giai đoạn đầu vì sẽ làm tăng độ phức tạp vận hành. Hướng phù hợp hơn là **modular monolith**.

### 4.4 Entity Analysis

Các thực thể chính:

1. `User`: lưu tài khoản chung của bệnh nhân, bác sĩ, quản trị viên.
2. `PatientProfile`: lưu thông tin riêng của bệnh nhân.
3. `DoctorProfile`: lưu thông tin riêng của bác sĩ.
4. `Specialty`: lưu chuyên khoa.
5. `Appointment`: lưu lịch hẹn khám.
6. `VisitQueue`: theo dõi số thứ tự khám real-time.
7. `MedicalVisit`: lưu thông tin lượt khám và phí khám.
8. `Invoice`: lưu hóa đơn.
9. `Payment`: lưu giao dịch thanh toán.

### 4.5 ERD

Mã ERD được lưu trong file:

```text
docs/erd_diagram.mmd
```

Ảnh sơ đồ ERD được lưu trong file:

```text
docs/erd_diagram.png
```

---

## 5. Prompt Chain

### Prompt 1

Hãy phân tích vì sao `ClinicBillingService` hiện tại vi phạm Open/Closed Principle và Single Responsibility Principle.

### Prompt 2

Hãy đề xuất kiến trúc refactor `ClinicBillingService` bằng Strategy Pattern, tách riêng bảo hiểm, thanh toán và thông báo.

### Prompt 3

Hãy tạo các model `Patient`, `VisitRecord`, `ServiceItem` và `Invoice` cho hệ thống tính phí phòng khám.

### Prompt 4

Hãy tạo interface `InsurancePolicy` và các class `NoInsurancePolicy`, `BHYTInsurancePolicy`, `BaoVietInsurancePolicy`.

### Prompt 5

Hãy tạo interface `PaymentGateway` và các class `VNPayGateway`, `CashPaymentGateway`.

### Prompt 6

Hãy tạo `NotificationSender`, `SmsNotificationSender`, `ZaloZnsNotificationSender` và `ClinicBillingService` sau refactor.

### Prompt 7

Hãy phân tích root cause lỗi `MalformedJwtException` trong `JwtAuthenticationFilter` khi token sai định dạng.

### Prompt 8

Hãy đề xuất cách xử lý lỗi JWT tập trung ở tầng Security Filter để trả về JSON 401 đồng nhất.

### Prompt 9

Hãy đóng vai System Analyst và đề xuất Tech Stack cho hệ thống Rikkei Care.

### Prompt 10

Hãy phân tích Entity và tạo ERD Mermaid cho hệ thống Rikkei Care.

---

## 6. Phân tích lỗi AI

Ở lần sinh code đầu tiên, AI có xu hướng xử lý lỗi JWT bằng cách đặt try-catch trực tiếp trong `JwtAuthenticationFilter`.

Cách này có thể làm chương trình không crash, nhưng chưa tối ưu về kiến trúc vì filter xác thực bị trộn thêm trách nhiệm xử lý lỗi response. Nếu sau này có nhiều filter khác cũng phát sinh lỗi, mỗi filter lại phải tự viết try-catch và tự format JSON.

Cách khắc phục là tạo `SecurityExceptionHandlerFilter` để bắt lỗi tập trung. Khi JWT sai định dạng, hết hạn hoặc không hợp lệ, filter này trả về HTTP 401 với format JSON thống nhất.

Kết quả là hệ thống không còn trả HTTP 500 cho lỗi token sai định dạng, đồng thời code dễ bảo trì và đúng trách nhiệm hơn.

---

## 7. Hướng dẫn chạy

### Chạy phần 1

Mở class:

```text
src/refactoring/Main.java
```

Chạy trực tiếp bằng IntelliJ để xem demo tính phí, áp dụng bảo hiểm, thanh toán và gửi thông báo.

### Phần 2

Các class trong thư mục `src/security` là code minh họa cho hướng xử lý lỗi JWT trong Spring Security. Khi tích hợp vào project Spring Boot thực tế, token sai định dạng sẽ được trả về HTTP 401 JSON thay vì HTTP 500.

### Phần 3

Mở file:

```text
docs/erd_diagram.mmd
```

Có thể copy nội dung file này vào Mermaid Live Editor để render lại sơ đồ ERD nếu cần.
