import React, { useState, useEffect, useCallback } from 'react';
import Topbar from '../components/Topbar';
import StatsRow from '../components/StatsRow';
import CallTable from '../components/CallTable';
import DetailPanel from '../components/DetailPanel';
import AudioLibrary from '../components/AudioLibrary';
import ConnectingModal from '../components/ConnectingModal';
import NewRecordModal from '../components/NewRecordModal';
import HistoryModal from '../components/HistoryModal';
import { deleteCallRecord, fetchCallHistory, fetchCallRecords, fetchRecordings, initiateCall, updateCallRecordStatus } from '../api/api';
import { useWebSocket } from '../hooks/useWebSocket';

export default function Dashboard() {
  const [records,    setRecords]    = useState([]);
  const [recordings, setRecordings] = useState([]);
  const [loadError,  setLoadError]  = useState('');
  const [selected,   setSelected]   = useState(null);
  const [filter,     setFilter]     = useState('all');
  const [search,     setSearch]     = useState('');
  const [dialRecord, setDialRecord] = useState(null);
  const [dialPhase,  setDialPhase]  = useState(null); // 'dialing' | 'connected' | 'done'
  const [showNewRecord, setShowNewRecord] = useState(false);
  const [editRecord, setEditRecord] = useState(null);
  const [historyRecord, setHistoryRecord] = useState(null);
  const [historyEntries, setHistoryEntries] = useState([]);
  const [historyLoading, setHistoryLoading] = useState(false);
  const [historyError, setHistoryError] = useState('');
  const [lastSync, setLastSync] = useState(null);

  const loadCallRecords = useCallback(async () => {
    const data = await fetchCallRecords({
      search: search.trim(),
      status: filter,
    });
    setRecords(data);
    setSelected(prev => prev ? data.find(record => record.id === prev.id) || null : null);
    setLastSync(new Date());
    setLoadError('');
  }, [filter, search]);

  const loadRecordings = useCallback(async () => {
    const data = await fetchRecordings();
    setRecordings(data);
  }, []);

  // ── Load from Spring Boot on mount ─────────────────────────────────────────
  useEffect(() => {
    loadCallRecords()
      .catch(() => {
        setLoadError('Could not reach the backend API. Start the server, then refresh this page.');
      });

    loadRecordings().catch(() => {});

    const refreshTimer = setInterval(() => {
      loadCallRecords().catch(() => {});
      loadRecordings().catch(() => {});
    }, 8000);

    return () => clearInterval(refreshTimer);
  }, [loadCallRecords, loadRecordings]);

  // ── WebSocket: live call status updates from Spring Boot ───────────────────
  const handleStatusUpdate = useCallback(({ callId, status, action }) => {
    if (action === 'created' || action === 'deleted' || action === 'updated') {
      loadCallRecords().catch(() => {});
      return;
    }

    setRecords(prev => prev.map(r => r.id === callId ? { ...r, status } : r));
    // If the selected record was updated, refresh the panel
    setSelected(prev => prev && prev.id === callId ? { ...prev, status } : prev);
    setLastSync(new Date());
  }, [loadCallRecords]);

  useWebSocket(handleStatusUpdate);

  const handleStatusChange = async (record, status) => {
    try {
      const updated = await updateCallRecordStatus(record.id, status, 'Status changed manually');
      setRecords(prev => prev.map(r => r.id === updated.id ? updated : r));
      setSelected(prev => prev && prev.id === updated.id ? updated : prev);
    } catch {
      await loadCallRecords().catch(() => {});
    }
  };

  const handleShowHistory = async (record) => {
    setHistoryRecord(record);
    setHistoryEntries([]);
    setHistoryError('');
    setHistoryLoading(true);

    try {
      const entries = await fetchCallHistory(record.id);
      setHistoryEntries(entries);
    } catch {
      setHistoryError('Could not load call history. Check that the backend is running.');
    } finally {
      setHistoryLoading(false);
    }
  };

  const handleDeleteRecord = async (record) => {
    const confirmed = window.confirm(`Delete call record for ${record.employeeName}?`);
    if (!confirmed) return;

    try {
      await deleteCallRecord(record.id);
      setRecords(prev => prev.filter(r => r.id !== record.id));
      setSelected(prev => prev && prev.id === record.id ? null : prev);
    } catch {
      await loadCallRecords().catch(() => {});
    }
  };

  const displayed = records;

  // ── Initiate call flow ─────────────────────────────────────────────────────
  const handleDial = async (record, callMode = 'speak') => {
    setDialRecord(record);
    setDialPhase('dialing');

    try {
      const updated = await initiateCall(record.id, callMode);
      setRecords(prev => prev.map(r => r.id === updated.id ? updated : r));
      setSelected(prev => prev && prev.id === updated.id ? updated : prev);
      setDialRecord(updated);
      return;
    } catch (error) {
      window.alert(error.message || 'Could not start this call');
      setDialRecord(null);
      setDialPhase(null);
      await loadCallRecords().catch(() => {});
      return;
    }

  };

  const activeCount = records.filter(r => r.status === 'active').length;

  return (
    <>
      <div style={{ flex: 1, display: 'flex', flexDirection: 'column', overflow: 'hidden' }}>
        {/* Top bar */}
        <Topbar
          activeCount={activeCount}
          searchQuery={search}
          onSearchChange={setSearch}
          onNewRecord={() => {
            setEditRecord(null);
            setShowNewRecord(true);
          }}
        />

        {/* Scrollable content */}
        <main style={{
          flex: 1, overflowY: 'auto',
          padding: '18px 22px',
          display: 'flex', flexDirection: 'column', gap: 14,
        }}>
          <div style={{
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            gap: 12,
            padding: '9px 12px',
            border: '0.5px solid var(--color-border)',
            borderRadius: 'var(--radius-md)',
            background: 'var(--color-surface-2)',
            fontSize: 12,
            color: 'var(--color-text-2)',
          }}>
            <span style={{ display: 'inline-flex', alignItems: 'center', gap: 7 }}>
              <span style={{
                width: 7,
                height: 7,
                borderRadius: '50%',
                background: loadError ? 'var(--color-danger)' : '#22c55e',
                display: 'inline-block',
                boxShadow: loadError ? '0 0 0 4px rgba(248,66,66,0.12)' : '0 0 0 4px rgba(34,197,94,0.12)',
              }} />
              {loadError ? 'Backend unreachable' : 'Connected to backend'}
            </span>
            <span style={{ fontFamily: 'var(--font-mono)', color: 'var(--color-text-3)' }}>
              {lastSync ? `Last sync ${lastSync.toLocaleTimeString()}` : 'Waiting for backend sync'}
            </span>
          </div>

          {loadError && (
            <div style={{
              padding: '10px 12px',
              border: '0.5px solid var(--color-danger)',
              borderRadius: 'var(--radius-md)',
              background: 'var(--color-surface-2)',
              color: 'var(--color-danger-text)',
              fontSize: 12,
            }}>
              {loadError}
            </div>
          )}

          {/* Stats row */}
          <StatsRow records={records} />

          {/* Table + right panel */}
          <div style={{
            display: 'grid',
            gridTemplateColumns: '1fr 262px',
            gap: 14,
            alignItems: 'start',
          }}>
            {/* Call records table */}
            <CallTable
              records={displayed}
              selectedId={selected?.id}
              onSelect={setSelected}
              onDial={handleDial}
              onStatusChange={handleStatusChange}
              filter={filter}
              onFilterChange={setFilter}
            />

            {/* Right panel stack */}
            <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
              <DetailPanel
                record={selected}
                onDial={handleDial}
                onDelete={handleDeleteRecord}
                onHistory={handleShowHistory}
                onEdit={record => {
                  setEditRecord(record);
                  setShowNewRecord(true);
                }}
              />
              {dialRecord && (
                <ConnectingModal record={dialRecord} phase={dialPhase} />
              )}
              <AudioLibrary recordings={recordings} onRefresh={loadRecordings} />
            </div>
          </div>
        </main>
      </div>
      <NewRecordModal
        open={showNewRecord}
        editRecord={editRecord}
        onClose={() => {
          setShowNewRecord(false);
          setEditRecord(null);
        }}
        onCreated={loadCallRecords}
      />
      <HistoryModal
        record={historyRecord}
        entries={historyEntries}
        loading={historyLoading}
        error={historyError}
        onClose={() => setHistoryRecord(null)}
      />
    </>
  );
}
