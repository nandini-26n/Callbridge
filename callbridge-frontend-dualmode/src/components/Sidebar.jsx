import React from 'react';

const NAV_ITEMS = [
  { id: 'dashboard',  label: 'Call log',      icon: 'log'   },
  { id: 'employees',  label: 'Employees',     icon: 'user'  },
  { id: 'devices',    label: 'Devices',       icon: 'device' },
  { id: 'receivers',  label: 'Receivers',     icon: 'phone' },
  { id: 'recordings', label: 'Audio library', icon: 'audio' },
  { id: 'analytics',  label: 'Analytics',     icon: 'chart' },
];

function NavIcon({ type }) {
  const s = { width: 15, height: 15, flexShrink: 0 };
  const p = { fill: 'none', stroke: 'currentColor', strokeWidth: 1.5 };
  if (type === 'log')
    return <svg style={s} viewBox="0 0 16 16" {...p}><rect x="2" y="2" width="12" height="12" rx="2"/><path d="M5 8h6M5 5.5h3M5 10.5h4"/></svg>;
  if (type === 'user')
    return <svg style={s} viewBox="0 0 16 16" {...p}><circle cx="8" cy="5.5" r="2.5"/><path d="M3 13c0-2.8 2.2-5 5-5s5 2.2 5 5"/></svg>;
  if (type === 'phone')
    return <svg style={s} viewBox="0 0 16 16" {...p}><path d="M4 2h2l1 3-1.5 1.5c1 2 2 3 3.5 3.5L10.5 8l3 1v2a1 1 0 0 1-1 1C5.5 12 4 5.5 4 4V2z"/></svg>;
  if (type === 'device')
    return <svg style={s} viewBox="0 0 16 16" {...p}><rect x="4.5" y="1.8" width="7" height="12.4" rx="1.5"/><path d="M7 12h2"/></svg>;
  if (type === 'audio')
    return <svg style={s} viewBox="0 0 16 16" {...p}><circle cx="8" cy="8" r="5"/><path d="M6 7h4M6 9h2"/></svg>;
  if (type === 'chart')
    return <svg style={s} viewBox="0 0 16 16" {...p}><path d="M2 12l3-3 2 2 4-5 3 1"/></svg>;
  return null;
}

export default function Sidebar({ activePage, onNavigate }) {
  return (
    <aside style={{
      width: 210,
      background: 'var(--color-surface)',
      borderRight: '0.5px solid var(--color-border)',
      display: 'flex',
      flexDirection: 'column',
      flexShrink: 0,
    }}>
      {/* Brand */}
      <div style={{
        padding: '18px 16px 14px',
        borderBottom: '0.5px solid var(--color-border)',
      }}>
        <div style={{ fontSize: 15, fontWeight: 600, color: 'var(--color-text-1)', display: 'flex', alignItems: 'center', gap: 8 }}>
          <div style={{
            width: 26, height: 26, borderRadius: 6,
            background: 'var(--color-primary)',
            display: 'flex', alignItems: 'center', justifyContent: 'center',
          }}>
            <svg width="13" height="13" viewBox="0 0 16 16" fill="none">
              <path d="M3 2h3l1.5 4L6 7.5C7.2 10 8.5 11.5 11 12.5L12.5 10l4 1.5V14a1 1 0 0 1-1 1C4 15 3 8 3 5V2z"
                fill="none" stroke="white" strokeWidth="1.3" strokeLinejoin="round"/>
            </svg>
          </div>
          CallBridge
        </div>
        <div style={{ fontSize: 11, color: 'var(--color-text-3)', marginTop: 2, paddingLeft: 34 }}>
          Agent Console
        </div>
      </div>

      {/* Navigation */}
      <nav style={{ padding: '10px 8px', flex: 1 }}>
        {NAV_ITEMS.map(item => (
          <button
            key={item.id}
            type="button"
            onClick={() => onNavigate(item.id)}
            style={{
              width: '100%',
              display: 'flex', alignItems: 'center', gap: 9,
              padding: '7px 10px', borderRadius: 'var(--radius-md)',
              fontSize: 13, marginBottom: 2, cursor: 'pointer',
              border: 'none',
              textAlign: 'left',
              background: activePage === item.id ? 'var(--color-surface-2)' : 'transparent',
              color: activePage === item.id ? 'var(--color-text-1)' : 'var(--color-text-2)',
              fontWeight: activePage === item.id ? 600 : 400,
              transition: 'background 0.15s',
            }}
          >
            <NavIcon type={item.icon} />
            {item.label}
            {activePage === item.id && (
              <div style={{
                width: 6, height: 6, borderRadius: '50%',
                background: '#22c55e', marginLeft: 'auto',
              }} />
            )}
          </button>
        ))}
      </nav>

      {/* Logged-in user */}
      <div style={{
        padding: '12px 14px',
        borderTop: '0.5px solid var(--color-border)',
        display: 'flex', alignItems: 'center', gap: 9,
      }}>
        <div style={{
          width: 30, height: 30, borderRadius: '50%',
          background: '#B5D4F4', color: '#0C447C',
          fontSize: 11, fontWeight: 600,
          display: 'flex', alignItems: 'center', justifyContent: 'center',
          flexShrink: 0,
        }}>AK</div>
        <div>
          <div style={{ fontSize: 12, fontWeight: 500 }}>Admin</div>
          <div style={{ fontSize: 11, color: 'var(--color-text-3)' }}>Supervisor</div>
        </div>
        <div style={{ marginLeft: 'auto', width: 7, height: 7, borderRadius: '50%', background: '#22c55e' }} />
      </div>
    </aside>
  );
}
