INSERT INTO users (user_profile_id, username, password, email, user_status, role, created_at, updated_at, version)
VALUES
    (1, 'customer123', '$2a$12$GkCnLDdrxtPK0Unz6S1Geusia4uWHeQNIGjDuc8polFfVxjV9OAai', 'customer123@nexorabank.com', 'ACTIVE', 'CUSTOMER', GETDATE(), GETDATE(), 0),
    (2, 'staff123',    '$2a$12$U7hnrtnqHLRfhdNABDZQJenM59hqd0GumzG.XvRxV2I0XMa9VzdC6', 'staff123@nexorabank.com',    'ACTIVE', 'STAFF',    GETDATE(), GETDATE(), 0),
    (3, 'admin123',    '$2a$12$g1tds1iuZBAVRqZN7DUfRuj5/dBTW.yyBxN3VMSkh6SmlqL333kBS', 'admin123@nexorabank.com',    'ACTIVE', 'ADMIN',    GETDATE(), GETDATE(), 0);