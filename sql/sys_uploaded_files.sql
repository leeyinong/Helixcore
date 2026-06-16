CREATE TABLE `sys_uploaded_files` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `file_name` VARCHAR(255),
  `file_path` VARCHAR(255),
  `upload_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `file_type` VARCHAR(255),
);