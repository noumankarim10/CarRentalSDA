import { useEffect, useState } from 'react';
import { Alert, Button, Form, Modal } from 'react-bootstrap';
import { errMsg } from '../api/client';

/** Generic form dialog. fields: [{ name, label, type, options:[{value,label}], required, help }] */
export default function FormModal({ show, title, fields, initial = {}, onSubmit, onClose, submitLabel = 'Save' }) {
  const [v, setV] = useState(initial);
  const [err, setErr] = useState('');
  const [busy, setBusy] = useState(false);
  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => { setV(initial); setErr(''); }, [show]);
  const set = (n, val) => setV((p) => ({ ...p, [n]: val }));

  const submit = async (e) => {
    e.preventDefault(); setBusy(true); setErr('');
    try { await onSubmit(v); } catch (ex) { setErr(errMsg(ex)); } finally { setBusy(false); }
  };

  return (
    <Modal show={show} onHide={onClose} centered scrollable>
      <Form onSubmit={submit}>
        <Modal.Header closeButton><Modal.Title>{title}</Modal.Title></Modal.Header>
        <Modal.Body>
          {err && <Alert variant="danger">{err}</Alert>}
          {fields.map((f) => (
            <Form.Group className="mb-3" key={f.name}>
              {f.type !== 'checkbox' && <Form.Label>{f.label}{f.required && ' *'}</Form.Label>}
              {f.type === 'select' ? (
                <Form.Select value={v[f.name] ?? ''} required={f.required} onChange={(e) => set(f.name, e.target.value)}>
                  <option value="">Select…</option>
                  {f.options.map((o) => <option key={o.value} value={o.value}>{o.label}</option>)}
                </Form.Select>
              ) : f.type === 'checkbox' ? (
                <Form.Check type="checkbox" label={f.label} checked={!!v[f.name]} onChange={(e) => set(f.name, e.target.checked)} />
              ) : f.type === 'textarea' ? (
                <Form.Control as="textarea" rows={3} value={v[f.name] ?? ''} required={f.required} onChange={(e) => set(f.name, e.target.value)} />
              ) : (
                <Form.Control type={f.type || 'text'} step={f.type === 'number' ? 'any' : undefined} value={v[f.name] ?? ''} required={f.required} onChange={(e) => set(f.name, e.target.value)} />
              )}
              {f.help && <Form.Text className="text-muted">{f.help}</Form.Text>}
            </Form.Group>
          ))}
        </Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={onClose}>Cancel</Button>
          <Button type="submit" disabled={busy}>{busy ? 'Saving…' : submitLabel}</Button>
        </Modal.Footer>
      </Form>
    </Modal>
  );
}
