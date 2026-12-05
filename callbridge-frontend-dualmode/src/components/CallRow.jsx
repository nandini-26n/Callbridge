import React from 'react';

const AVATAR_COLORS = [
  ['#B5D4F4', '#0C447C'],
  ['#9FE1CB', '#085041'],
  ['#F5C4B3', '#712B13'],
  ['#CECBF6', '#3C3489'],
  ['#C0DD97', '#27500A'],
];

export default function CallRow({ record, index, selected, onSelect, onDial, onStatusChange, isLast, connectDisabledReason }) {
  const [bg, fg] = AVATAR_COLORS[index % AVATAR_COLORS.length];
  const initials = record.employeeName
    .split(' ').map(w => w[0]).join('').slice(0, 2).toUpperCase();
  const actionLabel = record.status === 'active'
    ? 'On call'
    : record.status === 'dialing'
      ? 'Dialing'
      : connectDisabledReason
        ? 'Busy'
        : 'Speak';
  const canStartCall = !connectDisabledReason;
  const playAudioDisabledReason = connectDisabledReason
    || (!record.recordingId ? 'Play Audio requires an assigned recording' : '');

  const td = {
    padding: '11px 12px',
    verticalAlign: 'middle',
    fontSize: 13,
    overflow: 'hidden',
    textOverflow: 'ellipsis',
    whiteSpace: 'nowrap',
    borderBottom: isLast ? 'none' : '0.5px solid var(--color-border)',
  };

  return (
    <tr
      onClick={() => onSelect(record)}
      style={{
        cursor: 'pointer',
        background: selected ? 'var(--color-selected-row)' : 'transparent',
        boxShadow: selected ? 'inset 3px 0 0 var(--color-primary), inset 0 -1px 0 var(--color-primary-mid)' : 'none',
        outline: selected ? '1px solid var(--color-primary-mid)' : 'none',
        outlineOffset: -1,
        transition: 'background 0.12s, box-shadow 0.12s, outline-color 0.12s',
      }}
      onMouseEnter={e => { if (!selected) e.currentTarget.style.background = 'var(--color-surface-2)'; }}
      onMouseLeave={e => { if (!selected) e.currentTarget.style.background = 'transparent'; }}
    >
      {/* Sr. */}
      <td style={{ ...td, color: 'var(--color-text-3)', fontFamily: 'var(--font-mono)', fontSize: 11 }}>
        {String(index + 1).padStart(2, '0')}
      </td>

      {/* Employee */}
      <td style={td}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 7, overflow: 'hidden' }}>
          <div style={{
            width: 26, height: 26, borderRadius: '50%', flexShrink: 0,
            background: bg, color: fg, fontSize: 10, fontWeight: 600,
            display: 'flex', alignItems: 'center', justifyContent: 'center',
          }}>
            {initials}
          </div>
          <span style={{ fontWeight: 500, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
            {record.employeeName}
          </span>
        </div>
      </td>

      {/* Emp. No. */}
      <td style={{ ...td, fontFamily: 'var(--font-mono)', fontSize: 11, color: 'var(--color-text-2)' }}>
        {record.employeeNo}
      </td>

      {/* Caller */}
      <td style={{ ...td, fontSize: 11, color: 'var(--color-text-2)' }}>
        <div style={{ display: 'flex', flexDirection: 'column', gap: 2, overflow: 'hidden' }}>
          <span style={{ fontFamily: 'var(--font-mono)', overflow: 'hidden', textOverflow: 'ellipsis' }}>{record.callerId}</span>
          {record.callerName && (
            <span style={{ color: 'var(--color-text-1)', overflow: 'hidden', textOverflow: 'ellipsis' }}>
              {record.callerName}
            </span>
          )}
        </div>
      </td>

      {/* Receiver */}
      <td style={td}>
        <div style={{ display: 'flex', flexDirection: 'column', gap: 2, overflow: 'hidden' }}>
          <span
            onClick={e => { e.stopPropagation(); onDial(record, 'speak'); }}
            title="Click to auto-dial"
            style={{
              color: 'var(--color-primary)',
              fontWeight: 600,
              textDecoration: 'underline',
              textDecorationStyle: 'dotted',
              cursor: 'pointer',
              overflow: 'hidden',
              textOverflow: 'ellipsis',
            }}
          >
            {record.receiverName || 'Unnamed receiver'}
          </span>
          <span style={{ fontFamily: 'var(--font-mono)', fontSize: 10, color: 'var(--color-text-3)' }}>
            {record.receiverId}
          </span>
        </div>
      </td>

      {/* Issue */}
      <td style={{ ...td, fontSize: 12 }}>
        {record.issue}
      </td>

      {/* Recording */}
      <td style={td}>
        <div style={{
          display: 'inline-flex', alignItems: 'center', gap: 4,
          background: 'var(--color-surface-2)',
          border: '0.5px solid var(--color-border)',
          borderRadius: 'var(--radius-sm)', padding: '2px 7px',
        }}>
          <svg width="8" height="8" viewBox="0 0 12 12" fill="none">
            <circle cx="6" cy="6" r="5" stroke="var(--color-text-3)" strokeWidth="1.2"/>
            <polygon points="5,4 5,8 9,6" fill="var(--color-text-3)"/>
          </svg>
          <span style={{ fontFamily: 'var(--font-mono)', fontSize: 10, color: 'var(--color-text-2)' }}>
            {record.recordingId}
          </span>
        </div>
      </td>

      {/* Status */}
      <td style={td}>
        <select
          value={record.status}
          onClick={e => e.stopPropagation()}
          onChange={e => onStatusChange(record, e.target.value)}
          style={{
            width: '100%',
            minWidth: 86,
            padding: '3px 6px',
            borderRadius: 'var(--radius-sm)',
            border: '0.5px solid var(--color-border)',
            background: 'var(--color-surface)',
            color: 'var(--color-text-1)',
            fontSize: 11,
            fontWeight: 600,
            outline: 'none',
          }}
        >
          <option value="pending">Pending</option>
          <option value="hold">Hold</option>
          <option value="dialing">Dialing</option>
          <option value="active">Active</option>
          <option value="solved">Solved</option>
          <option value="failed">Failed</option>
        </select>
      </td>

      {/* Action */}
      <td style={td}>
        <div style={{ display: 'flex', gap: 6 }}>
          <button
            disabled={!canStartCall}
            title={connectDisabledReason || 'Connect and speak'}
            onClick={e => {
              e.stopPropagation();
              if (canStartCall) onDial(record, 'speak');
            }}
            style={{
              flex: 1,
              minWidth: 0,
              padding: '4px 8px', fontSize: 11, borderRadius: 20, fontWeight: 500,
              border: '0.5px solid var(--color-primary-mid)',
              background: connectDisabledReason
                ? 'var(--color-surface-2)'
                : record.status === 'active' || record.status === 'dialing'
                  ? 'var(--color-success)'
                  : 'var(--color-primary-light)',
              color: connectDisabledReason
                ? 'var(--color-text-3)'
                : record.status === 'active' || record.status === 'dialing'
                  ? '#fff'
                  : 'var(--color-primary)',
              cursor: connectDisabledReason ? 'not-allowed' : 'pointer',
              whiteSpace: 'nowrap',
              opacity: connectDisabledReason ? 0.85 : 1,
            }}
            onMouseEnter={e => e.currentTarget.style.opacity = '0.8'}
            onMouseLeave={e => e.currentTarget.style.opacity = connectDisabledReason ? '0.85' : '1'}
          >
            {actionLabel}
          </button>
          <button
            disabled={Boolean(playAudioDisabledReason)}
            title={playAudioDisabledReason || 'Connect and play assigned audio'}
            onClick={e => {
              e.stopPropagation();
              if (!playAudioDisabledReason) onDial(record, 'play_audio');
            }}
            style={{
              flex: 1,
              minWidth: 0,
              padding: '4px 8px', fontSize: 11, borderRadius: 20, fontWeight: 500,
              border: '0.5px solid var(--color-border)',
              background: playAudioDisabledReason ? 'var(--color-surface-2)' : '#EAF7EF',
              color: playAudioDisabledReason ? 'var(--color-text-3)' : '#166534',
              cursor: playAudioDisabledReason ? 'not-allowed' : 'pointer',
              whiteSpace: 'nowrap',
              opacity: playAudioDisabledReason ? 0.85 : 1,
            }}
            onMouseEnter={e => e.currentTarget.style.opacity = '0.8'}
            onMouseLeave={e => e.currentTarget.style.opacity = playAudioDisabledReason ? '0.85' : '1'}
          >
            Play
          </button>
        </div>
      </td>
    </tr>
  );
}
