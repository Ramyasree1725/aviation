-- AeroMaintain Enterprise AMMS - Normalized MySQL 8 Schema (40 Tables)

CREATE TABLE organizations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    facility_location VARCHAR(180) NOT NULL,
    regulatory_reference VARCHAR(120),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    organization_id BIGINT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    reset_token VARCHAR(100),
    reset_token_expiry DATETIME NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    FOREIGN KEY (organization_id) REFERENCES organizations(id),
    INDEX idx_aero_users_email (email)
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE departments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    organization_id BIGINT NOT NULL,
    head_name VARCHAR(120),
    FOREIGN KEY (organization_id) REFERENCES organizations(id)
);

CREATE TABLE aircraft_models (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    model_code VARCHAR(40) NOT NULL UNIQUE,
    manufacturer VARCHAR(100) NOT NULL,
    model_name VARCHAR(100) NOT NULL,
    category VARCHAR(80) NOT NULL
);

CREATE TABLE aircraft (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT DEFAULT 0,
    registration_number VARCHAR(40) NOT NULL,
    organization_id BIGINT NOT NULL,
    model_id BIGINT NOT NULL,
    serial_number VARCHAR(100) NOT NULL UNIQUE,
    operator_name VARCHAR(150) NOT NULL,
    manufacturing_date DATE NOT NULL,
    registration_date DATE NOT NULL,
    availability_status VARCHAR(40) NOT NULL,
    assigned_facility VARCHAR(150),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    UNIQUE KEY uk_org_reg (organization_id, registration_number),
    FOREIGN KEY (organization_id) REFERENCES organizations(id),
    FOREIGN KEY (model_id) REFERENCES aircraft_models(id)
);

CREATE TABLE aircraft_components (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    part_number VARCHAR(80) NOT NULL,
    serial_number VARCHAR(100) NOT NULL UNIQUE,
    component_category VARCHAR(80) NOT NULL,
    manufacturer VARCHAR(100) NOT NULL,
    aircraft_id BIGINT NULL,
    install_record_ref VARCHAR(80),
    removal_record_ref VARCHAR(80),
    document_reference VARCHAR(120),
    admin_status VARCHAR(40) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    FOREIGN KEY (aircraft_id) REFERENCES aircraft(id)
);

CREATE TABLE component_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    component_id BIGINT NOT NULL,
    aircraft_id BIGINT NULL,
    event_type VARCHAR(40) NOT NULL,
    reference_code VARCHAR(80) NOT NULL,
    recorded_by VARCHAR(120) NOT NULL,
    notes VARCHAR(400),
    event_at DATETIME NOT NULL,
    FOREIGN KEY (component_id) REFERENCES aircraft_components(id)
);

CREATE TABLE maintenance_schedules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    schedule_code VARCHAR(40) NOT NULL UNIQUE,
    aircraft_id BIGINT NOT NULL,
    planned_date DATE NOT NULL,
    task_reference VARCHAR(150) NOT NULL,
    approved_doc_reference VARCHAR(150) NOT NULL,
    priority VARCHAR(30) NOT NULL,
    status VARCHAR(40) NOT NULL,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (aircraft_id) REFERENCES aircraft(id)
);

CREATE TABLE maintenance_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_number VARCHAR(40) NOT NULL UNIQUE,
    aircraft_id BIGINT NOT NULL,
    category VARCHAR(80) NOT NULL,
    priority VARCHAR(30) NOT NULL,
    description VARCHAR(500) NOT NULL,
    approved_doc_ref VARCHAR(150),
    requested_by VARCHAR(120) NOT NULL,
    status VARCHAR(40) NOT NULL,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (aircraft_id) REFERENCES aircraft(id)
);

CREATE TABLE work_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT DEFAULT 0,
    work_order_number VARCHAR(40) NOT NULL UNIQUE,
    aircraft_id BIGINT NOT NULL,
    request_id BIGINT NULL,
    category VARCHAR(80) NOT NULL,
    priority VARCHAR(30) NOT NULL,
    department_id BIGINT NULL,
    planned_start_date DATE NOT NULL,
    planned_completion_date DATE NOT NULL,
    actual_completion_date DATE NULL,
    description VARCHAR(600) NOT NULL,
    supporting_doc_ref VARCHAR(200),
    status VARCHAR(40) NOT NULL,
    approved_by VARCHAR(120),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    FOREIGN KEY (aircraft_id) REFERENCES aircraft(id),
    FOREIGN KEY (request_id) REFERENCES maintenance_requests(id),
    FOREIGN KEY (department_id) REFERENCES departments(id)
);

CREATE TABLE work_order_assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    work_order_id BIGINT NOT NULL,
    employee_id BIGINT NOT NULL,
    assigned_role VARCHAR(80),
    progress_notes VARCHAR(400),
    assigned_at DATETIME NOT NULL,
    FOREIGN KEY (work_order_id) REFERENCES work_orders(id)
);

