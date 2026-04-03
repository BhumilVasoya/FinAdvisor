import React, { useEffect, useMemo, useState } from 'react';
import toast from 'react-hot-toast';
import { MdAdd, MdEdit, MdDelete } from 'react-icons/md';
import { expenseApi } from '../api/transaction';
import { Button, Card, Input } from '../components/UI';
import Modal from '../components/Modal';
import { formatCurrency } from '../utils/format';
import '../styles/pages.css';

const emptyForm = { category: '', description: '', amount: '', date: '' };

const Expenses = () => {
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
      const res = await expenseApi.getAll();
      setRows(res.data || []);
    } catch (_) {
      toast.error('Failed to load expenses');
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
      category: row.category || '',
      description: row.description || '',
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
        category: form.category,
        description: form.description,
        amount: Number(form.amount),
        date: form.date,
      };
      if (editing?.id) await expenseApi.update(editing.id, payload);
      else await expenseApi.create(payload);
      toast.success(editing ? 'Expense updated' : 'Expense added');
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
    if (!confirm('Delete this expense?')) return;
    try {
      await expenseApi.delete(row.id);
      toast.success('Expense deleted');
      await load();
    } catch (_) {
      toast.error('Delete failed');
    }
  };

  return (
    <div className="page-wrap">
      <div className="page-header">
        <h1 className="page-title">Expenses</h1>
        <Button onClick={openAdd}>
          <MdAdd style={{ marginRight: 8 }} /> Add expense
        </Button>
      </div>

      <Card title="Summary">
        <div className="summary-grid">
          <div className="summary-item">
            <div className="label">Total expenses</div>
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
              <th>Category</th>
              <th>Description</th>
              <th>Date</th>
              <th>Amount</th>
              <th style={{ width: 120 }}>Actions</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan={5} className="table-empty">Loading...</td></tr>
            ) : rows.length === 0 ? (
              <tr><td colSpan={5} className="table-empty">No expenses yet</td></tr>
            ) : (
              rows.map((r) => (
                <tr key={r.id}>
                  <td>{r.category || '—'}</td>
                  <td>{r.description || '—'}</td>
                  <td>{r.date ? new Date(r.date).toLocaleDateString() : '—'}</td>
                  <td className="amount-expense">{formatCurrency(r.amount)}</td>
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
        title={editing ? 'Edit Expense' : 'Add Expense'}
      >
        <form onSubmit={onSave}>
          <Input label="Category" value={form.category} onChange={(e) => setForm((p) => ({ ...p, category: e.target.value }))} />
          <Input label="Description" value={form.description} onChange={(e) => setForm((p) => ({ ...p, description: e.target.value }))} />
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

export default Expenses;

