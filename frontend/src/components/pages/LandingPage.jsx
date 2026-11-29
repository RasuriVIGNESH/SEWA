import { Activity, ArrowRight, BellRing, ClipboardCheck, ShieldCheck } from 'lucide-react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../auth/AuthProvider';
import { ClinicalDisclaimer } from '../ui';

export default function LandingPage() {
  const { isAuthenticated } = useAuth();
  const primaryPath = isAuthenticated ? '/dashboard' : '/login';
  const primaryLabel = isAuthenticated ? 'Open workspace' : 'Sign in';

  return <main className="landing-page">
    <header className="landing-nav">
      <Link className="brand landing-brand" to="/" aria-label="SEWA home"><span className="brand__symbol"><Activity size={20} /></span><span>SEWA<small>Clinical workspace</small></span></Link>
      <nav aria-label="Public navigation"><Link to={primaryPath}>{primaryLabel}</Link>{!isAuthenticated && <Link className="landing-nav__register" to="/register">Create account</Link>}</nav>
    </header>
    <section className="landing-hero">
      <div className="landing-hero__content"><div className="eyebrow">DOCTOR-FOCUSED MONITORING</div><h1>Clinical context, made easier to review.</h1><p>SEWA brings patient records, estimated model-risk assessments, and backend-generated alerts into one focused clinician workspace.</p><div className="landing-hero__actions"><Link to={primaryPath} className="button">{primaryLabel}<ArrowRight size={17} /></Link>{!isAuthenticated && <Link className="landing-secondary-link" to="/register">Register a doctor account</Link>}</div><ClinicalDisclaimer /></div>
      <div className="landing-visual" aria-label="Workspace features" role="img"><div className="landing-visual__glow" /><div className="landing-visual__header"><span className="landing-visual__dot" /><span>SEWA WORKSPACE</span><span className="landing-visual__status">CONNECTED</span></div><div className="landing-visual__body"><div className="landing-visual__label">REVIEW WORKFLOW</div><div className="landing-visual__item"><span className="landing-visual__icon"><ClipboardCheck size={17} /></span><span><strong>Patient records</strong><small>Search and review backend records</small></span><ArrowRight size={16} /></div><div className="landing-visual__item"><span className="landing-visual__icon landing-visual__icon--amber"><BellRing size={17} /></span><span><strong>Alert queue</strong><small>Track server-generated alert status</small></span><ArrowRight size={16} /></div><div className="landing-visual__foot"><ShieldCheck size={15} /> Backend-authoritative clinical data</div></div></div>
    </section>
    <section className="landing-features"><div><span className="landing-feature__number">01</span><h2>Patient overview</h2><p>Find patient records through backend search and pagination.</p></div><div><span className="landing-feature__number">02</span><h2>Assessment context</h2><p>Review estimated score, risk category, completeness, and history as provided by the service.</p></div><div><span className="landing-feature__number">03</span><h2>Alert workflow</h2><p>Acknowledge and resolve alerts with backend-confirmed status changes.</p></div></section>
    <footer className="landing-footer"><span>SEWA · Clinical monitoring workspace</span><span>Estimates support review and are not a diagnosis.</span></footer>
  </main>;
}
