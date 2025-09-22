-- Database migration script
-- Fix student table structure issues

-- Create student table if not exists
CREATE TABLE IF NOT EXISTS `student` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'Primary key ID',
    `user_id` bigint NOT NULL COMMENT 'Associated user ID',
    `name` varchar(100) NOT NULL COMMENT 'Student name',
    `gender` varchar(10) DEFAULT NULL COMMENT 'Gender',
    `nationality` varchar(50) DEFAULT NULL COMMENT 'Nationality',
    `email` varchar(100) DEFAULT NULL COMMENT 'Email',
    `phone` varchar(20) DEFAULT NULL COMMENT 'Phone number',
    `school` varchar(200) DEFAULT NULL COMMENT 'School',
    `enrollment_year` int DEFAULT NULL COMMENT 'Enrollment year',
    `graduation_year` int DEFAULT NULL COMMENT 'Graduation year',
    `education_level` varchar(20) DEFAULT NULL COMMENT 'Education level',
    `major` varchar(100) DEFAULT NULL COMMENT 'Major',
    `chinese_level` varchar(20) DEFAULT NULL COMMENT 'Chinese level',
    `career_goal` text COMMENT 'Career goal',
    `expected_salary` varchar(50) DEFAULT NULL COMMENT 'Expected salary',
    `skills` text COMMENT 'Skills',
    `resume_url` varchar(500) DEFAULT NULL COMMENT 'Resume URL',
    `status` varchar(20) DEFAULT 'DRAFT' COMMENT 'Resume status',
    `review_notes` text COMMENT 'Review notes',
    `reviewed_by` bigint DEFAULT NULL COMMENT 'Reviewed by',
    `reviewed_at` datetime DEFAULT NULL COMMENT 'Reviewed at',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    `create_by` bigint DEFAULT NULL COMMENT 'Created by',
    `update_by` bigint DEFAULT NULL COMMENT 'Updated by',
    `is_deleted` tinyint NOT NULL DEFAULT '0' COMMENT 'Is deleted (0-not deleted, 1-deleted)',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_school` (`school`),
    KEY `idx_major` (`major`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Student information table';

-- Add user_id field if student table exists but missing this field
-- Note: This will fail if column already exists, which is expected
ALTER TABLE `student` 
ADD COLUMN `user_id` bigint NOT NULL COMMENT 'Associated user ID' AFTER `id`;

ALTER TABLE `student` 
ADD UNIQUE KEY `uk_user_id` (`user_id`);

-- Insert test data
INSERT IGNORE INTO `student` (
    `user_id`, `name`, `gender`, `nationality`, `email`, `phone`, 
    `school`, `enrollment_year`, `graduation_year`, `education_level`, 
    `major`, `chinese_level`, `career_goal`, `expected_salary`, 
    `skills`, `status`, `create_time`, `update_time`, `create_by`, `update_by`
) VALUES 
(
    6, 'Zhang San', 'MALE', 'China', 'zhangsan@indochina.edu', '13400134000',
    'Peking University', 2020, 2024, 'BACHELOR', 'Computer Science', 'NATIVE',
    'Hope to develop in software development and become an excellent full-stack engineer', '8000-12000',
    'Java, Python, JavaScript, React, Spring Boot', 'APPROVED', 
    NOW(), NOW(), 1, 1
),
(
    7, 'Budi Santoso', 'MALE', 'Indonesia', 'budi@indochina.edu', '13500135000',
    'Universitas Indonesia', 2019, 2023, 'BACHELOR', 'International Business', 'INTERMEDIATE',
    'Hope to work in business development in multinational companies', '6000-10000',
    'Business negotiation, Market analysis, Cross-cultural communication, English, Chinese', 'APPROVED',
    NOW(), NOW(), 1, 1
);

-- Verify data insertion
SELECT COUNT(*) as student_count FROM student;
SELECT * FROM student LIMIT 5;