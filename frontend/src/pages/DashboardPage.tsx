import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { dashboardApi } from '../api/api';
import type { DashboardSummary } from '../types';
import { 
  Activity, 
  CheckCircle, 
  XCircle, 
  Clock, 
  HelpCircle,
  RefreshCw,
  ArrowRight
} from 'lucide-react';

export const DashboardPage: React.FC = () => {
  const [data, setData] = useState<DashboardSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const navigate = useNavigate();

  const fetchSummary = async () => {
    setLoading(true);
    setError(null);
    try {
      const summary = await dashboardApi.getDashboardSummary();
      setData(summary);
    } catch (err: any) {
      setError(err.message || 'Failed to load dashboard summary.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchSummary();
  }, []);

  // Compute Platform Metrics
  const totalWebsites = data.length;
  const healthyWebsites = data.filter(site => site.enabled && site.lastCheckSuccess === true).length;
  const unhealthyWebsites = data.filter(site => site.enabled && site.lastCheckSuccess === false).length;
  const inactiveWebsites = data.filter(site => !site.enabled).length;

  const activeSitesWithAvailability = data.filter(site => site.enabled && site.availabilityPercentage !== null);
  const overallAvailability = activeSitesWithAvailability.length > 0 
    ? activeSitesWithAvailability.reduce((sum, site) => sum + (site.availabilityPercentage || 0), 0) / activeSitesWithAvailability.length
    : 100.0;

  const activeSitesWithLatency = data.filter(site => site.enabled && site.averageResponseTimeMs !== null);
  const overallAvgResponse = activeSitesWithLatency.length > 0
    ? activeSitesWithLatency.reduce((sum, site) => sum + (site.averageResponseTimeMs || 0), 0) / activeSitesWithLatency.length
    : 0.0;

  if (loading) {
    return (
      <div className="loader-container">
        <div className="spinner"></div>
        <p>Loading real-time platform statistics...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="error-state">
        <p>{error}</p>
        <button className="btn btn-secondary btn-sm" onClick={fetchSummary}>
          <RefreshCw size={14} /> Retry Connection
        </button>
      </div>
    );
  }

  return (
    <div>
      {/* Header */}
      <div className="page-header">
        <div>
          <h2 className="page-title">SRE Operations Dashboard</h2>
          <p className="page-subtitle">Real-time status metrics and availability summary</p>
        </div>
        <button className="btn btn-secondary" onClick={fetchSummary}>
          <RefreshCw size={16} /> Refresh
        </button>
      </div>

      {/* Metrics Summary Cards Grid */}
      <div className="metrics-grid">
        <div className="metric-card">
          <div className="metric-header">
            <span>Monitored Sites</span>
            <Activity className="metric-icon" size={18} />
          </div>
          <span className="metric-value">{totalWebsites}</span>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
            {inactiveWebsites} monitoring paused
          </div>
        </div>

        <div className="metric-card" style={{ borderLeft: '3px solid var(--success)' }}>
          <div className="metric-header">
            <span>Healthy (Online)</span>
            <CheckCircle className="metric-icon" style={{ color: 'var(--success)' }} size={18} />
          </div>
          <span className="metric-value" style={{ color: 'var(--success-text)' }}>{healthyWebsites}</span>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
            System checks succeeding
          </div>
        </div>

        <div className="metric-card" style={{ borderLeft: '3px solid var(--danger)' }}>
          <div className="metric-header">
            <span>Unhealthy (Outage)</span>
            <XCircle className="metric-icon" style={{ color: 'var(--danger)' }} size={18} />
          </div>
          <span className="metric-value" style={{ color: 'var(--danger-text)' }}>{unhealthyWebsites}</span>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
            Active connection/timeout issues
          </div>
        </div>

        <div className="metric-card" style={{ borderLeft: '3px solid var(--primary)' }}>
          <div className="metric-header">
            <span>Average Availability</span>
            <Activity className="metric-icon" style={{ color: 'var(--primary)' }} size={18} />
          </div>
          <span className="metric-value" style={{ color: 'var(--primary)' }}>
            {overallAvailability.toFixed(2)}%
          </span>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
            Cumulative uptime rate (24h)
          </div>
        </div>

        <div className="metric-card" style={{ borderLeft: '3px solid var(--warning)' }}>
          <div className="metric-header">
            <span>Avg Response Time</span>
            <Clock className="metric-icon" style={{ color: 'var(--warning)' }} size={18} />
          </div>
          <span className="metric-value" style={{ color: 'var(--warning-text)' }}>
            {overallAvgResponse.toFixed(0)} ms
          </span>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
            Health check latency (24h)
          </div>
        </div>
      </div>

      {/* Website Status Table */}
      <h3 style={{ marginBottom: '20px', fontSize: '1.25rem', fontWeight: 600 }}>Active Websites Status</h3>
      {data.length === 0 ? (
        <div className="empty-state">
          <p>No websites are registered in the system.</p>
          <button className="btn btn-primary btn-sm" onClick={() => navigate('/websites')}>
            Go Configure Websites
          </button>
        </div>
      ) : (
        <div className="table-container">
          <table className="dashboard-table">
            <thead>
              <tr>
                <th>Website Name</th>
                <th>Target URL</th>
                <th>Monitoring status</th>
                <th>Uptime (24h)</th>
                <th>Avg Latency</th>
                <th>Last Check Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {data.map(site => (
                <tr key={site.websiteId}>
                  <td style={{ fontWeight: 600 }}>{site.name}</td>
                  <td className="mono-cell" style={{ fontSize: '0.85rem' }}>{site.url}</td>
                  <td>
                    {site.enabled ? (
                      <span className="badge badge-success">
                        <span className="pulse-dot"></span> Active
                      </span>
                    ) : (
                      <span className="badge badge-muted">Paused</span>
                    )}
                  </td>
                  <td className="mono-cell">
                    {site.enabled && site.availabilityPercentage !== null 
                      ? `${site.availabilityPercentage.toFixed(2)}%` 
                      : '—'}
                  </td>
                  <td className="mono-cell">
                    {site.enabled && site.averageResponseTimeMs !== null 
                      ? `${site.averageResponseTimeMs.toFixed(0)} ms` 
                      : '—'}
                  </td>
                  <td>
                    {!site.enabled ? (
                      <span className="badge badge-muted">Disabled</span>
                    ) : site.lastCheckSuccess === null ? (
                      <span className="badge badge-warning">
                        <HelpCircle size={12} /> Pending
                      </span>
                    ) : site.lastCheckSuccess ? (
                      <span className="badge badge-success">
                        <CheckCircle size={12} /> UP ({site.lastCheckStatusCode})
                      </span>
                    ) : (
                      <span className="badge badge-danger">
                        <XCircle size={12} /> OUTAGE ({site.lastCheckStatusCode || 'ERR'})
                      </span>
                    )}
                  </td>
                  <td>
                    <button 
                      className="btn btn-secondary btn-sm"
                      onClick={() => navigate(`/websites/${site.websiteId}`)}
                    >
                      Metrics <ArrowRight size={14} />
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
};

export default DashboardPage;
