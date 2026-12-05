import React, { useEffect, useMemo, useState } from 'react';
import {
  createCallRecord,
  fetchCallers,
  fetchEmployees,
  fetchReceivers,
  fetchRecordings,
  updateCallRecord,
} from '../api/api';

const controlStyle = {
  width: '100%',
  padding: '8px 10px',
  border: '0.5px solid var(--color-border)',
  borderRadius: 'var(--radius-md)',
  background: 'var(--color-surface)',
  color: 'var(--color-text-1)',
  fontSize: 13,
  outline: 'none',
};

const secondaryButtonStyle = {
  padding: '5px 9px',
  borderRadius: 'var(--radius-sm)',
  border: '0.5px solid var(--color-border)',
  background: 'var(--color-surface-2)',
  color: 'var(--color-text-2)',
  fontSize: 11,
  fontWeight: 700,
};

function Field({ label, children }) {
  return (
    <label style={{ display: 'flex', flexDirection: 'column', gap: 5 }}>
      <span style={{ fontSize: 11, fontWeight: 600, color: 'var(--color-text-2)' }}>{label}</span>
      {children}
    </label>
  );
}

function ModeSection({ title, mode, onModeChange, children }) {
  return (
    <div style={{
      border: '0.5px solid var(--color-border)',
      borderRadius: 'var(--radius-md)',
      padding: 12,
      background: 'var(--color-surface)',
      display: 'flex',
      flexDirection: 'column',
      gap: 10,
    }}>
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 10 }}>
        <div style={{ fontSize: 12, fontWeight: 700 }}>{title}</div>
        <div style={{ display: 'flex', gap: 5 }}>
          {['existing', 'new'].map(option => (
            <button
              key={option}
              type="button"
              onClick={() => onModeChange(option)}
              style={{
                ...secondaryButtonStyle,
                background: mode === option ? 'var(--color-primary-light)' : 'var(--color-surface-2)',
                color: mode === option ? 'var(--color-primary)' : 'var(--color-text-2)',
                borderColor: mode === option ? 'var(--color-primary-mid)' : 'var(--color-border)',
              }}
            >
              {option === 'existing' ? 'Existing' : 'New'}
            </button>
          ))}
        </div>
      </div>
      {children}
    </div>
  );
}

const emptyForm = {
  employeeMode: 'existing',
  callerMode: 'existing',
  receiverMode: 'existing',
  recordingMode: 'existing',
  employeeId: '',
  employeeNo: '',
  employeeName: '',
  employeePhoneNumber: '',
  callerId: '',
  callerCode: '',
  callerName: '',
  receiverId: '',
  receiverCode: '',
  receiverName: '',
  receiverPhoneNumber: '',
  recordingId: '',
  recordingCode: '',
  recordingLabel: '',
  recordingDuration: '',
  issue: '',
  status: 'pending',
};

