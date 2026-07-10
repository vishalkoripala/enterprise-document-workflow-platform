import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import WorkflowTimeline from '../components/WorkflowTimeline';
import { 
  FileText, Download, User, Calendar, MessageSquare, 
  History, Check, X, AlertTriangle, ArrowLeft, Play, Sparkles, Zap
} from 'lucide-react';

function DocumentDetails({ user }) {
  const { id } = useParams();
  const [doc, setDoc] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [commentText, setCommentText] = useState('');
  const [submittingReview, setSubmittingReview] = useState(false);
  const navigate = useNavigate();

  const fetchDetails = () => {
    axios.get(`/api/documents/${id}`)
      .then(res => {
        setDoc(res.data);
        setLoading(false);
      })
      .catch(err => {
        setError('Error fetching document details. Access Denied or file not found.');
        setLoading(false);
      });
  };

  useEffect(() => {
    fetchDetails();
    // Poll document details every 3 seconds during AI stages to show updates in real-time
    const interval = setInterval(() => {
      if (doc && !['APPROVED', 'REJECTED', 'CHANGES_REQUESTED', 'REVIEWER_ASSIGNED', 'REVIEW_STARTED'].includes(doc.status)) {
        fetchDetails();
      }
    }, 3000);
    return () => clearInterval(interval);
  }, [id, doc?.status]);

  const handleDownload = () => {
    axios.get(`/api/documents/${id}/download`, { responseType: 'blob' })
      .then(res => {
        const url = window.URL.createObjectURL(new Blob([res.data]));
        const link = document.createElement('a');
        link.href = url;
        link.setAttribute('download', doc.title);
        document.body.appendChild(link);
        link.click();
        link.remove();
      })
      .catch(err => console.error('Error downloading document', err));
  };

  const handleStartReview = () => {
    axios.post(`/api/documents/${id}/start-review`)
      .then(() => {
        fetchDetails();
      })
      .catch(err => console.error(err));
  };

  const handleReviewAction = (action) => {
    if (action === 'CHANGES_REQUESTED' && !commentText.trim()) {
      alert('Please provide comment feedback explaining the requested changes.');
      return;
    }

    setSubmittingReview(true);
    axios.post(`/api/documents/${id}/action`, {
      action,
      comment: commentText
    })
      .then(() => {
        setCommentText('');
        setSubmittingReview(false);
        fetchDetails();
      })
      .catch(err => {
        console.error(err);
        setSubmittingReview(false);
      });
  };

  const getStatusBadgeClass = (status) => {
    return status?.toLowerCase() || '';
  };

  const formatSize = (bytes) => {
    if (!bytes) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  };

  if (loading) {
    return (
      <main className="main-wrapper">
        <div className="loading-container" style={{ margin: 'auto' }}>
          <div className="spinner"></div>
          <p>Retrieving document details...</p>
        </div>
      </main>
    );
  }

  if (error || !doc) {
    return (
      <main className="main-wrapper">
        <div className="glass-panel" style={{ textAlign: 'center', padding: '48px 0', border: '1px solid rgba(239, 68, 68, 0.2)' }}>
          <AlertTriangle size={48} style={{ color: '#ef4444', marginBottom: '16px' }} />
          <h3>System Alert</h3>
          <p style={{ color: 'var(--text-muted)', marginTop: '8px' }}>{error || 'Document not found.'}</p>
          <button className="btn btn-primary" style={{ marginTop: '24px' }} onClick={() => navigate('/dashboard')}>
            <ArrowLeft size={16} />
            <span>Return to Dashboard</span>
          </button>
        </div>
      </main>
    );
  }

  // Check if reviewer can act
  const isAssignedReviewer = user.role === 'REVIEWER' && doc.assignedReviewer === user.fullName;
  const showStartReviewBtn = isAssignedReviewer && doc.status === 'REVIEWER_ASSIGNED';
  const showReviewPanel = isAssignedReviewer && doc.status === 'REVIEW_STARTED';

  let aiAnalysis = null;
  try {
    aiAnalysis = doc.aiAnalysisJson ? JSON.parse(doc.aiAnalysisJson) : null;
  } catch (e) {
    console.error("Failed to parse AI Analysis", e);
  }

  return (
    <main className="main-wrapper">
      <div className="dashboard-header" style={{ borderBottom: '1px solid var(--panel-border)', paddingBottom: '16px', marginBottom: '24px' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
          <button className="btn btn-outline" style={{ padding: '8px' }} onClick={() => navigate('/dashboard')}>
            <ArrowLeft size={18} />
          </button>
          <div>
            <h1 style={{ fontSize: '1.4rem', color: 'var(--text-title)' }}>{doc.title}</h1>
            <span className={`badge ${getStatusBadgeClass(doc.status)}`} style={{ marginTop: '4px' }}>
              {doc.status.replace(/_/g, ' ')}
            </span>
          </div>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={handleDownload}>
            <Download size={16} />
            <span>Download Original</span>
          </button>
        </div>
      </div>

      {/* Visual Workflow Timeline */}
      <div className="glass-panel" style={{ padding: '32px 24px' }}>
        <h3 className="panel-title" style={{ marginBottom: '20px' }}>Workflow Pipeline</h3>
        <WorkflowTimeline currentStatus={doc.status} />
      </div>

      <div className="details-grid">
        {/* Left Side: Extracted Text & Summary */}
        <div className="details-left">
          
          {aiAnalysis && aiAnalysis.type === 'RESUME' && (
            <div className="glass-panel" style={{ border: '1px solid rgba(139, 92, 246, 0.3)' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '16px' }}>
                <Sparkles size={20} style={{ color: 'var(--accent-violet)' }} />
                <h3 className="panel-title" style={{ color: 'var(--text-title)' }}>Resume Intelligence Profile</h3>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '24px', marginBottom: '24px' }}>
                <div>
                  <h4 style={{ fontSize: '0.85rem', color: 'var(--text-muted)', textTransform: 'uppercase', marginBottom: '8px' }}>Candidate Profile</h4>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '8px', fontSize: '0.9rem' }}>
                    <div><span style={{ color: 'var(--text-muted)' }}>Name:</span> <strong style={{ color: 'var(--text-title)' }}>{aiAnalysis.candidateName}</strong></div>
                    <div><span style={{ color: 'var(--text-muted)' }}>Email:</span> <span style={{ color: 'var(--accent-cyan)' }}>{aiAnalysis.email}</span></div>
                    <div><span style={{ color: 'var(--text-muted)' }}>Phone:</span> <span style={{ color: 'var(--text-title)' }}>{aiAnalysis.phone}</span></div>
                    <div><span style={{ color: 'var(--text-muted)' }}>Education:</span> <span style={{ color: 'var(--text-title)' }}>{aiAnalysis.education}</span></div>
                  </div>
                </div>

                <div>
                  <h4 style={{ fontSize: '0.85rem', color: 'var(--text-muted)', textTransform: 'uppercase', marginBottom: '8px' }}>AI Match Ratings</h4>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '8px', fontSize: '0.9rem' }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                      <span style={{ color: 'var(--text-muted)' }}>Candidate Score:</span>
                      <span className="badge" style={{ backgroundColor: 'rgba(99, 102, 241, 0.15)', color: 'var(--accent-indigo)', fontWeight: 'bold' }}>{aiAnalysis.candidateScore} / 100</span>
                    </div>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                      <span style={{ color: 'var(--text-muted)' }}>Hiring Rating:</span>
                      <span style={{ color: 'var(--accent-amber)', fontWeight: 'bold' }}>{aiAnalysis.candidateRating}</span>
                    </div>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                      <span style={{ color: 'var(--text-muted)' }}>Decision:</span>
                      <span className="badge" style={{ 
                        backgroundColor: aiAnalysis.hiringRecommendation === 'Strong Hire' ? 'rgba(16, 185, 129, 0.15)' : 
                                         aiAnalysis.hiringRecommendation === 'Hire' ? 'rgba(99, 102, 241, 0.15)' : 
                                         aiAnalysis.hiringRecommendation === 'Interview' ? 'rgba(245, 158, 11, 0.15)' : 'rgba(239, 68, 68, 0.15)',
                        color: aiAnalysis.hiringRecommendation === 'Strong Hire' ? 'var(--accent-emerald)' : 
                               aiAnalysis.hiringRecommendation === 'Hire' ? 'var(--accent-indigo)' : 
                               aiAnalysis.hiringRecommendation === 'Interview' ? 'var(--accent-amber)' : 'var(--accent-rose)',
                        fontWeight: 'bold'
                      }}>{aiAnalysis.hiringRecommendation}</span>
                    </div>
                  </div>
                </div>
              </div>

              <div style={{ marginBottom: '20px' }}>
                <h4 style={{ fontSize: '0.85rem', color: 'var(--text-muted)', textTransform: 'uppercase', marginBottom: '8px' }}>Skills Match Analysis</h4>
                <div style={{ display: 'flex', flexWrap: 'wrap', gap: '8px', marginBottom: '12px' }}>
                  {aiAnalysis.skills?.map((s, idx) => (
                    <span key={idx} className="badge uploaded" style={{ padding: '4px 10px', fontSize: '0.75rem' }}>{s}</span>
                  ))}
                </div>
                <div style={{ background: 'rgba(255,255,255,0.02)', padding: '12px', borderRadius: '10px', border: '1px solid var(--panel-border)', fontSize: '0.85rem' }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '4px' }}>
                    <span style={{ color: 'var(--text-muted)' }}>Skill Match Score:</span>
                    <strong style={{ color: 'var(--text-title)' }}>{aiAnalysis.skillAnalysis?.skillMatchScore}%</strong>
                  </div>
                  <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                    <span style={{ color: 'var(--text-muted)' }}>Top Matches:</span>
                    <span style={{ color: 'var(--accent-cyan)' }}>{aiAnalysis.skillAnalysis?.topSkills?.join(', ')}</span>
                  </div>
                </div>
              </div>

              <div>
                <h4 style={{ fontSize: '0.85rem', color: 'var(--text-muted)', textTransform: 'uppercase', marginBottom: '8px' }}>Experience Evaluation</h4>
                <div style={{ background: 'rgba(255,255,255,0.02)', padding: '12px', borderRadius: '10px', border: '1px solid var(--panel-border)', fontSize: '0.85rem' }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '4px' }}>
                    <span style={{ color: 'var(--text-muted)' }}>Years of Experience:</span>
                    <strong style={{ color: 'var(--text-title)' }}>{aiAnalysis.experience}</strong>
                  </div>
                  <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '4px' }}>
                    <span style={{ color: 'var(--text-muted)' }}>Experience Score:</span>
                    <strong style={{ color: 'var(--text-title)' }}>{aiAnalysis.experienceAnalysis?.experienceScore} / 100</strong>
                  </div>
                  <div>
                    <span style={{ color: 'var(--text-muted)' }}>Summary:</span>
                    <p style={{ color: 'var(--text-body)', marginTop: '4px' }}>{aiAnalysis.experienceAnalysis?.experienceSummary}</p>
                  </div>
                </div>
              </div>
            </div>
          )}

          {aiAnalysis && aiAnalysis.type === 'INVOICE' && (
            <div className="glass-panel" style={{ border: '1px solid rgba(6, 182, 212, 0.3)' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '16px' }}>
                <Zap size={20} style={{ color: 'var(--accent-cyan)' }} />
                <h3 className="panel-title" style={{ color: 'var(--text-title)' }}>Invoice Extraction Report</h3>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(140px, 1fr))', gap: '16px' }}>
                <div style={{ background: 'rgba(255,255,255,0.02)', padding: '16px', borderRadius: '12px', border: '1px solid var(--panel-border)' }}>
                  <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)', textTransform: 'uppercase', display: 'block', marginBottom: '4px' }}>Vendor</span>
                  <strong style={{ color: 'var(--text-title)', fontSize: '1rem' }}>{aiAnalysis.vendor}</strong>
                </div>

                <div style={{ background: 'rgba(255,255,255,0.02)', padding: '16px', borderRadius: '12px', border: '1px solid var(--panel-border)' }}>
                  <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)', textTransform: 'uppercase', display: 'block', marginBottom: '4px' }}>Invoice Number</span>
                  <strong style={{ color: 'var(--text-title)', fontSize: '1rem' }}>{aiAnalysis.invoiceNumber}</strong>
                </div>

                <div style={{ background: 'rgba(255,255,255,0.02)', padding: '16px', borderRadius: '12px', border: '1px solid var(--panel-border)' }}>
                  <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)', textTransform: 'uppercase', display: 'block', marginBottom: '4px' }}>Amount Due</span>
                  <strong style={{ color: 'var(--accent-emerald)', fontSize: '1.2rem' }}>${aiAnalysis.amount?.toFixed(2)}</strong>
                </div>

                <div style={{ background: 'rgba(255,255,255,0.02)', padding: '16px', borderRadius: '12px', border: '1px solid var(--panel-border)' }}>
                  <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)', textTransform: 'uppercase', display: 'block', marginBottom: '4px' }}>Invoice Date</span>
                  <strong style={{ color: 'var(--text-title)', fontSize: '1rem' }}>{aiAnalysis.date}</strong>
                </div>
              </div>
            </div>
          )}

          {aiAnalysis && aiAnalysis.type === 'CONTRACT' && (
            <div className="glass-panel" style={{ border: '1px solid rgba(245, 158, 11, 0.3)' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '16px' }}>
                <Zap size={20} style={{ color: 'var(--accent-amber)' }} />
                <h3 className="panel-title" style={{ color: 'var(--text-title)' }}>Contract Analysis Report</h3>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '24px' }}>
                <div style={{ display: 'flex', flexDirection: 'column', gap: '12px', fontSize: '0.9rem' }}>
                  <div><span style={{ color: 'var(--text-muted)' }}>Contracting Parties:</span> <br/><strong style={{ color: 'var(--text-title)', fontSize: '1rem' }}>{aiAnalysis.parties}</strong></div>
                  <div><span style={{ color: 'var(--text-muted)' }}>Contract Duration:</span> <br/><strong style={{ color: 'var(--text-title)' }}>{aiAnalysis.duration}</strong></div>
                </div>

                <div style={{ display: 'flex', flexDirection: 'column', gap: '12px', fontSize: '0.9rem' }}>
                  <div><span style={{ color: 'var(--text-muted)' }}>Effective Date:</span> <br/><strong style={{ color: 'var(--text-title)' }}>{aiAnalysis.effectiveDate}</strong></div>
                  <div><span style={{ color: 'var(--text-muted)' }}>Expiration Date:</span> <br/><strong style={{ color: 'var(--accent-rose)' }}>{aiAnalysis.expiryDate}</strong></div>
                </div>
              </div>
            </div>
          )}

          {doc.aiSummary && (
            <div className="glass-panel">
              <h3 className="panel-title" style={{ marginBottom: '12px' }}>AI Summary Report</h3>
              <p style={{ fontSize: '0.95rem', color: 'var(--text-title)', lineHeight: '1.6', background: 'rgba(255,255,255,0.02)', padding: '16px', borderRadius: '12px', borderLeft: '3px solid var(--accent-indigo)' }}>
                {doc.aiSummary}
              </p>
            </div>
          )}

          {doc.extractedText && (
            <div className="glass-panel">
              <h3 className="panel-title" style={{ marginBottom: '12px' }}>Extracted Document Contents</h3>
              <pre style={{ 
                whiteSpace: 'pre-wrap', 
                wordBreak: 'break-word', 
                background: '#070913', 
                padding: '20px', 
                borderRadius: '12px', 
                fontSize: '0.85rem', 
                color: 'var(--text-body)', 
                border: '1px solid var(--panel-border)',
                fontFamily: 'monospace',
                maxHeight: '400px',
                overflowY: 'auto'
              }}>
                {doc.extractedText}
              </pre>
            </div>
          )}
        </div>

        {/* Right Side: Document Meta, Review Comments & History Logs */}
        <div className="details-right">
          
          {/* Document Properties */}
          <div className="glass-panel">
            <h3 className="panel-title" style={{ marginBottom: '16px' }}>Properties</h3>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.85rem' }}>
                <span style={{ color: 'var(--text-muted)' }}>Uploaded By:</span>
                <span style={{ color: 'var(--text-title)', fontWeight: 600 }}>{doc.uploadedBy}</span>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.85rem' }}>
                <span style={{ color: 'var(--text-muted)' }}>File Size:</span>
                <span style={{ color: 'var(--text-title)', fontWeight: 600 }}>{formatSize(doc.fileSize)}</span>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.85rem' }}>
                <span style={{ color: 'var(--text-muted)' }}>File Type:</span>
                <span style={{ color: 'var(--text-title)', fontWeight: 600 }}>{doc.fileType}</span>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.85rem' }}>
                <span style={{ color: 'var(--text-muted)' }}>Assigned Reviewer:</span>
                <span style={{ color: 'var(--text-title)', fontWeight: 600 }}>
                  {doc.assignedReviewer || <span style={{ color: 'var(--text-muted)', fontWeight: 'normal', fontStyle: 'italic' }}>Unassigned</span>}
                </span>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.85rem' }}>
                <span style={{ color: 'var(--text-muted)' }}>Created At:</span>
                <span style={{ color: 'var(--text-title)', fontWeight: 600 }}>{new Date(doc.createdAt).toLocaleDateString()}</span>
              </div>
            </div>
          </div>

          {/* Extracted Metadata Key-Value */}
          {doc.metadata && doc.metadata.length > 0 && (
            <div className="glass-panel">
              <h3 className="panel-title" style={{ marginBottom: '16px' }}>Extracted Entities</h3>
              <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
                {doc.metadata.map((m, idx) => (
                  <div key={idx} style={{ display: 'flex', justifyContent: 'space-between', padding: '8px 12px', background: 'rgba(255,255,255,0.02)', borderRadius: '8px', border: '1px solid var(--panel-border)', fontSize: '0.85rem' }}>
                    <span style={{ color: 'var(--text-muted)', fontWeight: 600 }}>{m.metaKey}</span>
                    <span style={{ color: 'var(--text-title)', fontWeight: 600 }}>{m.metaValue}</span>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* Review Action Card */}
          {showStartReviewBtn && (
            <div className="glass-panel" style={{ border: '1px solid rgba(99, 102, 241, 0.3)', background: 'rgba(99, 102, 241, 0.05)' }}>
              <h3 className="panel-title" style={{ marginBottom: '8px', color: 'var(--text-title)' }}>Assigned to You</h3>
              <p style={{ fontSize: '0.8rem', color: 'var(--text-body)', marginBottom: '16px' }}>
                Start the evaluation process on this document to unlock actions.
              </p>
              <button className="btn btn-primary" style={{ width: '100%', justifyContent: 'center' }} onClick={handleStartReview}>
                <Play size={16} />
                <span>Start Review</span>
              </button>
            </div>
          )}

          {showReviewPanel && (
            <div className="glass-panel" style={{ border: '1px solid rgba(99, 102, 241, 0.3)' }}>
              <h3 className="panel-title" style={{ marginBottom: '16px' }}>Evaluation Controls</h3>
              
              <div className="form-group" style={{ marginBottom: '16px' }}>
                <label className="form-label">Review Comments</label>
                <textarea 
                  className="form-control" 
                  rows="4" 
                  placeholder="Provide detailed feedback, recommendations, or note changes required..."
                  value={commentText}
                  onChange={(e) => setCommentText(e.target.value)}
                  style={{ resize: 'none' }}
                  disabled={submittingReview}
                />
              </div>

              <div style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
                <button 
                  className="btn btn-success" 
                  style={{ justifyContent: 'center' }} 
                  onClick={() => handleReviewAction('APPROVED')}
                  disabled={submittingReview}
                >
                  <Check size={16} />
                  <span>Approve Document</span>
                </button>
                
                <button 
                  className="btn btn-outline" 
                  style={{ justifyContent: 'center', borderColor: 'var(--accent-amber)', color: 'var(--accent-amber)' }} 
                  onClick={() => handleReviewAction('CHANGES_REQUESTED')}
                  disabled={submittingReview}
                >
                  <AlertTriangle size={16} />
                  <span>Request Changes</span>
                </button>

                <button 
                  className="btn btn-danger" 
                  style={{ justifyContent: 'center' }} 
                  onClick={() => handleReviewAction('REJECTED')}
                  disabled={submittingReview}
                >
                  <X size={16} />
                  <span>Reject Document</span>
                </button>
              </div>
            </div>
          )}

          {/* Comments & Discussion */}
          <div className="glass-panel">
            <h3 className="panel-title" style={{ marginBottom: '16px', display: 'flex', alignItems: 'center', gap: '8px' }}>
              <MessageSquare size={18} />
              <span>Review Feedback</span>
            </h3>

            {doc.comments && doc.comments.length === 0 ? (
              <p style={{ color: 'var(--text-muted)', fontSize: '0.85rem', textAlign: 'center', padding: '16px 0' }}>
                No review comments submitted.
              </p>
            ) : (
              <div className="comments-list">
                {doc.comments?.map(c => (
                  <div key={c.id} className="comment-card">
                    <div className="comment-header">
                      <span className="comment-author">{c.username}</span>
                      <span className="comment-time">{new Date(c.createdAt).toLocaleDateString()}</span>
                    </div>
                    <p className="comment-text">{c.comment}</p>
                    {c.statusAtComment && (
                      <div className="comment-status">
                        <span className={`badge ${getStatusBadgeClass(c.statusAtComment)}`} style={{ padding: '1px 6px', fontSize: '0.65rem' }}>
                          {c.statusAtComment.replace(/_/g, ' ')}
                        </span>
                      </div>
                    )}
                  </div>
                ))}
              </div>
            )}
          </div>

          {/* Processing Timeline / Audit Logs */}
          <div className="glass-panel">
            <h3 className="panel-title" style={{ marginBottom: '20px', display: 'flex', alignItems: 'center', gap: '8px' }}>
              <History size={18} />
              <span>Activity History</span>
            </h3>
            
            <ul className="history-list">
              {doc.history?.map((log, idx) => (
                <li key={idx} className="history-item">
                  <div className="history-avatar">
                    <FileText size={14} />
                  </div>
                  <div className="history-content">
                    <span className="history-action">{log.action.replace(/_/g, ' ')}</span>
                    <span className="history-details">{log.details}</span>
                    <span className="history-time">{new Date(log.createdAt).toLocaleString()}</span>
                  </div>
                </li>
              ))}
            </ul>
          </div>

        </div>
      </div>
    </main>
  );
}

export default DocumentDetails;
