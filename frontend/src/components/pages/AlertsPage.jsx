import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { AlertTriangle } from 'lucide-react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../auth/AuthProvider';
import { acknowledgeAlert, listAlerts, resolveAlert } from '../../services/alertApi';
import { Button, EmptyState, ErrorState, LoadingState, PageHeading, Panel, Pagination, StatusBadge } from '../ui';

const statuses = ['OPEN', 'ACKNOWLEDGED', 'RESOLVED', 'DISMISSED'];
const tone = (v) => ({ EMERGENCY: 'red', URGENT: 'amber', WARNING: 'blue', OPEN: 'red', ACKNOWLEDGED: 'amber', RESOLVED: 'green', DISMISSED: 'neutral' }[v] || 'neutral');

export default function AlertsPage() {
  const { token } = useAuth(); const qc = useQueryClient(); const [status, setStatus] = useState('OPEN'); const [page, setPage] = useState(0);
  const alerts = useQuery({ queryKey: ['alerts', { status, page, size: 20 }], queryFn: ({ signal }) => listAlerts({ status, page, size: 20 }, token, signal), refetchInterval: status === 'OPEN' ? 20000 : false, refetchIntervalInBackground: false });
  const refreshAlerts = () => qc.invalidateQueries({ queryKey: ['alerts'] });
  const ack = useMutation({ mutationFn: (id) => acknowledgeAlert(id, token), onSuccess: refreshAlerts, onError: (error) => { if (error.status === 409) refreshAlerts(); } });
  const resolve = useMutation({ mutationFn: (id) => resolveAlert(id, {}, token), onSuccess: refreshAlerts, onError: (error) => { if (error.status === 409) refreshAlerts(); } });
  const rows = alerts.data?.content || [];
  return <div className="page"><PageHeading eyebrow="CLINICAL WORKFLOW" title="Alert queue" description="Review alert state provided by the backend." />
    <Panel className="filter-panel"><label className="field field--inline"><span>Alert status</span><select value={status} onChange={(e) => { setStatus(e.target.value); setPage(0); }}>{statuses.map((value) => <option key={value}>{value}</option>)}</select></label><span className="muted">{alerts.data?.totalElements ?? '—'} results</span></Panel>
    {(ack.isError || resolve.isError) && <ErrorState error={ack.error || resolve.error} onRetry={() => { ack.reset(); resolve.reset(); alerts.refetch(); }} />}
    <Panel title={`${status.charAt(0)}${status.slice(1).toLowerCase()} alerts`}>
      {alerts.isLoading ? <LoadingState label="Loading alerts…" /> : alerts.isError ? <ErrorState error={alerts.error} onRetry={() => alerts.refetch()} /> : !rows.length ? <EmptyState title={`No ${status.toLowerCase()} alerts`} detail="The backend returned no alerts for this filter." /> : <div className="table-wrap"><table><thead><tr><th scope="col">Patient</th><th scope="col">Severity</th><th scope="col">Alert</th><th scope="col">Opened</th><th scope="col">Status</th><th scope="col">Actions</th></tr></thead><tbody>{rows.map((a) => <tr key={a.id}><td><Link to={`/patients/${a.patientId}`} className="table-link">{a.patientName}</Link></td><td><StatusBadge tone={tone(a.severity)}>{a.severity}</StatusBadge></td><td><Link to={`/alerts/${a.id}`} className="alert-summary"><strong>{a.alertType.replaceAll('_', ' ')}</strong><small>{a.message}</small></Link></td><td>{new Date(a.openedAt).toLocaleString()}</td><td><StatusBadge tone={tone(a.status)}>{a.status}</StatusBadge></td><td><div className="table-actions">{a.status === 'OPEN' && <Button variant="secondary" disabled={ack.isPending || resolve.isPending} onClick={() => ack.mutate(a.id)}><AlertTriangle size={14} /> Acknowledge</Button>}{['OPEN', 'ACKNOWLEDGED'].includes(a.status) && <Button variant="secondary" disabled={ack.isPending || resolve.isPending} onClick={() => resolve.mutate(a.id)}>Resolve</Button>}<Link className="row-action" to={`/alerts/${a.id}`}>Details</Link></div></td></tr>)}</tbody></table></div>}
      {alerts.data && <Pagination page={alerts.data.number ?? page} totalPages={alerts.data.totalPages ?? 0} onChange={setPage} />}
    </Panel>
    <p className="disclaimer">Acknowledgement records an alert workflow action; it does not indicate diagnosis or treatment.</p>
  </div>;
}
