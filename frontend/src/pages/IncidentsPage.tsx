import React, { useState, useEffect } from 'react';
import { websiteApi } from '../api/api';
import { incidentService } from '../services/incidentService';
import type { Incident } from '../types';
import { 
  AlertTriangle, 
  CheckCircle2, 
  Clock, 
  RefreshCw 
} from 'lucide-react';

export const IncidentsPage: React.FC = () => {
  const [incidents, setIncidents] = useState<Incident[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const fetchIncidents = async () => {
    setLoading(true);
    setError(null);
    try {
      // Fetch all registered websites
      const websites = await websiteApi.listWebsites();
      if (websites.length === 0) {
        setIncidents([]);
        return;
      }
      
      // Compile incidents globally across all websites
      const list = await incidentService.compileAllIncidents(
        websites.map(w => ({ id: w.id, name: w.name, url: w.url }))
      );
      setIncidents(list);
    } catch (err: any) {
      setError(err.message || 'Failed to compile SRE incident logs.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchIncidents();
  }, []);

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleString(undefined, {
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit',
    });
  };

  const formatDuration = (ms: number | null) => {
    if (ms === null) return 'Ongoing';
    const totalSecs = Math.floor(ms / 1000);
    const mins = Math.floor(totalSecs / 60);
    const secs = totalSecs % 60;
    
    if (mins > 0) {
      return `${mins}m ${secs}s`;
    }
    return `${secs}s`;
  };

  // Compile active vs resolved
  const activeIncidents = incidents.filter(i => i.endTime === null);
  const resolvedIncidents = incidents.filter(i => i.endTime !== null);

  if (loading) {
    return (
      <div className="loader-container">
        <div className="spinner"></div>
        <p>Compiling time-series incident history across all targets...</p>
      </div>
    );
  }

  return (
    <div>
      {/* Header */}
      <div className="page-header">
        <div>
          <h2 className="page-title">Outages & Incidents Log</h2>
          <p className="page-subtitle">Historical records of checks failures and recovery events</p>
        </div>
        <button className="btn btn-secondary" onClick={fetchIncidents}>
          <RefreshCw size={16} /> Refresh Incidents
        </button>
      </div>

      {error && (
        <div className="error-state">
          <p>{error}</p>
          <button className="btn btn-secondary btn-sm" onClick={fetchIncidents}>
            Retry
          </button>
        </div>
      )}

      {/* Incident stats counters */}
      <div className="metrics-grid" style={{ marginBottom: '32px' }}>
        <div className="metric-card" style={{ borderLeft: '3px solid var(--danger)' }}>
          <div className="metric-header">
            <span>Ongoing Outages</span>
            <AlertTriangle className="metric-icon" style={{ color: 'var(--danger)' }} size={18} />
          </div>
          <span className="metric-value" style={{ color: 'var(--danger-text)' }}>
            {activeIncidents.length}
          </span>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
            Websites currently failing pings
          </div>
        </div>

        <div className="metric-card" style={{ borderLeft: '3px solid var(--success)' }}>
          <div className="metric-header">
            <span>Resolved Outages (24h)</span>
            <CheckCircle2 className="metric-icon" style={{ color: 'var(--success)' }} size={18} />
          </div>
          <span className="metric-value" style={{ color: 'var(--success-text)' }}>
            {resolvedIncidents.length}
          </span>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
            Recovery sequences completed
          </div>
        </div>

        <div className="metric-card">
          <div className="metric-header">
            <span>Total Logged Incidents</span>
            <Clock className="metric-icon" size={18} />
          </div>
          <span className="metric-value">{incidents.length}</span>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
            Total incident blocks analyzed
          </div>
        </div>
      </div>

      {/* Incident History list */}
      {incidents.length === 0 ? (
        <div className="empty-state">
          <CheckCircle2 size={48} style={{ color: 'var(--success)' }} />
          <p style={{ color: 'var(--success-text)', fontWeight: 550 }}>All systems operational. No incidents logged in the last 24h.</p>
        </div>
      ) : (
        <div className="table-container">
          <table className="dashboard-table">
            <thead>
              <tr>
                <th>Website</th>
                <th>Status</th>
                <th>Outage Start Time</th>
                <th>Outage End / Restore Time</th>
                <th>Duration</th>
                <th>Outage Diagnostic Log</th>
              </tr>
            </thead>
            <tbody>
              {incidents.map(inc => (
                <tr key={inc.id}>
                  <td>
                    <div style={{ fontWeight: 600 }}>{inc.websiteName}</div>
                    <div className="mono-cell" style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>{inc.websiteUrl}</div>
                  </td>
                  <td>
                    {inc.endTime === null ? (
                      <span className="badge badge-danger">
                        <span className="pulse-dot danger"></span> Ongoing
                      </span>
                    ) : (
                      <span className="badge badge-muted">Resolved</span>
                    )}
                  </td>
                  <td className="mono-cell">{formatDate(inc.startTime)}</td>
                  <td className="mono-cell">
                    {inc.endTime ? formatDate(inc.endTime) : '—'}
                  </td>
                  <td className="mono-cell" style={{ fontWeight: 600 }}>
                    {formatDuration(inc.durationMs)}
                  </td>
                  <td style={{ color: 'var(--danger-text)', fontSize: '0.9rem' }}>
                    {inc.errorMessage || 'Unknown monitoring outage'}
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

export default IncidentsPage;
