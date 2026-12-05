import React, { useCallback, useEffect, useState } from 'react';
import Topbar from '../components/Topbar';
import AudioLibrary from '../components/AudioLibrary';
import { fetchRecordings } from '../api/api';

export default function RecordingsPage() {
  const [recordings, setRecordings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadRecordings = useCallback(async () => {
    const data = await fetchRecordings();
    setRecordings(data);
  }, []);

  useEffect(() => {
    loadRecordings()
      .catch(() => setError('Could not load recordings. Start the backend and refresh this page.'))
      .finally(() => setLoading(false));
  }, [loadRecordings]);

  const withFiles = recordings.filter(recording => recording.fileUrl).length;

  return (
    <div style={{ flex: 1, display: 'flex', flexDirection: 'column', overflow: 'hidden' }}>
      <Topbar title="Audio library" showActive={false} />
      <main style={{ flex: 1, overflowY: 'auto', padding: '18px 22px', display: 'grid', gridTemplateColumns: 'minmax(360px, 520px) 1fr', gap: 14, alignItems: 'start' }}>
        <AudioLibrary recordings={recordings} onRefresh={loadRecordings} />

        <section style={{
          background: 'var(--color-surface)',
          border: '0.5px solid var(--color-border)',
          borderRadius: 'var(--radius-md)',
          padding: 16,
          display: 'flex',
          flexDirection: 'column',
          gap: 14,
        }}>
          <div>
            <div style={{ fontSize: 18, fontWeight: 800 }}>Recording operations</div>
            <div style={{ fontSize: 12, color: 'var(--color-text-3)', marginTop: 4 }}>
              Upload sample clips now, then reuse them from the new record form.
            </div>
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 10 }}>
            {[
              ['Clips', recordings.length],
              ['Playable', withFiles],
              ['Missing files', recordings.length - withFiles],
            ].map(([label, value]) => (
              <div key={label} style={{
                background: 'var(--color-surface-2)',
                border: '0.5px solid var(--color-border)',
                borderRadius: 'var(--radius-md)',
                padding: 12,
              }}>
                <div style={{ fontSize: 22, fontWeight: 800 }}>{value}</div>
                <div style={{ fontSize: 11, color: 'var(--color-text-3)' }}>{label}</div>
              </div>
            ))}
          </div>

          {error && <div style={{ color: 'var(--color-danger-text)', fontSize: 13 }}>{error}</div>}
          {loading && <div style={{ fontSize: 13, color: 'var(--color-text-3)' }}>Loading recordings...</div>}

          <div style={{
            padding: 12,
            borderRadius: 'var(--radius-md)',
            background: 'var(--color-surface-2)',
            color: 'var(--color-text-2)',
            fontSize: 12,
            lineHeight: 1.6,
          }}>
            Keep the four pre-existing demo recordings, then add new ones as needed. Records linked to a recording will block delete, which protects call history from broken audio references.
          </div>
        </section>
      </main>
    </div>
  );
}
