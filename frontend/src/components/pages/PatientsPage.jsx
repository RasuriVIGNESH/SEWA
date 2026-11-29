import { useEffect, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Plus, Search, UserRound } from 'lucide-react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../auth/AuthProvider';
import { createPatient, listPatients } from '../../services/patientApi';
import { Button, EmptyState, ErrorState, Field, LoadingState, PageHeading, Pagination, Panel, fieldError } from '../ui';

const emptyForm = { medicalRecordNumber: '', firstName: '', lastName: '', dateOfBirth: '', sex: '', phoneNumber: '' };

export default function PatientsPage() {
  const { token } = useAuth(); const qc = useQueryClient();
  const [search, setSearch] = useState(''); const [query, setQuery] = useState(''); const [page, setPage] = useState(0); const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState(emptyForm);
  useEffect(() => { const id = setTimeout(() => { setQuery(search.trim()); setPage(0); }, 400); return () => clearTimeout(id); }, [search]);
  const patients = useQuery({ queryKey: ['patients', { q: query, page, size: 20 }], queryFn: ({ signal }) => listPatients({ q: query, page, size: 20 }, token, signal), placeholderData: (previous) => previous });
  const create = useMutation({ mutationFn: (body) => createPatient(body, token), onSuccess: () => { qc.invalidateQueries({ queryKey: ['patients'] }); setShowForm(false); setForm(emptyForm); } });
  const set = (key) => (e) => setForm((current) => ({ ...current, [key]: e.target.value }));

  function submit(e) { e.preventDefault(); const payload = { ...form }; Object.keys(payload).forEach((key) => { if (!payload[key]) delete payload[key]; }); create.mutate(payload); }
  const rows = patients.data?.content || [];
  return <div className="page">
    <PageHeading eyebrow="PATIENT DIRECTORY" title="Patients" description="Search the backend patient directory and open a monitoring record." action={<Button onClick={() => setShowForm((v) => !v)}><Plus size={17} /> Add patient</Button>} />
    <Panel className="search-panel"><div className="search-box"><Search size={18} /><input aria-label="Search patients" value={search} onChange={(e) => setSearch(e.target.value)} placeholder="Search by patient name or identifier" /></div><span className="muted">Search updates as you type</span></Panel>
    {showForm && <Panel title="Admit patient"><div className="notice notice--blue form-intro">FHIR creates or reconciles the patient identity during admission. You do not need to enter a FHIR ID.</div><form className="form-grid" onSubmit={submit}>
      <Field label="First name" required value={form.firstName} onChange={set('firstName')} error={fieldError(create.error, 'firstName')} />
      <Field label="Last name" value={form.lastName} onChange={set('lastName')} error={fieldError(create.error, 'lastName')} />
      <Field label="Medical record number" value={form.medicalRecordNumber} onChange={set('medicalRecordNumber')} error={fieldError(create.error, 'medicalRecordNumber')} />
      <Field label="Date of birth" type="date" value={form.dateOfBirth} onChange={set('dateOfBirth')} error={fieldError(create.error, 'dateOfBirth')} />
      <label className="field"><span>Sex</span><select value={form.sex} onChange={set('sex')} aria-invalid={Boolean(fieldError(create.error, 'sex'))}><option value="">Select</option><option value="female">Female</option><option value="male">Male</option><option value="other">Other</option><option value="unknown">Unknown</option></select>{fieldError(create.error, 'sex') && <small className="field__error">{fieldError(create.error, 'sex')}</small>}</label>
      <Field label="Phone number" type="tel" value={form.phoneNumber} onChange={set('phoneNumber')} error={fieldError(create.error, 'phoneNumber')} />
      {create.isError && <div className="form-error form-grid__full" role="alert">{create.error.message}{create.error.correlationId && ` Reference: ${create.error.correlationId}`}</div>}
      <div className="form-actions form-grid__full"><Button variant="secondary" onClick={() => setShowForm(false)}>Cancel</Button><Button type="submit" disabled={create.isPending}>{create.isPending ? 'Saving…' : 'Admit patient'}</Button></div>
    </form></Panel>}
    <Panel title="Patient records">
      {patients.isLoading ? <LoadingState label="Loading patient records…" /> : patients.isError ? <ErrorState error={patients.error} onRetry={() => patients.refetch()} /> : rows.length === 0 ? <EmptyState title="No patients found" detail={query ? 'Try another search term.' : 'The backend returned no patient records.'} /> : <>
        <div className="table-wrap"><table><thead><tr><th scope="col">Patient</th><th scope="col">Medical record no.</th><th scope="col">FHIR sync</th><th scope="col">Date of birth</th><th scope="col"><span className="sr-only">Open</span></th></tr></thead><tbody>{rows.map((p) => <tr key={p.id}><td><Link className="patient-cell" to={`/patients/${p.id}`}><span className="avatar avatar--patient"><UserRound size={16} /></span><span><strong>{[p.firstName, p.lastName].filter(Boolean).join(' ')}</strong><small>{p.assignedToCurrentDoctor ? 'Assigned to you' : 'Patient record'}</small></span></Link></td><td>{p.medicalRecordNumber || '—'}</td><td>{p.fhirSyncStatus || '—'}</td><td>{p.dateOfBirth ? new Date(`${p.dateOfBirth}T00:00:00`).toLocaleDateString() : '—'}</td><td><Link className="row-action" to={`/patients/${p.id}`}>Open</Link></td></tr>)}</tbody></table></div>
        <Pagination page={patients.data.number ?? page} totalPages={patients.data.totalPages ?? 0} onChange={setPage} />
      </>}
    </Panel>
  </div>;
}
