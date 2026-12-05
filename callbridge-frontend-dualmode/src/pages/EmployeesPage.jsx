import React, { useEffect, useMemo, useState } from 'react';
import Topbar from '../components/Topbar';
import { fetchEmployees } from '../api/api';

function EmployeeCard({ employee }) {
  return (
    <div style={{
      background: 'var(--color-surface)',
      border: '0.5px solid var(--color-border)',
      borderRadius: 'var(--radius-md)',
      padding: 14,
      display: 'flex',
      flexDirection: 'column',
      gap: 7,
      minHeight: 104,
    }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
        <div style={{
          width: 34,
          height: 34,
          borderRadius: '50%',
          background: 'var(--color-primary-light)',
          color: 'var(--color-primary)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          fontSize: 12,
          fontWeight: 800,
          flexShrink: 0,
        }}>
          {(employee.employeeName || 'NA').slice(0, 2).toUpperCase()}
        </div>
        <div style={{ minWidth: 0 }}>
          <div style={{ fontSize: 13, fontWeight: 700, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
            {employee.employeeName || 'Unnamed employee'}
          </div>
          <div style={{ fontSize: 11, color: 'var(--color-text-3)', fontFamily: 'var(--font-mono)' }}>
            {employee.employeeNo || `ID-${employee.id}`}
          </div>
        </div>
      </div>
      <div style={{
        marginTop: 'auto',
        padding: '7px 9px',
        borderRadius: 'var(--radius-sm)',
        background: 'var(--color-surface-2)',
        color: 'var(--color-text-2)',
        fontSize: 11,
      }}>
        {employee.phoneNumber || 'No phone number saved'}
      </div>
    </div>
  );
}

export default function EmployeesPage() {
  const [employees, setEmployees] = useState([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchEmployees()
      .then(setEmployees)
      .catch(() => setError('Could not load employees. Start the backend and refresh this page.'))
      .finally(() => setLoading(false));
  }, []);

  const displayed = useMemo(() => {
    const q = search.toLowerCase();
    return employees.filter(employee => !q || [
      employee.employeeName,
      employee.employeeNo,
      employee.phoneNumber,
      String(employee.id || ''),
    ].some(value => (value || '').toLowerCase().includes(q)));
  }, [employees, search]);

  return (
    <div style={{ flex: 1, display: 'flex', flexDirection: 'column', overflow: 'hidden' }}>
      <Topbar title="Employees" searchQuery={search} onSearchChange={setSearch} showActive={false} />
      <main style={{ flex: 1, overflowY: 'auto', padding: '18px 22px', display: 'flex', flexDirection: 'column', gap: 14 }}>
        <section style={{
          background: 'var(--color-surface-2)',
          border: '0.5px solid var(--color-border)',
          borderRadius: 'var(--radius-md)',
          padding: '15px 16px',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          gap: 16,
        }}>
          <div>
            <div style={{ fontSize: 18, fontWeight: 800 }}>Employee directory</div>
            <div style={{ fontSize: 12, color: 'var(--color-text-3)', marginTop: 4 }}>
              Existing employees can be reused while adding new call records.
            </div>
          </div>
          <div style={{
            minWidth: 92,
            textAlign: 'center',
            padding: '8px 11px',
            borderRadius: 'var(--radius-md)',
            background: 'var(--color-surface)',
            border: '0.5px solid var(--color-border)',
          }}>
            <div style={{ fontSize: 20, fontWeight: 800 }}>{employees.length}</div>
            <div style={{ fontSize: 10, color: 'var(--color-text-3)', textTransform: 'uppercase' }}>Employees</div>
          </div>
        </section>

        {error && <div style={{ color: 'var(--color-danger-text)', fontSize: 13 }}>{error}</div>}
        {loading ? (
          <div style={{ fontSize: 13, color: 'var(--color-text-3)' }}>Loading employees...</div>
        ) : (
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(220px, 1fr))', gap: 12 }}>
            {displayed.map(employee => <EmployeeCard key={employee.id} employee={employee} />)}
          </div>
        )}
      </main>
    </div>
  );
}
