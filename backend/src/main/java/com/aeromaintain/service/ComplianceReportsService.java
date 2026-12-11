package com.aeromaintain.service;

import com.aeromaintain.dto.AeroDtos.*;
import com.aeromaintain.enums.DocumentStatus;
import com.aeromaintain.enums.InvoiceStatus;

import java.util.List;
import java.util.Map;

public interface ComplianceReportsService {
    List<DocumentDto> listDocuments(Long orgId);
    DocumentDto uploadDocument(DocumentCreate request);
    DocumentDto approveDocument(Long id, DocumentStatus status);
    List<ExpenseDto> listExpenses(Long orgId);
    ExpenseDto createExpense(ExpenseCreate request);
    List<InvoiceDto> listInvoices(Long orgId);
    InvoiceDto updateInvoiceStatus(Long id, InvoiceStatus status);
    List<QualityAuditDto> listQualityAudits(Long orgId);
    QualityAuditDto createQualityAudit(QualityAuditCreate request);
    List<NotificationDto> listNotifications(Long orgId);
    NotificationDto markNotificationRead(Long id);
    List<AuditLogDto> listAuditLogs();
    Map<String, Object> buildDashboard(Long orgId);
    String exportWorkOrdersCsv(Long orgId);
}
