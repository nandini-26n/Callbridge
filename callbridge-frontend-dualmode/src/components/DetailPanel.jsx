import React from 'react';

export default function DetailPanel({ record, onDial, onDelete, onHistory, onEdit }) {
  if (!record) {
    return (
      <div style={{
        background: 'var(--color-surface)',
        border: '0.5px solid var(--color-border)',
        borderRadius: 'var(--radius-lg)',
        padding: 18,
      }}>
        <div style={{ fontWeight: 500, marginBottom: 8, fontSize: 13 }}>Select a record</div>
        <div style={{ fontSize: 12, color: 'var(--color-text-3)', lineHeight: 1.8 }}>
          Click any row in the table to view its full details here.<br /><br />
          Clicking a <span style={{ color: 'var(--color-primary)', fontFamily: 'var(--font-mono)', fontSize: 11 }}>Receiver ID</span> starts a normal speak call.
        </div>
      </div>
    );
  }

  const details = [
    { k: 'Employee no.',   v: record.employeeNo,       mono: true  },
    { k: 'Caller ID',      v: record.callerId,         mono: true  },
    { k: 'Caller name',    v: record.callerName || '--'            },
    { k: 'Receiver ID',    v: record.receiverId,       mono: true, link: true },
    { k: 'Receiver name',  v: record.receiverName || '--', link: true },
    { k: 'Issue',          v: record.issue                         },
    { k: 'Recording ID',   v: record.recordingId,      mono: true  },
    { k: 'Audio clip',     v: record.recordingLabel                },
    { k: 'Status',         v: record.status                        },
  ];

  const statusColors = {
    pending:  { bg: '#EEF2F7', color: '#334155' },
    dialing:  { bg: '#EEE7FE', color: '#5B21B6' },
    active:   { bg: '#E6F1FB', color: '#0C447C' },
    solved:   { bg: '#EAF3DE', color: '#27500A' },
    resolved: { bg: '#EAF3DE', color: '#27500A' },
    hold:     { bg: '#FAEEDA', color: '#633806' },
    failed:   { bg: '#FBE8E8', color: '#7F1D1D' },
  };
  const sc = statusColors[record.status] || statusColors.pending;

  // Step indicators: step1 always done, step2 depends on status, step3 done if resolved
  const stepDone  = { bg: '#C0DD97', color: '#27500A' };
  const stepCur   = { bg: '#378ADD', color: '#fff'    };
  const stepWait  = { bg: '#D3D1C7', color: '#444441' };

  const isSolved = record.status === 'solved' || record.status === 'resolved';
  const step2Style = isSolved ? stepDone : record.status === 'active' ? stepCur : stepWait;
  const step3Style = isSolved ? stepDone : stepWait;

  const steps = [
    { label: `Connect to ${record.receiverName || record.receiverId}`, style: stepDone  },
    { label: 'App auto-dials receiver\'s phone',        style: step2Style },
    { label: 'Speak live or play assigned audio',       style: step3Style },
  ];

  return (
    <div style={{
      background: 'var(--color-surface)',
      border: '0.5px solid var(--color-border)',
      borderRadius: 'var(--radius-lg)',
      padding: 18,
    }}>
      {/* Header */}
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 14 }}>
        <div style={{ fontWeight: 600, fontSize: 14 }}>{record.employeeName}</div>
        <span style={{
          fontSize: 11, padding: '2px 8px', borderRadius: 20,
          fontWeight: 500, background: sc.bg, color: sc.color,
        }}>
          {isSolved ? 'Solved' : record.status.charAt(0).toUpperCase() + record.status.slice(1)}
        </span>
      </div>

      {/* Details rows */}
      {details.map(row => (
        <div key={row.k} style={{
          display: 'flex', justifyContent: 'space-between', alignItems: 'center',
          padding: '6px 0',
          borderBottom: '0.5px solid var(--color-border)',
          fontSize: 12,
        }}>
          <span style={{ color: 'var(--color-text-2)' }}>{row.k}</span>
          <span
            onClick={row.link ? () => onDial(record, 'speak') : undefined}
            style={{
              fontFamily: row.mono ? 'var(--font-mono)' : 'inherit',
              fontSize: row.mono ? 11 : 12,
              color: row.link ? 'var(--color-primary)' : 'var(--color-text-1)',
              fontWeight: 500,
              cursor: row.link ? 'pointer' : 'default',
              textDecoration: row.link ? 'underline dotted' : 'none',
            }}
          >
            {row.v}
          </span>
        </div>
      ))}

      {/* Call flow steps */}
      <div style={{
        background: 'var(--color-surface-2)',
        borderRadius: 'var(--radius-md)',
        padding: '10px 13px', marginTop: 14,
      }}>
        <div style={{
          fontSize: 10, fontWeight: 500, color: 'var(--color-text-3)',
          textTransform: 'uppercase', letterSpacing: '.05em', marginBottom: 10,
        }}>
          Call flow
        </div>
        {steps.map((step, i) => (
          <div key={i} style={{ display: 'flex', alignItems: 'flex-start', gap: 8, marginBottom: i < 2 ? 8 : 0 }}>
            <div style={{
              width: 18, height: 18, borderRadius: '50%', flexShrink: 0, marginTop: 1,
              background: step.style.bg, color: step.style.color,
              fontSize: 10, fontWeight: 600,
              display: 'flex', alignItems: 'center', justifyContent: 'center',
            }}>
              {i + 1}
            </div>
            <span style={{ fontSize: 12, color: 'var(--color-text-2)', lineHeight: 1.5 }}>
              {step.label}
            </span>
          </div>
        ))}
      </div>

      {/* Action buttons */}
      <div style={{ display: 'flex', gap: 8, marginTop: 14 }}>
        <button
          onClick={() => onDial(record, 'speak')}
          style={{
            flex: 1, padding: '8px 0', borderRadius: 'var(--radius-md)',
            fontSize: 13, fontWeight: 500, border: 'none',
            background: 'var(--color-primary)', color: '#E6F1FB', cursor: 'pointer',
            transition: 'opacity 0.15s',
          }}
          onMouseEnter={e => e.currentTarget.style.opacity = '0.85'}
          onMouseLeave={e => e.currentTarget.style.opacity = '1'}
        >
          Speak
        </button>
        <button
          onClick={() => onDial(record, 'play_audio')}
          disabled={!record.recordingId}
          title={record.recordingId ? 'Connect and play assigned audio' : 'Play Audio requires an assigned recording'}
          style={{
            flex: 1, padding: '8px 0', borderRadius: 'var(--radius-md)',
            fontSize: 13, fontWeight: 500, border: 'none',
            background: record.recordingId ? '#166534' : 'var(--color-surface-2)',
            color: record.recordingId ? '#EAF7EF' : 'var(--color-text-3)',
            cursor: record.recordingId ? 'pointer' : 'not-allowed',
            transition: 'opacity 0.15s',
          }}
          onMouseEnter={e => e.currentTarget.style.opacity = '0.85'}
          onMouseLeave={e => e.currentTarget.style.opacity = '1'}
        >
          Play Audio
        </button>
        <button
          onClick={() => onHistory(record)}
          style={{
            padding: '8px 14px', borderRadius: 'var(--radius-md)',
            fontSize: 13, fontWeight: 500, cursor: 'pointer',
            border: '0.5px solid var(--color-border)',
            background: 'var(--color-surface-2)', color: 'var(--color-text-1)',
          }}
        >
          History
        </button>
      </div>
      <button
        onClick={() => onEdit(record)}
        style={{
          width: '100%',
          marginTop: 8,
          padding: '8px 0',
          borderRadius: 'var(--radius-md)',
          fontSize: 13,
          fontWeight: 600,
          cursor: 'pointer',
          border: '0.5px solid var(--color-border)',
          background: 'var(--color-surface-2)',
          color: 'var(--color-text-1)',
        }}
      >
        Edit record
      </button>
      <button
        onClick={() => onDelete(record)}
        style={{
          width: '100%',
          marginTop: 8,
          padding: '8px 0',
          borderRadius: 'var(--radius-md)',
          fontSize: 13,
          fontWeight: 600,
          cursor: 'pointer',
          border: '0.5px solid var(--color-danger)',
          background: 'var(--color-danger-light)',
          color: 'var(--color-danger-text)',
        }}
      >
        Delete record
      </button>
    </div>
  );
}
