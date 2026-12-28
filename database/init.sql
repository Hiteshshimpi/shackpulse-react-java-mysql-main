-- Creates the shackpulse database and the shackpulse user (run once, from the project folder):
--   sudo mysql < database/init.sql
-- Tables are created by the backend (Hibernate ddl-auto=update) on first start.
CREATE DATABASE IF NOT EXISTS shackpulse;
CREATE USER IF NOT EXISTS 'shackpulse'@'%' IDENTIFIED BY 'shackpulse123';
GRANT ALL PRIVILEGES ON shackpulse.* TO 'shackpulse'@'%';
FLUSH PRIVILEGES;
