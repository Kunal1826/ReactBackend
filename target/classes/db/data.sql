-- ================================================================
-- R.E.A.C.T. seed data
-- Runs after Hibernate creates tables (spring.jpa.defer-datasource-initialization=true)
-- INSERT IGNORE avoids duplicate errors on restart.
-- ================================================================

-- Locations (one row = one physical spot in the office)
-- wing and odc are optional (can be NULL for open floors)
INSERT IGNORE INTO locations (id, building, floor, wing, odc) VALUES
(1, 'Tower A', '1',      NULL,    NULL),
(2, 'Tower A', '2',      'North', 'ODC-101'),
(3, 'Tower A', '2',      'North', 'ODC-102'),
(4, 'Tower A', '2',      'South', 'ODC-201'),
(5, 'Tower A', '3',      'North', 'ODC-301'),
(6, 'Tower B', '1',      NULL,    NULL),
(7, 'Tower B', '2',      'East',  'ODC-B1'),
(8, 'Tower B', '2',      'West',  'ODC-B2'),
(9, 'Annex',   'Ground', NULL,    NULL);

-- Departments
-- Each department has an email used for notifications in future
INSERT IGNORE INTO departments (id, name, email) VALUES
(1, 'Facilities',   'facilities@react-app.com'),
(2, 'IT Support',   'itsupport@react-app.com'),
(3, 'Network Ops',  'netops@react-app.com'),
(4, 'Housekeeping', 'housekeeping@react-app.com'),
(5, 'Security',     'security@react-app.com'),
(6, 'Admin',        'admin-ops@react-app.com'),
(7, 'HR',           'hr@react-app.com');

-- Categories mapped to the department that resolves them
-- This mapping IS the "auto-allocation" - pick a category, the department is determined
INSERT IGNORE INTO categories (id, name, description, department_id) VALUES
(1, 'Infrastructure', 'AC, lighting, furniture, leakage',   1),
(2, 'Hardware',       'Laptop, monitor, peripherals',       2),
(3, 'Software',       'VPN, licenses, installs, email',     2),
(4, 'Network',        'Wi-Fi, LAN, printers, internet',     3),
(5, 'Pantry',         'Coffee, water, cleanliness',         4),
(6, 'Security',       'ID cards, visitor passes',           5),
(7, 'Stationery',     'Pens, notebooks, markers',           6),
(8, 'HR',             'HR queries, seating requests',       7),
(9, 'Other',          'Fallback category',                  6);
