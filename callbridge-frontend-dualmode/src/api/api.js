// Local default matches the backend's development port. Override with
// REACT_APP_API_BASE when serving through a reverse proxy.
const BASE = process.env.REACT_APP_API_BASE || 'http://localhost:8080/api';

// ── Call Records ──────────────────────────────────────────────────────────────

export async function fetchCallRecords(filters = {}) {
  const params = new URLSearchParams();
  if (filters.search) params.set('search', filters.search);
  if (filters.status && filters.status !== 'all') params.set('status', filters.status);

  const query = params.toString();
  const res = await fetch(`${BASE}/call-records${query ? `?${query}` : ''}`);
  if (!res.ok) throw new Error('Failed to fetch call records');
  return res.json();
}

export async function createCallRecord(payload) {
  const res = await fetch(`${BASE}/call-records`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  });
  if (!res.ok) throw new Error('Failed to create call record');
  return res.json();
}

export async function updateCallRecord(id, payload) {
  const res = await fetch(`${BASE}/call-records/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  });
  if (!res.ok) throw new Error('Failed to update call record');
  return res.json();
}

export async function updateCallRecordStatus(id, status, note) {
  const res = await fetch(`${BASE}/call-records/${id}/status`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ status, note }),
  });
  if (!res.ok) throw new Error('Failed to update call record status');
  return res.json();
}

export async function fetchCallHistory(id) {
  const res = await fetch(`${BASE}/call-records/${id}/history`);
  if (!res.ok) throw new Error('Failed to fetch call history');
  return res.json();
}

export async function deleteCallRecord(id) {
  const res = await fetch(`${BASE}/call-records/${id}`, { method: 'DELETE' });
  if (!res.ok) throw new Error('Failed to delete call record');
}

// ── Initiate Call (queues the call for the assigned Android device) ───────────

export async function initiateCall(callRecordId, callMode = 'speak') {
  const res = await fetch(`${BASE}/calls/initiate`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ callRecordId, callMode }),
  });
  if (!res.ok) {
    let message = 'Failed to initiate call';
    try {
      const body = await res.json();
      message = body.message || body.error || message;
    } catch {
      message = res.status === 409
        ? 'Another call is already dialing or active for this employee or receiver'
        : message;
    }
    throw new Error(message);
  }
  return res.json();
}

// ── Employees ─────────────────────────────────────────────────────────────────

export async function fetchEmployees() {
  const res = await fetch(`${BASE}/employees`);
  if (!res.ok) throw new Error('Failed to fetch employees');
  return res.json();
}

// Android Devices

export async function fetchAndroidDevices() {
  const res = await fetch(`${BASE}/android/devices`);
  if (!res.ok) throw new Error('Failed to fetch Android devices');
  return res.json();
}

export async function updateAndroidDevice(id, payload) {
  const res = await fetch(`${BASE}/android/devices/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  });
  if (!res.ok) throw new Error('Failed to update Android device');
  return res.json();
}

// ── Recordings (Audio Library) ────────────────────────────────────────────────

export async function fetchRecordings() {
  const res = await fetch(`${BASE}/recordings`);
  if (!res.ok) throw new Error('Failed to fetch recordings');
  return res.json();
}

export async function createRecording(payload, file) {
  const formData = new FormData();
  formData.append('recordingId', payload.recordingId);
  formData.append('label', payload.label);
  formData.append('duration', payload.duration || '');
  formData.append('file', file);

  const res = await fetch(`${BASE}/recordings`, {
    method: 'POST',
    body: formData,
  });
  if (!res.ok) throw new Error('Failed to create recording');
  return res.json();
}

export async function uploadRecordingFile(id, file) {
  const formData = new FormData();
  formData.append('file', file);

  const res = await fetch(`${BASE}/recordings/${id}/upload`, {
    method: 'PUT',
    body: formData,
  });
  if (!res.ok) throw new Error('Failed to upload recording file');
  return res.json();
}

export async function deleteRecording(id) {
  const res = await fetch(`${BASE}/recordings/${id}`, { method: 'DELETE' });
  if (!res.ok) throw new Error('Failed to delete recording');
}

// ── Receivers ─────────────────────────────────────────────────────────────────

export async function fetchReceivers() {
  const res = await fetch(`${BASE}/receivers`);
  if (!res.ok) throw new Error('Failed to fetch receivers');
  return res.json();
}

// ── Callers ───────────────────────────────────────────────────────────────────

export async function fetchCallers() {
  const res = await fetch(`${BASE}/callers`);
  if (!res.ok) throw new Error('Failed to fetch callers');
  return res.json();
}
