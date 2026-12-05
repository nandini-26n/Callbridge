import React, { useCallback, useEffect, useMemo, useState } from 'react';
import Topbar from '../components/Topbar';
import { fetchCallRecords } from '../api/api';
import { useWebSocket } from '../hooks/useWebSocket';

function Metric({ label, value, helper, color = 'var(--color-text-1)' }) {
  return (
    <div style={{
      background: 'var(--color-surface)',
      border: '0.5px solid var(--color-border)',
      borderRadius: 'var(--radius-md)',
      padding: 15,
    }}>
      <div style={{ fontSize: 11, color: 'var(--color-text-3)', textTransform: 'uppercase', fontWeight: 800 }}>{label}</div>
      <div style={{ fontSize: 28, fontWeight: 800, color, marginTop: 6 }}>{value}</div>
      <div style={{ fontSize: 12, color: 'var(--color-text-2)', marginTop: 4 }}>{helper}</div>
    </div>
  );
}

function StatusBar({ label, count, total, color }) {
  const width = total > 0 ? `${Math.round((count / total) * 100)}%` : '0%';
  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 12 }}>
        <span style={{ fontWeight: 700 }}>{label}</span>
        <span style={{ color: 'var(--color-text-3)' }}>{count}</span>
      </div>
      <div style={{ height: 8, borderRadius: 8, background: 'var(--color-surface-2)', overflow: 'hidden' }}>
        <div style={{ width, height: '100%', background: color, borderRadius: 8 }} />
      </div>
    </div>
  );
}

