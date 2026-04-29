INSERT INTO user_profiles (given_name, surname, dob, phone, address, gender, created_at, updated_at, version)
VALUES
    (N'A', N'Nguyễn Văn', '1995-01-15', N'0901234567', N'123 Lê Lợi, Q1, TP.HCM',       N'MALE',   GETDATE(), GETDATE(), 0),
    (N'B', N'Trần Thị',   '1992-06-20', N'0912345678', N'456 Nguyễn Huệ, Q1, TP.HCM',   N'FEMALE', GETDATE(), GETDATE(), 0),
    (N'C', N'Lê Văn',     '1990-03-10', N'0923456789', N'789 Hai Bà Trưng, Q3, TP.HCM', N'MALE',   GETDATE(), GETDATE(), 0),
    (N'D', N'Phạm Minh',  '1998-11-05', N'0934567890', N'12 Nguyễn Trãi, Q5, TP.HCM',   N'MALE',   GETDATE(), GETDATE(), 0),
    (N'E', N'Hoàng Anh',  '1996-08-25', N'0945678901', N'88 Cách Mạng Tháng 8, Q10, TP.HCM', N'FEMALE', GETDATE(), GETDATE(), 0);