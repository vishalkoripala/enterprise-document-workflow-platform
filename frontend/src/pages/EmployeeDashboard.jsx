import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import { FileUp, FileText, ArrowRight, CheckCircle2, AlertCircle, Clock, Eye, Trash2 } from 'lucide-react';

function EmployeeDashboard({ user }) {
  const [documents, setDocuments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showUploadModal, setShowUploadModal] = useState(false);
  const [selectedFile, setSelectedFile] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [uploadError, setUploadError] = useState('');
  const navigate = useNavigate();

  const fetchDocuments = () => {
    axios.get('/api/documents')
      .then(res => {
        setDocuments(res.data);
        setLoading(false);
      })
      .catch(err => {
        console.error(err);
        setLoading(false);
      });
  };

  useEffect(() => {
    fetchDocuments();
    // Poll documents every 5 seconds to show real-time pipeline status updates
    const interval = setInterval(fetchDocuments, 5000);
    return () => clearInterval(interval);
  }, []);

  const handleFileChange = (e) => {
    setSelectedFile(e.target.files[0]);
    setUploadError('');
  };

  const handleUploadSubmit = (e) => {
    e.preventDefault();
    if (!selectedFile) {
      setUploadError('Please select a file to upload.');
      return;
    }

    const formData = new FormData();
    formData.append('file', selectedFile);

    setUploading(true);
    setUploadError('');

    axios.post('/api/documents/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
      .then(res => {
        setUploading(false);
        setShowUploadModal(false);
        setSelectedFile(null);
        fetchDocuments();
      })
      .catch(err => {
        setUploadError('Failed to upload file. Please try again.');
        setUploading(false);
      });
  };

  // Stats computation
  const total = documents.length;
  const approved = documents.filter(d => d.status === 'APPROVED').count || documents.filter(d => d.status === 'APPROVED').length;
  const rejected = documents.filter(d => d.status === 'REJECTED').length;
  const pending = total - approved - rejected;

  const getStatusBadgeClass = (status) => {
    return status.toLowerCase();
  };

  const formatSize = (bytes) => {
    if (!bytes) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  };

  return (
    <main className="main-wrapper">
      <div className="dashboard-header">
        <div className="header-title">
          <h1>Employee Portal</h1>
          <p>Manage and track your document pipelines in real-time</p>
        </div>
        <div className="header-actions">
          <button className="btn btn-primary" onClick={() => setShowUploadModal(true)}>
            <FileUp size={18} />
            <span>Upload Document</span>
          </button>
        </div>
      </div>

      <div className="grid-stats">
        <div className="card-stat">
          <div className="stat-icon indigo">
            <FileText size={24} />
          </div>
          <div className="stat-info">
            <span className="stat-value">{total}</span>
            <span className="stat-label">Total Uploaded</span>
          </div>
        </div>

        <div className="card-stat">
          <div className="stat-icon emerald">
            <CheckCircle2 size={24} />
          </div>
          <div className="stat-info">
            <span className="stat-value">{approved}</span>
            <span className="stat-label">Approved</span>
          </div>
        </div>

        <div className="card-stat">
          <div className="stat-icon amber">
            <Clock size={24} />
          </div>
          <div className="stat-info">
            <span className="stat-value">{pending}</span>
            <span className="stat-label">In Progress</span>
          </div>
        </div>

        <div className="card-stat">
          <div className="stat-icon rose">
            <AlertCircle size={24} />
          </div>
          <div className="stat-info">
            <span className="stat-value">{rejected}</span>
            <span className="stat-label">Rejected</span>
          </div>
        </div>
      </div>

      <div className="glass-panel">
        <div className="panel-header">
          <h2 className="panel-title">My Documents</h2>
        </div>

        {loading ? (
          <div className="loading-container">
            <div className="spinner"></div>
            <p>Loading files...</p>
          </div>
        ) : documents.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '48px 0', color: 'var(--text-muted)' }}>
            <FileText size={48} style={{ marginBottom: '16px', opacity: 0.3 }} />
            <p>No documents uploaded yet.</p>
            <button className="btn btn-outline" style={{ marginTop: '16px' }} onClick={() => setShowUploadModal(true)}>
              Upload your first document
            </button>
          </div>
        ) : (
          <div className="table-wrapper">
            <table className="custom-table">
              <thead>
                <tr>
                  <th>Title</th>
                  <th>Type</th>
                  <th>Size</th>
                  <th>Current Status</th>
                  <th>Uploaded Date</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {documents.map(doc => (
                  <tr key={doc.id}>
                    <td style={{ fontWeight: 600, color: 'var(--text-title)' }}>{doc.title}</td>
                    <td><span className="badge uploaded" style={{ padding: '2px 8px' }}>{doc.fileType}</span></td>
                    <td>{formatSize(doc.fileSize)}</td>
                    <td>
                      <span className={`badge ${getStatusBadgeClass(doc.status)}`}>
                        {doc.status.replace(/_/g, ' ')}
                      </span>
                    </td>
                    <td>{new Date(doc.createdAt).toLocaleDateString()}</td>
                    <td>
                      <button className="btn btn-secondary" style={{ padding: '6px 12px', fontSize: '0.8rem' }} onClick={() => navigate(`/document/${doc.id}`)}>
                        <Eye size={14} />
                        <span>View Details</span>
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Upload Modal */}
      {showUploadModal && (
        <div className="modal-overlay">
          <div className="modal-content">
            <div className="modal-header">
              <h3 className="modal-title">Upload New Document</h3>
              <button className="close-btn" onClick={() => setShowUploadModal(false)}>&times;</button>
            </div>

            {uploadError && (
              <div style={{ background: 'rgba(239,68,68,0.1)', border: '1px solid rgba(239,68,68,0.3)', color: '#ef4444', padding: '12px', borderRadius: '8px', fontSize: '0.85rem', marginBottom: '20px', textAlign: 'center' }}>
                {uploadError}
              </div>
            )}

            <form onSubmit={handleUploadSubmit}>
              <div className="form-group" style={{ marginBottom: '24px' }}>
                <label className="upload-dropzone">
                  <FileUp size={48} className="upload-icon" />
                  <span className="upload-title">
                    {selectedFile ? selectedFile.name : 'Choose file to process'}
                  </span>
                  <span className="upload-subtitle">
                    Supports PDF, DOCX, TXT (Max 10MB)
                  </span>
                  <input 
                    type="file" 
                    className="file-input" 
                    accept=".pdf,.docx,.txt"
                    onChange={handleFileChange}
                    disabled={uploading}
                  />
                </label>
              </div>

              <div style={{ display: 'flex', gap: '16px', justifyContent: 'flex-end' }}>
                <button type="button" className="btn btn-secondary" onClick={() => setShowUploadModal(false)} disabled={uploading}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary" disabled={uploading}>
                  {uploading ? <div className="spinner" style={{ width: '18px', height: '18px' }}></div> : 'Start Processing'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </main>
  );
}

export default EmployeeDashboard;
