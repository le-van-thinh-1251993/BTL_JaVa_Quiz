# ỨNG DỤNG TRẮC NGHIỆM OFFLINE BẰNG JAVA

## 📖 Giới thiệu
[cite_start]Đây là ứng dụng desktop được xây dựng nhằm giúp người dùng thực hiện các bài thi trắc nghiệm offline trên máy tính mà không cần kết nối mạng[cite: 4]. [cite_start]Hệ thống hỗ trợ quản lý ngân hàng câu hỏi, tạo bài thi có giới hạn thời gian, tự động chấm điểm và lưu trữ kết quả [cite: 5-8].

## 🚀 Chức năng chính

### 1. Quản lý ngân hàng câu hỏi
- [cite_start]Thêm, sửa, xóa câu hỏi trong cơ sở dữ liệu[cite: 44].
- [cite_start]Import danh sách câu hỏi hàng loạt từ file CSV[cite: 45].
- [cite_start]Dữ liệu câu hỏi gồm: Nội dung, 4 đáp án (A/B/C/D) và đáp án đúng[cite: 46].

### 2. Tạo và làm bài trắc nghiệm
- [cite_start]Người dùng tùy chọn số lượng câu hỏi[cite: 48].
- [cite_start]Hệ thống lấy ngẫu nhiên câu hỏi từ ngân hàng dữ liệu[cite: 49].
- [cite_start]Có đồng hồ đếm ngược (Timer) hiển thị thời gian làm bài[cite: 50].

### 3. Chấm điểm và xem kết quả
- [cite_start]Tự động chấm điểm ngay khi nộp bài hoặc hết giờ[cite: 52].
- [cite_start]Hiển thị số câu đúng trên tổng số câu[cite: 53].
- [cite_start]Cho phép xem lại chi tiết bài làm (đáp án đã chọn vs đáp án đúng)[cite: 54].
- [cite_start]Lưu lịch sử thi vào bảng Kết quả (Tên, điểm, ngày thi)[cite: 55].

### 4. Xuất dữ liệu
- [cite_start]Export danh sách câu hỏi hoặc lịch sử thi ra file CSV[cite: 57].

## 🛠 Công nghệ sử dụng
- [cite_start]**Ngôn ngữ:** Java (JDK 17+)[cite: 10, 13].
- [cite_start]**Giao diện (GUI):** Java Swing[cite: 12].
- [cite_start]**Cơ sở dữ liệu:** SQLite (Lưu trữ file `quiz.db` cục bộ, không cần cài đặt server)[cite: 11].
- [cite_start]**Thư viện:** `sqlite-jdbc`[cite: 13].
- [cite_start]**IDE:** Visual Studio Code[cite: 13].

## 📂 Cấu trúc dự án
[cite_start]Dự án được tổ chức theo mô hình 3 lớp (DAO, Model, UI) [cite: 15-16]:

```text
BTL JAVA/
├── src/
│   ├── dao/                 # Truy cập CSDL
│   │   ├── DBConnection.java
│   │   ├── QuestionDAO.java
│   │   └── ResultDAO.java
│   ├── model/               # Định nghĩa đối tượng
│   │   ├── Question.java
│   │   └── Result.java
│   ├── ui/                  # Giao diện người dùng
│   │   ├── MainMenu.java
│   │   ├── QuizForm.java
│   │   └── ImportForm.java
│   └── Main.java            # Điểm khởi chạy ứng dụng
├── lib/
│   └── sqlite-jdbc-3.45.1.0.jar  # Driver SQLite
├── quiz.db                  # File cơ sở dữ liệu
└── QuizApp.jar              # File thực thi (nếu đã đóng gói)
