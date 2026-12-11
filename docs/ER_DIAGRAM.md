# AeroMaintain Database ER Diagram

```mermaid
erDiagram
    ORGANIZATIONS ||--o{ AIRCRAFT : operates
    ORGANIZATIONS ||--o{ USERS : employs
    USERS ||--o{ USER_ROLES : assigned
    ROLES ||--o{ USER_ROLES : grants
    AIRCRAFT_MODELS ||--o{ AIRCRAFT : classifies
    AIRCRAFT ||--o{ AIRCRAFT_COMPONENTS : equips
    AIRCRAFT_COMPONENTS ||--o{ COMPONENT_HISTORY : tracks
    AIRCRAFT ||--o{ MAINTENANCE_SCHEDULES : schedules
    AIRCRAFT ||--o{ MAINTENANCE_REQUESTS : initiates
    AIRCRAFT ||--o{ WORK_ORDERS : maintains
    WORK_ORDERS ||--o{ WORK_ORDER_ASSIGNMENTS : staffs
    AIRCRAFT ||--o{ INSPECTIONS : audits
    INSPECTIONS ||--o{ INSPECTION_FINDINGS : logs
    INSPECTIONS ||--o{ CORRECTIVE_ACTIONS : remediates
    DEPARTMENTS ||--o{ EMPLOYEES : groups
    EMPLOYEES ||--o{ EMPLOYEE_QUALIFICATIONS : holds
    EMPLOYEES ||--o{ EMPLOYEE_TRAINING : completes
    SPARE_PART_CATEGORIES ||--o{ SPARE_PARTS : categorizes
    SPARE_PARTS ||--o{ INVENTORY : stocks
    INVENTORY ||--o{ INVENTORY_MOVEMENTS : audits
    SUPPLIERS ||--o{ PURCHASE_ORDERS : supplies
    PURCHASE_REQUESTS ||--o{ PURCHASE_ORDERS : generates
    PURCHASE_ORDERS ||--o{ GOODS_RECEIPTS : receives
    MAINTENANCE_DOCUMENTS ||--o{ DOCUMENT_VERSIONS : versions
    WORK_ORDERS ||--o{ MAINTENANCE_EXPENSES : incurs
    AIRCRAFT ||--o{ AIRCRAFT_AVAILABILITY_RECORDS : logs
    ORGANIZATIONS ||--o{ QUALITY_AUDITS : oversees
    QUALITY_AUDITS ||--o{ COMPLIANCE_RECORDS : references
```
