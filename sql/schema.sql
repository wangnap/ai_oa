CREATE DATABASE IF NOT EXISTS ai_oa
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE ai_oa;

DROP TABLE IF EXISTS rag_knowledge_chunk;
DROP TABLE IF EXISTS rag_knowledge_document;
DROP TABLE IF EXISTS ai_memory_link;
DROP TABLE IF EXISTS ai_memory_note;
DROP TABLE IF EXISTS oa_notice;
DROP TABLE IF EXISTS oa_meeting;
DROP TABLE IF EXISTS oa_attendance_record;
DROP TABLE IF EXISTS oa_task;
DROP TABLE IF EXISTS oa_approval_record;
DROP TABLE IF EXISTS oa_approval_flow_definition;
DROP TABLE IF EXISTS oa_reimbursement;
DROP TABLE IF EXISTS oa_leave_request;
DROP TABLE IF EXISTS sys_role_permission;
DROP TABLE IF EXISTS sys_user_role;
DROP TABLE IF EXISTS sys_permission;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_department;
DROP TABLE IF EXISTS sys_tenant;

CREATE TABLE sys_tenant (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  code VARCHAR(64) NOT NULL UNIQUE,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE sys_department (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  tenant_id BIGINT NOT NULL,
  parent_id BIGINT NULL,
  name VARCHAR(100) NOT NULL,
  manager_user_id BIGINT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_department_tenant (tenant_id),
  INDEX idx_department_parent (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  tenant_id BIGINT NOT NULL,
  department_id BIGINT NOT NULL,
  username VARCHAR(64) NOT NULL UNIQUE,
  password VARCHAR(128) NOT NULL,
  display_name VARCHAR(100) NOT NULL,
  role VARCHAR(40) NOT NULL,
  enabled TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user_tenant (tenant_id),
  INDEX idx_user_department (department_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE sys_role (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  tenant_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  name VARCHAR(100) NOT NULL,
  description VARCHAR(255) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_role_tenant_code (tenant_id, code),
  INDEX idx_role_tenant (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE sys_permission (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(100) NOT NULL UNIQUE,
  name VARCHAR(100) NOT NULL,
  module VARCHAR(64) NOT NULL,
  description VARCHAR(255) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_permission_module (module)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE sys_user_role (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_role (user_id, role_id),
  INDEX idx_user_role_user (user_id),
  INDEX idx_user_role_role (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE sys_role_permission (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  role_id BIGINT NOT NULL,
  permission_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_role_permission (role_id, permission_id),
  INDEX idx_role_permission_role (role_id),
  INDEX idx_role_permission_permission (permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE oa_leave_request (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  tenant_id BIGINT NOT NULL,
  applicant_user_id BIGINT NOT NULL,
  days INT NOT NULL,
  reason VARCHAR(500) NOT NULL,
  status VARCHAR(40) NOT NULL,
  process_instance_id VARCHAR(64) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_leave_tenant (tenant_id),
  INDEX idx_leave_applicant (applicant_user_id),
  INDEX idx_leave_status (status),
  INDEX idx_leave_process_instance (process_instance_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE oa_reimbursement (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  tenant_id BIGINT NOT NULL,
  applicant_user_id BIGINT NOT NULL,
  amount DECIMAL(12,2) NOT NULL,
  expense_type VARCHAR(80) NOT NULL,
  reason VARCHAR(500) NOT NULL,
  status VARCHAR(40) NOT NULL,
  process_instance_id VARCHAR(64) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_reimbursement_tenant (tenant_id),
  INDEX idx_reimbursement_applicant (applicant_user_id),
  INDEX idx_reimbursement_status (status),
  INDEX idx_reimbursement_process_instance (process_instance_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE oa_approval_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  tenant_id BIGINT NOT NULL,
  business_type VARCHAR(40) NOT NULL,
  business_id BIGINT NOT NULL,
  task_id VARCHAR(64) NOT NULL,
  task_name VARCHAR(100) NOT NULL,
  approver_user_id BIGINT NOT NULL,
  action VARCHAR(40) NOT NULL,
  comment VARCHAR(500) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_approval_business (business_type, business_id),
  INDEX idx_approval_approver (approver_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE oa_approval_flow_definition (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  tenant_id BIGINT NOT NULL,
  business_type VARCHAR(40) NOT NULL,
  process_key VARCHAR(100) NOT NULL,
  name VARCHAR(100) NOT NULL,
  version_no INT NOT NULL,
  definition_json TEXT NOT NULL,
  deployment_id VARCHAR(64) NULL,
  active TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_flow_tenant_business (tenant_id, business_type),
  INDEX idx_flow_active (active),
  INDEX idx_flow_process_key (process_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE oa_task (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  tenant_id BIGINT NOT NULL,
  creator_user_id BIGINT NOT NULL,
  title VARCHAR(200) NOT NULL,
  description VARCHAR(1000) NULL,
  assignee VARCHAR(100) NULL,
  due_date DATE NULL,
  status VARCHAR(40) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_task_tenant (tenant_id),
  INDEX idx_task_creator (creator_user_id),
  INDEX idx_task_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE oa_attendance_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  tenant_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  work_date DATE NOT NULL,
  check_in_time DATETIME NULL,
  check_out_time DATETIME NULL,
  status VARCHAR(40) NOT NULL,
  remark VARCHAR(255) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_attendance_user_date (user_id, work_date),
  INDEX idx_attendance_tenant (tenant_id),
  INDEX idx_attendance_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE oa_meeting (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  tenant_id BIGINT NOT NULL,
  creator_user_id BIGINT NOT NULL,
  title VARCHAR(200) NOT NULL,
  description VARCHAR(1000) NULL,
  start_time DATETIME NOT NULL,
  end_time DATETIME NOT NULL,
  location VARCHAR(200) NULL,
  participants VARCHAR(500) NULL,
  status VARCHAR(40) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_meeting_tenant (tenant_id),
  INDEX idx_meeting_creator (creator_user_id),
  INDEX idx_meeting_start_time (start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE oa_notice (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  tenant_id BIGINT NOT NULL,
  publisher_user_id BIGINT NOT NULL,
  title VARCHAR(200) NOT NULL,
  content TEXT NOT NULL,
  scope VARCHAR(100) NOT NULL,
  status VARCHAR(40) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_notice_tenant (tenant_id),
  INDEX idx_notice_status (status),
  INDEX idx_notice_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE rag_knowledge_document (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  tenant_id BIGINT NOT NULL,
  title VARCHAR(200) NOT NULL,
  chunk_count INT NOT NULL DEFAULT 0,
  created_by BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_knowledge_document_tenant (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE rag_knowledge_chunk (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  document_id BIGINT NOT NULL,
  tenant_id BIGINT NOT NULL,
  chunk_no INT NOT NULL,
  content TEXT NOT NULL,
  vector_id VARCHAR(100) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_knowledge_chunk_document (document_id),
  INDEX idx_knowledge_chunk_tenant (tenant_id),
  FULLTEXT INDEX ft_knowledge_chunk_content (content)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ai_memory_note (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  tenant_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  biz_type VARCHAR(40) NOT NULL,
  original_text TEXT NOT NULL,
  summary VARCHAR(500) NOT NULL,
  context_text VARCHAR(1000) NULL,
  keywords VARCHAR(500) NULL,
  tags VARCHAR(500) NULL,
  vector_id VARCHAR(100) NULL,
  confidence DECIMAL(4,2) NOT NULL DEFAULT 0.80,
  status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_memory_note_user_biz (user_id, biz_type),
  INDEX idx_memory_note_tenant (tenant_id),
  INDEX idx_memory_note_status (status),
  INDEX idx_memory_note_updated_at (updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ai_memory_link (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  tenant_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  source_note_id BIGINT NOT NULL,
  target_note_id BIGINT NOT NULL,
  relation_type VARCHAR(40) NOT NULL,
  reason VARCHAR(500) NULL,
  weight DECIMAL(4,2) NOT NULL DEFAULT 0.80,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_memory_link_relation (source_note_id, target_note_id, relation_type),
  INDEX idx_memory_link_user (user_id),
  INDEX idx_memory_link_source (source_note_id),
  INDEX idx_memory_link_target (target_note_id),
  INDEX idx_memory_link_relation_type (relation_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO sys_tenant (id, name, code) VALUES
  (1, '明德科技有限公司', 'demo');

INSERT INTO sys_department (id, tenant_id, parent_id, name, manager_user_id) VALUES
  (1, 1, NULL, '总经办', 1),
  (2, 1, 1, '人力资源部', 2),
  (3, 1, 1, '技术研发部', 6),
  (4, 1, 3, 'AI办公项目组', 3),
  (5, 1, 1, '财务部', 5),
  (6, 1, 1, '产品部', 7),
  (7, 1, 1, '市场运营部', 8),
  (8, 1, 1, '行政部', 2),  (9, 1, 1, '客户成功部', 8);

INSERT INTO sys_user (id, tenant_id, department_id, username, password, display_name, role, enabled) VALUES
  (1, 1, 1, 'admin', '123456', '系统管理员', 'ADMIN', 1),
  (2, 1, 2, 'manager', '123456', '人事经理', 'DEPARTMENT_MANAGER', 1),
  (3, 1, 4, 'employee', '123456', '张三', 'EMPLOYEE', 1),
  (4, 1, 4, 'agent', '123456', 'AI执行助手', 'AI_AGENT', 1),
  (5, 1, 5, 'finance_manager', '123456', '财务负责人', 'DEPARTMENT_MANAGER', 1),
  (6, 1, 3, 'tech_lead', '123456', '技术负责人', 'DEPARTMENT_MANAGER', 1),
  (7, 1, 6, 'product_manager', '123456', '产品经理', 'DEPARTMENT_MANAGER', 1),
  (8, 1, 7, 'ops_manager', '123456', '运营负责人', 'DEPARTMENT_MANAGER', 1),
  (9, 1, 9, 'customer_success', '123456', '客户成功专员', 'EMPLOYEE', 1),
  (10, 1, 8, 'admin_staff', '123456', '行政专员', 'EMPLOYEE', 1);

INSERT INTO sys_role (id, tenant_id, code, name, description) VALUES
  (1, 1, 'ADMIN', '系统管理员', '拥有系统管理、组织管理、权限配置和业务操作权限'),
  (2, 1, 'DEPARTMENT_MANAGER', '部门负责人', '拥有部门审批、任务管理和基础办公权限'),
  (3, 1, 'EMPLOYEE', '普通员工', '拥有基础办公、请假申请、任务和 AI 使用权限'),
  (4, 1, 'AI_AGENT', 'AI执行角色', '供 AI 工具调用业务系统时使用的系统执行角色');

INSERT INTO sys_permission (id, code, name, module, description) VALUES
  (1, 'system:dashboard:view', '查看系统概览', '系统管理', '查看系统首页、运行状态和统计信息'),
  (2, 'org:view', '查看组织架构', '组织管理', '查看企业、部门和用户信息'),
  (3, 'user:create', '新增用户', '权限管理', '创建系统用户并分配部门'),
  (4, 'user:update', '编辑用户', '权限管理', '修改用户姓名、部门、状态和角色'),
  (5, 'user:delete', '删除用户', '权限管理', '删除非内置系统用户'),
  (6, 'user:password:reset', '重置密码', '权限管理', '为用户重置登录密码'),
  (7, 'role:view', '查看角色', '权限管理', '查看角色和角色拥有的权限'),
  (8, 'role:create', '新增角色', '权限管理', '创建新的业务角色'),
  (9, 'role:update', '编辑角色', '权限管理', '修改角色名称、说明和权限'),
  (10, 'role:delete', '删除角色', '权限管理', '删除非内置业务角色'),
  (11, 'role:permission:update', '分配角色权限', '权限管理', '为角色分配或移除权限'),
  (12, 'leave:create', '发起请假', 'OA办公', '创建请假申请并启动审批流程'),
  (13, 'leave:approve', '审批请假', 'OA办公', '处理请假审批待办'),
  (14, 'task:create', '创建任务', 'OA办公', '创建并分配任务'),
  (15, 'task:update', '更新任务', 'OA办公', '修改任务状态、负责人和截止时间'),
  (16, 'reimbursement:create', '发起报销', 'OA办公', '创建报销申请并启动审批流程'),
  (17, 'reimbursement:approve', '审批报销', 'OA办公', '处理报销审批待办'),
  (18, 'attendance:manage', '考勤管理', 'OA办公', '打卡、查看考勤记录和异常处理'),
  (19, 'meeting:manage', '日程会议管理', 'OA办公', '创建会议、查看会议和参会提醒'),
  (20, 'notice:manage', '公告通知管理', 'OA办公', '发布公告、查看公告和通知提醒'),
  (21, 'knowledge:write', '维护知识库', 'AI能力', '上传或写入企业知识文档'),
  (22, 'knowledge:query', '检索知识库', 'AI能力', '通过 RAG 查询企业知识库'),
  (23, 'ai:chat', '使用AI助手', 'AI能力', '使用 AI 办公助手进行问答和业务操作');

INSERT INTO sys_user_role (user_id, role_id) VALUES
  (1, 1),
  (2, 2),
  (3, 3),
  (4, 4),
  (5, 2),
  (6, 2),
  (7, 2),
  (8, 2),
  (9, 3),
  (10, 3);

INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission;

INSERT INTO sys_role_permission (role_id, permission_id) VALUES
  (2, 1), (2, 2), (2, 7), (2, 12), (2, 13), (2, 14), (2, 15), (2, 16), (2, 17), (2, 18), (2, 19), (2, 20), (2, 22), (2, 23),
  (3, 1), (3, 2), (3, 12), (3, 14), (3, 16), (3, 18), (3, 19), (3, 20), (3, 22), (3, 23),
  (4, 12), (4, 14), (4, 16), (4, 18), (4, 19), (4, 20), (4, 21), (4, 22), (4, 23);

INSERT INTO oa_approval_flow_definition (tenant_id, business_type, process_key, name, version_no, definition_json, deployment_id, active) VALUES
  (1, 'LEAVE', 'leaveApproval', '请假审批流', 0,
   '[{"nodeId":"managerApproval","name":"部门负责人审批","assigneeType":"ROLE","assigneeValue":"DEPARTMENT_MANAGER"},{"nodeId":"hrApproval","name":"HR审批","assigneeType":"ROLE","assigneeValue":"DEPARTMENT_MANAGER"}]',
   NULL, 1);

INSERT INTO oa_notice (tenant_id, publisher_user_id, title, content, scope, status) VALUES
  (1, 1, '办公系统试运行通知', 'AI智能办公协同系统进入试运行阶段，请各部门通过系统处理请假、报销、会议和公告事项。', '全员', 'PUBLISHED');

INSERT INTO ai_memory_note (id, tenant_id, user_id, biz_type, original_text, summary, context_text, keywords, tags, confidence, status) VALUES
  (1, 1, 3, 'MEETING', '技术评审会默认安排技术研发部和产品部参加，地点通常为会议室A。', '技术评审会默认参会部门为技术研发部、产品部，默认会议室为会议室A。', '张三使用AI创建技术评审会议时可自动补全参会部门和地点。', '技术评审会,技术研发部,产品部,会议室A', '会议,用户偏好,默认配置', 0.90, 'ACTIVE'),
  (2, 1, 3, 'REIMBURSEMENT', '客户招待费用通常归类为餐饮报销。', '客户招待费用通常应归类为餐饮报销。', '张三描述招待客户产生费用时，AI可默认识别为餐饮报销场景。', '客户招待,餐饮,报销', '报销,费用类型,用户偏好', 0.85, 'ACTIVE');

INSERT INTO ai_memory_link (tenant_id, user_id, source_note_id, target_note_id, relation_type, reason, weight) VALUES
  (1, 3, 1, 2, 'RELATED', '两条记忆都属于张三常用办公协同偏好。', 0.60);
