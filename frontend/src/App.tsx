import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import MainLayout from './layouts/MainLayout';
import DashboardPage from './pages/DashboardPage';
import WebsitesPage from './pages/WebsitesPage';
import WebsiteDetailsPage from './pages/WebsiteDetailsPage';
import HistoryPage from './pages/HistoryPage';
import IncidentsPage from './pages/IncidentsPage';

export const App: React.FC = () => {
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<MainLayout />}>
          <Route path="/" element={<Navigate to="/dashboard" replace />} />
          <Route path="/dashboard" element={<DashboardPage />} />
          <Route path="/websites" element={<WebsitesPage />} />
          <Route path="/websites/:id" element={<WebsiteDetailsPage />} />
          <Route path="/history" element={<HistoryPage />} />
          <Route path="/incidents" element={<IncidentsPage />} />
          {/* Wildcard catch all redirects to dashboard */}
          <Route path="*" element={<Navigate to="/dashboard" replace />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
};

export default App;