CREATE TABLE inspections (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    inspection_ref VARCHAR(40) NOT NULL UNIQUE,
    aircraft_id BIGINT NOT NULL,
    category VARCHAR(80) NOT NULL,
    scheduled_date DATE NOT NULL,
    assigned_inspector VARCHAR(120) NOT NULL,
    status VARCHAR(40) NOT NULL,
    document_reference VARCHAR(150),
    reviewed_by VARCHAR(120),
    created_at DATETIME NOT NULL,
    FOREIGN KEY (aircraft_id) REFERENCES aircraft(id)
);

CREATE TABLE inspection_findings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    inspection_id BIGINT NOT NULL,
    finding_summary VARCHAR(500) NOT NULL,
    severity VARCHAR(30) NOT NULL,
    recorded_by VARCHAR(120) NOT NULL,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (inspection_id) REFERENCES inspections(id)
);

CREATE TABLE corrective_actions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    inspection_id BIGINT NULL,
    organization_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    assigned_to VARCHAR(120) NOT NULL,
    due_date DATE NOT NULL,
    status VARCHAR(40) NOT NULL,
    completion_notes VARCHAR(400),
    FOREIGN KEY (organization_id) REFERENCES organizations(id)
);

CREATE TABLE employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_code VARCHAR(40) NOT NULL UNIQUE,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(30),
    department_id BIGINT NOT NULL,
    organization_id BIGINT NOT NULL,
    designation VARCHAR(100) NOT NULL,
    employment_status VARCHAR(30) NOT NULL,
    joining_date DATE NOT NULL,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (department_id) REFERENCES departments(id),
    FOREIGN KEY (organization_id) REFERENCES organizations(id)
);

CREATE TABLE employee_qualifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    qualification_name VARCHAR(150) NOT NULL,
    authorization_ref VARCHAR(100) NOT NULL,
    expiry_date DATE NOT NULL,
    verified_by_authority BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (employee_id) REFERENCES employees(id)
);

CREATE TABLE employee_training (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    course_title VARCHAR(180) NOT NULL,
    completed_date DATE NOT NULL,
    certificate_ref VARCHAR(100),
    FOREIGN KEY (employee_id) REFERENCES employees(id)
);

CREATE TABLE attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    attendance_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    hours_worked DECIMAL(5,2),
    FOREIGN KEY (employee_id) REFERENCES employees(id)
);

CREATE TABLE shifts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    shift_date DATE NOT NULL,
    shift_code VARCHAR(30) NOT NULL,
    facility VARCHAR(120) NOT NULL,
    FOREIGN KEY (employee_id) REFERENCES employees(id)
);

CREATE TABLE spare_part_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE suppliers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    supplier_code VARCHAR(40) NOT NULL UNIQUE,
    supplier_name VARCHAR(150) NOT NULL,
    company_name VARCHAR(150) NOT NULL,
    contact_person VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    address VARCHAR(255),
    status VARCHAR(30) NOT NULL,
    supporting_doc_ref VARCHAR(150)
);

CREATE TABLE spare_parts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    part_number VARCHAR(50) NOT NULL UNIQUE,
    part_name VARCHAR(150) NOT NULL,
    manufacturer VARCHAR(100) NOT NULL,
    serial_number VARCHAR(100),
    category_id BIGINT NOT NULL,
    unit_of_measure VARCHAR(30) NOT NULL,
    unit_cost DECIMAL(19,2) NOT NULL,
    reorder_level INT NOT NULL,
    storage_location VARCHAR(100) NOT NULL,
    supplier_id BIGINT NULL,
    documentation_ref VARCHAR(150),
    FOREIGN KEY (category_id) REFERENCES spare_part_categories(id),
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id)
);

CREATE TABLE inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT DEFAULT 0,
    spare_part_id BIGINT NOT NULL,
    organization_id BIGINT NOT NULL,
    quantity_available INT NOT NULL,
    quantity_reserved INT NOT NULL DEFAULT 0,
    updated_at DATETIME NOT NULL,
    UNIQUE KEY uk_part_org (spare_part_id, organization_id),
    FOREIGN KEY (spare_part_id) REFERENCES spare_parts(id),
    FOREIGN KEY (organization_id) REFERENCES organizations(id)
);

CREATE TABLE inventory_movements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    inventory_id BIGINT NOT NULL,
    movement_type VARCHAR(30) NOT NULL,
    quantity_delta INT NOT NULL,
    balance_after INT NOT NULL,
    reference_code VARCHAR(80),
    performed_by VARCHAR(120),
    notes VARCHAR(300),
    created_at DATETIME NOT NULL,
    FOREIGN KEY (inventory_id) REFERENCES inventory(id)
);

CREATE TABLE purchase_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pr_number VARCHAR(40) NOT NULL UNIQUE,
    organization_id BIGINT NOT NULL,
    requested_by VARCHAR(120) NOT NULL,
    approved_by VARCHAR(120),
    status VARCHAR(30) NOT NULL,
    notes VARCHAR(400),
    created_at DATETIME NOT NULL,
    FOREIGN KEY (organization_id) REFERENCES organizations(id)
);

