import React, { useState } from 'react';
import api from '../services/api';

export function FleetPlanningView({ tab, aircraft, models, orgs, components, schedules, workOrders, inspections, employees, onRefresh, notify }) {
  const [acForm, setAcForm] = useState({ registrationNumber: '', organizationId: '', modelId: '', serialNumber: '', operatorName: 'SkyLine Regional Aviation', manufacturingDate: '2021-05-01', registrationDate: '2021-07-01', assignedFacility: 'BLR Hangar Alpha' });
  const [woForm, setWoForm] = useState({ aircraftId: '', category: 'Scheduled Check', priority: 'MEDIUM', plannedStartDate: '2026-12-12', plannedCompletionDate: '2026-12-16', description: '', supportingDocRef: 'AMM-REF-101' });
  const [schForm, setSchForm] = useState({ aircraftId: '', plannedDate: '2026-12-20', taskReference: '', approvedDocReference: 'MPD-2026-REV1', priority: 'MEDIUM' });
  const [compForm, setCompForm] = useState({ partNumber: '', serialNumber: '', componentCategory: 'Avionics Transponder', manufacturer: 'Honeywell Aerospace', aircraftId: '', installRecordRef: 'INST-2026', documentReference: 'FORM1-01' });

  const submitAircraft = async (e) => {
    e.preventDefault();
    try {
      await api.post('/aircraft', { ...acForm, organizationId: Number(acForm.organizationId || orgs[0]?.id), modelId: Number(acForm.modelId || models[0]?.id) });
      notify('Aircraft registered cleanly');
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Error', true); }
  };

  const submitWo = async (e) => {
    e.preventDefault();
    try {
      await api.post('/work-orders', { ...woForm, aircraftId: Number(woForm.aircraftId || aircraft[0]?.id) });
      notify('Maintenance work order generated');
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Error', true); }
  };

  const transitionWo = async (id, status) => {
    try {
      await api.patch(`/work-orders/${id}/status?status=${status}`);
      notify(`Work order moved to ${status}`);
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Blocked', true); }
  };

  const submitSchedule = async (e) => {
    e.preventDefault();
    try {
      await api.post('/maintenance-schedules', { ...schForm, aircraftId: Number(schForm.aircraftId || aircraft[0]?.id) });
      notify('Maintenance schedule registered with approved document reference');
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Error', true); }
  };

  const submitComp = async (e) => {
    e.preventDefault();
    try {
      await api.post('/components', { ...compForm, aircraftId: compForm.aircraftId ? Number(compForm.aircraftId) : null });
      notify('Component registered');
      onRefresh();
    } catch (err) { notify(err.response?.data?.message || 'Error', true); }
  };

  if (tab === 'components') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Aircraft Component Traceability Registry</h3></div>
        <form className="form-grid" onSubmit={submitComp}>
          <input className="input-ctrl" placeholder="Part Number" value={compForm.partNumber} onChange={(e) => setCompForm({ ...compForm, partNumber: e.target.value })} required />
          <input className="input-ctrl" placeholder="Serial Number" value={compForm.serialNumber} onChange={(e) => setCompForm({ ...compForm, serialNumber: e.target.value })} required />
          <input className="input-ctrl" placeholder="Category" value={compForm.componentCategory} onChange={(e) => setCompForm({ ...compForm, componentCategory: e.target.value })} required />
          <select className="select-ctrl" value={compForm.aircraftId} onChange={(e) => setCompForm({ ...compForm, aircraftId: e.target.value })}>
            <option value="">In Store / Unassigned</option>
            {aircraft.map((a) => <option key={a.id} value={a.id}>{a.registrationNumber}</option>)}
          </select>
          <button className="btn btn-primary" type="submit">Register Component</button>
        </form>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Part #</th><th>Serial #</th><th>Category</th><th>Aircraft</th><th>Doc Ref</th><th>Status</th></tr></thead>
            <tbody>{components.slice(0, 30).map((c) => (
              <tr key={c.id}><td><strong>{c.partNumber}</strong></td><td>{c.serialNumber}</td><td>{c.componentCategory}</td><td>{c.aircraftReg}</td><td>{c.documentReference}</td><td><span className="badge badge-blue">{c.adminStatus}</span></td></tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  if (tab === 'planning') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Administrative Maintenance Planning &amp; Approved Task References</h3></div>
        <form className="form-grid" onSubmit={submitSchedule}>
          <select className="select-ctrl" value={schForm.aircraftId} onChange={(e) => setSchForm({ ...schForm, aircraftId: e.target.value })}>
            {aircraft.map((a) => <option key={a.id} value={a.id}>{a.registrationNumber}</option>)}
          </select>
          <input className="input-ctrl" type="date" value={schForm.plannedDate} onChange={(e) => setSchForm({ ...schForm, plannedDate: e.target.value })} required />
          <input className="input-ctrl" placeholder="Task Reference" value={schForm.taskReference} onChange={(e) => setSchForm({ ...schForm, taskReference: e.target.value })} required />
          <input className="input-ctrl" placeholder="Approved AMM/MPD Doc Ref" value={schForm.approvedDocReference} onChange={(e) => setSchForm({ ...schForm, approvedDocReference: e.target.value })} required />
          <button className="btn btn-primary" type="submit">Schedule Event</button>
        </form>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Schedule #</th><th>Aircraft</th><th>Planned Date</th><th>Task Reference</th><th>Approved Doc</th><th>Priority</th><th>Status</th></tr></thead>
            <tbody>{schedules.map((s) => (
              <tr key={s.id}><td><strong>{s.scheduleCode}</strong></td><td>{s.aircraftReg}</td><td>{s.plannedDate}</td><td>{s.taskReference}</td><td>{s.approvedDocReference}</td><td><span className="badge badge-orange">{s.priority}</span></td><td>{s.status}</td></tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  if (tab === 'workorders') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Maintenance Work Orders Workflow</h3></div>
        <form className="form-grid" onSubmit={submitWo}>
          <select className="select-ctrl" value={woForm.aircraftId} onChange={(e) => setWoForm({ ...woForm, aircraftId: e.target.value })}>
            {aircraft.map((a) => <option key={a.id} value={a.id}>{a.registrationNumber} - {a.modelName}</option>)}
          </select>
          <input className="input-ctrl" placeholder="Category" value={woForm.category} onChange={(e) => setWoForm({ ...woForm, category: e.target.value })} required />
          <input className="input-ctrl" placeholder="Description" value={woForm.description} onChange={(e) => setWoForm({ ...woForm, description: e.target.value })} required />
          <input className="input-ctrl" placeholder="Approved Doc Ref" value={woForm.supportingDocRef} onChange={(e) => setWoForm({ ...woForm, supportingDocRef: e.target.value })} />
          <button className="btn btn-primary" type="submit">Generate Work Order</button>
        </form>
        <div className="table-wrap">
          <table>
            <thead><tr><th>WO #</th><th>Aircraft</th><th>Category</th><th>Priority</th><th>Planned End</th><th>Doc Ref</th><th>Status</th><th>Action</th></tr></thead>
            <tbody>{workOrders.map((w) => (
              <tr key={w.id}>
                <td><strong>{w.workOrderNumber}</strong></td><td>{w.aircraftReg}</td><td>{w.category}</td>
                <td><span className="badge badge-orange">{w.priority}</span></td><td>{w.plannedCompletionDate}</td>
                <td>{w.supportingDocRef}</td>
                <td><span className={`badge ${w.status === 'CLOSED' ? 'badge-green' : 'badge-blue'}`}>{w.status}</span></td>
                <td>
                  {w.status !== 'CLOSED' && w.status !== 'CANCELLED' && (
                    <button className="btn btn-outline btn-sm" onClick={() => transitionWo(w.id, w.status === 'IN_PROGRESS' ? 'CLOSED' : 'IN_PROGRESS')}>
                      {w.status === 'IN_PROGRESS' ? 'Close WO' : 'Start Work'}
                    </button>
                  )}
                </td>
              </tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  if (tab === 'inspections') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Quality Inspections &amp; Findings Governance</h3></div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Ref</th><th>Aircraft</th><th>Category</th><th>Date</th><th>Inspector</th><th>Doc Ref</th><th>Status</th></tr></thead>
            <tbody>{inspections.map((i) => (
              <tr key={i.id}><td><strong>{i.inspectionRef}</strong></td><td>{i.aircraftReg}</td><td>{i.category}</td><td>{i.scheduledDate}</td><td>{i.assignedInspector}</td><td>{i.documentReference}</td><td><span className="badge badge-blue">{i.status}</span></td></tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  if (tab === 'technicians') {
    return (
      <div className="panel">
        <div className="panel-head"><h3 className="panel-title">Technicians &amp; Engineering Workforce</h3></div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Emp Code</th><th>Name</th><th>Department</th><th>Designation</th><th>Joined</th><th>Status</th></tr></thead>
            <tbody>{employees.map((e) => (
              <tr key={e.id}><td><strong>{e.employeeCode}</strong></td><td>{e.fullName}</td><td>{e.departmentName}</td><td>{e.designation}</td><td>{e.joiningDate}</td><td><span className="badge badge-green">{e.employmentStatus}</span></td></tr>
            ))}</tbody>
          </table>
        </div>
      </div>
    );
  }

  return (
    <div className="panel">
      <div className="panel-head"><h3 className="panel-title">Aircraft Fleet Registry</h3></div>
      <form className="form-grid" onSubmit={submitAircraft}>
        <input className="input-ctrl" placeholder="Registration (VT-SKY-099)" value={acForm.registrationNumber} onChange={(e) => setAcForm({ ...acForm, registrationNumber: e.target.value })} required />
        <select className="select-ctrl" value={acForm.organizationId} onChange={(e) => setAcForm({ ...acForm, organizationId: e.target.value })}>
          {orgs.map((o) => <option key={o.id} value={o.id}>{o.name}</option>)}
        </select>
        <select className="select-ctrl" value={acForm.modelId} onChange={(e) => setAcForm({ ...acForm, modelId: e.target.value })}>
          {models.map((m) => <option key={m.id} value={m.id}>{m.manufacturer} {m.modelName}</option>)}
        </select>
        <input className="input-ctrl" placeholder="Serial Number (MSN-...)" value={acForm.serialNumber} onChange={(e) => setAcForm({ ...acForm, serialNumber: e.target.value })} required />
        <button className="btn btn-primary" type="submit">Register Aircraft</button>
      </form>
      <div className="table-wrap">
        <table>
          <thead><tr><th>Registration</th><th>Model</th><th>Serial #</th><th>Organization</th><th>Facility</th><th>Status</th></tr></thead>
          <tbody>{aircraft.map((a) => (
            <tr key={a.id}>
              <td><strong>{a.registrationNumber}</strong></td><td>{a.manufacturer} {a.modelName}</td><td>{a.serialNumber}</td>
              <td>{a.organizationName}</td><td>{a.assignedFacility}</td>
              <td><span className={`badge ${a.availabilityStatus === 'AVAILABLE' ? 'badge-green' : 'badge-orange'}`}>{a.availabilityStatus}</span></td>
            </tr>
          ))}</tbody>
        </table>
      </div>
    </div>
  );
}
