import React from 'react';

function formatStatus(status) {
  if (!status) return 'New';
  return status.charAt(0).toUpperCase() + status.slice(1);
}

function formatDate(value) {
  if (!value) return '';
  return new Date(value).toLocaleString();
}

export default function HistoryModal({ record, entries, loading, error, onClose }) {
  if (!record) return null;

  return (
    <div style={{
      position: 'fixed',
      inset: 0,
      zIndex: 45,
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center',
      background: 'rgba(0,0,0,0.22)',
      padding: 18,
    }}>
      <div style={{
        width: 'min(520px, 100%)',
        maxHeight: 'calc(100vh - 36px)',
        background: 'var(--color-surface)',
        border: '0.5px solid var(--color-border)',
        borderRadius: 'var(--radius-lg)',
        boxShadow: '0 18px 50px rgba(0,0,0,0.18)',
        overflow: 'hidden',
        display: 'flex',
        flexDirection: 'column',
      }}>
        <div style={{
          padding: '15px 18px',
          borderBottom: '0.5px solid var(--color-border)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
        }}>
          <div>
            <div style={{ fontSize: 15, fontWeight: 700 }}>Call history</div>
            <div style={{ fontSize: 12, color: 'var(--color-text-3)', marginTop: 2 }}>
              {record.employeeName} · {record.receiverId}
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close"
            style={{
              width: 30,
              height: 30,
              borderRadius: '50%',
              border: '0.5px solid var(--color-border)',
              background: 'var(--color-surface-2)',
              color: 'var(--color-text-2)',
              fontSize: 18,
              lineHeight: 1,
            }}
          >
            x
          </button>
        </div>

        <div style={{ padding: 18, overflowY: 'auto' }}>
          {loading && (
            <div style={{ fontSize: 13, color: 'var(--color-text-3)' }}>Loading history...</div>
          )}

          {error && (
            <div style={{
              padding: '9px 11px',
              borderRadius: 'var(--radius-md)',
              background: 'var(--color-danger-light)',
              color: 'var(--color-danger-text)',
              fontSize: 12,
            }}>
              {error}
            </div>
          )}

          {!loading && !error && entries.length === 0 && (
            <div style={{ fontSize: 13, color: 'var(--color-text-3)' }}>No history yet</div>
          )}

          {!loading && !error && entries.map(entry => (
            <div
              key={entry.id}
              style={{
                padding: '11px 0',
                borderBottom: '0.5px solid var(--color-border)',
                display: 'flex',
                flexDirection: 'column',
                gap: 5,
              }}
            >
              <div style={{ display: 'flex', justifyContent: 'space-between', gap: 10 }}>
                <div style={{ fontSize: 13, fontWeight: 700 }}>
                  {formatStatus(entry.oldStatus)} → {formatStatus(entry.newStatus)}
                </div>
                <div style={{ fontSize: 11, color: 'var(--color-text-3)', whiteSpace: 'nowrap' }}>
                  {formatDate(entry.changedAt)}
                </div>
              </div>
              <div style={{ fontSize: 12, color: 'var(--color-text-2)' }}>{entry.note}</div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
