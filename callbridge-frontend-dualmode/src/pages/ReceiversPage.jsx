import React, { useEffect, useMemo, useState } from 'react';
import Topbar from '../components/Topbar';
import { fetchReceivers } from '../api/api';

function valueOf(receiver, names, fallback = '--') {
  for (const name of names) {
    if (receiver[name]) return receiver[name];
  }
  return fallback;
}

export default function ReceiversPage() {
  const [receivers, setReceivers] = useState([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchReceivers()
      .then(setReceivers)
      .catch(() => setError('Could not load receivers. Start the backend and refresh this page.'))
      .finally(() => setLoading(false));
  }, []);

  const displayed = useMemo(() => {
    const q = search.toLowerCase();
    return receivers.filter(receiver => !q || [
      receiver.receiverId,
      receiver.receiverName,
      receiver.phoneNumber,
      receiver.receiverPhoneNumber,
      String(receiver.id || ''),
    ].some(value => (value || '').toLowerCase().includes(q)));
  }, [receivers, search]);

  return (
    <div style={{ flex: 1, display: 'flex', flexDirection: 'column', overflow: 'hidden' }}>
      <Topbar title="Receivers" searchQuery={search} onSearchChange={setSearch} showActive={false} />
      <main style={{ flex: 1, overflowY: 'auto', padding: '18px 22px', display: 'flex', flexDirection: 'column', gap: 14 }}>
        <section style={{
          display: 'grid',
          gridTemplateColumns: '1.4fr .6fr',
          gap: 12,
        }}>
          <div style={{
            background: 'var(--color-surface-2)',
            border: '0.5px solid var(--color-border)',
            borderRadius: 'var(--radius-md)',
            padding: 16,
          }}>
            <div style={{ fontSize: 18, fontWeight: 800 }}>Receiver directory</div>
            <div style={{ fontSize: 12, color: 'var(--color-text-3)', marginTop: 4 }}>
              Receiver IDs and phone details used by call records.
            </div>
          </div>
          <div style={{
            background: 'var(--color-surface)',
            border: '0.5px solid var(--color-border)',
            borderRadius: 'var(--radius-md)',
            padding: 16,
          }}>
            <div style={{ fontSize: 24, fontWeight: 800 }}>{receivers.length}</div>
            <div style={{ fontSize: 11, color: 'var(--color-text-3)' }}>Total receivers</div>
          </div>
        </section>

        {error && <div style={{ color: 'var(--color-danger-text)', fontSize: 13 }}>{error}</div>}
        <div style={{
          background: 'var(--color-surface)',
          border: '0.5px solid var(--color-border)',
          borderRadius: 'var(--radius-md)',
          overflow: 'hidden',
        }}>
          <div style={{
            display: 'grid',
            gridTemplateColumns: '120px 1fr 170px',
            gap: 10,
            padding: '10px 13px',
            background: 'var(--color-surface-2)',
            color: 'var(--color-text-3)',
            fontSize: 10,
            textTransform: 'uppercase',
            fontWeight: 800,
          }}>
            <span>Receiver ID</span>
            <span>Name</span>
            <span>Phone</span>
          </div>
          {loading ? (
            <div style={{ padding: 14, fontSize: 13, color: 'var(--color-text-3)' }}>Loading receivers...</div>
          ) : displayed.length === 0 ? (
            <div style={{ padding: 14, fontSize: 13, color: 'var(--color-text-3)' }}>No receivers found</div>
          ) : displayed.map(receiver => (
            <div key={receiver.id} style={{
              display: 'grid',
              gridTemplateColumns: '120px 1fr 170px',
              gap: 10,
              padding: '11px 13px',
              borderTop: '0.5px solid var(--color-border)',
              fontSize: 13,
              alignItems: 'center',
            }}>
              <span style={{ fontFamily: 'var(--font-mono)', fontSize: 11 }}>{valueOf(receiver, ['receiverId'])}</span>
              <span>{valueOf(receiver, ['receiverName'], 'Unnamed receiver')}</span>
              <span style={{ color: 'var(--color-text-2)', fontFamily: 'var(--font-mono)', fontSize: 11 }}>
                {valueOf(receiver, ['phoneNumber', 'receiverPhoneNumber'])}
              </span>
            </div>
          ))}
        </div>
      </main>
    </div>
  );
}
