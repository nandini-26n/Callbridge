import React from 'react';

/**
 * ConnectingModal
 *
 * Displayed in the right panel when a call is being initiated.
 * Shows three phases:
 *   'dialing'   — spinner + "Dialing RC-XXXX…"
 *   'connected' — green spinner + "Connected — playing REC-XXX to receiver"
 *   'done'      — checkmark + "Audio complete. Call ended."
 */
export default function ConnectingModal({ record, phase }) {
  if (!record || !phase) return null;

  const messages = {
    dialing:   `Dialing ${record.receiverId}…`,
    connected: `Connected — playing ${record.recordingId} to receiver`,
    done:      'Audio complete. Call ended.',
  };

  const spinnerColor = phase === 'connected' ? '#22c55e' : 'var(--color-primary-mid)';
  const bgColor      = phase === 'connected' ? '#EAF3DE' : phase === 'done' ? 'var(--color-surface-2)' : 'var(--color-primary-light)';
  const borderColor  = phase === 'connected' ? '#22c55e' : phase === 'done' ? 'var(--color-border)' : 'var(--color-primary-mid)';

  return (
    <div style={{
      background: bgColor,
      border: `0.5px solid ${borderColor}`,
      borderRadius: 'var(--radius-lg)',
      padding: '16px',
      textAlign: 'center',
      transition: 'all 0.3s ease',
    }}>
      {/* Icon area */}
      <div style={{ display: 'flex', justifyContent: 'center', marginBottom: 10 }}>
        {phase === 'done' ? (
          // Checkmark
          <div style={{
            width: 36, height: 36, borderRadius: '50%',
            background: '#C0DD97', display: 'flex',
            alignItems: 'center', justifyContent: 'center',
          }}>
            <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
              <path d="M3 8l4 4 6-6" stroke="#27500A" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
            </svg>
          </div>
        ) : (
          // Spinner
          <div style={{
            width: 36, height: 36, borderRadius: '50%',
            border: `2px solid ${spinnerColor}20`,
            borderTopColor: spinnerColor,
            animation: 'spin 0.85s linear infinite',
          }} />
        )}
      </div>

      {/* Phase label */}
      <div style={{
        fontSize: 11, fontWeight: 500,
        color: phase === 'connected' ? '#27500A' : phase === 'done' ? 'var(--color-text-2)' : 'var(--color-primary)',
        textTransform: 'uppercase', letterSpacing: '.06em', marginBottom: 5,
      }}>
        {phase === 'dialing' ? 'Dialing' : phase === 'connected' ? 'Live' : 'Completed'}
      </div>

      {/* Message */}
      <div style={{ fontSize: 12, color: 'var(--color-text-2)', lineHeight: 1.5 }}>
        {messages[phase]}
      </div>

      {/* Receiver info */}
      {phase !== 'done' && (
        <div style={{
          marginTop: 10, fontSize: 11,
          fontFamily: 'var(--font-mono)',
          color: 'var(--color-text-3)',
        }}>
          {record.employeeName} → {record.receiverId}
        </div>
      )}

      <style>{`
        @keyframes spin {
          to { transform: rotate(360deg); }
        }
      `}</style>
    </div>
  );
}
