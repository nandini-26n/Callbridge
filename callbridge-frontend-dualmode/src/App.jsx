import React from 'react';
import Dashboard from './pages/Dashboard';
import Sidebar from './components/Sidebar';
import EmployeesPage from './pages/EmployeesPage';
import ReceiversPage from './pages/ReceiversPage';
import RecordingsPage from './pages/RecordingsPage';
import AnalyticsPage from './pages/AnalyticsPage';
import DevicesPage from './pages/DevicesPage';
import { ThemeProvider } from './contexts/ThemeContext';

export default function App() {
  const [page, setPage] = React.useState('dashboard');

  const pages = {
    dashboard: <Dashboard />,
    employees: <EmployeesPage />,
    devices: <DevicesPage />,
    receivers: <ReceiversPage />,
    recordings: <RecordingsPage />,
    analytics: <AnalyticsPage />,
  };

  return (
    <ThemeProvider>
      <div style={{ display: 'flex', height: '100vh', background: 'var(--color-bg)' }}>
        <Sidebar activePage={page} onNavigate={setPage} />
        {pages[page] || pages.dashboard}
      </div>
    </ThemeProvider>
  );
}
