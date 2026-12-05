import React, { useEffect, useMemo, useState } from 'react';
import Topbar from '../components/Topbar';
import { fetchAndroidDevices, fetchEmployees, updateAndroidDevice } from '../api/api';

function DeviceStatus({ active }) {
  return (
    <span style={{
      display: 'inline-flex',
      alignItems: 'center',
      gap: 6,
      padding: '4px 9px',
      borderRadius: 20,
      background: active ? 'var(--color-success-light)' : 'var(--color-danger-light)',
      color: active ? 'var(--color-success)' : 'var(--color-danger-text)',
      fontSize: 12,
      fontWeight: 700,
      whiteSpace: 'nowrap',
    }}>
      <span style={{
        width: 7,
        height: 7,
        borderRadius: '50%',
        background: active ? 'var(--color-success)' : 'var(--color-danger)',
      }} />
      {active ? 'Active' : 'Inactive'}
    </span>
  );
}

function DeviceRow({ device, employees, onSave }) {
  const [deviceName, setDeviceName] = useState(device.deviceName || '');
  const [employeeId, setEmployeeId] = useState(device.employeeId ? String(device.employeeId) : '');
  const [active, setActive] = useState(Boolean(device.active));
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    setDeviceName(device.deviceName || '');
    setEmployeeId(device.employeeId ? String(device.employeeId) : '');
    setActive(Boolean(device.active));
  }, [device]);

  const dirty = deviceName !== (device.deviceName || '')
    || employeeId !== (device.employeeId ? String(device.employeeId) : '')
    || active !== Boolean(device.active);

  async function save() {
    setSaving(true);
    try {
      await onSave(device.id, {
        deviceName: deviceName.trim() || 'Android phone',
        employeeId: employeeId ? Number(employeeId) : null,
        active,
      });
    } finally {
      setSaving(false);
    }
  }

  return (
    <tr>
      <td style={cellStyle}>
        <input
          value={deviceName}
          onChange={e => setDeviceName(e.target.value)}
          style={inputStyle}
        />
        <div style={{ marginTop: 5, fontSize: 11, color: 'var(--color-text-3)', fontFamily: 'var(--font-mono)' }}>
          Token ...{device.deviceTokenSuffix || 'unknown'}
        </div>
      </td>
      <td style={cellStyle}>
        <select
          value={employeeId}
          onChange={e => setEmployeeId(e.target.value)}
          style={selectStyle}
        >
          <option value="">Unassigned</option>
          {employees.map(employee => (
            <option key={employee.id} value={employee.id}>
              {employee.employeeName || `Employee ${employee.id}`} ({employee.employeeNo || employee.id})
            </option>
          ))}
        </select>
      </td>
      <td style={cellStyle}>
        <DeviceStatus active={active} />
      </td>
      <td style={cellStyle}>
        <label style={{ display: 'inline-flex', alignItems: 'center', gap: 8, fontSize: 12, color: 'var(--color-text-2)' }}>
          <input
            type="checkbox"
            checked={active}
            onChange={e => setActive(e.target.checked)}
            style={{ width: 16, height: 16 }}
          />
          Receives calls
        </label>
      </td>
      <td style={{ ...cellStyle, textAlign: 'right' }}>
        <button
          type="button"
          disabled={!dirty || saving}
          onClick={save}
          style={{
            border: 'none',
            borderRadius: 'var(--radius-md)',
            padding: '7px 12px',
            background: dirty ? 'var(--color-primary)' : 'var(--color-surface-2)',
            color: dirty ? '#fff' : 'var(--color-text-3)',
            fontSize: 12,
            fontWeight: 700,
            cursor: dirty && !saving ? 'pointer' : 'default',
          }}
        >
          {saving ? 'Saving' : 'Save'}
        </button>
      </td>
    </tr>
  );
}

const cellStyle = {
  padding: '12px 14px',
  borderTop: '0.5px solid var(--color-border)',
  verticalAlign: 'middle',
};

const inputStyle = {
  width: '100%',
  border: '0.5px solid var(--color-border)',
  borderRadius: 'var(--radius-sm)',
  background: 'var(--color-surface-2)',
  color: 'var(--color-text-1)',
  padding: '7px 9px',
  fontSize: 13,
  outline: 'none',
};

const selectStyle = {
  ...inputStyle,
  minWidth: 230,
};

