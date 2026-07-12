import React, { useState, useEffect, useCallback, useMemo } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import { Eye, CheckSquare, ListTodo, Percent, ClipboardCheck, MessageSquare, CheckCircle, XCircle, FileText } from 'lucide-react';

function ReviewerWorkspace({ user }) {
  const [documents, setDocuments] = useState([]);
  const [summary, setSummary] = useState(null);
  
  // Tabs: 'assigned' (pending) or 'completed'
  const [activeTab, setActiveTab] = useState('assigned');
  const [loading, setLoading] = useState(true);

  const navigate = useNavigate();

  const fetchData = useCallback(() => {
    setLoading(true);
    
    // Fetch Assigned Documents
    axios.get('/api/documents').then(docsRes => {
      const allDocs = docsRes.data || [];
      setDocuments(allDocs);
      
      const pendingDocs = allDocs.filter(d => ['REVIEWER_ASSIGNED', 'REVIEW_STARTED'].includes(d.status)).length;
      const completedDocs = allDocs.filter(d => ['APPROVED', 'REJECTED', 'CHANGES_REQUESTED'].includes(d.status)).length;

      setSummary({
          totalAssigned: pendingDocs + completedDocs,
          pendingReviews: pendingDocs,
          completedReviews: completedDocs
      });
      
      setLoading(false);
    }).catch(err => {
      console.error("Error fetching documents:", err);
      setLoading(false);
    });
  }, []);

  useEffect(() => {
    fetchData();
  }, [fetchData]);

  const currentItems = useMemo(() => {
    if (activeTab === 'completed') {
      return documents.filter(d => ['APPROVED', 'REJECTED', 'CHANGES_REQUESTED'].includes(d.status));
    }
    return documents.filter(d => !['APPROVED', 'REJECTED', 'CHANGES_REQUESTED'].includes(d.status));
  }, [activeTab, documents]);

  const parseAi = (jsonStr) => {
    try {
      return jsonStr ? JSON.parse(jsonStr) : null;
    } catch (e) {
      return null;
    }
  };

  return (
    <main className="main-wrapper">
      <div className="dashboard-header">
        <div className="header-title">
          <h1>Reviewer Workspace</h1>
          <p>Claim, evaluate, and provide sign-offs on assigned documents</p>
        </div>
      </div>

      {summary && (
        <div className="grid-stats">
          <div className="card-stat">
            <div className="stat-icon indigo">
              <ClipboardCheck size={24} />
            </div>
            <div className="stat-info">
              <span className="stat-value">{summary.totalAssigned}</span>
              <span className="stat-label">Total Assigned</span>
            </div>
          </div>

          <div className="card-stat">
            <div className="stat-icon amber">
              <ListTodo size={24} />
            </div>
            <div className="stat-info">
              <span className="stat-value">{summary.pendingReviews}</span>
              <span className="stat-label">Pending Reviews</span>
            </div>
          </div>

          <div className="card-stat">
            <div className="stat-icon emerald">
              <CheckCircle size={24} />
            </div>
            <div className="stat-info">
              <span className="stat-value">{summary.completedReviews}</span>
              <span className="stat-label">Completed Reviews</span>
            </div>
          </div>
        </div>
      )}

      {/* Status Tabs */}
      <div style={{ display: 'flex', gap: '16px', borderBottom: '1px solid var(--panel-border)', marginBottom: '24px', paddingBottom: '2px' }}>
        <button 
          onClick={() => setActiveTab('assigned')} 
          style={{ background: 'none', border: 'none', padding: '10px 16px', color: activeTab === 'assigned' ? 'var(--text-title)' : 'var(--text-muted)', fontWeight: 600, borderBottom: activeTab === 'assigned' ? '2px solid var(--accent-indigo)' : 'none', cursor: 'pointer', transition: 'var(--transition)' }}
        >
          Pending Documents
        </button>
        <button 
          onClick={() => setActiveTab('completed')} 
          style={{ background: 'none', border: 'none', padding: '10px 16px', color: activeTab === 'completed' ? 'var(--text-title)' : 'var(--text-muted)', fontWeight: 600, borderBottom: activeTab === 'completed' ? '2px solid var(--accent-indigo)' : 'none', cursor: 'pointer', transition: 'var(--transition)' }}
        >
          Completed Reviews
        </button>
      </div>

      <div className="glass-panel">
        {loading ? (
          <div className="loading-container">
            <div className="spinner"></div>
            <p>Loading workspace data...</p>
          </div>
        ) : currentItems.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '48px 0', color: 'var(--text-muted)' }}>
            <FileText size={48} style={{ marginBottom: '16px', opacity: 0.3 }} />
            <p>No documents found in this view.</p>
          </div>
        ) : (
          <div className="table-wrapper">
            <table className="custom-table">
              <thead>
                <tr>
                  <th>Document Title</th>
                  <th>File Type</th>
                  <th>AI Score</th>
                  <th>Current Status</th>
                  <th>Last Updated</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {currentItems.map(item => {
                  const ai = parseAi(item.aiAnalysisJson);
                  return (
                    <tr key={`doc-${item.id}`}>
                      <td style={{ fontWeight: 600, color: 'var(--text-title)' }}>{item.title}</td>
                      <td>{item.fileType}</td>
                      <td>
                        {ai?.candidateScore != null ? (
                          <span className="badge uploaded" style={{ padding: '2px 8px', background: 'rgba(59, 130, 246, 0.15)', color: 'var(--accent-blue)' }}>
                            {ai.candidateScore} Score
                          </span>
                        ) : ai?.amount != null ? (
                          <span className="badge uploaded" style={{ padding: '2px 8px', background: 'rgba(16, 185, 129, 0.15)', color: 'var(--accent-emerald)' }}>
                            Invoice
                          </span>
                        ) : '-'}
                      </td>
                      <td>
                        <span className={`status-badge status-${item.status.toLowerCase()}`}>
                          {item.status.replace(/_/g, ' ')}
                        </span>
                      </td>
                      <td>{new Date(item.updatedAt || item.createdAt).toLocaleString()}</td>
                      <td>
                        <button className={`btn ${activeTab === 'assigned' ? 'btn-primary' : 'btn-secondary'}`} style={{ padding: '6px 12px', fontSize: '0.8rem' }} onClick={() => navigate(`/document/${item.id}`)}>
                          <Eye size={14} /> Review Document
                        </button>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </main>
  );
}

export default ReviewerWorkspace;
