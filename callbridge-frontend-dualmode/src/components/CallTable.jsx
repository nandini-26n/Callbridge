import React from 'react';
import CallRow from './CallRow';

const HEADERS = [
  { label: 'Sr.',         w: '4%'  },
  { label: 'Employee',    w: '12%' },
  { label: 'Emp. No.',    w: '8%'  },
  { label: 'Caller',      w: '10%' },
  { label: 'Receiver',    w: '12%' },
  { label: 'Issue',       w: '13%' },
  { label: 'Recording',   w: '9%'  },
  { label: 'Status',      w: '9%'  },
  { label: 'Action',      w: '15%' },
];

export default function CallTable({
  records, selectedId, onSelect, onDial, onStatusChange, filter, onFilterChange,
}) {
  const isBusy = status => status === 'dialing' || status === 'active';

  const getConnectDisabledReason = record => {
    if (record.status === 'dialing') return 'Call is already dialing';
    if (record.status === 'active') return 'Call is already active';

    const conflict = records.find(other =>
      other.id !== record.id
      && isBusy(other.status)
      && (
        other.receiverId === record.receiverId
        || other.employeeNo === record.employeeNo
      )
    );

    if (!conflict) return '';
    if (conflict.receiverId === record.receiverId) return 'Receiver is already in a dialing or active call';
    return 'Employee already has a dialing or active call';
  };

  return (
    <div style={{
      background: 'var(--color-surface)',
      border: '0.5px solid var(--color-border)',
      borderRadius: 'var(--radius-lg)',
      overflow: 'hidden',
    }}>
      {/* Header bar */}
      <div style={{
        padding: '12px 18px',
        borderBottom: '0.5px solid var(--color-border)',
        display: 'flex', alignItems: 'center', gap: 10,
      }}>
        <span style={{ fontSize: 13, fontWeight: 600, flex: 1 }}>
          Call records
          <span style={{ fontSize: 11, fontWeight: 400, color: 'var(--color-text-3)', marginLeft: 8 }}>
            {records.length} shown
          </span>
        </span>
        <div style={{ display: 'flex', gap: 4 }}>
          {['all', 'pending', 'dialing', 'active', 'solved', 'hold', 'failed'].map(f => (
            <button
              key={f}
              onClick={() => onFilterChange(f)}
              style={{
                padding: '4px 12px', borderRadius: 20, fontSize: 12, fontWeight: 500,
                border: '0.5px solid var(--color-border)',
                background: filter === f ? 'var(--color-surface-2)' : 'transparent',
                color: filter === f ? 'var(--color-text-1)' : 'var(--color-text-3)',
                cursor: 'pointer',
              }}
            >
              {f === 'all' ? 'All' : f.charAt(0).toUpperCase() + f.slice(1)}
            </button>
          ))}
        </div>
      </div>

      {/* Single table — no separate scroll wrapper so header stays locked to body */}
      <div style={{ overflowX: 'auto' }}>
        <table style={{
          width: '100%',
          borderCollapse: 'collapse',
          tableLayout: 'fixed',
        }}>
          <colgroup>
            {HEADERS.map(h => <col key={h.label} style={{ width: h.w }} />)}
          </colgroup>

          <thead>
            <tr>
              {HEADERS.map(h => (
                <th key={h.label} style={{
                  fontSize: 11, fontWeight: 500,
                  color: 'var(--color-text-3)',
                  textTransform: 'uppercase',
                  letterSpacing: '.05em',
                  padding: '9px 12px',
                  textAlign: 'left',
                  borderBottom: '0.5px solid var(--color-border)',
                  background: 'var(--color-surface-2)',
                  whiteSpace: 'nowrap',
                  overflow: 'hidden',
                }}>
                  {h.label}
                </th>
              ))}
            </tr>
          </thead>

          <tbody>
            {records.length === 0 ? (
              <tr>
                <td colSpan={9} style={{
                  padding: 40, textAlign: 'center',
                  color: 'var(--color-text-3)', fontSize: 13,
                }}>
                  No records found
                </td>
              </tr>
            ) : (
              records.map((r, i) => (
                <CallRow
                  key={r.id}
                  record={r}
                  index={i}
                  selected={selectedId === r.id}
                  onSelect={onSelect}
                  onDial={onDial}
                  onStatusChange={onStatusChange}
                  isLast={i === records.length - 1}
                  connectDisabledReason={getConnectDisabledReason(r)}
                />
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