export default function DevicesPage() {
  const [devices, setDevices] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  async function load() {
    setLoading(true);
    setError('');
    try {
      const [deviceRows, employeeRows] = await Promise.all([
        fetchAndroidDevices(),
        fetchEmployees(),
      ]);
      setDevices(deviceRows);
      setEmployees(employeeRows);
    } catch {
      setError('Could not load devices. Start the backend and refresh this page.');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  const stats = useMemo(() => ({
    total: devices.length,
    active: devices.filter(device => device.active).length,
    assigned: devices.filter(device => device.employeeId).length,
  }), [devices]);

  const displayed = useMemo(() => {
    const q = search.toLowerCase();
    return devices.filter(device => !q || [
      device.deviceName,
      device.employeeName,
      device.employeeNo,
      device.deviceTokenSuffix,
      String(device.id || ''),
    ].some(value => (value || '').toLowerCase().includes(q)));
  }, [devices, search]);

  async function saveDevice(id, payload) {
    setNotice('');
    const updated = await updateAndroidDevice(id, payload);
    setDevices(rows => rows.map(row => row.id === id ? updated : row));
    setNotice('Device updated.');
  }

  return (
    <div style={{ flex: 1, display: 'flex', flexDirection: 'column', overflow: 'hidden' }}>
      <Topbar title="Android devices" searchQuery={search} onSearchChange={setSearch} showActive={false} />
      <main style={{ flex: 1, overflowY: 'auto', padding: '18px 22px', display: 'flex', flexDirection: 'column', gap: 14 }}>
        <section style={{
          display: 'grid',
          gridTemplateColumns: 'repeat(3, minmax(150px, 1fr))',
          gap: 12,
        }}>
          {[
            ['Registered phones', stats.total],
            ['Active phones', stats.active],
            ['Assigned phones', stats.assigned],
          ].map(([label, value]) => (
            <div key={label} style={{
              background: 'var(--color-surface)',
              border: '0.5px solid var(--color-border)',
              borderRadius: 'var(--radius-md)',
              padding: '13px 14px',
            }}>
              <div style={{ fontSize: 11, color: 'var(--color-text-3)', textTransform: 'uppercase', fontWeight: 800 }}>
                {label}
              </div>
              <div style={{ fontSize: 24, fontWeight: 900, marginTop: 3 }}>{value}</div>
            </div>
          ))}
        </section>

        <section style={{
          background: 'var(--color-surface)',
          border: '0.5px solid var(--color-border)',
          borderRadius: 'var(--radius-md)',
          overflow: 'hidden',
        }}>
          <div style={{
            padding: '13px 14px',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            gap: 12,
          }}>
            <div>
              <div style={{ fontSize: 15, fontWeight: 800 }}>Phone assignment</div>
              <div style={{ fontSize: 12, color: 'var(--color-text-3)', marginTop: 2 }}>
                Active assigned phones poll only for calls from their employee.
              </div>
            </div>
            <button
              type="button"
              onClick={load}
              style={{
                border: '0.5px solid var(--color-border)',
                borderRadius: 'var(--radius-md)',
                background: 'var(--color-surface-2)',
                color: 'var(--color-text-1)',
                padding: '7px 11px',
                fontSize: 12,
                fontWeight: 700,
              }}
            >
              Refresh
            </button>
          </div>

          {error && <div style={{ padding: '0 14px 12px', color: 'var(--color-danger-text)', fontSize: 13 }}>{error}</div>}
          {notice && <div style={{ padding: '0 14px 12px', color: 'var(--color-success)', fontSize: 13 }}>{notice}</div>}

          {loading ? (
            <div style={{ padding: 14, color: 'var(--color-text-3)', fontSize: 13 }}>Loading devices...</div>
          ) : error ? null
          : displayed.length === 0 ? (
            <div style={{ padding: 14, color: 'var(--color-text-3)', fontSize: 13 }}>
              No phones found. Register a phone from the Android app first.
            </div>
          ) : (
            <div style={{ overflowX: 'auto' }}>
              <table style={{ width: '100%', borderCollapse: 'collapse', minWidth: 820 }}>
                <thead>
                  <tr style={{ background: 'var(--color-surface-2)', color: 'var(--color-text-2)', fontSize: 11, textTransform: 'uppercase' }}>
                    <th style={headStyle}>Phone</th>
                    <th style={headStyle}>Employee assignment</th>
                    <th style={headStyle}>Status</th>
                    <th style={headStyle}>Polling</th>
                    <th style={{ ...headStyle, textAlign: 'right' }}>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {displayed.map(device => (
                    <DeviceRow key={device.id} device={device} employees={employees} onSave={saveDevice} />
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      </main>
    </div>
  );
}

const headStyle = {
  textAlign: 'left',
  padding: '9px 14px',
  fontWeight: 900,
  letterSpacing: 0,
};
