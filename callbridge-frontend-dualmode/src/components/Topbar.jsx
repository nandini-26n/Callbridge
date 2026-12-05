import React from 'react';
import { useTheme } from '../contexts/ThemeContext';

export default function Topbar({
  title = 'Call log',
  activeCount = 0,
  searchQuery = '',
  onSearchChange,
  onNewRecord,
  showActive = true,
}) {
  const { theme, toggleTheme } = useTheme();

  return (
    <header style={{
      background: 'var(--color-surface)',
      borderBottom: '0.5px solid var(--color-border)',
      padding: '0 22px',
      height: 52,
      display: 'flex',
      alignItems: 'center',
      gap: 14,
      flexShrink: 0,
    }}>
      <span style={{ fontSize: 15, fontWeight: 600 }}>{title}</span>

      {showActive && (
        <div style={{
          display: 'inline-flex', alignItems: 'center', gap: 5,
          padding: '3px 10px', borderRadius: 20,
          background: 'var(--color-danger-light)',
          color: 'var(--color-danger-text)',
          fontSize: 12, fontWeight: 500,
        }}>
          <span style={{
            width: 6, height: 6, borderRadius: '50%',
            background: 'var(--color-danger)',
            animation: 'blink 1.2s infinite',
            display: 'inline-block',
          }} />
          {activeCount} active
        </div>
      )}

      {onSearchChange && (
        <div style={{ position: 'relative', flex: 1, maxWidth: 300, marginLeft: 'auto' }}>
          <span style={{
            position: 'absolute', left: 10, top: '50%',
            transform: 'translateY(-50%)',
            color: 'var(--color-text-3)', fontSize: 11,
            pointerEvents: 'none',
          }}>Search</span>
          <input
            type="text"
            placeholder="Name, ID, issue..."
            value={searchQuery}
            onChange={e => onSearchChange(e.target.value)}
            style={{
              width: '100%',
              padding: '7px 12px 7px 56px',
              fontSize: 13,
              border: '0.5px solid var(--color-border)',
              borderRadius: 'var(--radius-md)',
              background: 'var(--color-surface-2)',
              color: 'var(--color-text-1)',
              outline: 'none',
              transition: 'border-color 0.15s',
            }}
            onFocus={e => e.target.style.borderColor = 'var(--color-primary-mid)'}
            onBlur={e => e.target.style.borderColor = 'var(--color-border)'}
          />
        </div>
      )}

      {onNewRecord && (
        <button
          onClick={onNewRecord}
          style={{
            padding: '7px 14px',
            borderRadius: 'var(--radius-md)',
            fontSize: 13, fontWeight: 500,
            border: 'none',
            background: 'var(--color-primary)',
            color: '#E6F1FB',
            cursor: 'pointer',
            transition: 'opacity 0.15s',
            marginLeft: onSearchChange ? 0 : 'auto',
          }}
          onMouseEnter={e => e.target.style.opacity = '0.85'}
          onMouseLeave={e => e.target.style.opacity = '1'}
        >
          + New record
        </button>
      )}

      <button
        type="button"
        onClick={toggleTheme}
        title={theme === 'dark' ? 'Switch to light mode' : 'Switch to dark mode'}
        aria-label={theme === 'dark' ? 'Switch to light mode' : 'Switch to dark mode'}
        style={{
          width: 34,
          height: 34,
          borderRadius: '50%',
          border: '0.5px solid var(--color-border)',
          background: 'var(--color-surface-2)',
          color: 'var(--color-text-1)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          marginLeft: onSearchChange || onNewRecord ? 0 : 'auto',
        }}
      >
        {theme === 'dark' ? (
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
            <circle cx="8" cy="8" r="3.2" stroke="currentColor" strokeWidth="1.5" />
            <path d="M8 1.8v1.5M8 12.7v1.5M1.8 8h1.5M12.7 8h1.5M3.6 3.6l1.1 1.1M11.3 11.3l1.1 1.1M12.4 3.6l-1.1 1.1M4.7 11.3l-1.1 1.1" stroke="currentColor" strokeWidth="1.4" strokeLinecap="round" />
          </svg>
        ) : (
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
            <path d="M12.8 10.3A5.5 5.5 0 0 1 5.7 3.2 5.7 5.7 0 1 0 12.8 10.3z" stroke="currentColor" strokeWidth="1.5" strokeLinejoin="round" />
          </svg>
        )}
      </button>
    </header>
  );
}
