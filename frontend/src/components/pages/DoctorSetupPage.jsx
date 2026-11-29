import { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { createDoctor } from '../../services/doctorApi';
import { Button, Field, PageHeading, Panel } from '../ui';

export default function DoctorSetupPage() {
  const [form, setForm] = useState({ name: '', email: '', password: '', specialization: '', phoneNumber: '' });
  const [created, setCreated] = useState(null);
  const create = useMutation({ mutationFn: createDoctor, onSuccess: (result) => { setCreated(result); setForm({ name: '', email: '', password: '', specialization: '', phoneNumber: '' }); } });
  const update = (key) => (e) => setForm((state) => ({ ...state, [key]: e.target.value }));
  return <div className="page"><PageHeading eyebrow="SETUP ONLY" title="Doctor setup" description="Create the bootstrap doctor account for a demonstration environment." />
    <div className="notice notice--amber">Doctor creation is currently public for bootstrap. In a production hospital system, only an administrator must be able to create accounts.</div>
    <Panel title="Create doctor"><form className="form-grid" onSubmit={(e) => { e.preventDefault(); setCreated(null); create.mutate({ ...form }); }}>
      <Field label="Name" required value={form.name} onChange={update('name')} />
      <Field label="Email" type="email" required value={form.email} onChange={update('email')} />
      <Field label="Password" type="password" autoComplete="new-password" required value={form.password} onChange={update('password')} />
      <Field label="Specialization (optional)" value={form.specialization} onChange={update('specialization')} />
      <Field label="Phone number (optional)" type="tel" value={form.phoneNumber} onChange={update('phoneNumber')} />
      {create.isError && <div className="form-error form-grid__full" role="alert">{create.error.message}</div>}
      {created && <div className="notice notice--green form-grid__full" role="status">Doctor account created for {created.name} ({created.email}). The password was not retained or displayed.</div>}
      <div className="form-actions form-grid__full"><Button type="submit" disabled={create.isPending}>{create.isPending ? 'Creating…' : 'Create doctor'}</Button></div>
    </form></Panel>
  </div>;
}
