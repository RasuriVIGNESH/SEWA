import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { ArrowLeft, BellRing, Clock3 } from 'lucide-react';
import { Link, useParams } from 'react-router-dom';
import { useAuth } from '../../auth/AuthProvider';
import { acknowledgeAlert, getAlert, resolveAlert } from '../../services/alertApi';
import { Button, ErrorState, Field, LoadingState, PageHeading, Panel, StatusBadge } from '../ui';

const tone = (v) => ({ EMERGENCY: 'red', URGENT: 'amber', WARNING: 'blue', OPEN: 'red', ACKNOWLEDGED: 'amber', RESOLVED: 'green', DISMISSED: 'neutral' }[v] || 'neutral');
export default function AlertDetailPage() {
  const { alertId } = useParams(); const { token } = useAuth(); const qc = useQueryClient(); const [note, setNote] = useState('');
  const key = ['alert', alertId];
  const alert = useQuery({ queryKey: key, queryFn: ({ signal }) => getAlert(alertId, token, signal), retry: false });
  const update = useMutation({ mutationFn: async (kind) => kind === 'ack' ? acknowledgeAlert(alertId, token) : resolveAlert(alertId, { note: note.trim() || undefined }, token), onSuccess: async () => { await qc.invalidateQueries({ queryKey: key }); await qc.invalidateQueries({ queryKey: ['alerts'] }); }, onError: (error) => { if (error.status === 409) { qc.invalidateQueries({ queryKey: key }); qc.invalidateQueries({ queryKey: ['alerts'] }); } } });
  if (alert.isLoading) return <div className="page"><LoadingState label="Loading alert…" /></div>;
  if (alert.isError) return <div className="page"><Link className="back-link" to="/alerts"><ArrowLeft size={16} /> Alert queue</Link><ErrorState error={alert.error} onRetry={() => alert.refetch()} /></div>;
  const a = alert.data;
  return <div className="page"><Link className="back-link" to="/alerts"><ArrowLeft size={16} /> Back to alert queue</Link>
    <PageHeading eyebrow="ALERT DETAIL" title={a.patientName} description={`Alert #${a.id} · ${a.alertType.replaceAll('_', ' ')}`} action={<StatusBadge tone={tone(a.status)}>{a.status}</StatusBadge>} />
    {update.isError && <ErrorState error={update.error} onRetry={() => { update.reset(); alert.refetch(); }} />}
    <div className="content-grid content-grid--patient"><Panel title="Alert information"><div className="alert-hero"><StatusBadge tone={tone(a.severity)}>{a.severity}</StatusBadge><h2>{a.message}</h2><p>Estimated risk alerts support clinical review and are not a diagnosis.</p></div><div className="info-list"><div><BellRing size={17} /><span><small>Alert type</small><strong>{a.alertType.replaceAll('_', ' ')}</strong></span></div><div><Clock3 size={17} /><span><small>Opened</small><strong>{new Date(a.openedAt).toLocaleString()}</strong></span></div>{a.acknowledgedAt && <div><Clock3 size={17} /><span><small>Acknowledged at</small><strong>{new Date(a.acknowledgedAt).toLocaleString()}</strong></span></div>}{a.resolvedAt && <div><Clock3 size={17} /><span><small>Resolved at</small><strong>{new Date(a.resolvedAt).toLocaleString()}</strong></span></div>}</div><Link className="inline-link detail-patient-link" to={`/patients/${a.patientId}`}>Open patient record</Link></Panel>
      <Panel title="Workflow actions"><p className="muted">Actions are saved by the backend. The UI reflects the change only after a successful response.</p>{['OPEN'].includes(a.status) && <Button className="action-full" disabled={update.isPending} onClick={() => update.mutate('ack')}>{update.isPending ? 'Saving…' : 'Acknowledge alert'}</Button>}{['OPEN', 'ACKNOWLEDGED'].includes(a.status) && <form className="form-stack resolve-form" onSubmit={(e) => { e.preventDefault(); update.mutate('resolve'); }}><Field label="Resolution note (optional)" value={note} onChange={(e) => setNote(e.target.value)} placeholder="Add a brief workflow note" /><Button type="submit" variant="secondary" disabled={update.isPending}>{update.isPending ? 'Saving…' : 'Resolve alert'}</Button></form>}{!['OPEN', 'ACKNOWLEDGED'].includes(a.status) && <div className="notice notice--green">This alert is {a.status.toLowerCase()}.</div>}</Panel></div>
  </div>;
}
