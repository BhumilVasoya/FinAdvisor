import React, { useEffect, useMemo, useState } from 'react';
import toast from 'react-hot-toast';
import { MdAdd, MdEdit, MdDelete } from 'react-icons/md';
import { incomeApi } from '../api/transaction';
import { Button, Card, Input } from '../components/UI';
import Modal from '../components/Modal';
import { formatCurrency } from '../utils/format';
import '../styles/pages.css';

const emptyForm = { source: '', amount: '', date: '' };

const Incomes = () => {
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(true);

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(emptyForm);
  const [saving, setSaving] = useState(false);

  const total = useMemo(
    () => rows.reduce((acc, r) => acc + (Number(r.amount) || 0), 0),
    [rows]
  );

  const load = async () => {
    setLoading(true);
    try {
      const res = await incomeApi.getAll();
      setRows(res.data || []);
    } catch (e) {
      toast.error('Failed to load incomes');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const openAdd = () => {
    setEditing(null);
    setForm({ ...emptyForm, date: new Date().toISOString().slice(0, 10) });
    setModalOpen(true);
  };

  const openEdit = (row) => {
    setEditing(row);
    setForm({
      source: row.source || '',
      amount: row.amount ?? '',
      date: row.date ? String(row.date).slice(0, 10) : '',
    });
    setModalOpen(true);
  };

  const onSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const payload = {
        source: form.source,
        amount: Number(form.amount),
        date: form.date,
      };
      if (editing?.id) await incomeApi.update(editing.id, payload);
      else await incomeApi.create(payload);
      toast.success(editing ? 'Income updated' : 'Income added');
      setModalOpen(false);
      await load();
    } catch (err) {
      toast.error(err?.response?.data?.message || 'Save failed');
    } finally {
      setSaving(false);
    }
  };

  const onDelete = async (row) => {
    if (!row?.id) return;
    if (!confirm('Delete this income?')) return;
    try {
      await incomeApi.delete(row.id);
      toast.success('Income deleted');
      await load();
    } catch (_) {
      toast.error('Delete failed');
    }
  };

  return (
    <div className="page-wrap">
      <div className="page-header">
        <h1 className="page-title">Incomes</h1>
        <Button onClick={openAdd}>
          <MdAdd style={{ marginRight: 8 }} /> Add income
        </Button>
      </div>

      <Card title="Summary">
        <div className="summary-grid">
          <div className="summary-item">
            <div className="label">Total incomes</div>
            <div className="value mono">{formatCurrency(total)}</div>
          </div>
          <div className="summary-item">
            <div className="label">Records</div>
            <div className="value mono">{rows.length}</div>
          </div>
        </div>
      </Card>

      <div className="table-container">
        <table className="data-table">
          <thead>
            <tr>
              <th>Source</th>
              <th>Date</th>
              <th>Amount</th>
              <th style={{ width: 120 }}>Actions</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan={4} className="table-empty">Loading...</td></tr>
            ) : rows.length === 0 ? (
              <tr><td colSpan={4} className="table-empty">No incomes yet</td></tr>
            ) : (
              rows.map((r) => (
                <tr key={r.id}>
                  <td>{r.source || '—'}</td>
                  <td>{r.date ? new Date(r.date).toLocaleDateString() : '—'}</td>
                  <td className="amount-income">{formatCurrency(r.amount)}</td>
                  <td>
                    <div className="action-buttons">
                      <button className="icon-btn edit" onClick={() => openEdit(r)} aria-label="Edit">
                        <MdEdit />
                      </button>
                      <button className="icon-btn delete" onClick={() => onDelete(r)} aria-label="Delete">
                        <MdDelete />
                      </button>
                    </div>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      <Modal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        title={editing ? 'Edit Income' : 'Add Income'}
      >
        <form onSubmit={onSave}>
          <Input label="Source" value={form.source} onChange={(e) => setForm((p) => ({ ...p, source: e.target.value }))} />
          <Input label="Amount" type="number" value={form.amount} onChange={(e) => setForm((p) => ({ ...p, amount: e.target.value }))} />
          <Input label="Date" type="date" value={form.date} onChange={(e) => setForm((p) => ({ ...p, date: e.target.value }))} />
          <div className="form-actions">
            <Button type="button" variant="secondary" onClick={() => setModalOpen(false)}>Cancel</Button>
            <Button type="submit" loading={saving}>{editing ? 'Update' : 'Add'}</Button>
          </div>
        </form>
      </Modal>
    </div>
  );
};

export default Incomes;

