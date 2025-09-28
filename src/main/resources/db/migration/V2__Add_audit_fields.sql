-- V3__Add_audit_fields.sql

-- Add created_by and updated_by fields to users table
ALTER TABLE users 
ADD COLUMN created_by BIGINT,
ADD COLUMN updated_by BIGINT,
ADD CONSTRAINT fk_users_created_by FOREIGN KEY (created_by) REFERENCES users(id),
ADD CONSTRAINT fk_users_updated_by FOREIGN KEY (updated_by) REFERENCES users(id);

-- Add created_by and updated_by fields to roles table
ALTER TABLE roles 
ADD COLUMN created_by BIGINT,
ADD COLUMN updated_by BIGINT,
ADD CONSTRAINT fk_roles_created_by FOREIGN KEY (created_by) REFERENCES users(id),
ADD CONSTRAINT fk_roles_updated_by FOREIGN KEY (updated_by) REFERENCES users(id);

-- Add created_by field to permissions table
ALTER TABLE permissions 
ADD COLUMN created_by BIGINT,
ADD CONSTRAINT fk_permissions_created_by FOREIGN KEY (created_by) REFERENCES users(id);
