import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { dashboardApi, websiteApi } from '../api/api';
import type { WebsiteDetails } from '../types';
import { 
  ArrowLeft, 
  Activity, 
  CheckCircle, 
  Clock, 
  Calendar,
  AlertCircle,
  Play,
  Pause,
  RefreshCw
} from 'lucide-react';

export const WebsiteDetailsPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [details, setDetails] = useState<WebsiteDetails | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const siteId = Number(id);

  const fetchDetails = async () => {
    if (isNaN(siteId)) {
      setError('Invalid Website ID.');
      setLoading(false);
      return;
    }
    setLoading(true);
    setError(null);
    try {
      const data = await dashboardApi.getWebsiteDetails(siteId);
      setDetails(data);
    } catch (err: any) {
      setError(err.message || 'Failed to load website details.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDetails();
  }, [id]);

  const handleToggle = async () => {
    if (!details) return;
    try {
      const site = details.website;
      if (site.enabled) {
        await websiteApi.disableMonitoring(site.id);
      } else {
        await websiteApi.enableMonitoring(site.id);
      }
      fetchDetails(); // refresh
    } catch (err: any) {
      alert(`Toggle failed: ${err.message}`);
    }
  };

  if (loading) {
    return (
      <div className="loader-container">
        <div className="spinner"></div>
        <p>Loading SRE detailed metrics dashboard...</p>
      </div>
    );
  }

  if (error || !details) {
    return (
      <div className="error-state">
        <AlertCircle size={40} />
        <p>{error || 'Website details could not be found.'}</p>
        <div style={{ display: 'flex', gap: '12px' }}>
          <button className="btn btn-secondary" onClick={() => navigate('/dashboard')}>
            Back to Dashboard
          </button>
          <button className="btn btn-primary" onClick={fetchDetails}>
            Retry
          </button>
        </div>
      </div>
    );
  }

  const site = details.website;
  const latest = details.latestResult;
  const history = details.recentHistory || [];

  // Format Dates
  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleString(undefined, {
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit',
    });
  };

  // Compile visual uptime checks (latest 60 checks)
  const timelineChecks = [...history]
    .sort((a, b) => new Date(a.timestamp).getTime() - new Date(b.timestamp).getTime())
    .slice(-60); // get the last 60 runs

  return (
    <div>
      {/* Header with Back button */}
      <div className="page-header" style={{ marginBottom: '24px' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
          <button className="btn btn-secondary btn-sm" onClick={() => navigate('/dashboard')}>
            <ArrowLeft size={16} /> Back
          </button>
          <div>
            <h2 className="page-title">{site.name}</h2>
            <p className="page-subtitle" style={{ fontFamily: 'var(--font-mono)', fontSize: '0.85rem' }}>{site.url}</p>
          </div>
        </div>

        <div style={{ display: 'flex', gap: '12px' }}>
          <button className="btn btn-secondary" onClick={fetchDetails}>
            <RefreshCw size={16} /> Refresh
          </button>
          <button className="btn btn-secondary" onClick={handleToggle}>
            {site.enabled ? (
              <>
                <Pause size={14} /> Pause Checks
              </>
            ) : (
              <>
                <Play size={14} /> Resume Checks
              </>
            )}
          </button>
        </div>
      </div>

      {/* SRE metrics overview */}
      <div className="metrics-grid">
        <div className="metric-card" style={{ borderLeft: '3px solid var(--primary)' }}>
          <div className="metric-header">
            <span>Uptime Availability</span>
            <Activity className="metric-icon" size={18} />
          </div>
          <span className="metric-value">{details.availabilityPercentage.toFixed(2)}%</span>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
            Calculated rate (last 24 hours)
          </div>
        </div>

        <div className="metric-card" style={{ borderLeft: '3px solid var(--warning)' }}>
          <div className="metric-header">
            <span>Average Latency</span>
            <Clock className="metric-icon" size={18} />
          </div>
          <span className="metric-value">{details.averageResponseTimeMs.toFixed(0)} ms</span>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
            Average response time (last 24 hours)
          </div>
        </div>

        <div className="metric-card" style={{ borderLeft: '3px solid var(--success)' }}>
          <div className="metric-header">
            <span>Last Check Status</span>
            <CheckCircle className="metric-icon" size={18} />
          </div>
          <span className="metric-value">
            {!site.enabled ? (
              <span style={{ color: 'var(--text-secondary)' }}>PAUSED</span>
            ) : latest === null ? (
              <span style={{ color: 'var(--warning-text)' }}>PENDING</span>
            ) : latest.success ? (
              <span style={{ color: 'var(--success-text)' }}>ONLINE</span>
            ) : (
              <span style={{ color: 'var(--danger-text)' }}>OUTAGE</span>
            )}
          </span>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
            {latest ? `Response: ${latest.statusCode || 'ERROR'}` : 'Awaiting check run'}
          </div>
        </div>

        <div className="metric-card">
          <div className="metric-header">
            <span>Last Checked Time</span>
            <Calendar className="metric-icon" size={18} />
          </div>
          <span className="metric-value" style={{ fontSize: '1.25rem', padding: '8px 0' }}>
            {latest ? formatDate(latest.timestamp) : '—'}
          </span>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
            Timestamp of last ping
          </div>
        </div>
      </div>

      {/* SRE Uptime Bar Graph Visualizer */}
      <div className="card" style={{ marginBottom: '40px' }}>
        <h3 style={{ marginBottom: '16px', fontSize: '1.15rem', fontWeight: 600 }}>Uptime Timeline (Last 60 runs)</h3>
        {timelineChecks.length === 0 ? (
          <p style={{ color: 'var(--text-secondary)', textAlign: 'center', padding: '24px' }}>
            No health checks have run yet. Waiting for the scheduler to trigger...
          </p>
        ) : (
          <div>
            {/* Visual timeline */}
            <div style={{ display: 'flex', gap: '3px', height: '32px', marginBottom: '12px' }}>
              {timelineChecks.map((run) => (
                <div 
                  key={run.id}
                  style={{
                    flexGrow: 1,
                    backgroundColor: run.success ? 'var(--success)' : 'var(--danger)',
                    borderRadius: '2px',
                    cursor: 'pointer',
                    boxShadow: run.success ? '0 0 4px rgba(16, 185, 129, 0.4)' : '0 0 4px rgba(239, 68, 68, 0.4)'
                  }}
                  title={`[${formatDate(run.timestamp)}] Status: ${run.statusCode || 'Failed'}, Latency: ${run.responseTimeMs}ms`}
                />
              ))}
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
              <span>{formatDate(timelineChecks[0].timestamp)}</span>
              <span>100% check loop timeline</span>
              <span>{formatDate(timelineChecks[timelineChecks.length - 1].timestamp)}</span>
            </div>
          </div>
        )}
      </div>

      {/* SRE Recent History Table */}
      <h3 style={{ marginBottom: '20px', fontSize: '1.15rem', fontWeight: 600 }}>Recent Pings (Last 10 runs)</h3>
      {history.length === 0 ? (
        <div className="empty-state">
          <p>No check history logs present in database.</p>
        </div>
      ) : (
        <div className="table-container">
          <table className="dashboard-table">
            <thead>
              <tr>
                <th>Ping Time</th>
                <th>Status</th>
                <th>Response Time</th>
                <th>Status Code</th>
                <th>Diagnostic Error Log</th>
              </tr>
            </thead>
            <tbody>
              {history.slice(-10).reverse().map(run => (
                <tr key={run.id}>
                  <td className="mono-cell">{formatDate(run.timestamp)}</td>
                  <td>
                    {run.success ? (
                      <span className="badge badge-success">Success</span>
                    ) : (
                      <span className="badge badge-danger">Failure</span>
                    )}
                  </td>
                  <td className="mono-cell">{run.responseTimeMs} ms</td>
                  <td className="mono-cell">{run.statusCode || '—'}</td>
                  <td style={{ color: run.success ? 'var(--text-secondary)' : 'var(--danger-text)' }}>
                    {run.errorMessage || '—'}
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

export default WebsiteDetailsPage;
