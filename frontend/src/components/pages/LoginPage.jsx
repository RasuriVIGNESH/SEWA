import { useEffect, useState } from 'react';
import { Activity, ArrowRight } from 'lucide-react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../auth/AuthProvider';
import { Button, Field } from '../ui';

export default function LoginPage() {
  const { signIn, isAuthenticated } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [pending, setPending] = useState(false);
  useEffect(() => { if (isAuthenticated) navigate('/dashboard', { replace: true }); }, [isAuthenticated, navigate]);
  if (isAuthenticated) return null;

  async function submit(event) {
    event.preventDefault(); setPending(true); setError('');
    try { await signIn({ email: email.trim(), password }); setPassword(''); navigate('/dashboard', { replace: true }); }
    catch { setPassword(''); setError('Unable to sign in. Check your credentials or contact your system administrator.'); }
    finally { setPending(false); }
  }

  return <main className="login-page"><section className="login-card">
    <Link className="brand brand--login" to="/"><span className="brand__symbol"><Activity size={20} /></span><span>SEWA<small>Clinical workspace</small></span></Link>
    <div className="eyebrow">SECURE CLINICIAN ACCESS</div><h1>Sign in to your workspace</h1><p className="muted">Access patient monitoring and alert workflows.</p>
    <form onSubmit={submit} className="form-stack">
      <Field label="Email address" type="email" autoComplete="username" required value={email} onChange={(e) => setEmail(e.target.value)} placeholder="name@hospital.org" />
      <Field label="Password" type="password" autoComplete="current-password" required value={password} onChange={(e) => setPassword(e.target.value)} />
      {error && <div className="form-error" role="alert">{error}</div>}
      <Button type="submit" disabled={pending} className="button--wide">{pending ? 'Signing in…' : 'Sign in'} <ArrowRight size={17} /></Button>
    </form>
    <p className="login-footnote">Protected clinical workspace · Use your hospital account</p>
    <p className="login-register-link">New to SEWA? <Link to="/register">Create a doctor account</Link></p>
  </section><aside className="login-aside"><div className="login-aside__icon"><Activity size={28} /></div><div><div className="eyebrow">SEWA MONITORING</div><h2>Clear information.<br />Confident review.</h2><p>Review estimated risk, patient context, and alerts in one focused workspace.</p></div><div className="login-aside__note">Clinical decision support only. Estimates do not replace professional judgment.</div></aside></main>;
}
