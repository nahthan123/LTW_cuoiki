USE [UniversityDB];
GO

/* ------------------------------------------------------------
   PREPARE REFERENCE TABLES (if missing)
------------------------------------------------------------ */
IF OBJECT_ID('dbo.users', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.users (
        id UNIQUEIDENTIFIER NOT NULL PRIMARY KEY,
        username VARCHAR(50) NOT NULL UNIQUE,
        password VARCHAR(255) NOT NULL,
        status VARCHAR(20) NULL
    );
END;
GO

IF OBJECT_ID('dbo.departments', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.departments (
        id UNIQUEIDENTIFIER NOT NULL PRIMARY KEY,
        code VARCHAR(20) NULL,
        name NVARCHAR(100) NULL
    );
END;
GO

IF OBJECT_ID('dbo.majors', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.majors (
        id UNIQUEIDENTIFIER NOT NULL PRIMARY KEY,
        major_code VARCHAR(20) NULL,
        major_name NVARCHAR(150) NULL
    );
END;
GO

IF OBJECT_ID('dbo.training_programs', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.training_programs (
        id UNIQUEIDENTIFIER NOT NULL PRIMARY KEY,
        code VARCHAR(20) NULL,
        name NVARCHAR(150) NULL
    );
END;
GO

IF OBJECT_ID('dbo.employees', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.employees (
        id UNIQUEIDENTIFIER NOT NULL PRIMARY KEY,
        code VARCHAR(20) NULL,
        full_name NVARCHAR(100) NULL
    );
END;
GO

/* ------------------------------------------------------------
   STUDENT CLASSES
------------------------------------------------------------ */
IF OBJECT_ID('dbo.student_classes', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.student_classes (
        id UNIQUEIDENTIFIER NOT NULL CONSTRAINT PK_student_classes PRIMARY KEY DEFAULT NEWID(),
        class_code VARCHAR(20) NOT NULL,
        class_name NVARCHAR(100) NOT NULL,
        course_year VARCHAR(20) NULL,
        major_id UNIQUEIDENTIFIER NULL,
        department_id UNIQUEIDENTIFIER NULL,
        advisor_id UNIQUEIDENTIFIER NULL,
        created_at DATETIME2 NULL DEFAULT SYSDATETIME(),
        updated_at DATETIME2 NULL DEFAULT SYSDATETIME(),
        created_by UNIQUEIDENTIFIER NULL,
        updated_by UNIQUEIDENTIFIER NULL,
        deleted_at DATETIME2 NULL,
        deleted_by UNIQUEIDENTIFIER NULL,
        is_active BIT NOT NULL DEFAULT 1
    );
END;
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'UQ_student_classes_class_code' AND object_id = OBJECT_ID('dbo.student_classes'))
BEGIN
    CREATE UNIQUE INDEX UQ_student_classes_class_code ON dbo.student_classes(class_code);
END;
GO

/* ------------------------------------------------------------
   STUDENTS
------------------------------------------------------------ */
IF OBJECT_ID('dbo.students', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.students (
        id UNIQUEIDENTIFIER NOT NULL CONSTRAINT PK_students PRIMARY KEY DEFAULT NEWID(),
        user_id UNIQUEIDENTIFIER NULL,
        student_code VARCHAR(20) NOT NULL,
        full_name NVARCHAR(100) NOT NULL,
        date_of_birth DATE NULL,
        gender NVARCHAR(10) NULL,
        personal_identification_number VARCHAR(20) NULL,
        date_of_issue DATE NULL,
        card_place NVARCHAR(100) NULL,
        address NVARCHAR(300) NULL,
        current_address NVARCHAR(300) NULL,
        department_id UNIQUEIDENTIFIER NULL,
        major_id UNIQUEIDENTIFIER NULL,
        program_id UNIQUEIDENTIFIER NULL,
        status UNIQUEIDENTIFIER NULL,
        class_id UNIQUEIDENTIFIER NULL,
        admission_year INT NULL,
        created_at DATETIME2 NULL DEFAULT SYSDATETIME(),
        updated_at DATETIME2 NULL DEFAULT SYSDATETIME(),
        created_by UNIQUEIDENTIFIER NULL,
        updated_by UNIQUEIDENTIFIER NULL,
        deleted_at DATETIME2 NULL,
        deleted_by UNIQUEIDENTIFIER NULL,
        is_active BIT NOT NULL DEFAULT 1
    );
END;
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'UQ_students_student_code' AND object_id = OBJECT_ID('dbo.students'))
BEGIN
    CREATE UNIQUE INDEX UQ_students_student_code ON dbo.students(student_code);
END;
GO

/* ------------------------------------------------------------
   STUDENT STATUS
------------------------------------------------------------ */
IF OBJECT_ID('dbo.student_status', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.student_status (
        id UNIQUEIDENTIFIER NOT NULL CONSTRAINT PK_student_status PRIMARY KEY DEFAULT NEWID(),
        student_id UNIQUEIDENTIFIER NOT NULL,
        status_code NVARCHAR(50) NOT NULL,
        status_name NVARCHAR(100) NOT NULL,
        start_date DATE NULL,
        end_date DATE NULL,
        description NVARCHAR(255) NULL,
        reason NVARCHAR(255) NULL,
        created_at DATETIME2 NULL DEFAULT SYSDATETIME(),
        updated_at DATETIME2 NULL DEFAULT SYSDATETIME(),
        created_by UNIQUEIDENTIFIER NULL,
        updated_by UNIQUEIDENTIFIER NULL,
        deleted_at DATETIME2 NULL,
        deleted_by UNIQUEIDENTIFIER NULL,
        is_active BIT NOT NULL DEFAULT 1
    );
END;
GO

/* ------------------------------------------------------------
   FOREIGN KEYS
------------------------------------------------------------ */
IF OBJECT_ID('dbo.FK_students_users', 'F') IS NULL
BEGIN
    ALTER TABLE dbo.students WITH CHECK
    ADD CONSTRAINT FK_students_users FOREIGN KEY (user_id) REFERENCES dbo.users(id);
END;
GO

IF OBJECT_ID('dbo.FK_students_departments', 'F') IS NULL AND OBJECT_ID('dbo.departments', 'U') IS NOT NULL
BEGIN
    ALTER TABLE dbo.students WITH CHECK
    ADD CONSTRAINT FK_students_departments FOREIGN KEY (department_id) REFERENCES dbo.departments(id);
END;
GO

IF OBJECT_ID('dbo.FK_students_majors', 'F') IS NULL AND OBJECT_ID('dbo.majors', 'U') IS NOT NULL
BEGIN
    ALTER TABLE dbo.students WITH CHECK
    ADD CONSTRAINT FK_students_majors FOREIGN KEY (major_id) REFERENCES dbo.majors(id);
END;
GO

IF OBJECT_ID('dbo.FK_students_programs', 'F') IS NULL AND OBJECT_ID('dbo.training_programs', 'U') IS NOT NULL
BEGIN
    ALTER TABLE dbo.students WITH CHECK
    ADD CONSTRAINT FK_students_programs FOREIGN KEY (program_id) REFERENCES dbo.training_programs(id);
END;
GO

IF OBJECT_ID('dbo.FK_students_student_classes', 'F') IS NULL
BEGIN
    ALTER TABLE dbo.students WITH CHECK
    ADD CONSTRAINT FK_students_student_classes FOREIGN KEY (class_id) REFERENCES dbo.student_classes(id);
END;
GO

IF OBJECT_ID('dbo.FK_student_status_students', 'F') IS NULL
BEGIN
    ALTER TABLE dbo.student_status WITH CHECK
    ADD CONSTRAINT FK_student_status_students FOREIGN KEY (student_id) REFERENCES dbo.students(id);
END;
GO

IF OBJECT_ID('dbo.FK_student_classes_majors', 'F') IS NULL AND OBJECT_ID('dbo.majors', 'U') IS NOT NULL
BEGIN
    ALTER TABLE dbo.student_classes WITH CHECK
    ADD CONSTRAINT FK_student_classes_majors FOREIGN KEY (major_id) REFERENCES dbo.majors(id);
END;
GO

IF OBJECT_ID('dbo.FK_student_classes_departments', 'F') IS NULL AND OBJECT_ID('dbo.departments', 'U') IS NOT NULL
BEGIN
    ALTER TABLE dbo.student_classes WITH CHECK
    ADD CONSTRAINT FK_student_classes_departments FOREIGN KEY (department_id) REFERENCES dbo.departments(id);
END;
GO

IF OBJECT_ID('dbo.FK_student_classes_advisors', 'F') IS NULL AND OBJECT_ID('dbo.employees', 'U') IS NOT NULL
BEGIN
    ALTER TABLE dbo.student_classes WITH CHECK
    ADD CONSTRAINT FK_student_classes_advisors FOREIGN KEY (advisor_id) REFERENCES dbo.employees(id);
END;
GO

/* ------------------------------------------------------------
   SAMPLE DATA
------------------------------------------------------------ */
DECLARE @U1 UNIQUEIDENTIFIER = 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1';
DECLARE @U2 UNIQUEIDENTIFIER = 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2';
DECLARE @D1 UNIQUEIDENTIFIER = 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb1';
DECLARE @D2 UNIQUEIDENTIFIER = 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb2';
DECLARE @M1 UNIQUEIDENTIFIER = 'cccccccc-cccc-cccc-cccc-ccccccccccc1';
DECLARE @M2 UNIQUEIDENTIFIER = 'cccccccc-cccc-cccc-cccc-ccccccccccc2';
DECLARE @P1 UNIQUEIDENTIFIER = 'dddddddd-dddd-dddd-dddd-ddddddddddd1';
DECLARE @E1 UNIQUEIDENTIFIER = 'eeeeeeee-eeee-eeee-eeee-eeeeeeeeeee1';
DECLARE @C1 UNIQUEIDENTIFIER = 'f1111111-1111-1111-1111-111111111111';
DECLARE @C2 UNIQUEIDENTIFIER = 'f2222222-2222-2222-2222-222222222222';
DECLARE @S1 UNIQUEIDENTIFIER = 'a1111111-1111-1111-1111-111111111111';
DECLARE @S2 UNIQUEIDENTIFIER = 'a2222222-2222-2222-2222-222222222222';

IF NOT EXISTS (SELECT 1 FROM dbo.users WHERE id = @U1)
INSERT INTO dbo.users(id, username, password, status) VALUES
(@U1, 'student01', '123123', 'ACTIVE');

IF NOT EXISTS (SELECT 1 FROM dbo.users WHERE id = @U2)
INSERT INTO dbo.users(id, username, password, status) VALUES
(@U2, 'student02', '123123', 'ACTIVE');

IF NOT EXISTS (SELECT 1 FROM dbo.departments WHERE id = @D1)
INSERT INTO dbo.departments(id, code, name) VALUES
(@D1, 'CNTT', N'Khoa Công ngh? thông tin');

IF NOT EXISTS (SELECT 1 FROM dbo.departments WHERE id = @D2)
INSERT INTO dbo.departments(id, code, name) VALUES
(@D2, 'QTKD', N'Khoa Qu?n tr? kinh doanh');

IF NOT EXISTS (SELECT 1 FROM dbo.majors WHERE id = @M1)
INSERT INTO dbo.majors(id, major_code, major_name) VALUES
(@M1, 'CNTT', N'Công ngh? thông tin');

IF NOT EXISTS (SELECT 1 FROM dbo.majors WHERE id = @M2)
INSERT INTO dbo.majors(id, major_code, major_name) VALUES
(@M2, 'QTKD', N'Qu?n tr? kinh doanh');

IF NOT EXISTS (SELECT 1 FROM dbo.training_programs WHERE id = @P1)
INSERT INTO dbo.training_programs(id, code, name) VALUES
(@P1, 'CQ', N'Chính quy');

IF NOT EXISTS (SELECT 1 FROM dbo.employees WHERE id = @E1)
INSERT INTO dbo.employees(id, code, full_name) VALUES
(@E1, 'GV001', N'Nguy?n Văn C? v?n');

IF NOT EXISTS (SELECT 1 FROM dbo.student_classes WHERE id = @C1)
INSERT INTO dbo.student_classes(id, class_code, class_name, course_year, major_id, department_id, advisor_id, is_active)
VALUES (@C1, 'CNTT-K20A', N'L?p CNTT K20A', '2020', @M1, @D1, @E1, 1);

IF NOT EXISTS (SELECT 1 FROM dbo.student_classes WHERE id = @C2)
INSERT INTO dbo.student_classes(id, class_code, class_name, course_year, major_id, department_id, advisor_id, is_active)
VALUES (@C2, 'QTKD-K21A', N'L?p QTKD K21A', '2021', @M2, @D2, @E1, 1);

IF NOT EXISTS (SELECT 1 FROM dbo.students WHERE id = @S1)
INSERT INTO dbo.students(id, user_id, student_code, full_name, date_of_birth, gender, personal_identification_number, date_of_issue, card_place,
    address, current_address, department_id, major_id, program_id, class_id, admission_year, is_active)
VALUES (@S1, @U1, 'SV001', N'Nguy?n Văn An', '2004-05-10', N'NAM', '001204000001', '2022-06-15', N'C?c CSQLHC',
    N'C?u Gi?y, Hà N?i', N'KTX A', @D1, @M1, @P1, @C1, 2022, 1);

IF NOT EXISTS (SELECT 1 FROM dbo.students WHERE id = @S2)
INSERT INTO dbo.students(id, user_id, student_code, full_name, date_of_birth, gender, personal_identification_number, date_of_issue, card_place,
    address, current_address, department_id, major_id, program_id, class_id, admission_year, is_active)
VALUES (@S2, @U2, 'SV002', N'Tr?n Th? B?nh', '2003-08-21', N'NU', '001203000002', '2021-07-20', N'C?c CSQLHC',
    N'H?i Châu, Đà N?ng', N'Thanh Khê, Đà N?ng', @D2, @M2, @P1, @C2, 2021, 1);

IF NOT EXISTS (SELECT 1 FROM dbo.student_status WHERE status_code = N'DANG_HOC' AND student_id = @S1)
INSERT INTO dbo.student_status(id, student_id, status_code, status_name, start_date, end_date, description, reason, is_active)
VALUES (NEWID(), @S1, N'DANG_HOC', N'Đang h?c', '2022-09-01', NULL, N'Tr?ng thái m?c đ?nh', N'Nh?p h?c đúng h?n', 1);

IF NOT EXISTS (SELECT 1 FROM dbo.student_status WHERE status_code = N'BAO_LUU' AND student_id = @S2)
INSERT INTO dbo.student_status(id, student_id, status_code, status_name, start_date, end_date, description, reason, is_active)
VALUES (NEWID(), @S2, N'BAO_LUU', N'B?o lưu', '2025-01-15', '2025-12-31', N'B?o lưu 2 h?c k?', N'L? do s?c kh?e', 1);
GO

