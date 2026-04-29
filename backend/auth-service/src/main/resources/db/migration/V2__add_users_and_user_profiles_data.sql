INSERT INTO users (user_profile_id, username, password, email, user_status, role, created_at, updated_at, version)
VALUES
    (1, 'admin123',    '$2a$12$g1tds1iuZBAVRqZN7DUfRuj5/dBTW.yyBxN3VMSkh6SmlqL333kBS', 'admin123@nexorabank.com',    'ACTIVE', 'ADMIN',    GETDATE(), GETDATE(), 0),
    (2, 'staff123',    '$2a$12$U7hnrtnqHLRfhdNABDZQJenM59hqd0GumzG.XvRxV2I0XMa9VzdC6', 'staff123@nexorabank.com',    'ACTIVE', 'STAFF',    GETDATE(), GETDATE(), 0),
    (3, 'customer123', '$2a$12$GkCnLDdrxtPK0Unz6S1Geusia4uWHeQNIGjDuc8polFfVxjV9OAai', 'customer001@nexorabank.com', 'ACTIVE', 'CUSTOMER', GETDATE(), GETDATE(), 0),
    (4, 'customer456', '$2a$12$GkCnLDdrxtPK0Unz6S1Geusia4uWHeQNIGjDuc8polFfVxjV9OAai', 'customer002@nexorabank.com', 'ACTIVE', 'CUSTOMER', GETDATE(), GETDATE(), 0),
    (5, 'customer789', '$2a$12$GkCnLDdrxtPK0Unz6S1Geusia4uWHeQNIGjDuc8polFfVxjV9OAai', 'customer003@nexorabank.com', 'ACTIVE', 'CUSTOMER', GETDATE(), GETDATE(), 0);