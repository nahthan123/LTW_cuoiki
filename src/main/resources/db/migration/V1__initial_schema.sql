-- Flyway initial schema for Student Management (SQL Server)
SET NOCOUNT ON;

BEGIN TRANSACTION;

-- student_classes
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[student_classes]') AND type in (N'U'))
BEGIN
CREATE TABLE dbo.student_classes (
    id uniqueidentifier NOT NULL CONSTRAINT PK_student_classes PRIMARY KEY DEFAULT NEWID(),
    class_code nvarchar(100) NOT NULL,
    class_name nvarchar(255) NULL,
    course_year nvarchar(50) NULL,
    department_id uniqueidentifier NULL,
    major_id uniqueidentifier NULL,
    advisor_id uniqueidentifier NULL,
    is_active bit NOT NULL DEFAULT 1,
    created_at datetime2 NOT NULL DEFAULT SYSUTCDATETIME(),
    updated_at datetime2 NOT NULL DEFAULT SYSUTCDATETIME()
);
CREATE UNIQUE INDEX UX_student_classes_code ON dbo.student_classes(class_code);
END

-- students
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[students]') AND type in (N'U'))
BEGIN
CREATE TABLE dbo.students (
    id uniqueidentifier NOT NULL CONSTRAINT PK_students PRIMARY KEY DEFAULT NEWID(),
    user_id uniqueidentifier NULL,
    student_code nvarchar(100) NOT NULL,
    full_name nvarchar(255) NULL,
    date_of_birth date NULL,
    gender nvarchar(20) NULL,
    personal_identification_number nvarchar(100) NULL,
    date_of_issue date NULL,
    card_place nvarchar(255) NULL,
    address nvarchar(500) NULL,
    current_address nvarchar(500) NULL,
    department_id uniqueidentifier NULL,
    major_id uniqueidentifier NULL,
    program_id uniqueidentifier NULL,
    class_id uniqueidentifier NULL,
    admission_year int NULL,
    is_active bit NOT NULL DEFAULT 1,
    created_at datetime2 NOT NULL DEFAULT SYSUTCDATETIME(),
    updated_at datetime2 NOT NULL DEFAULT SYSUTCDATETIME(),
    CONSTRAINT FK_students_class FOREIGN KEY (class_id) REFERENCES dbo.student_classes(id)
);
CREATE UNIQUE INDEX UX_students_code ON dbo.students(student_code);
END

-- student_status
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[student_status]') AND type in (N'U'))
BEGIN
CREATE TABLE dbo.student_status (
    id uniqueidentifier NOT NULL CONSTRAINT PK_student_status PRIMARY KEY DEFAULT NEWID(),
    student_id uniqueidentifier NOT NULL,
    status_code nvarchar(100) NULL,
    status_name nvarchar(255) NULL,
    start_date date NULL,
    end_date date NULL,
    description nvarchar(max) NULL,
    reason nvarchar(255) NULL,
    is_active bit NOT NULL DEFAULT 1,
    created_at datetime2 NOT NULL DEFAULT SYSUTCDATETIME(),
    CONSTRAINT FK_status_student FOREIGN KEY (student_id) REFERENCES dbo.students(id)
);
END

-- student_class_sections
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[student_class_sections]') AND type in (N'U'))
BEGIN
CREATE TABLE dbo.student_class_sections (
    id uniqueidentifier NOT NULL CONSTRAINT PK_student_class_sections PRIMARY KEY DEFAULT NEWID(),
    student_id uniqueidentifier NOT NULL,
    student_class_id uniqueidentifier NOT NULL,
    status nvarchar(100) NULL,
    note nvarchar(500) NULL,
    start_date datetime2 NULL,
    end_date datetime2 NULL,
    is_active bit NOT NULL DEFAULT 1,
    created_at datetime2 NOT NULL DEFAULT SYSUTCDATETIME(),
    CONSTRAINT FK_section_student FOREIGN KEY (student_id) REFERENCES dbo.students(id),
    CONSTRAINT FK_section_class FOREIGN KEY (student_class_id) REFERENCES dbo.student_classes(id)
);
END

-- advisor_class_sections
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[advisor_class_sections]') AND type in (N'U'))
BEGIN
CREATE TABLE dbo.advisor_class_sections (
    id uniqueidentifier NOT NULL CONSTRAINT PK_advisor_class_sections PRIMARY KEY DEFAULT NEWID(),
    employee_id uniqueidentifier NOT NULL,
    student_class_id uniqueidentifier NOT NULL,
    start_date datetime2 NULL,
    end_date datetime2 NULL,
    is_active bit NOT NULL DEFAULT 1,
    created_at datetime2 NOT NULL DEFAULT SYSUTCDATETIME(),
    CONSTRAINT FK_advisor_class FOREIGN KEY (student_class_id) REFERENCES dbo.student_classes(id)
);
END

COMMIT TRANSACTION;
GO
