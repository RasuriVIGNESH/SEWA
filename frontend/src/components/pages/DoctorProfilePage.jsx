import { useEffect, useState } from 'react';
import { useMutation, useQuery } from '@tanstack/react-query';
import { CheckCircle2, KeyRound, UserRound } from 'lucide-react';
import { useAuth } from '../../auth/AuthProvider';
import { getCurrentDoctor, updateMyDoctor } from '../../services/doctorApi';
import { Button, ErrorState, Field, LoadingState, PageHeading, Panel, fieldError } from '../ui';

const emptyForm = { name: '', specialization: '', phoneNumber: '', newPassword: '', currentPassword: '' };

export default function DoctorProfilePage() {
  const { token } = useAuth();
  const [form, setForm] = useState(emptyForm);
  const [savedDoctor, setSavedDoctor] = useState(null);
  const doctor = useQuery({ queryKey: ['doctor-me'], queryFn: ({ signal }) => getCurrentDoctor(token, signal), retry: false });
  const update = useMutation({ mutationFn: (request) => updateMyDoctor(request, token), onSuccess: (doctor) => { setSavedDoctor(doctor); setForm((current) => ({ ...current, newPassword: '', currentPassword: '' })); } });
  useEffect(() => { if (doctor.data) setForm((current) => ({ ...current, name: doctor.data.name || '', specialization: doctor.data.specialization || '', phoneNumber: doctor.data.phoneNumber || '' })); }, [doctor.data]);
  const set = (key) => (event) => { setSavedDoctor(null); setForm((current) => ({ ...current, [key]: event.target.value })); };
  const passwordChange = Boolean(form.newPassword || form.currentPassword);

  function submit(event) {
    event.preventDefault();
    const request = { name: form.name.trim(), specialization: form.specialization.trim(), phoneNumber: form.phoneNumber.trim() };
    if (passwordChange) { request.newPassword = form.newPassword; request.currentPassword = form.currentPassword; }
    update.mutate(request);
  }

  if (doctor.isLoading) return <div className="page"><LoadingState label="Loading clinician profile…" /></div>;
  if (doctor.isError) return <div className="page"><ErrorState error={doctor.error} onRetry={() => doctor.refetch()} /></div>;
  return <div className="page"><PageHeading eyebrow="ACCOUNT SETTINGS" title="My profile" description="Update the clinician details used across the SEWA workspace." />
    <Panel title="Clinician details"><form className="form-grid" onSubmit={submit}>
      <div className="profile-section-heading form-grid__full"><UserRound size={17} /><span>Professional information</span></div>
      <Field label="Full name" required autoComplete="name" value={form.name} onChange={set('name')} placeholder="Dr. Jane Smith" error={fieldError(update.error, 'name')} />
      <Field label="Specialization" value={form.specialization} onChange={set('specialization')} placeholder="Critical care" error={fieldError(update.error, 'specialization')} />
      <Field label="Phone number" type="tel" autoComplete="tel" value={form.phoneNumber} onChange={set('phoneNumber')} placeholder="+1 555 0100" error={fieldError(update.error, 'phoneNumber')} />
      <div className="profile-section-heading form-grid__full"><KeyRound size={17} /><span>Change password <small>Optional</small></span></div>
      <Field label="New password" type="password" autoComplete="new-password" value={form.newPassword} onChange={set('newPassword')} placeholder="Leave blank to keep current password" error={fieldError(update.error, 'newPassword')} />
      <Field label="Current password" type="password" autoComplete="current-password" value={form.currentPassword} onChange={set('currentPassword')} required={Boolean(form.newPassword)} placeholder="Required to set a new password" error={fieldError(update.error, 'currentPassword')} />
      <p className="form-hint form-grid__full">To change your password, enter both your new password and your current password. Leave both fields empty to update only your profile details.</p>
      {update.isError && <div className="form-error form-grid__full" role="alert">{update.error.message}{update.error.correlationId && ` Reference: ${update.error.correlationId}`}</div>}
      {savedDoctor && <div className="notice notice--green form-grid__full" role="status"><CheckCircle2 size={16} /> Profile updated successfully{savedDoctor.name ? ` for ${savedDoctor.name}.` : '.'}</div>}
      <div className="form-actions form-grid__full"><Button type="submit" disabled={update.isPending}>{update.isPending ? 'Saving profile…' : 'Save profile'}</Button></div>
    </form></Panel>
  </div>;
}
