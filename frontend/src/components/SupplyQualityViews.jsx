import React, { useState } from 'react';
import { Download } from 'lucide-react';
import api from '../services/api';

export function SupplyProcurementView({ tab, spareParts, inventory, suppliers, prs, pos, orgs, onRefresh, notify }) {
  const [adjForm, setAdjForm] = useState({ sparePartId: '', organizationId: '', movementType: 'GOODS_RECEIPT', quantityDelta: 5, notes: '' });
  const [supForm, setSupForm] = useState({ supplierCode: '', supplierName: '', companyName: '', contactPerson: '', email: '', phone: '' });

  const adjustStock = async (e) => {
    e.preventDefault();
    try {
      await api.post('/inventory/adjust', {
        sparePartId: Number(adjForm.sparePartId || inventory[0]?.sparePartId),
        organizationId: Number(adjForm.organizationId || orgs[0]?.id),
        movementType: adjForm.movementType,
        quantityDelta: Number(adjForm.quantityDelta),
        notes: adjForm.notes
      });
      notify('Atomic spare part inventory ledger updated');
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Stock rule violation', true); }
  };

  const receivePo = async (po) => {
    const item = po.items?.find((i) => i.orderedQty > i.receivedQty);
    if (!item) return;
    try {
      await api.post(`/procurement/orders/${po.id}/receive`, {
        items: [{ sparePartId: item.sparePartId, receivedQty: item.orderedQty - item.receivedQty }],
        discrepancyNotes: 'Verified against 8130 documentation'
      });
      notify(`GRN posted for ${po.poNumber}`);
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Error', true); }
  };

  const addSupplier = async (e) => {
    e.preventDefault();
    try {
      await api.post('/suppliers', supForm);
      notify('Supplier registered');
      setSupForm({ supplierCode: '', supplierName: '', companyName: '', contactPerson: '', email: '', phone: '' });
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Error', true); }
  };

  if (tab === 'spareparts') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Aviation Spare Parts Catalog ({spareParts.length} SKUs)</h3></div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Part Number</th><th>Name</th><th>Category</th><th>Manufacturer</th><th>Bin</th><th>Unit Cost</th><th>Doc Ref</th></tr></thead>
            <tbody>{spareParts.slice(0, 35).map((p) => (
              <tr key={p.id}><td><strong>{p.partNumber}</strong></td><td>{p.partName}</td><td>{p.categoryName}</td><td>{p.manufacturer}</td><td>{p.storageLocation}</td><td>${p.unitCost}</td><td>{p.documentationRef}</td></tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  if (tab === 'suppliers') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Approved Aviation Suppliers</h3></div>
        <form className="form-grid" onSubmit={addSupplier}>
          <input className="input-ctrl" placeholder="Code (ASUP-99)" value={supForm.supplierCode} onChange={(e) => setSupForm({ ...supForm, supplierCode: e.target.value })} required />
          <input className="input-ctrl" placeholder="Company Name" value={supForm.companyName} onChange={(e) => setSupForm({ ...supForm, companyName: e.target.value })} required />
          <input className="input-ctrl" placeholder="Contact" value={supForm.contactPerson} onChange={(e) => setSupForm({ ...supForm, contactPerson: e.target.value })} required />
          <input className="input-ctrl" type="email" placeholder="Email" value={supForm.email} onChange={(e) => setSupForm({ ...supForm, email: e.target.value })} required />
          <input className="input-ctrl" placeholder="Phone" value={supForm.phone} onChange={(e) => setSupForm({ ...supForm, phone: e.target.value })} required />
          <button className="btn btn-primary" type="submit">Add Supplier</button>
        </form>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Code</th><th>Company</th><th>Contact</th><th>Email</th><th>Supporting Doc</th><th>Status</th></tr></thead>
            <tbody>{suppliers.map((s) => (
              <tr key={s.id}><td>{s.supplierCode}</td><td>{s.companyName}</td><td>{s.contactPerson}</td><td>{s.email}</td><td>{s.supportingDocRef}</td><td><span className="badge badge-green">{s.status}</span></td></tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  if (tab === 'procurement') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Purchase Orders &amp; Partial Goods Receipt (GRN)</h3></div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>PO #</th><th>Supplier</th><th>Total</th><th>Status</th><th>Approved By</th><th>GRN</th></tr></thead>
            <tbody>{pos.map((po) => (
              <tr key={po.id}>
                <td><strong>{po.poNumber}</strong></td><td>{po.supplierName}</td><td>${po.totalAmount}</td>
                <td><span className={`badge ${po.status === 'RECEIVED' ? 'badge-green' : 'badge-orange'}`}>{po.status}</span></td>
                <td>{po.approvedBy || '-'}</td>
                <td>{(po.status === 'APPROVED' || po.status === 'ORDERED' || po.status === 'PARTIALLY_RECEIVED') && <button className="btn btn-outline btn-sm" onClick={() => receivePo(po)}>Receive GRN</button>}</td>
              </tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  return (
    <div className="panel">
      <div className="panel-head"><h3 className="panel-title">Spare Parts Stock Ledger (Stores Only — Installation Eligibility Requires Authorized Inspection)</h3></div>
      <form className="form-grid" onSubmit={adjustStock}>
        <select className="select-ctrl" value={adjForm.sparePartId} onChange={(e) => setAdjForm({ ...adjForm, sparePartId: e.target.value })}>
          {inventory.map((i) => <option key={i.id} value={i.sparePartId}>{i.partNumber} - {i.partName}</option>)}
        </select>
        <select className="select-ctrl" value={adjForm.movementType} onChange={(e) => setAdjForm({ ...adjForm, movementType: e.target.value })}>
          <option value="GOODS_RECEIPT">GOODS_RECEIPT (+)</option><option value="ISSUE">ISSUE (-)</option><option value="RESERVATION">RESERVATION</option><option value="RETURN">RETURN (+)</option>
        </select>
        <input className="input-ctrl" type="number" value={adjForm.quantityDelta} onChange={(e) => setAdjForm({ ...adjForm, quantityDelta: e.target.value })} required />
        <input className="input-ctrl" placeholder="Notes / WO Ref" value={adjForm.notes} onChange={(e) => setAdjForm({ ...adjForm, notes: e.target.value })} />
        <button className="btn btn-primary" type="submit">Post Stock Movement</button>
      </form>
      <div className="table-wrap">
        <table>
          <thead><tr><th>Part Number</th><th>Name</th><th>Available</th><th>Reserved</th><th>Reorder</th><th>Unit Cost</th><th>Alert</th></tr></thead>
          <tbody>{inventory.slice(0, 30).map((inv) => (
            <tr key={inv.id}>
              <td><strong>{inv.partNumber}</strong></td><td>{inv.partName}</td><td>{inv.quantityAvailable}</td><td>{inv.quantityReserved}</td>
              <td>{inv.reorderLevel}</td><td>${inv.unitCost}</td>
              <td>{inv.lowStock ? <span className="badge badge-red">LOW STOCK</span> : <span className="badge badge-green">OK</span>}</td>
            </tr>
          ))}</tbody>
        </table>
      </div>
    </div>
  );
}

export function ComplianceFinanceAdminView({ tab, orgs, aircraft, documents, expenses, invoices, audits, notifications, auditLogs, users, onRefresh, notify }) {
  const [availForm, setAvailForm] = useState({ aircraftId: '', status: 'AVAILABLE', externalApprovalRef: '' });
  const [expForm, setExpForm] = useState({ organizationId: '', category: 'WORK_ORDER', amount: 1500, expenseDate: '2026-12-11', description: '' });

  const updateAvailability = async (e) => {
    e.preventDefault();
    try {
      await api.patch(`/aircraft-availability/${Number(availForm.aircraftId || aircraft[0]?.id)}`, {
        status: availForm.status,
        externalApprovalRef: availForm.externalApprovalRef
      });
      notify('Aircraft administrative status updated with external authorization ref');
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Permission denied', true); }
  };

  const addExpense = async (e) => {
    e.preventDefault();
    try {
      await api.post('/expenses', { ...expForm, organizationId: Number(expForm.organizationId || orgs[0]?.id) });
      notify('BigDecimal expense logged');
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Error', true); }
  };

  const exportCsv = async () => {
    try {
      const res = await api.get('/reports/work-orders/csv', { responseType: 'blob' });
      const url = URL.createObjectURL(res.data);
      const a = document.createElement('a');
      a.href = url; a.download = 'aeromaintain-work-orders.csv'; a.click();
      notify('Work Order CSV exported');
    } catch { notify('Export failed', true); }
  };

  if (tab === 'availability') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Administrative Aircraft Availability Status</h3></div>
        <div className="disclaimer-box">
          Updating availability records requires a valid external operational approval reference signed by authorized aviation personnel.
        </div>
        <form className="form-grid" onSubmit={updateAvailability}>
          <select className="select-ctrl" value={availForm.aircraftId} onChange={(e) => setAvailForm({ ...availForm, aircraftId: e.target.value })}>
            {aircraft.map((a) => <option key={a.id} value={a.id}>{a.registrationNumber} ({a.availabilityStatus})</option>)}
          </select>
          <select className="select-ctrl" value={availForm.status} onChange={(e) => setAvailForm({ ...availForm, status: e.target.value })}>
            <option value="AVAILABLE">AVAILABLE</option><option value="SCHEDULED_FOR_MAINTENANCE">SCHEDULED_FOR_MAINTENANCE</option>
            <option value="UNDER_MAINTENANCE">UNDER_MAINTENANCE</option><option value="AWAITING_REVIEW">AWAITING_REVIEW</option>
            <option value="RESTRICTED">RESTRICTED</option><option value="UNAVAILABLE">UNAVAILABLE</option>
          </select>
          <input className="input-ctrl" placeholder="External Approval Ref (CRS-REF-01)" value={availForm.externalApprovalRef} onChange={(e) => setAvailForm({ ...availForm, externalApprovalRef: e.target.value })} required />
          <button className="btn btn-primary" type="submit">Update Status Log</button>
        </form>
      </div>
    );
  }

  if (tab === 'documents') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Maintenance &amp; Quality Document Vault</h3></div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Doc Code</th><th>Title</th><th>Category</th><th>Entity</th><th>Expiry</th><th>Status</th><th>Approved By</th></tr></thead>
            <tbody>{documents.map((d) => (
              <tr key={d.id}><td><strong>{d.documentCode}</strong></td><td>{d.title}</td><td>{d.category}</td><td>{d.associatedEntityType} #{d.associatedEntityId}</td><td>{d.expiryDate}</td><td><span className="badge badge-green">{d.status}</span></td><td>{d.approvedBy || '-'}</td></tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  if (tab === 'expenses') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Maintenance Expenses &amp; Invoices (BigDecimal)</h3></div>
        <form className="form-grid" onSubmit={addExpense}>
          <select className="select-ctrl" value={expForm.organizationId} onChange={(e) => setExpForm({ ...expForm, organizationId: e.target.value })}>
            {orgs.map((o) => <option key={o.id} value={o.id}>{o.name}</option>)}
          </select>
          <select className="select-ctrl" value={expForm.category} onChange={(e) => setExpForm({ ...expForm, category: e.target.value })}>
            <option value="WORK_ORDER">WORK_ORDER</option><option value="SPARE_PARTS">SPARE_PARTS</option><option value="LABOR">LABOR</option>
          </select>
          <input className="input-ctrl" type="number" step="0.01" value={expForm.amount} onChange={(e) => setExpForm({ ...expForm, amount: e.target.value })} required />
          <input className="input-ctrl" placeholder="Description" value={expForm.description} onChange={(e) => setExpForm({ ...expForm, description: e.target.value })} required />
          <button className="btn btn-primary" type="submit">Log Expense</button>
        </form>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Code</th><th>Category</th><th>Amount</th><th>Date</th><th>Status</th><th>Description</th></tr></thead>
            <tbody>{expenses.map((ex) => (
              <tr key={ex.id}><td><strong>{ex.expenseCode}</strong></td><td>{ex.category}</td><td>${ex.amount}</td><td>{ex.expenseDate}</td><td>{ex.status}</td><td>{ex.description}</td></tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  if (tab === 'quality') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Quality Audits &amp; Organizational Regulatory References</h3></div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Audit Code</th><th>Title</th><th>Date</th><th>Lead Auditor</th><th>Regulatory Ref</th><th>Status</th></tr></thead>
            <tbody>{audits.map((a) => (
              <tr key={a.id}><td><strong>{a.auditCode}</strong></td><td>{a.auditTitle}</td><td>{a.scheduledDate}</td><td>{a.leadAuditor}</td><td>{a.regulatoryRef}</td><td><span className="badge badge-blue">{a.status}</span></td></tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  if (tab === 'notifications') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Expiry &amp; Operational Alerts Center</h3></div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Category</th><th>Role</th><th>Title</th><th>Message</th></tr></thead>
            <tbody>{notifications.map((n) => (
              <tr key={n.id}><td><span className="badge badge-orange">{n.category}</span></td><td>{n.targetRole}</td><td><strong>{n.title}</strong></td><td>{n.message}</td></tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  if (tab === 'reports') {
    return (
      <div className="panel">
        <div className="panel-head">
          <h3 className="panel-title">Enterprise Fleet &amp; Maintenance Export Reports</h3>
          <button className="btn btn-primary" onClick={exportCsv}><Download size={15} /> Export Work Orders CSV</button>
        </div>
        <button className="btn btn-outline" onClick={() => window.print()}>Print / Save Report PDF</button>
      </div>
    );
  }

  if (tab === 'audit') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Protected Aviation Compliance Audit Logs</h3></div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Actor</th><th>Action</th><th>Entity</th><th>Updated Value</th><th>IP</th></tr></thead>
            <tbody>{auditLogs.map((a) => (
              <tr key={a.id}><td>{a.actorUsername}</td><td><span className="badge badge-blue">{a.action}</span></td><td>{a.entityType} #{a.entityId}</td><td>{a.updatedValue}</td><td>{a.ipAddress}</td></tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  if (tab === 'users') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">AeroMaintain User Roles Directory</h3></div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Name</th><th>Email</th><th>Roles</th><th>Organization</th><th>Status</th></tr></thead>
            <tbody>{users.map((u) => (
              <tr key={u.id}><td>{u.fullName}</td><td>{u.email}</td><td>{u.roles?.join(', ')}</td><td>{u.organizationName}</td><td><span className="badge badge-green">{u.active ? 'ACTIVE' : 'INACTIVE'}</span></td></tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  return (
    <div className="panel">
      <div className="panel-head"><h3 className="panel-title">System Governance &amp; Safety Compliance Settings</h3></div>
      <p style={{ fontSize: 13, color: '#334155', lineHeight: 1.6 }}>
        AeroMaintain strictly enforces administrative governance: technical repair execution, return-to-service certifications, and airworthiness determinations are outside automated system authority.
      </p>
    </div>
  );
}
