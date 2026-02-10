-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(50) PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(20),
    nickname VARCHAR(50),
    avatar VARCHAR(255),
    grade VARCHAR(20),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    account_non_expired BOOLEAN DEFAULT TRUE,
    account_non_locked BOOLEAN DEFAULT TRUE,
    credentials_non_expired BOOLEAN DEFAULT TRUE,
    enabled BOOLEAN DEFAULT TRUE,
    provider VARCHAR(20) DEFAULT 'LOCAL',
    provider_id VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 角色表
CREATE TABLE IF NOT EXISTS roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 权限表
CREATE TABLE IF NOT EXISTS permissions (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    resource VARCHAR(100) NOT NULL,
    action VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS user_roles (
    user_id VARCHAR(50) REFERENCES users(id) ON DELETE CASCADE,
    role_id BIGINT REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS role_permissions (
    role_id BIGINT REFERENCES roles(id) ON DELETE CASCADE,
    permission_id BIGINT REFERENCES permissions(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

-- 初始化角色
INSERT INTO roles (name, description) VALUES 
    ('ADMIN', '系统管理员'),
    ('TEACHER', '教师'),
    ('STUDENT', '学生'),
    ('PARENT', '家长')
ON CONFLICT (name) DO NOTHING;

-- 初始化权限
INSERT INTO permissions (name, resource, action, description) VALUES
    ('user:create', 'user', 'create', '创建用户'),
    ('user:read', 'user', 'read', '查看用户'),
    ('user:update', 'user', 'update', '更新用户'),
    ('user:delete', 'user', 'delete', '删除用户'),
    ('homework:create', 'homework', 'create', '创建作业'),
    ('homework:read', 'homework', 'read', '查看作业'),
    ('homework:update', 'homework', 'update', '更新作业'),
    ('homework:delete', 'homework', 'delete', '删除作业'),
    ('homework:grade', 'homework', 'grade', '批改作业'),
    ('learning_plan:create', 'learning_plan', 'create', '创建学习计划'),
    ('learning_plan:read', 'learning_plan', 'read', '查看学习计划'),
    ('learning_plan:update', 'learning_plan', 'update', '更新学习计划'),
    ('learning_plan:delete', 'learning_plan', 'delete', '删除学习计划'),
    ('ai:use', 'ai', 'use', '使用AI服务')
ON CONFLICT (name) DO NOTHING;

-- 为管理员角色分配所有权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'ADMIN'
ON CONFLICT DO NOTHING;

-- 为教师角色分配权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'TEACHER' 
  AND p.name IN (
    'homework:create', 'homework:read', 'homework:update', 'homework:delete',
    'homework:grade', 'learning_plan:create', 'learning_plan:read',
    'learning_plan:update', 'learning_plan:delete', 'ai:use'
  )
ON CONFLICT DO NOTHING;

-- 为学生角色分配权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'STUDENT'
  AND p.name IN (
    'homework:read', 'homework:update', 'learning_plan:read',
    'learning_plan:update', 'ai:use'
  )
ON CONFLICT DO NOTHING;

-- 为家长角色分配权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'PARENT'
  AND p.name IN (
    'homework:read', 'learning_plan:read'
  )
ON CONFLICT DO NOTHING;

-- 创建默认管理员用户（密码: admin123）
INSERT INTO users (id, username, password, email, nickname, status, enabled)
VALUES (
    'admin',
    'admin',
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EHsM8lE9lBOsl7i',
    'admin@intellitask.com',
    '系统管理员',
    'ACTIVE',
    TRUE
)
ON CONFLICT (username) DO NOTHING;

-- 为管理员分配角色
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.username = 'admin' AND r.name = 'ADMIN'
ON CONFLICT DO NOTHING;
