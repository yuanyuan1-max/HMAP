-- 删除并创建数据库
DROP DATABASE IF EXISTS HMAP;
CREATE DATABASE HMAP DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE HMAP;

-- 学生表
DROP TABLE IF EXISTS `Student`;
CREATE TABLE `Student` (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '学生ID',
    stdno VARCHAR(50) NOT NULL UNIQUE COMMENT '学号',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名（登录账号）',
    password VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    avatar VARCHAR(255) COMMENT '头像URL',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT='学生表'
DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 团队表
DROP TABLE IF EXISTS `Team`;
CREATE TABLE `Team` (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '团队ID',
    team_name VARCHAR(100) NOT NULL COMMENT '团队名称',
    creator_student_id INT COMMENT '创建者学生ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    student_count INT NOT NULL DEFAULT 0 COMMENT '团队成员数量',
    teacher_count INT NOT NULL DEFAULT 0 COMMENT '指导老师数量',
    project_count INT NOT NULL DEFAULT 0 COMMENT '创建项目数量',
    invite_code VARCHAR(8) UNIQUE COMMENT '邀请码',
    invite_code_expires_at DATETIME COMMENT '邀请码过期时间',
    is_searchable BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否可搜索'
) COMMENT='团队表'
DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 学生-团队关系表（职位）
DROP TABLE IF EXISTS `Team_Member`;
CREATE TABLE `Team_Member` (
    student_id INT NOT NULL COMMENT '学生ID',
    team_id INT NOT NULL COMMENT '团队ID',
    role VARCHAR(50) NOT NULL COMMENT '职位（如队长/组员）',
    PRIMARY KEY (student_id, team_id),
    CONSTRAINT fk_member_student FOREIGN KEY (student_id) REFERENCES Student(id) ON DELETE CASCADE,
    CONSTRAINT fk_member_team FOREIGN KEY (team_id) REFERENCES Team(id) ON DELETE CASCADE
) COMMENT='团队成员表'
DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 项目表
DROP TABLE IF EXISTS `Project`;
CREATE TABLE `Project` (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '项目ID',
    project_name VARCHAR(100) NOT NULL COMMENT '项目名称',
    competition_type VARCHAR(100) NOT NULL COMMENT '比赛类型（如创新大赛、软件竞赛）',
    team_id INT NOT NULL COMMENT '所属团队ID',
    creator_student_id INT COMMENT '创建者学生ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    module_count INT NOT NULL DEFAULT 0 COMMENT '模块数量',
    CONSTRAINT fk_project_team FOREIGN KEY (team_id) REFERENCES Team(id) ON DELETE CASCADE,
    CONSTRAINT fk_project_creator FOREIGN KEY (creator_student_id) REFERENCES Student(id) ON DELETE SET NULL
) COMMENT='项目表'
DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 模块表
DROP TABLE IF EXISTS `Module`;
CREATE TABLE `Module` (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '模块ID',
    module_name VARCHAR(100) NOT NULL COMMENT '模块名称',
    project_id INT NOT NULL COMMENT '所属项目ID',
    responsible_student_id INT COMMENT '负责学生ID',
    module_content LONGTEXT COMMENT '模块内容',
    role VARCHAR(50) COMMENT '模块对应的角色',
    is_template_generated BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否已生成模板',
    template_id INT COMMENT '使用的模板ID',
    description TEXT COMMENT '模块描述',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME COMMENT '更新时间',
    CONSTRAINT fk_module_project FOREIGN KEY (project_id) REFERENCES Project(id) ON DELETE CASCADE,
    CONSTRAINT fk_module_student FOREIGN KEY (responsible_student_id) REFERENCES Student(id) ON DELETE SET NULL
) COMMENT='模块表'
DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 老师表
DROP TABLE IF EXISTS `Teacher`;
CREATE TABLE `Teacher` (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '教师ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名（工号或登录账号）',
    password VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
    teacher_no VARCHAR(50) NOT NULL UNIQUE COMMENT '工号',
    name VARCHAR(50) NOT NULL COMMENT '教师姓名',
    avatar VARCHAR(255) COMMENT '头像URL',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT='教师表'
DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 老师-团队关系表
DROP TABLE IF EXISTS `Teacher_Team`;
CREATE TABLE `Teacher_Team` (
    teacher_id INT NOT NULL COMMENT '教师ID',
    team_id INT NOT NULL COMMENT '团队ID',
    PRIMARY KEY (teacher_id, team_id),
    CONSTRAINT fk_tt_teacher FOREIGN KEY (teacher_id) REFERENCES Teacher(id) ON DELETE CASCADE,
    CONSTRAINT fk_tt_team FOREIGN KEY (team_id) REFERENCES Team(id) ON DELETE CASCADE
) COMMENT='教师-团队关系表'
DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 评论表
DROP TABLE IF EXISTS `Comment`;
CREATE TABLE `Comment` (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '评论ID',
    teacher_id INT NOT NULL COMMENT '教师ID',
    project_id INT NULL COMMENT '项目ID（可为空，表示评论模块）',
    module_id INT NULL COMMENT '模块ID（可为空，表示评论项目）',
    content TEXT NOT NULL COMMENT '评论内容',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    CONSTRAINT fk_comment_teacher FOREIGN KEY (teacher_id) REFERENCES Teacher(id) ON DELETE CASCADE,
    CONSTRAINT fk_comment_project FOREIGN KEY (project_id) REFERENCES Project(id) ON DELETE CASCADE,
    CONSTRAINT fk_comment_module FOREIGN KEY (module_id) REFERENCES Module(id) ON DELETE CASCADE
) COMMENT='评论表'
DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 团队加入申请表
DROP TABLE IF EXISTS `team_join_request`;
CREATE TABLE `team_join_request` (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '申请ID',
    team_id INT NOT NULL COMMENT '团队ID',
    student_id INT NOT NULL COMMENT '学生ID',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '申请状态：PENDING/APPROVED/REJECTED',
    request_message VARCHAR(500) COMMENT '申请理由',
    response_message VARCHAR(500) COMMENT '审核回复',
    requested_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    responded_at DATETIME COMMENT '审核时间',
    responder_id INT COMMENT '审核人ID',
    INDEX idx_team_id (team_id),
    INDEX idx_student_id (student_id),
    INDEX idx_status (status),
    INDEX idx_requested_at (requested_at),
    CONSTRAINT fk_join_request_team FOREIGN KEY (team_id) REFERENCES Team(id) ON DELETE CASCADE,
    CONSTRAINT fk_join_request_student FOREIGN KEY (student_id) REFERENCES Student(id) ON DELETE CASCADE
) COMMENT='团队加入申请表'
DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 模块模板表
DROP TABLE IF EXISTS `module_template`;
CREATE TABLE `module_template` (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '模板ID',
    template_name VARCHAR(100) NOT NULL COMMENT '模板名称',
    role VARCHAR(50) NOT NULL COMMENT '角色',
    template_content TEXT COMMENT '模板内容',
    description VARCHAR(500) COMMENT '模板描述',
    is_active BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME COMMENT '更新时间',
    INDEX idx_role (role),
    INDEX idx_is_active (is_active)
) COMMENT='模块模板表'
DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 模块整合表
DROP TABLE IF EXISTS `module_integration`;
CREATE TABLE `module_integration` (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '整合ID',
    project_id INT NOT NULL COMMENT '项目ID',
    integration_name VARCHAR(100) NOT NULL COMMENT '整合名称',
    integration_content LONGTEXT COMMENT '整合内容',
    integrated_modules TEXT COMMENT '已整合的模块ID列表',
    creator_id INT NOT NULL COMMENT '创建者ID',
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' COMMENT '状态',
    version INT NOT NULL DEFAULT 1 COMMENT '版本号',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME COMMENT '更新时间',
    INDEX idx_project_id (project_id),
    INDEX idx_creator_id (creator_id),
    INDEX idx_status (status),
    CONSTRAINT fk_integration_project FOREIGN KEY (project_id) REFERENCES Project(id) ON DELETE CASCADE
) COMMENT='模块整合表'
DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;


-- 项目文件表
DROP TABLE IF EXISTS `Project_File`;
CREATE TABLE `Project_File` (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '文件ID',
    file_name VARCHAR(255) NOT NULL COMMENT '文件名',
    original_name VARCHAR(255) NOT NULL COMMENT '原始文件名',
    file_path VARCHAR(500) NOT NULL COMMENT '文件路径',
    file_size BIGINT NOT NULL COMMENT '文件大小',
    file_type VARCHAR(100) COMMENT '文件类型',
    module_id INT COMMENT '模块ID',
    project_id INT COMMENT '项目ID',
    uploader_id INT NOT NULL COMMENT '上传者ID',
    uploader_type VARCHAR(20) NOT NULL COMMENT '上传者类型',
    description TEXT COMMENT '文件描述',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_module_id (module_id),
    INDEX idx_project_id (project_id),
    INDEX idx_uploader_id (uploader_id),
    CONSTRAINT fk_file_module FOREIGN KEY (module_id) REFERENCES Module(id) ON DELETE CASCADE,
    CONSTRAINT fk_file_project FOREIGN KEY (project_id) REFERENCES Project(id) ON DELETE CASCADE
) COMMENT='项目文件表'
DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 题目模块表
DROP TABLE IF EXISTS `Question_Module`;
CREATE TABLE `Question_Module` (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '模块ID',
    module_name VARCHAR(100) NOT NULL COMMENT '模块名称',
    module_order INT NOT NULL COMMENT '模块顺序',
    description TEXT COMMENT '模块描述',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT='题目模块表'
DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 题目表
DROP TABLE IF EXISTS `Question`;
CREATE TABLE `Question` (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '题目ID',
    module_id INT NOT NULL COMMENT '模块ID',
    title VARCHAR(200) NOT NULL COMMENT '题目标题',
    subtitle VARCHAR(200) COMMENT '副标题',
    question_content TEXT NOT NULL COMMENT '题目内容（JSON格式）',
    question_order INT NOT NULL COMMENT '题目顺序',
    level_number INT NOT NULL COMMENT '关卡编号（1-7）',
    is_required BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否必答',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    CONSTRAINT fk_question_module FOREIGN KEY (module_id) REFERENCES Question_Module(id) ON DELETE CASCADE
) COMMENT='题目表'
DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 学生答题记录表
DROP TABLE IF EXISTS `Student_Answer`;
CREATE TABLE `Student_Answer` (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '答题记录ID',
    student_id INT NOT NULL COMMENT '学生ID',
    question_id INT NOT NULL COMMENT '题目ID',
    answer_content TEXT COMMENT '答案内容（JSON格式）',
    answer_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '答题时间',
    CONSTRAINT fk_answer_student FOREIGN KEY (student_id) REFERENCES Student(id) ON DELETE CASCADE,
    CONSTRAINT fk_answer_question FOREIGN KEY (question_id) REFERENCES Question(id) ON DELETE CASCADE,
    UNIQUE KEY uk_student_question (student_id, question_id)
) COMMENT='学生答题记录表'
DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 学生模块完成状态表
DROP TABLE IF EXISTS `Student_Module_Progress`;
CREATE TABLE `Student_Module_Progress` (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '进度ID',
    student_id INT NOT NULL COMMENT '学生ID',
    module_id INT NOT NULL COMMENT '模块ID',
    is_completed BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否完成',
    completed_at DATETIME COMMENT '完成时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    CONSTRAINT fk_progress_student FOREIGN KEY (student_id) REFERENCES Student(id) ON DELETE CASCADE,
    CONSTRAINT fk_progress_module FOREIGN KEY (module_id) REFERENCES Question_Module(id) ON DELETE CASCADE,
    UNIQUE KEY uk_student_module (student_id, module_id)
) COMMENT='学生模块完成状态表'
DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 学生关卡进度表
DROP TABLE IF EXISTS `Student_Level_Progress`;
CREATE TABLE `Student_Level_Progress` (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '进度ID',
    student_id INT NOT NULL COMMENT '学生ID',
    module_id INT NOT NULL COMMENT '模块ID',
    level_number INT NOT NULL COMMENT '关卡编号（1-7）',
    is_completed BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否完成',
    is_unlocked BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否解锁',
    completed_at DATETIME COMMENT '完成时间',
    unlocked_at DATETIME COMMENT '解锁时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    CONSTRAINT fk_level_progress_student FOREIGN KEY (student_id) REFERENCES Student(id) ON DELETE CASCADE,
    CONSTRAINT fk_level_progress_module FOREIGN KEY (module_id) REFERENCES Question_Module(id) ON DELETE CASCADE,
    UNIQUE KEY uk_student_module_level (student_id, module_id, level_number)
) COMMENT='学生关卡进度表'
DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 创建反馈表
CREATE TABLE IF NOT EXISTS feedbacks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type VARCHAR(20) NOT NULL COMMENT '反馈类型：feature, bug, ui, performance, other',
    priority VARCHAR(10) NOT NULL COMMENT '优先级：low, medium, high, urgent',
    title VARCHAR(100) NOT NULL COMMENT '反馈标题',
    description TEXT NOT NULL COMMENT '详细描述',
    contact VARCHAR(50) NOT NULL COMMENT '联系方式',
    user_id BIGINT COMMENT '提交用户ID',
    user_name VARCHAR(50) COMMENT '提交用户名',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    status VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '状态：pending, processing, resolved, closed',
    admin_reply TEXT COMMENT '管理员回复',
    replied_at DATETIME COMMENT '回复时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户反馈表';
