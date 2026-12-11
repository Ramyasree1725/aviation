import React, { useEffect, useState } from 'react';
import {
  Activity, Bell, Calendar, CheckSquare, ClipboardList, Cpu, DollarSign, FileText,
  Layers, LogOut, Package, Plane, Search, Settings, ShieldAlert, ShieldCheck,
  ShoppingCart, Truck, Users, Wrench
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';
import DashboardView from '../components/DashboardView';
import { FleetPlanningView } from '../components/FleetPlanningViews';
import { SupplyProcurementView, ComplianceFinanceAdminView } from '../components/SupplyQualityViews';

const NAV = [
  { id: 'dashboard', label: 'Dashboard', icon: Activity },
  { id: 'fleet', label: 'Aircraft Fleet', icon: Plane },
  { id: 'components', label: 'Components', icon: Cpu },
  { id: 'planning', label: 'Maintenance Planning', icon: Calendar },
  { id: 'workorders', label: 'Work Orders', icon: Wrench },
  { id: 'inspections', label: 'Inspections', icon: CheckSquare },
  { id: 'technicians', label: 'Technicians', icon: Users },
  { id: 'spareparts', label: 'Spare Parts', icon: Layers },
  { id: 'inventory', label: 'Inventory', icon: Package },
  { id: 'procurement', label: 'Procurement', icon: ShoppingCart },
  { id: 'suppliers', label: 'Suppliers', icon: Truck },
  { id: 'documents', label: 'Documents', icon: FileText },
  { id: 'expenses', label: 'Expenses', icon: DollarSign, roles: ['SUPER_ADMIN', 'FINANCE_MANAGER', 'MAINTENANCE_MANAGER', 'AUDITOR'] },
  { id: 'availability', label: 'Aircraft Availability', icon: ClipboardList },
  { id: 'quality', label: 'Quality & Compliance', icon: ShieldCheck },
  { id: 'notifications', label: 'Notifications', icon: Bell },
  { id: 'reports', label: 'Reports', icon: FileText },
  { id: 'audit', label: 'Audit Logs', icon: ShieldAlert, roles: ['SUPER_ADMIN', 'AUDITOR', 'QUALITY_MANAGER', 'MAINTENANCE_MANAGER'] },
  { id: 'users', label: 'Users', icon: Users, roles: ['SUPER_ADMIN'] },
  { id: 'settings', label: 'Settings', icon: Settings }
];

export default function AeroWorkspace() {
  const { user, logout } = useAuth();
  const [tab, setTab] = useState('dashboard');
  const [orgFilter, setOrgFilter] = useState('');
  const [searchQuery, setSearchQuery] = useState('');
  const [toast, setToast] = useState(null);

  const [dashboard, setDashboard] = useState(null);
  const [orgs, setOrgs] = useState([]);
  const [models, setModels] = useState([]);
  const [aircraft, setAircraft] = useState([]);
  const [components, setComponents] = useState([]);
  const [schedules, setSchedules] = useState([]);
  const [workOrders, setWorkOrders] = useState([]);
  const [inspections, setInspections] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [spareParts, setSpareParts] = useState([]);
  const [inventory, setInventory] = useState([]);
  const [suppliers, setSuppliers] = useState([]);
  const [prs, setPrs] = useState([]);
  const [pos, setPos] = useState([]);
  const [documents, setDocuments] = useState([]);
  const [expenses, setExpenses] = useState([]);
  const [invoices, setInvoices] = useState([]);
  const [audits, setAudits] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [auditLogs, setAuditLogs] = useState([]);
  const [users, setUsers] = useState([]);

  const notify = (msg, isError = false) => {
    setToast({ msg, isError });
    setTimeout(() => setToast(null), 4000);
  };

  const roles = user?.roles || [];
  const hasAnyRole = (allowed) => !allowed || allowed.some((r) => roles.includes(r));

  const loadAll = async () => {
    const qs = orgFilter ? `?orgId=${orgFilter}` : '';
    const safeGet = async (url, fallback) => {
      try { const res = await api.get(url); return res.data.data; } catch { return fallback; }
    };

    const [
      dsh, og, md, ac, cmp, sch, wo, ins, emp, sp, inv, sup, pr, po, doc, aud, ntf
    ] = await Promise.all([
      safeGet(`/reports/dashboard${qs}`, null),
      safeGet('/organizations', []),
      safeGet('/aircraft/models', []),
      safeGet(`/aircraft${qs ? qs + '&' : '?'}size=50`, { content: [] }),
      safeGet('/components', []),
      safeGet(`/maintenance-schedules${qs}`, []),
      safeGet(`/work-orders${qs ? qs + '&' : '?'}size=50`, { content: [] }),
      safeGet(`/inspections${qs}`, []),
      safeGet(`/employees${qs ? qs + '&' : '?'}size=50`, { content: [] }),
      safeGet('/spare-parts', []),
      safeGet(`/inventory${qs}`, []),
      safeGet('/suppliers', []),
      safeGet(`/procurement/requests${qs}`, []),
      safeGet(`/procurement/orders${qs}`, []),
      safeGet(`/documents${qs}`, []),
      safeGet(`/quality/audits${qs}`, []),
      safeGet(`/notifications${qs}`, [])
    ]);

    setDashboard(dsh); setOrgs(og); setModels(md); setAircraft(ac.content || []);
    setComponents(cmp); setSchedules(sch); setWorkOrders(wo.content || []);
    setInspections(ins); setEmployees(emp.content || []); setSpareParts(sp);
    setInventory(inv); setSuppliers(sup); setPrs(pr); setPos(po);
    setDocuments(doc); setAudits(aud); setNotifications(ntf);

    if (hasAnyRole(['SUPER_ADMIN', 'FINANCE_MANAGER', 'MAINTENANCE_MANAGER', 'AUDITOR'])) {
      setExpenses(await safeGet(`/expenses${qs}`, []));
      setInvoices(await safeGet(`/expenses/invoices${qs}`, []));
    }
    if (hasAnyRole(['SUPER_ADMIN', 'AUDITOR', 'QUALITY_MANAGER', 'MAINTENANCE_MANAGER'])) {
      setAuditLogs(await safeGet('/audit-logs', []));
    }
    if (hasAnyRole(['SUPER_ADMIN'])) {
      setUsers(await safeGet('/users', []));
    }
  };

  useEffect(() => { loadAll(); }, [orgFilter]);

  const filterList = (list, keys) => {
    if (!searchQuery.trim()) return list;
    const q = searchQuery.toLowerCase();
    return list.filter((x) => keys.some((k) => String(x[k] || '').toLowerCase().includes(q)));
  };

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand-box">
          <div className="brand-logo"><Plane size={18} /></div>
          <div>
            <div style={{ fontWeight: 800, fontSize: 15 }}>AeroMaintain</div>
            <div style={{ fontSize: 11, color: '#94a3b8' }}>Aviation Maintenance ERP</div>
          </div>
        </div>
        <div className="nav-scroll">
          {NAV.filter((n) => hasAnyRole(n.roles)).map((n) => {
            const Icon = n.icon;
            return (
              <button key={n.id} className={`nav-item ${tab === n.id ? 'active' : ''}`} onClick={() => setTab(n.id)}>
                <Icon size={15} /><span>{n.label}</span>
              </button>
            );
          })}
        </div>
      </aside>

      <div className="main-col">
        <header className="topbar">
          <div className="search-box">
            <Search size={15} color="#64748b" />
            <input placeholder="Search tail #, work orders, parts..." value={searchQuery} onChange={(e) => setSearchQuery(e.target.value)} />
          </div>
          <div className="topbar-right">
            <select className="select-ctrl" value={orgFilter} onChange={(e) => setOrgFilter(e.target.value)}>
              <option value="">All Authorized Organizations</option>
              {orgs.map((o) => <option key={o.id} value={o.id}>{o.code} - {o.name}</option>)}
            </select>
            <span className="badge badge-blue">{roles[0] || 'USER'}</span>
            <span style={{ fontSize: 13, fontWeight: 600 }}>{user?.fullName}</span>
            <button className="btn btn-outline btn-sm" onClick={logout}><LogOut size={14} /> Logout</button>
          </div>
        </header>

        <main className="content-pad">
          {toast && <div className={`toast ${toast.isError ? 'toast-err' : 'toast-ok'}`}>{toast.msg}</div>}

          {tab === 'dashboard' && <DashboardView data={dashboard} />}
          {['fleet', 'components', 'planning', 'workorders', 'inspections', 'technicians'].includes(tab) && (
            <FleetPlanningView
              tab={tab}
              aircraft={filterList(aircraft, ['registrationNumber', 'modelName', 'serialNumber'])}
              models={models} orgs={orgs} components={components} schedules={schedules}
              workOrders={filterList(workOrders, ['workOrderNumber', 'aircraftReg', 'category'])}
              inspections={inspections} employees={employees} onRefresh={loadAll} notify={notify}
            />
          )}
          {['spareparts', 'inventory', 'procurement', 'suppliers'].includes(tab) && (
            <SupplyProcurementView
              tab={tab}
              spareParts={filterList(spareParts, ['partNumber', 'partName'])}
              inventory={filterList(inventory, ['partNumber', 'partName'])}
              suppliers={suppliers} prs={prs} pos={pos} orgs={orgs} onRefresh={loadAll} notify={notify}
            />
          )}
          {['documents', 'expenses', 'availability', 'quality', 'notifications', 'reports', 'audit', 'users', 'settings'].includes(tab) && (
            <ComplianceFinanceAdminView
              tab={tab} orgs={orgs} aircraft={aircraft} documents={documents} expenses={expenses}
              invoices={invoices} audits={audits} notifications={notifications} auditLogs={auditLogs}
              users={users} onRefresh={loadAll} notify={notify}
            />
          )}
        </main>
      </div>
    </div>
  );
}
