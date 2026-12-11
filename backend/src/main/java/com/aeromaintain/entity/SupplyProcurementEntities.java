package com.aeromaintain.entity;

import com.aeromaintain.entity.IdentityOrgEntities.*;
import com.aeromaintain.enums.*;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SupplyProcurementEntities {

    @Entity(name = "SparePartCategoryEntity")
    @Table(name = "spare_part_categories")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SparePartCategoryEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(nullable = false, unique = true, length = 100)
        private String name;
    }

    @Entity(name = "SupplierEntity")
    @Table(name = "suppliers")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SupplierEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(name = "supplier_code", nullable = false, unique = true, length = 40)
        private String supplierCode;
        @Column(name = "supplier_name", nullable = false, length = 150)
        private String supplierName;
        @Column(name = "company_name", nullable = false, length = 150)
        private String companyName;
        @Column(name = "contact_person", nullable = false, length = 120)
        private String contactPerson;
        @Column(nullable = false, length = 150)
        private String email;
        @Column(nullable = false, length = 30)
        private String phone;
        @Column(length = 255)
        private String address;
        @Column(nullable = false, length = 30)
        @Builder.Default
        private String status = "APPROVED";
        @Column(name = "supporting_doc_ref", length = 150)
        private String supportingDocRef;
    }

    @Entity(name = "SparePartEntity")
    @Table(name = "spare_parts")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SparePartEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(name = "part_number", nullable = false, unique = true, length = 50)
        private String partNumber;
        @Column(name = "part_name", nullable = false, length = 150)
        private String partName;
        @Column(nullable = false, length = 100)
        private String manufacturer;
        @Column(name = "serial_number", length = 100)
        private String serialNumber;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "category_id", nullable = false)
        private SparePartCategoryEntity category;
        @Column(name = "unit_of_measure", nullable = false, length = 30)
        private String unitOfMeasure;
        @Column(name = "unit_cost", nullable = false, precision = 19, scale = 2)
        private BigDecimal unitCost;
        @Column(name = "reorder_level", nullable = false)
        private Integer reorderLevel;
        @Column(name = "storage_location", nullable = false, length = 100)
        private String storageLocation;
        @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "supplier_id")
        private SupplierEntity supplier;
        @Column(name = "documentation_ref", length = 150)
        private String documentationRef;
    }

    @Entity(name = "InventoryEntity")
    @Table(name = "inventory", uniqueConstraints = @UniqueConstraint(name = "uk_part_org", columnNames = {"spare_part_id", "organization_id"}))
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class InventoryEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Version
        private Long version;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "spare_part_id", nullable = false)
        private SparePartEntity sparePart;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "organization_id", nullable = false)
        private OrganizationEntity organization;
        @Column(name = "quantity_available", nullable = false)
        private Integer quantityAvailable;
        @Column(name = "quantity_reserved", nullable = false)
        @Builder.Default
        private Integer quantityReserved = 0;
        @UpdateTimestamp @Column(name = "updated_at", nullable = false)
        private LocalDateTime updatedAt;
    }

    @Entity(name = "InventoryMovementEntity")
    @Table(name = "inventory_movements")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class InventoryMovementEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "inventory_id", nullable = false)
        private InventoryEntity inventory;
        @Enumerated(EnumType.STRING) @Column(name = "movement_type", nullable = false, length = 30)
        private StockMovementType movementType;
        @Column(name = "quantity_delta", nullable = false)
        private Integer quantityDelta;
        @Column(name = "balance_after", nullable = false)
        private Integer balanceAfter;
        @Column(name = "reference_code", length = 80)
        private String referenceCode;
        @Column(name = "performed_by", length = 120)
        private String performedBy;
        @Column(length = 300)
        private String notes;
        @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false)
        private LocalDateTime createdAt;
    }

    @Entity(name = "PurchaseRequestEntity")
    @Table(name = "purchase_requests")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PurchaseRequestEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(name = "pr_number", nullable = false, unique = true, length = 40)
        private String prNumber;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "organization_id", nullable = false)
        private OrganizationEntity organization;
        @Column(name = "requested_by", nullable = false, length = 120)
        private String requestedBy;
        @Column(name = "approved_by", length = 120)
        private String approvedBy;
        @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
        @Builder.Default
        private PurchaseRequestStatus status = PurchaseRequestStatus.SUBMITTED;
        @Column(length = 400)
        private String notes;
        @OneToMany(mappedBy = "purchaseRequest", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
        @Builder.Default
        private List<PurchaseRequestItemEntity> items = new ArrayList<>();
        @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false)
        private LocalDateTime createdAt;
    }

    @Entity(name = "PurchaseRequestItemEntity")
    @Table(name = "purchase_request_items")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PurchaseRequestItemEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "purchase_request_id", nullable = false)
        private PurchaseRequestEntity purchaseRequest;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "spare_part_id", nullable = false)
        private SparePartEntity sparePart;
        @Column(name = "requested_qty", nullable = false)
        private Integer requestedQty;
    }

    @Entity(name = "PurchaseOrderEntity")
    @Table(name = "purchase_orders")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PurchaseOrderEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Version
        private Long version;
        @Column(name = "po_number", nullable = false, unique = true, length = 40)
        private String poNumber;
        @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "purchase_request_id")
        private PurchaseRequestEntity purchaseRequest;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "supplier_id", nullable = false)
        private SupplierEntity supplier;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "organization_id", nullable = false)
        private OrganizationEntity organization;
        @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
        @Builder.Default
        private PurchaseOrderStatus status = PurchaseOrderStatus.SUBMITTED;
        @Column(name = "total_amount", nullable = false, precision = 19, scale = 2)
        private BigDecimal totalAmount;
        @Column(name = "approved_by", length = 120)
        private String approvedBy;
        @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
        @Builder.Default
        private List<PurchaseOrderItemEntity> items = new ArrayList<>();
        @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false)
        private LocalDateTime createdAt;
    }

    @Entity(name = "PurchaseOrderItemEntity")
    @Table(name = "purchase_order_items")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PurchaseOrderItemEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "purchase_order_id", nullable = false)
        private PurchaseOrderEntity purchaseOrder;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "spare_part_id", nullable = false)
        private SparePartEntity sparePart;
        @Column(name = "ordered_qty", nullable = false)
        private Integer orderedQty;
        @Column(name = "received_qty", nullable = false) @Builder.Default
        private Integer receivedQty = 0;
        @Column(name = "unit_price", nullable = false, precision = 19, scale = 2)
        private BigDecimal unitPrice;
    }

    @Entity(name = "GoodsReceiptEntity")
    @Table(name = "goods_receipts")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class GoodsReceiptEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(name = "grn_number", nullable = false, unique = true, length = 40)
        private String grnNumber;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "purchase_order_id", nullable = false)
        private PurchaseOrderEntity purchaseOrder;
        @Column(name = "received_by", nullable = false, length = 120)
        private String receivedBy;
        @Column(name = "received_qty_total", nullable = false)
        private Integer receivedQtyTotal;
        @Column(name = "discrepancy_notes", length = 400)
        private String discrepancyNotes;
        @CreationTimestamp @Column(name = "received_at", nullable = false, updatable = false)
        private LocalDateTime receivedAt;
    }
}
