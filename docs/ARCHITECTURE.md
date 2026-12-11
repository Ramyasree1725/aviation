# AeroMaintain System Architecture

```mermaid
flowchart LR
    UI["React.js Navy/Aviation UI (:5187)"] -->|"/api/v1 JSON + JWT Bearer"| SEC["Spring Security + JwtAuthFilter"]
    SEC --> CTRL["Versioned REST Controllers (/api/v1/*)"]
    CTRL --> VAL["Bean Validation + Org Isolation & Role Guards"]
    VAL --> SVC["@Transactional Maintenance, Inventory & Finance Services"]
    SVC --> REPO["40 Spring Data JPA Repositories"]
    REPO --> DB[("MySQL 8 / H2 MySQL Mode")]
    SVC --> AUD["Immutable Audit Trail & Notification Engine"]
```