CREATE TABLE purchase_request_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    purchase_request_id BIGINT NOT NULL,
    spare_part_id BIGINT NOT NULL,
    requested_qty INT NOT NULL,
    FOREIGN KEY (purchase_request_id) REFERENCES purchase_requests(id),
    FOREIGN KEY (spare_part_id) REFERENCES spare_parts(id)
);

CREATE TABLE purchase_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT DEFAULT 0,
    po_number VARCHAR(40) NOT NULL UNIQUE,
    purchase_request_id BIGINT NULL,
    supplier_id BIGINT NOT NULL,
    organization_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL,
    total_amount DECIMAL(19,2) NOT NULL,
    approved_by VARCHAR(120),
    created_at DATETIME NOT NULL,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id),
    FOREIGN KEY (organization_id) REFERENCES organizations(id)
);

CREATE TABLE purchase_order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    purchase_order_id BIGINT NOT NULL,
    spare_part_id BIGINT NOT NULL,
    ordered_qty INT NOT NULL,
    received_qty INT NOT NULL DEFAULT 0,
    unit_price DECIMAL(19,2) NOT NULL,
    FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(id),
    FOREIGN KEY (spare_part_id) REFERENCES spare_parts(id)
);

CREATE TABLE goods_receipts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    grn_number VARCHAR(40) NOT NULL UNIQUE,
    purchase_order_id BIGINT NOT NULL,
    received_by VARCHAR(120) NOT NULL,
    received_qty_total INT NOT NULL,
    discrepancy_notes VARCHAR(400),
    received_at DATETIME NOT NULL,
    FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(id)
);

CREATE TABLE maintenance_documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    document_code VARCHAR(40) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    category VARCHAR(60) NOT NULL,
    organization_id BIGINT NOT NULL,
    associated_entity_type VARCHAR(60) NOT NULL,
    associated_entity_id BIGINT NOT NULL,
    expiry_date DATE NULL,
    status VARCHAR(40) NOT NULL,
    uploaded_by VARCHAR(120) NOT NULL,
    approved_by VARCHAR(120),
    created_at DATETIME NOT NULL,
    FOREIGN KEY (organization_id) REFERENCES organizations(id)
);

CREATE TABLE document_versions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    document_id BIGINT NOT NULL,
    version_number INT NOT NULL,
    file_name VARCHAR(200) NOT NULL,
    uploaded_by VARCHAR(120) NOT NULL,
    uploaded_at DATETIME NOT NULL,
    FOREIGN KEY (document_id) REFERENCES maintenance_documents(id)
);

CREATE TABLE maintenance_expenses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    expense_code VARCHAR(40) NOT NULL UNIQUE,
    organization_id BIGINT NOT NULL,
    aircraft_id BIGINT NULL,
    work_order_id BIGINT NULL,
    category VARCHAR(40) NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    expense_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    description VARCHAR(300),
    FOREIGN KEY (organization_id) REFERENCES organizations(id)
);

CREATE TABLE invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_number VARCHAR(40) NOT NULL UNIQUE,
    supplier_id BIGINT NOT NULL,
    organization_id BIGINT NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    invoice_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id),
    FOREIGN KEY (organization_id) REFERENCES organizations(id)
);

CREATE TABLE aircraft_availability_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    aircraft_id BIGINT NOT NULL,
    previous_status VARCHAR(40),
    new_status VARCHAR(40) NOT NULL,
    external_approval_ref VARCHAR(150),
    changed_by VARCHAR(120) NOT NULL,
    changed_at DATETIME NOT NULL,
    FOREIGN KEY (aircraft_id) REFERENCES aircraft(id)
);

CREATE TABLE quality_audits (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    audit_code VARCHAR(40) NOT NULL UNIQUE,
    organization_id BIGINT NOT NULL,
    audit_title VARCHAR(200) NOT NULL,
    scheduled_date DATE NOT NULL,
    lead_auditor VARCHAR(120) NOT NULL,
    regulatory_ref VARCHAR(120),
    status VARCHAR(40) NOT NULL,
    findings_summary VARCHAR(600),
    FOREIGN KEY (organization_id) REFERENCES organizations(id)
);

CREATE TABLE compliance_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    regulatory_reference VARCHAR(120) NOT NULL,
    description VARCHAR(400) NOT NULL,
    review_date DATE NOT NULL,
    reviewed_by VARCHAR(120) NOT NULL,
    status VARCHAR(40) NOT NULL,
    FOREIGN KEY (organization_id) REFERENCES organizations(id)
);

CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    target_role VARCHAR(50),
    title VARCHAR(180) NOT NULL,
    message VARCHAR(400) NOT NULL,
    category VARCHAR(50) NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (organization_id) REFERENCES organizations(id)
);

CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    actor_user_id BIGINT,
    actor_username VARCHAR(150) NOT NULL,
    action VARCHAR(80) NOT NULL,
    entity_type VARCHAR(80) NOT NULL,
    entity_id VARCHAR(80),
    previous_value VARCHAR(500),
    updated_value VARCHAR(500),
    ip_address VARCHAR(64),
    created_at DATETIME NOT NULL
);
