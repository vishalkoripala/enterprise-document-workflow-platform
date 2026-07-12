import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';
import { 
  CheckCircle, XCircle, Clock, FileText, Download, Award, Briefcase, 
  Calendar, Check, User, Phone, Mail, Sparkles 
} from 'lucide-react';

function HrDashboard({ user }) {
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedApp, setSelectedApp] = useState(null);
  const [submitting, setSubmitting] = useState(false);
  
  // Modals state
  const [showAcceptModal, setShowAcceptModal] = useState(false);
  
  const openAcceptModal = () => {
    setInterviewTime(selectedApp?.jobInterviewTime || '');
    setHrContactNumber(selectedApp?.jobHrContactNumber || '');
    setHrEmail(selectedApp?.jobHrEmail || '');
    setShowAcceptModal(true);
  };
  
  // Accept form state
  const [interviewTime, setInterviewTime] = useState('');
  const [hrContactNumber, setHrContactNumber] = useState('');
  const [hrEmail, setHrEmail] = useState('');
  
  const navigate = useNavigate();

  useEffect(() => {
    fetchApplications();
  }, []);

  const fetchApplications = () => {
    setLoading(true);
    axios.get('/api/workflow/hr/applications')
      .then(res => {
        setApplications(res.data || []);
        // Automatically select the first application if none is selected
        if (res.data && res.data.length > 0 && !selectedApp) {
          setSelectedApp(res.data[0]);
        } else if (res.data && res.data.length === 0) {
          setSelectedApp(null);
        }
      })
      .catch(err => console.error("Error fetching HR applications:", err))
      .finally(() => setLoading(false));
  };

  const handleAction = (action, extraPayload = {}) => {
    if (!selectedApp) return;
    setSubmitting(true);
    
    axios.post(`/api/workflow/hr/${selectedApp.id}`, {
      action,
      ...extraPayload
    }).then(() => {
      setSelectedApp(null);
      setShowAcceptModal(false);
      // Reset form
      setInterviewTime('');
      setHrContactNumber('');
      setHrEmail('');
      fetchApplications();
    }).catch(err => console.error("Error submitting HR decision:", err))
      .finally(() => setSubmitting(false));
  };

  const parseAi = (jsonStr) => {
    try {
      return jsonStr ? JSON.parse(jsonStr) : null;
    } catch (e) {
      return null;
    }
  };

  if (loading && applications.length === 0) {
    return (
      <main className="main-wrapper">
        <div className="loading-container" style={{ margin: 'auto' }}>
          <div className="spinner"></div>
          <p>Loading HR Dashboard...</p>
        </div>
      </main>
    );
  }

  const aiDetails = selectedApp ? parseAi(selectedApp.aiAnalysisJson) : null;

  return (
    <main className="main-wrapper">
      <div className="dashboard-header" style={{ borderBottom: '1px solid var(--panel-border)', paddingBottom: '16px', marginBottom: '24px' }}>
        <div>
          <h1 style={{ fontSize: '1.75rem', fontWeight: 700, color: 'var(--text-title)', marginBottom: '4px' }}>HR Decision Dashboard</h1>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>Make final hiring decisions on recruiter-approved applications.</p>
        </div>
        <div className="header-actions">
          <div className="badge uploaded" style={{ fontSize: '0.9rem', padding: '6px 12px' }}>
            {applications.length} Pending Actions
          </div>
        </div>
      </div>

      <div className="dashboard-grid" style={{ gridTemplateColumns: 'minmax(350px, 1fr) minmax(500px, 2.5fr)', height: 'calc(100vh - 180px)', gap: '24px' }}>
        
        {/* Application List (Left Panel) */}
        <div className="glass-panel" style={{ padding: 0, display: 'flex', flexDirection: 'column', overflow: 'hidden' }}>
          <div style={{ padding: '20px', borderBottom: '1px solid var(--panel-border)', background: 'rgba(255,255,255,0.02)' }}>
            <h3 className="panel-title" style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
              <Briefcase size={18} color="var(--accent-indigo)" /> Pending Decisions
            </h3>
          </div>
          
          <div style={{ overflowY: 'auto', flex: 1, padding: '12px' }}>
            {applications.length === 0 ? (
              <div style={{ textAlign: 'center', padding: '48px 24px', color: 'var(--text-muted)' }}>
                <CheckCircle size={40} style={{ opacity: 0.3, margin: '0 auto 16px' }} />
                <p>All caught up!</p>
                <p style={{ fontSize: '0.8rem', marginTop: '4px' }}>No candidates pending HR review.</p>
              </div>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
                {applications.map(app => {
                  const ai = parseAi(app.aiAnalysisJson);
                  const isSelected = selectedApp?.id === app.id;
                  
                  return (
                    <div 
                      key={app.id} 
                      onClick={() => setSelectedApp(app)}
                      style={{ 
                        padding: '16px', 
                        borderRadius: '12px', 
                        border: `1px solid ${isSelected ? 'var(--accent-indigo)' : 'var(--panel-border)'}`,
                        background: isSelected ? 'rgba(99, 102, 241, 0.1)' : 'rgba(255,255,255,0.02)',
                        cursor: 'pointer',
                        transition: 'var(--transition)'
                      }}
                    >
                      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '8px', gap: '8px' }}>
                        <div style={{ fontWeight: 600, color: 'var(--text-title)', fontSize: '0.95rem', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>
                          {ai?.name || app.candidateName}
                        </div>
                        {app.candidateScore != null && (
                          <div className={`badge ${app.candidateScore >= 75 ? 'approved' : 'rejected'}`} style={{ padding: '2px 6px', fontSize: '0.7rem', flexShrink: 0 }}>
                            {app.candidateScore} Score
                          </div>
                        )}
                      </div>
                      <div style={{ fontSize: '0.8rem', color: 'var(--text-body)', marginBottom: '4px' }}>
                        {app.jobTitle}
                      </div>
                      <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                        <span>Recruiter: {app.assignedRecruiterUsername?.split(' ')[0]}</span>
                        <span>{new Date(app.appliedAt).toLocaleDateString()}</span>
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </div>
        </div>

        {/* Details (Right Panel) */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: '24px', overflowY: 'auto', paddingRight: '4px' }}>
          {!selectedApp ? (
            <div className="glass-panel" style={{ flex: 1, display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', textAlign: 'center' }}>
              <Award size={64} color="var(--text-muted)" style={{ opacity: 0.2, marginBottom: '24px' }} />
              <h2 style={{ color: 'var(--text-title)', marginBottom: '8px' }}>Select a Candidate</h2>
              <p style={{ color: 'var(--text-body)', maxWidth: '300px' }}>Choose a candidate from the left panel to review their application and make a final hiring decision.</p>
            </div>
          ) : (
            <>
              {/* Profile Header Card */}
              <div className="glass-panel" style={{ border: '1px solid rgba(99, 102, 241, 0.3)', position: 'relative', overflow: 'hidden' }}>
                <div style={{ position: 'absolute', top: 0, right: 0, width: '150px', height: '150px', background: 'radial-gradient(circle, rgba(99, 102, 241, 0.15) 0%, transparent 70%)', borderRadius: '50%', transform: 'translate(30%, -30%)' }}></div>
                
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                  <div>
                    <h2 style={{ fontSize: '1.8rem', color: 'var(--text-title)', marginBottom: '4px', display: 'flex', alignItems: 'center', gap: '12px' }}>
                      {aiDetails?.name || selectedApp.candidateName}
                      <span className="badge reviewer_assigned" style={{ fontSize: '0.75rem' }}>{selectedApp.status.replace(/_/g, ' ')}</span>
                    </h2>
                    <p style={{ color: 'var(--accent-cyan)', fontSize: '1rem', fontWeight: 500, marginBottom: '16px' }}>
                      Applying for: {selectedApp.jobTitle}
                    </p>
                    
                    <div style={{ display: 'flex', gap: '12px' }}>
                      <button className="btn btn-primary" onClick={() => navigate(`/jobs/${selectedApp.jobId}/applications/${selectedApp.id}`)} style={{ padding: '8px 16px', fontSize: '0.85rem' }}>
                        <Sparkles size={16} /> View Full AI Profile
                      </button>
                      {selectedApp.resume && (
                        <button className="btn btn-outline" onClick={() => window.open(`/api/documents/${selectedApp.resume.id}/download`, '_blank')} style={{ padding: '8px 16px', fontSize: '0.85rem' }}>
                          <FileText size={16} /> Original Resume
                        </button>
                      )}
                    </div>
                  </div>
                  
                  {aiDetails && (
                    <div style={{ textAlign: 'right', background: 'rgba(0,0,0,0.2)', padding: '16px', borderRadius: '12px', border: '1px solid var(--panel-border)' }}>
                      <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', textTransform: 'uppercase', marginBottom: '4px' }}>AI Match Score</div>
                      <div style={{ fontSize: '2.5rem', fontWeight: 800, color: aiDetails.candidateScore >= 75 ? 'var(--accent-emerald)' : 'var(--accent-rose)', lineHeight: 1 }}>
                        {aiDetails.candidateScore}
                      </div>
                    </div>
                  )}
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '24px' }}>
                {/* Recruiter Notes */}
                <div className="glass-panel" style={{ borderTop: '4px solid var(--accent-indigo)' }}>
                  <h3 className="panel-title" style={{ marginBottom: '16px', display: 'flex', alignItems: 'center', gap: '8px' }}>
                    <User size={18} color="var(--accent-indigo)" /> Recruiter Evaluation
                  </h3>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '12px', paddingBottom: '12px', borderBottom: '1px solid var(--panel-border)' }}>
                    <div style={{ width: '32px', height: '32px', borderRadius: '50%', background: 'rgba(99, 102, 241, 0.2)', display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'var(--accent-indigo)', fontWeight: 'bold', fontSize: '0.8rem' }}>
                      {selectedApp.assignedRecruiterUsername?.charAt(0)}
                    </div>
                    <div>
                      <div style={{ color: 'var(--text-title)', fontSize: '0.9rem', fontWeight: 600 }}>{selectedApp.assignedRecruiterUsername}</div>
                      <div style={{ color: 'var(--text-muted)', fontSize: '0.75rem' }}>Assigned Recruiter</div>
                    </div>
                  </div>
                  <p style={{ color: 'var(--text-body)', fontStyle: 'italic', whiteSpace: 'pre-wrap', lineHeight: '1.6', fontSize: '0.95rem' }}>
                    "{selectedApp.recruiterComments || "No specific comments provided by the recruiter."}"
                  </p>
                </div>

                {/* Candidate Quick Info */}
                <div className="glass-panel">
                  <h3 className="panel-title" style={{ marginBottom: '16px' }}>Candidate Details</h3>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
                    <div style={{ display: 'flex', gap: '12px', alignItems: 'center' }}>
                      <div style={{ width: '36px', height: '36px', borderRadius: '8px', background: 'rgba(255,255,255,0.05)', display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'var(--text-muted)' }}>
                        <Mail size={16} />
                      </div>
                      <div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', textTransform: 'uppercase' }}>Email Address</div>
                        <div style={{ fontSize: '0.9rem', color: 'var(--text-title)' }}>{aiDetails?.email || "Unknown"}</div>
                      </div>
                    </div>
                    
                    <div style={{ display: 'flex', gap: '12px', alignItems: 'center' }}>
                      <div style={{ width: '36px', height: '36px', borderRadius: '8px', background: 'rgba(255,255,255,0.05)', display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'var(--text-muted)' }}>
                        <Phone size={16} />
                      </div>
                      <div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', textTransform: 'uppercase' }}>Phone Number</div>
                        <div style={{ fontSize: '0.9rem', color: 'var(--text-title)' }}>{aiDetails?.phone || "Unknown"}</div>
                      </div>
                    </div>
                    
                    <div style={{ display: 'flex', gap: '12px', alignItems: 'center' }}>
                      <div style={{ width: '36px', height: '36px', borderRadius: '8px', background: 'rgba(255,255,255,0.05)', display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'var(--text-muted)' }}>
                        <Calendar size={16} />
                      </div>
                      <div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', textTransform: 'uppercase' }}>Applied On</div>
                        <div style={{ fontSize: '0.9rem', color: 'var(--text-title)' }}>{new Date(selectedApp.appliedAt).toLocaleString()}</div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              {/* HR Decision Form */}
              <div className="glass-panel" style={{ border: '1px solid rgba(16, 185, 129, 0.3)', background: 'linear-gradient(145deg, rgba(16, 185, 129, 0.05) 0%, rgba(0,0,0,0) 100%)' }}>
                <h3 className="panel-title" style={{ marginBottom: '16px' }}>Final HR Decision</h3>
                <p style={{ color: 'var(--text-body)', fontSize: '0.9rem', marginBottom: '24px' }}>
                  Please review the candidate profile and recruiter notes carefully before making a final decision. 
                  Accepting the candidate will automatically shortlist them and allow you to send an interview invitation.
                </p>
                
                <div style={{ display: 'flex', gap: '16px' }}>
                  <button 
                    className="btn btn-success" 
                    onClick={openAcceptModal} 
                    disabled={submitting}
                    style={{ flex: 1, padding: '14px', justifyContent: 'center', fontSize: '1rem', display: 'flex', alignItems: 'center', gap: '8px' }}
                  >
                    {submitting ? <div className="spinner" style={{width: '20px', height: '20px'}}></div> : <CheckCircle size={20} />} Shortlist & Invite
                  </button>
                  
                  <button 
                    className="btn btn-danger" 
                    onClick={() => handleAction('REJECT')} 
                    disabled={submitting}
                    style={{ flex: 1, padding: '14px', justifyContent: 'center', fontSize: '1rem', display: 'flex', alignItems: 'center', gap: '8px' }}
                  >
                    {submitting ? <div className="spinner" style={{width: '20px', height: '20px'}}></div> : <XCircle size={20} />} Reject Candidate
                  </button>
                </div>
              </div>
            </>
          )}
        </div>
      </div>
      
      {/* Shortlist Modal */}
      {showAcceptModal && (
        <div className="modal-overlay" onClick={() => setShowAcceptModal(false)}>
          <div className="modal-content" onClick={e => e.stopPropagation()} style={{ borderTop: '4px solid var(--accent-emerald)' }}>
            <div className="modal-header">
              <h2 className="modal-title" style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
                <CheckCircle color="var(--accent-emerald)" /> Shortlist Candidate
              </h2>
              <button className="close-btn" onClick={() => setShowAcceptModal(false)}>&times;</button>
            </div>
            
            <p style={{ color: 'var(--text-body)', fontSize: '0.9rem', marginBottom: '24px' }}>
              You are about to shortlist <strong>{aiDetails?.name || selectedApp?.candidateName}</strong>. 
              Please provide the interview details below. An automated email will be sent to the candidate.
            </p>

            <div className="form-group">
              <label className="form-label">Interview Date & Time</label>
              <input type="text" className="form-control" placeholder="e.g. 15th Aug 2026, 10:00 AM EST" value={interviewTime} onChange={e => setInterviewTime(e.target.value)} />
            </div>
            <div className="form-group">
              <label className="form-label">HR Contact / WhatsApp</label>
              <input type="text" className="form-control" placeholder="+1 234 567 8900" value={hrContactNumber} onChange={e => setHrContactNumber(e.target.value)} />
            </div>
            <div className="form-group">
              <label className="form-label">HR Email Address</label>
              <input type="email" className="form-control" placeholder="hr@enterprise.com" value={hrEmail} onChange={e => setHrEmail(e.target.value)} />
            </div>
            
            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '12px', marginTop: '32px' }}>
              <button className="btn btn-secondary" onClick={() => setShowAcceptModal(false)}>Cancel</button>
              <button 
                className="btn btn-success" 
                onClick={() => handleAction('ACCEPT', { interviewTime, hrContactNumber, hrEmail })}
                disabled={!interviewTime || !hrContactNumber || !hrEmail || submitting}
                style={{ display: 'flex', alignItems: 'center', gap: '8px' }}
              >
                {submitting ? <div className="spinner" style={{width: '18px', height: '18px'}}></div> : null}
                Send Invitation
              </button>
            </div>
          </div>
        </div>
      )}
    </main>
  );
}

export default HrDashboard;
