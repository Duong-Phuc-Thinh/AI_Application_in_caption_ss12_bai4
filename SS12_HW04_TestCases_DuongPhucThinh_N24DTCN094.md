# SS12_HW04_TestCases_NguyenLeVu_N24DTCN094

# Bảng danh sách Test Case - API Đăng ký mở tài khoản eKYC

API kiểm thử:

```http
POST /api/v1/accounts/register
```

Request body:

```json
{
  "fullName": "Nguyen Van A",
  "phone": "0901234567",
  "email": "vana@example.com",
  "citizenId": "012345678901"
}
```

Response mong đợi khi thành công:

```json
{
  "accountId": 1,
  "accountNumber": "881234567890",
  "status": "PENDING"
}
```

---

## 1. Test Case tổng hợp

| Test Case ID | Nhóm test | Mục tiêu kiểm thử | Input fullName | Input phone | Input email | Input citizenId | Preconditions | Expected Result | Priority |
|---|---|---|---|---|---|---|---|---|---|
| TC-EKYC-001 | Positive | Đăng ký thành công với dữ liệu hợp lệ | Nguyen Van An | 0901234567 | an.nguyen@example.com | 012345678901 | Chưa tồn tại phone/email/citizenId | HTTP 201, trả accountId, accountNumber, status=PENDING | High |
| TC-EKYC-002 | Positive | Đăng ký thành công với họ tên có dấu tiếng Việt | Trần Thị Bích Ngọc | 0912345678 | ngoc.tran@example.com | 012345678902 | Dữ liệu chưa tồn tại | HTTP 201, tạo hồ sơ thành công | High |
| TC-EKYC-003 | Positive | Đăng ký thành công với email chữ hoa/thường | Le Minh Hoang | 0931234567 | Hoang.LE@example.com | 012345678903 | Dữ liệu chưa tồn tại | HTTP 201, email được xử lý hợp lệ | Medium |
| TC-EKYC-004 | Positive | Đăng ký thành công với số điện thoại đầu số +84 | Pham Thanh Ha | +84901234567 | ha.pham@example.com | 012345678904 | Dữ liệu chưa tồn tại | HTTP 201, tạo hồ sơ thành công | Medium |
| TC-EKYC-005 | Negative | fullName rỗng |  | 0901234567 | test@example.com | 012345678905 | Không có | HTTP 400, lỗi fullName must not be blank | High |
| TC-EKYC-006 | Negative | fullName chỉ chứa khoảng trắng |    | 0901234567 | test@example.com | 012345678906 | Không có | HTTP 400, lỗi validation fullName | High |
| TC-EKYC-007 | Negative | phone rỗng | Nguyen Van A |  | test@example.com | 012345678907 | Không có | HTTP 400, lỗi phone must not be blank | High |
| TC-EKYC-008 | Negative | phone sai định dạng do chứa chữ | Nguyen Van A | 09012abc67 | test@example.com | 012345678908 | Không có | HTTP 400, lỗi Phone number is invalid | High |
| TC-EKYC-009 | Negative | phone quá ngắn | Nguyen Van A | 090123456 | test@example.com | 012345678909 | Không có | HTTP 400, lỗi Phone number is invalid | High |
| TC-EKYC-010 | Negative | phone quá dài | Nguyen Van A | 090123456789 | test@example.com | 012345678910 | Không có | HTTP 400, lỗi Phone number is invalid | Medium |
| TC-EKYC-011 | Negative | email rỗng | Nguyen Van A | 0901234567 |  | 012345678911 | Không có | HTTP 400, lỗi Email must not be blank | High |
| TC-EKYC-012 | Negative | email sai định dạng thiếu @ | Nguyen Van A | 0901234567 | testexample.com | 012345678912 | Không có | HTTP 400, lỗi Email format is invalid | High |
| TC-EKYC-013 | Negative | email sai định dạng thiếu domain | Nguyen Van A | 0901234567 | test@ | 012345678913 | Không có | HTTP 400, lỗi Email format is invalid | High |
| TC-EKYC-014 | Negative | citizenId rỗng | Nguyen Van A | 0901234567 | test@example.com |  | Không có | HTTP 400, lỗi Citizen ID must not be blank | High |
| TC-EKYC-015 | Boundary | citizenId chỉ có 11 số | Nguyen Van A | 0901234567 | test@example.com | 01234567891 | Không có | HTTP 400, lỗi citizenId phải đúng 12 số | High |
| TC-EKYC-016 | Boundary | citizenId đúng 12 số | Nguyen Van A | 0901234567 | test@example.com | 012345678914 | Chưa tồn tại | HTTP 201, tạo hồ sơ thành công | High |
| TC-EKYC-017 | Boundary | citizenId có 13 số | Nguyen Van A | 0901234567 | test@example.com | 0123456789145 | Không có | HTTP 400, lỗi citizenId phải đúng 12 số | High |
| TC-EKYC-018 | Negative | citizenId chứa chữ cái | Nguyen Van A | 0901234567 | test@example.com | 01234abc8901 | Không có | HTTP 400, lỗi citizenId không hợp lệ | High |
| TC-EKYC-019 | Negative | citizenId chứa ký tự đặc biệt | Nguyen Van A | 0901234567 | test@example.com | 01234567@901 | Không có | HTTP 400, lỗi citizenId không hợp lệ | High |
| TC-EKYC-020 | Negative | Trùng citizenId | Nguyen Van B | 0919999999 | b.nguyen@example.com | 012345678901 | citizenId đã tồn tại | HTTP 409, lỗi Citizen ID already exists | High |
| TC-EKYC-021 | Negative | Trùng phone | Nguyen Van C | 0901234567 | c.nguyen@example.com | 012345678920 | phone đã tồn tại | HTTP 409, lỗi Phone number already exists | High |
| TC-EKYC-022 | Negative | Trùng email | Nguyen Van D | 0909999999 | an.nguyen@example.com | 012345678921 | email đã tồn tại | HTTP 409, lỗi Email already exists | High |
| TC-EKYC-023 | Boundary | fullName rất dài | Nguyễn Văn A Nguyễn Văn A Nguyễn Văn A Nguyễn Văn A Nguyễn Văn A | 0901234567 | longname@example.com | 012345678922 | Nếu hệ thống giới hạn chiều dài tên | HTTP 201 hoặc HTTP 400 tùy rule length | Medium |
| TC-EKYC-024 | Negative | Request thiếu toàn bộ body | null | null | null | null | Không có body | HTTP 400 Bad Request | High |
| TC-EKYC-025 | Negative | Request có thêm field không dùng | Nguyen Van A | 0901234567 | extra@example.com | 012345678923 | JSON có extra field | Hệ thống bỏ qua field dư hoặc trả lỗi tùy cấu hình | Low |

---

## 2. Nhóm test cần ưu tiên trước khi bàn giao Front-end

- TC-EKYC-001: Đăng ký thành công.
- TC-EKYC-005: fullName rỗng.
- TC-EKYC-008: phone sai định dạng.
- TC-EKYC-012: email sai định dạng.
- TC-EKYC-015/016/017: citizenId 11/12/13 số.
- TC-EKYC-020/021/022: kiểm tra dữ liệu trùng lặp.
