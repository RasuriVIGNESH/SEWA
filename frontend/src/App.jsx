import { Navigate, Outlet, Route, Routes } from 'react-router-dom';
import { useAuth } from './auth/AuthProvider';
import AppLayout from './components/AppLayout';
import LoginPage from './components/pages/LoginPage';
import DashboardPage from './components/pages/DashboardPage';
import PatientsPage from './components/pages/PatientsPage';
import PatientDetailPage from './components/pages/PatientDetailPage';
import AlertsPage from './components/pages/AlertsPage';
import AlertDetailPage from './components/pages/AlertDetailPage';
import FhirStatusPage from './components/pages/FhirStatusPage';
import DoctorProfilePage from './components/pages/DoctorProfilePage';
import { EmptyState } from './components/ui';
import LandingPage from './components/pages/LandingPage';
import RegistrationPage from './components/pages/RegistrationPage';

function ProtectedRoute() {
  const { isAuthenticated } = useAuth();
  return isAuthenticated ? <Outlet /> : <Navigate to="/login" replace />;
}
function NotFoundPage() { return <div className="page"><EmptyState title="Page not found" detail="The requested page does not exist." /></div>; }

export default function App() {
  return <Routes>
    <Route path="/" element={<LandingPage />} />
    <Route path="/login" element={<LoginPage />} />
    <Route path="/register" element={<RegistrationPage />} />
    <Route element={<ProtectedRoute />}><Route element={<AppLayout />}>
      <Route path="/dashboard" element={<DashboardPage />} />
      <Route path="/patients" element={<PatientsPage />} />
      <Route path="/patients/:patientId" element={<PatientDetailPage />} />
      <Route path="/alerts" element={<AlertsPage />} />
      <Route path="/alerts/:alertId" element={<AlertDetailPage />} />
      <Route path="/admin/fhir-status" element={<FhirStatusPage />} />
      <Route path="/profile" element={<DoctorProfilePage />} />
      <Route path="*" element={<NotFoundPage />} />
    </Route></Route>
  </Routes>;
}
