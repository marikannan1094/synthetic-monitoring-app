import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { websiteApi } from '../api/api';
import type { Website } from '../types';
import { 
  Globe, 
  Plus, 
  Edit2, 
  Trash2, 
  Play, 
  Pause, 
  X,
  RefreshCw,
  Eye
} from 'lucide-react';

export const WebsitesPage: React.FC = () => {
  const [websites, setWebsites] = useState<Website[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const navigate = useNavigate();

  // Modal State
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [modalMode, setModalMode] = useState<'add' | 'edit'>('add');
  const [currentSiteId, setCurrentSiteId] = useState<number | null>(null);

  // Form Fields & Validation
  const [name, setName] = useState('');
  const [url, setUrl] = useState('');
  const [enabled, setEnabled] = useState(true);
  const [formErrors, setFormErrors] = useState<{ name?: string; url?: string }>({});

  const fetchWebsites = async () => {
    setLoading(true);
    setError(null);
    try {
      const list = await websiteApi.listWebsites();
      setWebsites(list);
    } catch (err: any) {
      setError(err.message || 'Failed to fetch websites.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchWebsites();
  }, []);

  const openAddModal = () => {
    setModalMode('add');
    setCurrentSiteId(null);
    setName('');
    setUrl('');
    setEnabled(true);
    setFormErrors({});
    setIsModalOpen(true);
  };

  const openEditModal = (site: Website) => {
    setModalMode('edit');
    setCurrentSiteId(site.id);
    setName(site.name);
    setUrl(site.url);
    setEnabled(site.enabled);
    setFormErrors({});
    setIsModalOpen(true);
  };

  const handleToggle = async (site: Website) => {
    try {
      if (site.enabled) {
        await websiteApi.disableMonitoring(site.id);
      } else {
        await websiteApi.enableMonitoring(site.id);
      }
      fetchWebsites(); // reload list
    } catch (err: any) {
      alert(`Status toggle failed: ${err.message}`);
    }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Are you sure you want to delete this website? This action will wipe out all historical health check data.')) {
      return;
    }
    try {
      await websiteApi.deleteWebsite(id);
      fetchWebsites();
    } catch (err: any) {
      alert(`Failed to delete website: ${err.message}`);
    }
  };

  const validateForm = () => {
    const errors: { name?: string; url?: string } = {};
    if (!name.trim()) {
      errors.name = 'Website name is required.';
    } else if (name.length > 255) {
      errors.name = 'Name must not exceed 255 characters.';
    }

    const urlPattern = /^(https?:\/\/)[a-zA-Z0-9.-]+\.[a-zA-Z]{2,63}(:\d+)?(\/.*)?$/;
    if (!url.trim()) {
      errors.url = 'URL is required.';
    } else if (!urlPattern.test(url)) {
      errors.url = 'Must be a valid HTTP/HTTPS URL (e.g. https://google.com).';
    } else if (url.length > 2000) {
      errors.url = 'URL must not exceed 2000 characters.';
    }

    setFormErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!validateForm()) return;

    try {
      if (modalMode === 'add') {
        await websiteApi.createWebsite({ name, url, enabled });
      } else if (modalMode === 'edit' && currentSiteId !== null) {
        await websiteApi.updateWebsite(currentSiteId, { name, url });
      }
      setIsModalOpen(false);
      fetchWebsites();
    } catch (err: any) {
      alert(`Operation failed: ${err.message}`);
    }
  };

  if (loading) {
    return (
      <div className="loader-container">
        <div className="spinner"></div>
        <p>Loading registered website database...</p>
      </div>
    );
  }

  return (
    <div>
      {/* Header */}
      <div className="page-header">
        <div>
          <h2 className="page-title">Website Registry</h2>
          <p className="page-subtitle">Configure targets and control check loops</p>
        </div>
        <div style={{ display: 'flex', gap: '12px' }}>
          <button className="btn btn-secondary" onClick={fetchWebsites}>
            <RefreshCw size={16} /> Reload
          </button>
          <button className="btn btn-primary" onClick={openAddModal}>
            <Plus size={16} /> Add Website
          </button>
        </div>
      </div>

      {error && (
        <div className="error-state">
          <p>{error}</p>
          <button className="btn btn-secondary btn-sm" onClick={fetchWebsites}>
            Retry
          </button>
        </div>
      )}

      {/* Website Configurations List Table */}
      {websites.length === 0 ? (
        <div className="empty-state">
          <Globe size={48} style={{ color: 'var(--text-muted)' }} />
          <p>No websites are currently configured for monitoring.</p>
          <button className="btn btn-primary" onClick={openAddModal}>
            Register Your First Site
          </button>
        </div>
      ) : (
        <div className="table-container">
          <table className="dashboard-table">
            <thead>
              <tr>
                <th>Site ID</th>
                <th>Name</th>
                <th>Target URL</th>
                <th>Status Loop</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {websites.map(site => (
                <tr key={site.id}>
                  <td className="mono-cell" style={{ color: 'var(--text-muted)' }}>#{site.id}</td>
                  <td style={{ fontWeight: 600 }}>{site.name}</td>
                  <td className="mono-cell" style={{ fontSize: '0.85rem' }}>{site.url}</td>
                  <td>
                    {site.enabled ? (
                      <span className="badge badge-success">Enabled</span>
                    ) : (
                      <span className="badge badge-muted">Paused</span>
                    )}
                  </td>
                  <td>
                    <div style={{ display: 'flex', gap: '8px' }}>
                      <button 
                        className="btn btn-secondary btn-sm"
                        onClick={() => navigate(`/websites/${site.id}`)}
                        title="View Live metrics"
                      >
                        <Eye size={14} /> View
                      </button>

                      <button 
                        className="btn btn-secondary btn-sm"
                        onClick={() => handleToggle(site)}
                        title={site.enabled ? "Pause Monitoring" : "Resume Monitoring"}
                      >
                        {site.enabled ? (
                          <>
                            <Pause size={12} /> Pause
                          </>
                        ) : (
                          <>
                            <Play size={12} /> Resume
                          </>
                        )}
                      </button>

                      <button 
                        className="btn btn-secondary btn-sm"
                        onClick={() => openEditModal(site)}
                        title="Edit config"
                      >
                        <Edit2 size={12} />
                      </button>

                      <button 
                        className="btn btn-danger btn-sm"
                        onClick={() => handleDelete(site.id)}
                        title="Delete site"
                      >
                        <Trash2 size={12} />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Edit / Add Modal Form */}
      {isModalOpen && (
        <div className="modal-backdrop">
          <div className="modal-content">
            <div className="modal-header">
              <h3 className="modal-title">
                {modalMode === 'add' ? 'Register New Website' : 'Modify Configuration'}
              </h3>
              <button className="modal-close" onClick={() => setIsModalOpen(false)}>
                <X size={20} />
              </button>
            </div>

            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label className="form-label">Website Name</label>
                <input 
                  type="text" 
                  className="form-control" 
                  placeholder="e.g. Google Search"
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                />
                {formErrors.name && <span className="error-text">{formErrors.name}</span>}
              </div>

              <div className="form-group">
                <label className="form-label">HTTP check URL</label>
                <input 
                  type="text" 
                  className="form-control" 
                  placeholder="e.g. https://google.com"
                  value={url}
                  onChange={(e) => setUrl(e.target.value)}
                />
                {formErrors.url && <span className="error-text">{formErrors.url}</span>}
              </div>

              {modalMode === 'add' && (
                <div className="form-group" style={{ display: 'flex', alignItems: 'center', gap: '8px', marginTop: '12px' }}>
                  <input 
                    type="checkbox" 
                    id="enabled-chk"
                    checked={enabled}
                    onChange={(e) => setEnabled(e.target.checked)}
                    style={{ width: '16px', height: '16px' }}
                  />
                  <label htmlFor="enabled-chk" style={{ cursor: 'pointer', fontSize: '0.9rem', fontWeight: 500 }}>
                    Enable monitoring immediately
                  </label>
                </div>
              )}

              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '12px', marginTop: '24px' }}>
                <button 
                  type="button" 
                  className="btn btn-secondary" 
                  onClick={() => setIsModalOpen(false)}
                >
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary">
                  {modalMode === 'add' ? 'Add Website' : 'Save Changes'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default WebsitesPage;
