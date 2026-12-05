import React, { useRef, useState } from 'react';
import { createRecording, deleteRecording, uploadRecordingFile } from '../api/api';

const API_ORIGIN = (process.env.REACT_APP_API_BASE || '').replace(/\/api\/?$/, '');

const inputStyle = {
  width: '100%',
  padding: '6px 8px',
  border: '0.5px solid var(--color-border)',
  borderRadius: 'var(--radius-sm)',
  background: 'var(--color-surface)',
  color: 'var(--color-text-1)',
  fontSize: 12,
  outline: 'none',
};

function resolveFileUrl(fileUrl) {
  if (!fileUrl) return '';
  if (fileUrl.startsWith('http')) return fileUrl;
  return `${API_ORIGIN}${fileUrl}`;
}

function PlayIcon() {
  return (
    <svg width="10" height="10" viewBox="0 0 12 12" fill="none">
      <circle cx="6" cy="6" r="5.5" stroke="var(--color-primary-mid)" strokeWidth="1"/>
      <polygon points="5,3.5 5,8.5 9.5,6" fill="var(--color-primary)"/>
    </svg>
  );
}

export default function AudioLibrary({ recordings, onRefresh }) {
  const fileInputs = useRef({});
  const [showCreate, setShowCreate] = useState(false);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [form, setForm] = useState({
    recordingId: '',
    label: '',
    duration: '',
    file: null,
  });

  const updateField = (name, value) => {
    setForm(prev => ({ ...prev, [name]: value }));
  };

  const handleUploadExisting = async (recording, file) => {
    if (!file) return;

    setSaving(true);
    setError('');
    try {
      await uploadRecordingFile(recording.id, file);
      await onRefresh();
    } catch {
      setError('Could not upload audio file.');
    } finally {
      setSaving(false);
      if (fileInputs.current[recording.id]) {
        fileInputs.current[recording.id].value = '';
      }
    }
  };

  const handleCreate = async (event) => {
    event.preventDefault();
    if (!form.recordingId.trim() || !form.label.trim() || !form.file || saving) return;

    setSaving(true);
    setError('');
    try {
      await createRecording({
        recordingId: form.recordingId.trim(),
        label: form.label.trim(),
        duration: form.duration.trim(),
      }, form.file);
      setForm({ recordingId: '', label: '', duration: '', file: null });
      setShowCreate(false);
      await onRefresh();
    } catch {
      setError('Could not create recording.');
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (recording) => {
    const confirmed = window.confirm(`Delete ${recording.recordingId}?`);
    if (!confirmed) return;

    setSaving(true);
    setError('');
    try {
      await deleteRecording(recording.id);
      await onRefresh();
    } catch {
      setError('Could not delete. This recording may be used by call records.');
    } finally {
      setSaving(false);
    }
  };

  return (
    <div style={{
      background: 'var(--color-surface)',
      border: '0.5px solid var(--color-border)',
      borderRadius: 'var(--radius-lg)',
      padding: '14px 16px',
    }}>
      <div style={{
        display: 'flex', alignItems: 'center', justifyContent: 'space-between',
        marginBottom: 10,
      }}>
        <div style={{ fontWeight: 600, fontSize: 13 }}>Audio library</div>
        <button
          type="button"
          onClick={() => setShowCreate(prev => !prev)}
          style={{
            padding: '4px 8px',
            borderRadius: 'var(--radius-sm)',
            border: '0.5px solid var(--color-primary-mid)',
            background: 'var(--color-primary-light)',
            color: 'var(--color-primary)',
            fontSize: 11,
            fontWeight: 700,
          }}
        >
          {showCreate ? 'Close' : '+ Audio'}
        </button>
      </div>

      {error && (
        <div style={{
          padding: '8px 9px',
          borderRadius: 'var(--radius-md)',
          background: 'var(--color-danger-light)',
          color: 'var(--color-danger-text)',
          fontSize: 12,
          marginBottom: 10,
        }}>
          {error}
        </div>
      )}

      {showCreate && (
        <form onSubmit={handleCreate} style={{
          display: 'flex',
          flexDirection: 'column',
          gap: 8,
          padding: 10,
          borderRadius: 'var(--radius-md)',
          background: 'var(--color-surface-2)',
          marginBottom: 10,
        }}>
          <input
            value={form.recordingId}
            onChange={e => updateField('recordingId', e.target.value)}
            placeholder="REC-010"
            style={inputStyle}
          />
          <input
            value={form.label}
            onChange={e => updateField('label', e.target.value)}
            placeholder="Recording label"
            style={inputStyle}
          />
          <input
            value={form.duration}
            onChange={e => updateField('duration', e.target.value)}
            placeholder="Duration, e.g. 0:45"
            style={inputStyle}
          />
          <input
            type="file"
            accept="audio/*"
            onChange={e => updateField('file', e.target.files?.[0] || null)}
            style={{ fontSize: 12 }}
          />
          <button
            type="submit"
            disabled={saving || !form.recordingId.trim() || !form.label.trim() || !form.file}
            style={{
              padding: '7px 0',
              borderRadius: 'var(--radius-md)',
              border: 'none',
              background: saving ? 'var(--color-border-mid)' : 'var(--color-primary)',
              color: '#E6F1FB',
              fontSize: 12,
              fontWeight: 700,
              cursor: saving ? 'not-allowed' : 'pointer',
            }}
          >
            Save audio
          </button>
        </form>
      )}

      <div style={{
        fontSize: 10, color: 'var(--color-text-3)',
        background: 'var(--color-surface-2)',
        padding: '1px 6px', borderRadius: 10,
        border: '0.5px solid var(--color-border)',
        display: 'inline-block',
        marginBottom: 6,
      }}>
        {recordings.length} clips
      </div>

      {recordings.length === 0 ? (
        <div style={{ fontSize: 12, color: 'var(--color-text-3)', padding: '8px 0' }}>
          No recordings found
        </div>
      ) : (
        recordings.map((rec, i) => (
          <div key={rec.id || rec.recordingId} style={{
            display: 'flex',
            flexDirection: 'column',
            gap: 7,
            padding: '9px 0',
            borderBottom: i < recordings.length - 1 ? '0.5px solid var(--color-border)' : 'none',
            fontSize: 12,
          }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
              <PlayIcon />
              <span style={{
                fontFamily: 'var(--font-mono)', fontSize: 10,
                background: 'var(--color-surface-2)',
                color: 'var(--color-text-2)',
                padding: '2px 6px', borderRadius: 4,
                border: '0.5px solid var(--color-border)',
                flexShrink: 0,
              }}>
                {rec.recordingId}
              </span>
              <span style={{ flex: 1, color: 'var(--color-text-1)', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                {rec.label}
              </span>
              <span style={{
                fontSize: 11, color: 'var(--color-text-3)',
                fontFamily: 'var(--font-mono)', flexShrink: 0,
              }}>
                {rec.duration || '--'}
              </span>
            </div>

            {rec.fileUrl ? (
              <audio controls src={resolveFileUrl(rec.fileUrl)} style={{ width: '100%', height: 32 }} />
            ) : (
              <div style={{ fontSize: 11, color: 'var(--color-text-3)' }}>No file uploaded</div>
            )}

            <div style={{ display: 'flex', gap: 6 }}>
              <input
                ref={node => { fileInputs.current[rec.id] = node; }}
                type="file"
                accept="audio/*"
                onChange={e => handleUploadExisting(rec, e.target.files?.[0])}
                style={{ display: 'none' }}
              />
              <button
                type="button"
                onClick={() => fileInputs.current[rec.id]?.click()}
                disabled={saving}
                style={{
                  flex: 1,
                  padding: '5px 0',
                  borderRadius: 'var(--radius-sm)',
                  border: '0.5px solid var(--color-border)',
                  background: 'var(--color-surface-2)',
                  color: 'var(--color-text-1)',
                  fontSize: 11,
                  fontWeight: 700,
                }}
              >
                {rec.fileUrl ? 'Replace file' : 'Upload file'}
              </button>
              <button
                type="button"
                onClick={() => handleDelete(rec)}
                disabled={saving}
                style={{
                  padding: '5px 8px',
                  borderRadius: 'var(--radius-sm)',
                  border: '0.5px solid var(--color-danger)',
                  background: 'var(--color-danger-light)',
                  color: 'var(--color-danger-text)',
                  fontSize: 11,
                  fontWeight: 700,
                }}
              >
                Delete
              </button>
            </div>
          </div>
        ))
      )}
    </div>
  );
}
