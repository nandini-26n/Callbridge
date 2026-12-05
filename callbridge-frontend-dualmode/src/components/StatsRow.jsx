import React from 'react';

export default function StatsRow({ records }) {
  const total     = records.length;
  const pending   = records.filter(r => r.status === 'pending').length;
  const active    = records.filter(r => r.status === 'active').length;
  const solved    = records.filter(r => r.status === 'solved' || r.status === 'resolved').length;
  const onHold    = records.filter(r => r.status === 'hold').length;
  const resolveRate = total > 0 ? Math.round((solved / total) * 100) : 0;
  const uniqueRec = new Set(records.map(r => r.recordingId)).size;

  const stats = [
    {
      label: 'Total calls',
      value: total,
      sub: `${pending} pending`,
      icon: '📞',
    },
    {
      label: 'Active now',
      value: active,
      sub: `${onHold} on hold`,
      color: 'var(--color-primary)',
      icon: '🔴',
    },
    {
      label: 'Solved',
      value: solved,
      sub: `${resolveRate}% success rate`,
      color: '#3B6D11',
      icon: '✅',
    },
    {
      label: 'Recordings used',
      value: uniqueRec,
      sub: 'distinct audio clips',
      icon: '🎵',
    },
  ];

  return (
    <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: 10 }}>
      {stats.map(s => (
        <div key={s.label} style={{
          background: 'var(--color-surface-2)',
          borderRadius: 'var(--radius-md)',
          padding: '13px 15px',
          border: '0.5px solid var(--color-border)',
        }}>
          <div style={{
            fontSize: 11, color: 'var(--color-text-3)',
            textTransform: 'uppercase', letterSpacing: '.06em', marginBottom: 5,
          }}>
            {s.label}
          </div>
          <div style={{
            fontSize: 24, fontWeight: 600,
            color: s.color || 'var(--color-text-1)',
            lineHeight: 1,
          }}>
            {s.value}
          </div>
          <div style={{ fontSize: 11, color: 'var(--color-text-2)', marginTop: 5 }}>
            {s.sub}
          </div>
        </div>
      ))}
    </div>
  );
}
