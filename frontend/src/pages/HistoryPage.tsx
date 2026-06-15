import React, { useState, useEffect } from 'react';
import { websiteApi, dashboardApi } from '../api/api';
import type { Website, MonitoringResult } from '../types';
import { 
  Activity, 
  ChevronLeft, 
  ChevronRight, 
  RefreshCw,
  Search
} from 'lucide-react';

export const HistoryPage: React.FC = () => {
  const [websites, setWebsites] = useState<Website[]>([]);
  const [selectedWebsiteId, setSelectedWebsiteId] = useState<number | ''>('');
  const [history, setHistory] = useState<MonitoringResult[]>([]);
  
  const [loadingWebsites, setLoadingWebsites] = useState(true);
  const [loadingHistory, setLoadingHistory] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // Pagination State
  const [currentPage, setCurrentPage] = useState(1);
  const itemsPerPage = 15;

  const fetchWebsites = async () => {
    setLoadingWebsites(true);
    try {
      const list = await websiteApi.listWebsites();
      setWebsites(list);
      if (list.length > 0) {
        setSelectedWebsiteId(list[0].id);
      }
    } catch (err: any) {
      setError(err.message || 'Failed to fetch websites.');
    } finally {
      setLoadingWebsites(false);
    }
  };

  const fetchHistory = async (id: number) => {
    setLoadingHistory(true);
    setError(null);
    try {
      const logs = await dashboardApi.getWebsiteHistory(id);
      // Sort chronologically descending (newest first)
      const sorted = [...logs].sort(
        (a, b) => new Date(b.timestamp).getTime() - new Date(a.timestamp).getTime()
      );
      setHistory(sorted);
      setCurrentPage(1); // reset to first page on change
    } catch (err: any) {
      setError(err.message || 'Failed to fetch check history.');
    } finally {
      setLoadingHistory(false);
    }
  };

  useEffect(() => {
    fetchWebsites();
  }, []);

  useEffect(() => {
    if (selectedWebsiteId !== '') {
      fetchHistory(selectedWebsiteId);
    } else {
      setHistory([]);
    }
  }, [selectedWebsiteId]);

  // Pagination calculation
  const totalItems = history.length;
  const totalPages = Math.ceil(totalItems / itemsPerPage);
  
  const indexOfLastItem = currentPage * itemsPerPage;
  const indexOfFirstItem = indexOfLastItem - itemsPerPage;
  const currentItems = history.slice(indexOfFirstItem, indexOfLastItem);

  const handlePrevPage = () => {
    if (currentPage > 1) setCurrentPage(currentPage - 1);
  };

  const handleNextPage = () => {
    if (currentPage < totalPages) setCurrentPage(currentPage + 1);
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleString(undefined, {
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit',
    });
  };

  if (loadingWebsites) {
    return (
      <div className="loader-container">
        <div className="spinner"></div>
        <p>Loading active websites database...</p>
      </div>
    );
  }

  return (
    <div>
      {/* Header */}
      <div className="page-header">
        <div>
          <h2 className="page-title">Monitoring History Logs</h2>
          <p className="page-subtitle">Granular time-series log entries of ping executions</p>
        </div>
        {selectedWebsiteId !== '' && (
          <button className="btn btn-secondary" onClick={() => fetchHistory(selectedWebsiteId)}>
            <RefreshCw size={16} /> Refresh Logs
          </button>
        )}
      </div>

      {/* Selector and Filter Panel */}
      <div className="card" style={{ marginBottom: '32px', display: 'flex', alignItems: 'center', gap: '16px' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '8px', color: 'var(--text-secondary)' }}>
          <Search size={18} />
          <span style={{ fontWeight: 550, fontSize: '0.9rem' }}>Filter by Website:</span>
        </div>
        
        {websites.length === 0 ? (
          <span style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>No websites configured.</span>
        ) : (
          <select 
            className="form-control" 
            style={{ maxWidth: '300px', cursor: 'pointer' }}
            value={selectedWebsiteId}
            onChange={(e) => setSelectedWebsiteId(e.target.value === '' ? '' : Number(e.target.value))}
          >
            {websites.map(site => (
              <option key={site.id} value={site.id}>
                {site.name} ({site.url.replace(/^https?:\/\//, '')})
              </option>
            ))}
          </select>
        )}
      </div>

      {error && (
        <div className="error-state">
          <p>{error}</p>
        </div>
      )}

      {/* History table view */}
      {selectedWebsiteId === '' ? (
        <div className="empty-state">
          <Activity size={48} style={{ color: 'var(--text-muted)' }} />
          <p>Please select a website above to view its historical ping data.</p>
        </div>
      ) : loadingHistory ? (
        <div className="loader-container">
          <div className="spinner"></div>
          <p>Loading historical check logs...</p>
        </div>
      ) : history.length === 0 ? (
        <div className="empty-state">
          <Activity size={48} style={{ color: 'var(--text-muted)' }} />
          <p>No health check runs recorded in the database for this website.</p>
        </div>
      ) : (
        <div className="table-container">
          <table className="dashboard-table">
            <thead>
              <tr>
                <th>Execution Timestamp</th>
                <th>Ping Latency</th>
                <th>Uptime Status</th>
                <th>HTTP Status Code</th>
                <th>Diagnostic Errors / Payload</th>
              </tr>
            </thead>
            <tbody>
              {currentItems.map(run => (
                <tr key={run.id}>
                  <td className="mono-cell">{formatDate(run.timestamp)}</td>
                  <td className="mono-cell" style={{ fontWeight: 600 }}>{run.responseTimeMs} ms</td>
                  <td>
                    {run.success ? (
                      <span className="badge badge-success">Success</span>
                    ) : (
                      <span className="badge badge-danger">Failure</span>
                    )}
                  </td>
                  <td className="mono-cell" style={{ fontWeight: 550 }}>{run.statusCode || '—'}</td>
                  <td style={{ color: run.success ? 'var(--text-secondary)' : 'var(--danger-text)', fontSize: '0.9rem' }}>
                    {run.errorMessage || '—'}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>

          {/* Pagination bar controls */}
          <div className="pagination">
            <span className="pagination-info">
              Showing log {indexOfFirstItem + 1} to {Math.min(indexOfLastItem, totalItems)} of {totalItems} total checks
            </span>
            <div className="pagination-controls">
              <button 
                className="btn btn-secondary btn-sm"
                onClick={handlePrevPage}
                disabled={currentPage === 1}
              >
                <ChevronLeft size={16} /> Prev
              </button>
              <button 
                className="btn btn-secondary btn-sm"
                onClick={handleNextPage}
                disabled={currentPage === totalPages || totalPages === 0}
              >
                Next <ChevronRight size={16} />
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default HistoryPage;
