CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL,
    description VARCHAR(255)
);

CREATE TABLE permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL,
    description VARCHAR(255)
);

CREATE TABLE users_roles (
    user_id BIGINT,
    role_id BIGINT,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

CREATE TABLE roles_permissions (
    role_id BIGINT,
    permission_id BIGINT,
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
);

CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    username VARCHAR(50) NOT NULL,
    action VARCHAR(255) NOT NULL,
    ip_address VARCHAR(45),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Insert Roles & Permissions & Users
INSERT INTO roles (name, description) VALUES 
('ADMIN', 'System Administrator with full access'),
('DEVOPS', 'DevOps team member with configuration access'),
('VIEWER', 'ReadOnly viewer access');

INSERT INTO permissions (name, description) VALUES
('READ_METRICS', 'View traffic metrics and statistics'),
('READ_RECOMMENDATIONS', 'View optimization recommendations'),
('APPLY_OPTIMIZATIONS', 'Trigger optimization application'),
('MANAGE_USERS', 'Create, update, and delete users');

INSERT INTO roles_permissions (role_id, permission_id) VALUES
((SELECT id FROM roles WHERE name='ADMIN'), (SELECT id FROM permissions WHERE name='READ_METRICS')),
((SELECT id FROM roles WHERE name='ADMIN'), (SELECT id FROM permissions WHERE name='READ_RECOMMENDATIONS')),
((SELECT id FROM roles WHERE name='ADMIN'), (SELECT id FROM permissions WHERE name='APPLY_OPTIMIZATIONS')),
((SELECT id FROM roles WHERE name='ADMIN'), (SELECT id FROM permissions WHERE name='MANAGE_USERS')),
((SELECT id FROM roles WHERE name='DEVOPS'), (SELECT id FROM permissions WHERE name='READ_METRICS')),
((SELECT id FROM roles WHERE name='DEVOPS'), (SELECT id FROM permissions WHERE name='READ_RECOMMENDATIONS')),
((SELECT id FROM roles WHERE name='DEVOPS'), (SELECT id FROM permissions WHERE name='APPLY_OPTIMIZATIONS')),
((SELECT id FROM roles WHERE name='VIEWER'), (SELECT id FROM permissions WHERE name='READ_METRICS')),
((SELECT id FROM roles WHERE name='VIEWER'), (SELECT id FROM permissions WHERE name='READ_RECOMMENDATIONS'));