export default function NewRecordModal({ open, onClose, onCreated, editRecord }) {
  const [employees, setEmployees] = useState([]);
  const [callers, setCallers] = useState([]);
  const [receivers, setReceivers] = useState([]);
  const [recordings, setRecordings] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!open) return;

    setError('');
    Promise.all([
      fetchEmployees(),
      fetchCallers(),
      fetchReceivers(),
      fetchRecordings(),
    ])
      .then(([employeeData, callerData, receiverData, recordingData]) => {
        setEmployees(employeeData);
        setCallers(callerData);
        setReceivers(receiverData);
        setRecordings(recordingData);
        setForm(editRecord ? formFromRecord(editRecord) : emptyForm);
      })
      .catch(() => setError('Could not load form options. Check that the backend is running.'));
  }, [open, editRecord]);

  const canSubmit = useMemo(() => {
    const hasEmployee = form.employeeMode === 'existing'
      ? form.employeeId
      : form.employeeNo.trim() && form.employeeName.trim();
    const hasCaller = form.callerMode === 'existing'
      ? form.callerId
      : form.callerCode.trim();
    const hasReceiver = form.receiverMode === 'existing'
      ? form.receiverId
      : form.receiverCode.trim();
    const hasRecording = form.recordingMode === 'existing'
      ? form.recordingId
      : form.recordingCode.trim() && form.recordingLabel.trim();

    return hasEmployee && hasCaller && hasReceiver && hasRecording && form.issue.trim() && form.status;
  }, [form]);

  if (!open) return null;

  const updateField = (name, value) => {
    setForm(prev => ({ ...prev, [name]: value }));
  };

  const buildPayload = () => {
    const payload = {
      issue: form.issue.trim(),
      status: form.status,
    };

    if (form.employeeMode === 'existing') {
      payload.employeeId = Number(form.employeeId);
    } else {
      payload.employeeNo = form.employeeNo.trim();
      payload.employeeName = form.employeeName.trim();
      payload.employeePhoneNumber = form.employeePhoneNumber.trim();
    }

    if (form.callerMode === 'existing') {
      payload.callerId = Number(form.callerId);
    } else {
      payload.callerCode = form.callerCode.trim();
      payload.callerName = form.callerName.trim();
    }

    if (form.receiverMode === 'existing') {
      payload.receiverId = Number(form.receiverId);
    } else {
      payload.receiverCode = form.receiverCode.trim();
      payload.receiverName = form.receiverName.trim();
      payload.receiverPhoneNumber = form.receiverPhoneNumber.trim();
    }

    if (form.recordingMode === 'existing') {
      payload.recordingId = Number(form.recordingId);
    } else {
      payload.recordingCode = form.recordingCode.trim();
      payload.recordingLabel = form.recordingLabel.trim();
      payload.recordingDuration = form.recordingDuration.trim();
    }

    return payload;
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    if (!canSubmit || loading) return;

    setLoading(true);
    setError('');

    try {
      if (editRecord) {
        await updateCallRecord(editRecord.id, buildPayload());
      } else {
        await createCallRecord(buildPayload());
      }
      setForm(emptyForm);
      await onCreated();
      onClose();
    } catch {
      setError('Could not save the record. Check the backend and entered details.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{
      position: 'fixed',
      inset: 0,
      zIndex: 40,
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center',
      background: 'rgba(0,0,0,0.22)',
      padding: 18,
    }}>
      <form
        onSubmit={handleSubmit}
        style={{
          width: 'min(760px, 100%)',
          maxHeight: 'calc(100vh - 36px)',
          background: 'var(--color-surface)',
          border: '0.5px solid var(--color-border)',
          borderRadius: 'var(--radius-lg)',
          boxShadow: '0 18px 50px rgba(0,0,0,0.18)',
          overflow: 'hidden',
          display: 'flex',
          flexDirection: 'column',
        }}
      >
        <div style={{
          padding: '15px 18px',
          borderBottom: '0.5px solid var(--color-border)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          flexShrink: 0,
        }}>
          <div>
            <div style={{ fontSize: 15, fontWeight: 700 }}>{editRecord ? 'Edit call record' : 'New call record'}</div>
            <div style={{ fontSize: 12, color: 'var(--color-text-3)', marginTop: 2 }}>Record details</div>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close"
            style={{
              width: 30,
              height: 30,
              borderRadius: '50%',
              border: '0.5px solid var(--color-border)',
              background: 'var(--color-surface-2)',
              color: 'var(--color-text-2)',
              fontSize: 18,
              lineHeight: 1,
            }}
          >
            x
          </button>
        </div>

        <div style={{
          padding: 18,
          overflowY: 'auto',
          display: 'grid',
          gridTemplateColumns: 'repeat(auto-fit, minmax(260px, 1fr))',
          gap: 13,
        }}>
          <ModeSection
            title="Employee"
            mode={form.employeeMode}
            onModeChange={mode => updateField('employeeMode', mode)}
          >
            {form.employeeMode === 'existing' ? (
              <Field label="Choose employee">
                <select value={form.employeeId} onChange={e => updateField('employeeId', e.target.value)} style={controlStyle}>
                  <option value="">Select employee</option>
                  {employees.map(employee => (
                    <option key={employee.id} value={employee.id}>
                      {employee.employeeName} ({employee.employeeNo})
                    </option>
                  ))}
                </select>
              </Field>
            ) : (
              <>
                <Field label="Employee no.">
                  <input value={form.employeeNo} onChange={e => updateField('employeeNo', e.target.value)} placeholder="EMP-0101" style={controlStyle} />
                </Field>
                <Field label="Employee name">
                  <input value={form.employeeName} onChange={e => updateField('employeeName', e.target.value)} placeholder="Full name" style={controlStyle} />
                </Field>
                <Field label="Employee phone number">
                  <input value={form.employeePhoneNumber} onChange={e => updateField('employeePhoneNumber', e.target.value)} placeholder="+919900000000" style={controlStyle} />
                </Field>
              </>
            )}
          </ModeSection>

          <ModeSection
            title="Caller"
            mode={form.callerMode}
            onModeChange={mode => updateField('callerMode', mode)}
          >
            {form.callerMode === 'existing' ? (
              <Field label="Choose caller">
                <select value={form.callerId} onChange={e => updateField('callerId', e.target.value)} style={controlStyle}>
                  <option value="">Select caller</option>
                  {callers.map(caller => (
                    <option key={caller.id} value={caller.id}>
                      {caller.callerId}{caller.callerName ? ` - ${caller.callerName}` : ''}
                    </option>
                  ))}
                </select>
              </Field>
            ) : (
              <>
                <Field label="Caller ID">
                  <input value={form.callerCode} onChange={e => updateField('callerCode', e.target.value)} placeholder="CL-7900" style={controlStyle} />
                </Field>
                <Field label="Caller name">
                  <input value={form.callerName} onChange={e => updateField('callerName', e.target.value)} placeholder="Optional" style={controlStyle} />
                </Field>
              </>
            )}
          </ModeSection>

          <ModeSection
            title="Receiver"
            mode={form.receiverMode}
            onModeChange={mode => updateField('receiverMode', mode)}
          >
            {form.receiverMode === 'existing' ? (
              <Field label="Choose receiver">
                <select value={form.receiverId} onChange={e => updateField('receiverId', e.target.value)} style={controlStyle}>
                  <option value="">Select receiver</option>
                  {receivers.map(receiver => (
                    <option key={receiver.id} value={receiver.id}>
                      {receiver.receiverId}{receiver.receiverName ? ` - ${receiver.receiverName}` : ''}
                    </option>
                  ))}
                </select>
              </Field>
            ) : (
              <>
                <Field label="Receiver ID">
                  <input value={form.receiverCode} onChange={e => updateField('receiverCode', e.target.value)} placeholder="RC-3400" style={controlStyle} />
                </Field>
                <Field label="Receiver name">
                  <input value={form.receiverName} onChange={e => updateField('receiverName', e.target.value)} placeholder="Optional" style={controlStyle} />
                </Field>
                <Field label="Phone number">
                  <input value={form.receiverPhoneNumber} onChange={e => updateField('receiverPhoneNumber', e.target.value)} placeholder="+919900000000" style={controlStyle} />
                </Field>
              </>
            )}
          </ModeSection>

          <ModeSection
            title="Recording"
            mode={form.recordingMode}
            onModeChange={mode => updateField('recordingMode', mode)}
          >
            {form.recordingMode === 'existing' ? (
              <Field label="Choose recording">
                <select value={form.recordingId} onChange={e => updateField('recordingId', e.target.value)} style={controlStyle}>
                  <option value="">Select recording</option>
                  {recordings.map(recording => (
                    <option key={recording.id} value={recording.id}>
                      {recording.recordingId} - {recording.label}
                    </option>
                  ))}
                </select>
              </Field>
            ) : (
              <>
                <Field label="Recording ID">
                  <input value={form.recordingCode} onChange={e => updateField('recordingCode', e.target.value)} placeholder="REC-010" style={controlStyle} />
                </Field>
                <Field label="Recording label">
                  <input value={form.recordingLabel} onChange={e => updateField('recordingLabel', e.target.value)} placeholder="Billing reminder" style={controlStyle} />
                </Field>
                <Field label="Duration">
                  <input value={form.recordingDuration} onChange={e => updateField('recordingDuration', e.target.value)} placeholder="0:45" style={controlStyle} />
                </Field>
              </>
            )}
          </ModeSection>

          <div style={{
            border: '0.5px solid var(--color-border)',
            borderRadius: 'var(--radius-md)',
            padding: 12,
            display: 'flex',
            flexDirection: 'column',
            gap: 10,
          }}>
            <Field label="Issue">
              <input
                value={form.issue}
                onChange={e => updateField('issue', e.target.value)}
                placeholder="Example: Billing dispute"
                style={controlStyle}
              />
            </Field>

            <Field label="Status">
              <select value={form.status} onChange={e => updateField('status', e.target.value)} style={controlStyle}>
                <option value="pending">Pending</option>
                <option value="hold">Hold</option>
                <option value="dialing">Dialing</option>
                <option value="active">Active</option>
                <option value="solved">Solved</option>
                <option value="failed">Failed</option>
              </select>
            </Field>
          </div>
        </div>

        {error && (
          <div style={{
            margin: '0 18px 14px',
            padding: '9px 11px',
            borderRadius: 'var(--radius-md)',
            background: 'var(--color-danger-light)',
            color: 'var(--color-danger-text)',
            fontSize: 12,
          }}>
            {error}
          </div>
        )}

        <div style={{
          padding: '13px 18px',
          borderTop: '0.5px solid var(--color-border)',
          display: 'flex',
          justifyContent: 'flex-end',
          gap: 8,
          flexShrink: 0,
        }}>
          <button
            type="button"
            onClick={onClose}
            style={{
              padding: '8px 14px',
              borderRadius: 'var(--radius-md)',
              border: '0.5px solid var(--color-border)',
              background: 'var(--color-surface-2)',
              color: 'var(--color-text-1)',
              fontSize: 13,
              fontWeight: 600,
            }}
          >
            Cancel
          </button>
          <button
            type="submit"
            disabled={!canSubmit || loading}
            style={{
              padding: '8px 15px',
              borderRadius: 'var(--radius-md)',
              border: 'none',
              background: canSubmit && !loading ? 'var(--color-primary)' : 'var(--color-border-mid)',
              color: '#E6F1FB',
              fontSize: 13,
              fontWeight: 600,
              cursor: canSubmit && !loading ? 'pointer' : 'not-allowed',
            }}
          >
            {loading ? 'Saving...' : editRecord ? 'Update record' : 'Save record'}
          </button>
        </div>
      </form>
    </div>
  );
}

function formFromRecord(record) {
  return {
    ...emptyForm,
    employeeMode: 'existing',
    callerMode: 'existing',
    receiverMode: 'existing',
    recordingMode: 'existing',
    employeeId: record.employeeDbId ? String(record.employeeDbId) : '',
    employeeNo: record.employeeNo || '',
    employeeName: record.employeeName || '',
    employeePhoneNumber: record.employeePhoneNumber || '',
    callerId: record.callerDbId ? String(record.callerDbId) : '',
    callerCode: record.callerId || '',
    callerName: record.callerName || '',
    receiverId: record.receiverDbId ? String(record.receiverDbId) : '',
    receiverCode: record.receiverId || '',
    receiverName: record.receiverName || '',
    receiverPhoneNumber: record.receiverPhoneNumber || '',
    recordingId: record.recordingDbId ? String(record.recordingDbId) : '',
    recordingCode: record.recordingId || '',
    recordingLabel: record.recordingLabel || '',
    issue: record.issue || '',
    status: record.status || 'pending',
  };
}