export default function AnalyticsPage() {
  const [records, setRecords] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [lastSync, setLastSync] = useState(null);
  const [now, setNow] = useState(new Date());

  const loadRecords = useCallback(async () => {
    const data = await fetchCallRecords();
    setRecords(data);
    setLastSync(new Date());
  }, []);

  useEffect(() => {
    loadRecords()
      .catch(() => setError('Could not load analytics. Start the backend and refresh this page.'))
      .finally(() => setLoading(false));

    const refreshTimer = setInterval(() => {
      loadRecords().catch(() => {});
    }, 8000);
    const clockTimer = setInterval(() => setNow(new Date()), 1000);

    return () => {
      clearInterval(refreshTimer);
      clearInterval(clockTimer);
    };
  }, [loadRecords]);

  useWebSocket(({ callId, status, action }) => {
    if (action === 'created' || action === 'deleted') {
      loadRecords().catch(() => {});
      return;
    }

    setRecords(prev => prev.map(record => record.id === callId ? { ...record, status } : record));
    setLastSync(new Date());
  });

  const analytics = useMemo(() => {
    const total = records.length;
    const pending = records.filter(record => record.status === 'pending').length;
    const dialing = records.filter(record => record.status === 'dialing').length;
    const active = records.filter(record => record.status === 'active').length;
    const hold = records.filter(record => record.status === 'hold').length;
    const solved = records.filter(record => record.status === 'solved' || record.status === 'resolved').length;
    const failed = records.filter(record => record.status === 'failed').length;
    const recordings = new Set(records.map(record => record.recordingId).filter(Boolean)).size;
    const resolveRate = total > 0 ? Math.round((solved / total) * 100) : 0;
    return { total, pending, dialing, active, hold, solved, failed, recordings, resolveRate };
  }, [records]);

  const recent = records.slice().reverse().slice(0, 6);

  return (
    <div style={{ flex: 1, display: 'flex', flexDirection: 'column', overflow: 'hidden' }}>
      <Topbar title="Analytics" activeCount={analytics.active} />
      <main style={{ flex: 1, overflowY: 'auto', padding: '18px 22px', display: 'flex', flexDirection: 'column', gap: 14 }}>
        <section style={{
          background: 'linear-gradient(135deg, #0f5f7a 0%, #176b50 100%)',
          color: '#f8fbff',
          borderRadius: 'var(--radius-md)',
          padding: 18,
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          gap: 16,
        }}>
          <div>
            <div style={{ fontSize: 20, fontWeight: 800 }}>Live operations dashboard</div>
            <div style={{ fontSize: 12, opacity: 0.82, marginTop: 4 }}>
              WebSocket updates appear instantly, with automatic refresh every 8 seconds.
            </div>
          </div>
          <div style={{ textAlign: 'right', fontFamily: 'var(--font-mono)' }}>
            <div style={{ fontSize: 20, fontWeight: 800 }}>{now.toLocaleTimeString()}</div>
            <div style={{ fontSize: 11, opacity: 0.78 }}>
              {lastSync ? `Synced ${lastSync.toLocaleTimeString()}` : 'Waiting for sync'}
            </div>
          </div>
        </section>

        {error && <div style={{ color: 'var(--color-danger-text)', fontSize: 13 }}>{error}</div>}
        {loading ? (
          <div style={{ fontSize: 13, color: 'var(--color-text-3)' }}>Loading analytics...</div>
        ) : (
          <>
            <section style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: 10 }}>
              <Metric label="Total calls" value={analytics.total} helper="Records in MySQL" />
              <Metric label="Active now" value={analytics.active} helper={`${analytics.pending} pending, ${analytics.hold} on hold`} color="var(--color-primary)" />
              <Metric label="Solved" value={analytics.solved} helper={`${analytics.resolveRate}% success rate`} color="#3B6D11" />
              <Metric label="Audio clips" value={analytics.recordings} helper="Used by records" />
            </section>

            <section style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 14 }}>
              <div style={{
                background: 'var(--color-surface)',
                border: '0.5px solid var(--color-border)',
                borderRadius: 'var(--radius-md)',
                padding: 16,
                display: 'flex',
                flexDirection: 'column',
                gap: 14,
              }}>
                <div style={{ fontSize: 14, fontWeight: 800 }}>Status distribution</div>
                <StatusBar label="Pending" count={analytics.pending} total={analytics.total} color="#64748b" />
                <StatusBar label="Dialing" count={analytics.dialing} total={analytics.total} color="#8b5cf6" />
                <StatusBar label="Active" count={analytics.active} total={analytics.total} color="var(--color-primary)" />
                <StatusBar label="Hold" count={analytics.hold} total={analytics.total} color="#d97706" />
                <StatusBar label="Solved" count={analytics.solved} total={analytics.total} color="#3B6D11" />
                <StatusBar label="Failed" count={analytics.failed} total={analytics.total} color="var(--color-danger)" />
              </div>

              <div style={{
                background: 'var(--color-surface)',
                border: '0.5px solid var(--color-border)',
                borderRadius: 'var(--radius-md)',
                padding: 16,
              }}>
                <div style={{ fontSize: 14, fontWeight: 800, marginBottom: 10 }}>Recent call records</div>
                {recent.length === 0 ? (
                  <div style={{ fontSize: 12, color: 'var(--color-text-3)' }}>No records yet</div>
                ) : recent.map(record => (
                  <div key={record.id} style={{
                    display: 'grid',
                    gridTemplateColumns: '1fr 82px',
                    gap: 10,
                    padding: '9px 0',
                    borderTop: '0.5px solid var(--color-border)',
                    fontSize: 12,
                  }}>
                    <div>
                      <div style={{ fontWeight: 700 }}>{record.employeeName}</div>
                      <div style={{ color: 'var(--color-text-3)' }}>{record.callerId} to {record.receiverId}</div>
                    </div>
                    <div style={{
                      justifySelf: 'end',
                      alignSelf: 'center',
                      padding: '3px 8px',
                      borderRadius: 20,
                      background: 'var(--color-surface-2)',
                      fontSize: 11,
                      textTransform: 'capitalize',
                    }}>
                      {record.status}
                    </div>
                  </div>
                ))}
              </div>
            </section>
          </>
        )}
      </main>
    </div>
  );
}
