import React from 'react';
import { NavLink, Outlet } from 'react-router-dom';
import { 
  Activity, 
  Globe, 
  LayoutDashboard, 
  AlertTriangle,
  ServerCrash
} from 'lucide-react';

export const MainLayout: React.FC = () => {
  return (
    <div className="app-container">
      {/* Sidebar Navigation */}
      <aside className="sidebar">
        <div className="brand-section">
          <span className="brand-icon">
            <ServerCrash size={28} />
          </span>
          <h1 className="brand-name">Synthetic SRE</h1>
        </div>

        <nav style={{ display: 'flex', flexDirection: 'column', height: '100%' }}>
          <ul className="nav-menu">
            <li className="nav-item">
              <NavLink 
                to="/dashboard" 
                className={({ isActive }) => isActive ? "active" : ""}
              >
                <LayoutDashboard size={20} />
                Dashboard
              </NavLink>
            </li>
            <li className="nav-item">
              <NavLink 
                to="/websites" 
                className={({ isActive }) => isActive ? "active" : ""}
              >
                <Globe size={20} />
                Websites
              </NavLink>
            </li>
            <li className="nav-item">
              <NavLink 
                to="/history" 
                className={({ isActive }) => isActive ? "active" : ""}
              >
                <Activity size={20} />
                History
              </NavLink>
            </li>
            <li className="nav-item">
              <NavLink 
                to="/incidents" 
                className={({ isActive }) => isActive ? "active" : ""}
              >
                <AlertTriangle size={20} />
                Incidents
              </NavLink>
            </li>
          </ul>
        </nav>
      </aside>

      {/* Main Workspace panel */}
      <main className="main-content">
        <Outlet />
      </main>
    </div>
  );
};
export default MainLayout;
