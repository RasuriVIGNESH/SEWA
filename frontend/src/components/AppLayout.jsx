import { Activity, Bell, HeartPulse, LogOut, Settings, UserRound, Users } from 'lucide-react';
import { useQuery } from '@tanstack/react-query';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthProvider';
import { getCurrentDoctor } from '../services/doctorApi';

const links = [
  { to: '/dashboard', label: 'Overview', icon: HeartPulse },
  { to: '/patients', label: 'Patients', icon: Users },
  { to: '/alerts', label: 'Alert queue', icon: Bell },
];

export default function AppLayout() {
  const { token, logout } = useAuth();
  const navigate = useNavigate();
  const doctor = useQuery({ queryKey: ['doctor-me'], queryFn: ({ signal }) => getCurrentDoctor(token, signal), retry: false, staleTime: 300000 });
  const name = doctor.data?.name || 'Doctor';
  const initials = name.split(/\s+/).filter(Boolean).slice(0, 2).map((part) => part[0]).join('').toUpperCase() || 'DR';
  const signOut = () => {
    const confirmed = window.confirm('Sign out of the SEWA clinical workspace? Any unsaved changes will be lost.');
    if (!confirmed) return;
    logout();
    navigate('/login', { replace: true });
  };
  return <div className="app-shell">
    <a className="skip-link" href="#main-content">Skip to content</a>
    <aside className="sidebar">
      <div className="brand"><span className="brand__symbol"><Activity size={19} /></span><span>SEWA<small>Clinical workspace</small></span></div>
      <div className="sidebar__label">WORKSPACE</div>
      <nav aria-label="Main navigation" className="nav-list">{links.map(({ to, label, icon: Icon }) => <NavLink key={to} to={to} className={({ isActive }) => `nav-link${isActive ? ' is-active' : ''}`}><Icon size={18} /><span>{label}</span></NavLink>)}</nav>
      <div className="sidebar__label sidebar__label--bottom">ADMINISTRATION</div>
      <nav aria-label="Administration" className="nav-list"><NavLink to="/admin/fhir-status" className={({ isActive }) => `nav-link${isActive ? ' is-active' : ''}`}><Settings size={18} /><span>System status</span></NavLink><NavLink to="/profile" className={({ isActive }) => `nav-link${isActive ? ' is-active' : ''}`}><UserRound size={18} /><span>My profile</span></NavLink></nav>
      <div className="sidebar__footer"><span className="online-dot" /> API-connected workspace</div>
    </aside>
    <section className="workspace"><header className="topbar"><span className="topbar__context">Clinical monitoring</span><div className="topbar__actions"><NavLink className="user-control" to="/profile"><span className="avatar">{initials}</span><span>{name}</span><UserRound size={16} /></NavLink><button className="user-control" onClick={signOut}><LogOut size={16} /><span>Sign out</span></button></div></header><main id="main-content" className="main-content"><Outlet /></main></section>
  </div>;
}
