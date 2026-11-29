import { useState } from 'react';
import { Activity, ArrowLeft, CheckCircle2 } from 'lucide-react';
import { Link } from 'react-router-dom';
import { useMutation } from '@tanstack/react-query';
import { createDoctor } from '../../services/doctorApi';
import { Button, Field, Panel } from '../ui';

const emptyForm = { name: '', email: '', password: '', specialization: '', phoneNumber: '' };

export default function RegistrationPage() {
  const [form, setForm] = useState(emptyForm);
  const [createdDoctor, setCreatedDoctor] = useState(null);
  const registration = useMutation({
    mutationFn: (request) => createDoctor(request),
    onSuccess: (doctor) => {
      setCreatedDoctor(doctor);
      setForm(emptyForm);
    },
  });
  const update = (key) => (event) => setForm((current) => ({ ...current, [key]: event.target.value }));

  function submit(event) {
    event.preventDefault();
    setCreatedDoctor(null);
    const request = {
      name: form.name.trim(),
      email: form.email.trim(),
      password: form.password,
      ...(form.specialization.trim() ? { specialization: form.specialization.trim() } : {}),
      ...(form.phoneNumber.trim() ? { phoneNumber: form.phoneNumber.trim() } : {}),
    };
    registration.mutate(request);
  }

  return <main className="registration-page">
    <header className="registration-topbar"><Link className="brand" to="/"><span className="brand__symbol"><Activity size={20} /></span><span>SEWA<small>Clinical workspace</small></span></Link><Link className="back-link" to="/login">Already registered? Sign in</Link></header>
    <section className="registration-content">
      <Link className="back-link" to="/"><ArrowLeft size={15} /> Back to SEWA</Link>
      <div className="eyebrow">DOCTOR ACCOUNT</div><h1>Create your account</h1><p className="registration-intro">Register a doctor profile to access the SEWA demonstration workspace.</p>
      <div className="notice notice--blue registration-warning">Create your clinician account to access patient monitoring, alerts, and FHIR synchronization.</div>
      {createdDoctor ? <Panel className="registration-success"><span className="registration-success__icon"><CheckCircle2 size={23} /></span><h2>Account created</h2><p>The backend created an account for <strong>{createdDoctor.name}</strong> ({createdDoctor.email}). Your password was not retained or displayed.</p><Link to="/login" className="button">Continue to sign in</Link></Panel> : <Panel title="Doctor details">
        <form className="form-grid" onSubmit={submit}>
          <Field label="Full name" autoComplete="name" required value={form.name} onChange={update('name')} />
          <Field label="Email address" type="email" autoComplete="email" required value={form.email} onChange={update('email')} />
          <Field label="Password" type="password" autoComplete="new-password" required value={form.password} onChange={update('password')} />
          <Field label="Specialization (optional)" value={form.specialization} onChange={update('specialization')} />
          <Field label="Phone number (optional)" type="tel" autoComplete="tel" value={form.phoneNumber} onChange={update('phoneNumber')} />
          {registration.isError && <div className="form-error form-grid__full" role="alert">{registration.error.message}</div>}
          <div className="form-actions form-grid__full"><Link className="inline-link" to="/login">Cancel</Link><Button type="submit" disabled={registration.isPending}>{registration.isPending ? 'Creating account…' : 'Create account'}</Button></div>
        </form>
      </Panel>}
      <p className="registration-note">Your account details are sent securely to the SEWA API. Use an approved hospital email address.</p>
    </section>
  </main>;
}
