import React from 'react';
import {
  ResponsiveContainer, BarChart, Bar, PieChart, Pie, Cell, XAxis, YAxis, Tooltip, CartesianGrid
} from 'recharts';

const COLORS = ['#0284c7', '#0a192f', '#ea580c', '#16a34a', '#d97706', '#6366f1'];

export default function DashboardView({ data }) {
  if (!data) return <div className="panel">Loading aviation maintenance telemetry...</div>;
  const k = data.kpis || {};

  const cards = [
    { label: 'Total Fleet Aircraft', value: k.totalAircraft ?? 0, sub: `${k.activeAircraft ?? 0} Available` },
    { label: 'Under Maintenance', value: k.aircraftUnderMaintenance ?? 0, sub: `${k.scheduledEvents ?? 0} Scheduled Events` },
    { label: 'Open Work Orders', value: k.openWorkOrders ?? 0, sub: `${k.pendingInspections ?? 0} Pending Inspections` },
    { label: 'Available Spare Parts', value: Number(k.availableSpareParts ?? 0).toLocaleString(), sub: `${k.lowStockSpareParts ?? 0} Low Stock Alerts` },
    { label: 'Procurement Queue', value: k.pendingProcurementRequests ?? 0, sub: 'Pending PR Approvals' },
    { label: 'Aviation Workforce', value: k.activeTechnicians ?? 0, sub: `${k.expiredQualifications ?? 0} Expired Auth Alerts` },
    { label: 'Monthly Expenditure', value: `$${Number(k.monthlyExpenditure ?? 0).toLocaleString()}`, sub: 'BigDecimal Validated' }
  ];

  return (
    <div>
      <div className="disclaimer-box">
        <strong>Regulatory Boundary:</strong> Aircraft operational availability shown below reflects administrative status logs only and never represents automated airworthiness or flight-release determinations.
      </div>

      <div className="kpi-grid">
        {cards.map((c) => (
          <div className="kpi-card" key={c.label}>
            <div className="kpi-label">{c.label}</div>
            <div className="kpi-value">{c.value}</div>
            <div className="kpi-sub">{c.sub}</div>
          </div>
        ))}
      </div>

      <div className="charts-grid">
        <div className="panel">
          <div className="panel-head"><h3 className="panel-title">Work Order Status Distribution</h3></div>
          <div style={{ width: '100%', height: 240 }}>
            <ResponsiveContainer>
              <BarChart data={data.workOrdersByStatus || []}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="status" />
                <YAxis />
                <Tooltip />
                <Bar dataKey="count" fill="#0284c7" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="panel">
          <div className="panel-head"><h3 className="panel-title">Maintenance Spend by Category ($)</h3></div>
          <div style={{ width: '100%', height: 240 }}>
            <ResponsiveContainer>
              <PieChart>
                <Pie data={data.expensesByCategory || []} dataKey="amount" nameKey="category" outerRadius={85} label>
                  {(data.expensesByCategory || []).map((_, idx) => <Cell key={idx} fill={COLORS[idx % COLORS.length]} />)}
                </Pie>
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="panel">
          <div className="panel-head"><h3 className="panel-title">Fleet Availability Administrative States</h3></div>
          <div style={{ width: '100%', height: 240 }}>
            <ResponsiveContainer>
              <BarChart data={data.aircraftAvailability || []}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="status" />
                <YAxis />
                <Tooltip />
                <Bar dataKey="count" fill="#ea580c" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Recent Compliance &amp; System Audit Trail</h3></div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>User</th><th>Action</th><th>Entity</th><th>Details</th></tr></thead>
            <tbody>
              {(data.recentActivities || []).map((a) => (
                <tr key={a.id}>
                  <td>{a.actorUsername}</td>
                  <td><span className="badge badge-blue">{a.action}</span></td>
                  <td>{a.entityType} #{a.entityId}</td>
                  <td>{a.updatedValue}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
