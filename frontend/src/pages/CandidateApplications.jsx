import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';
import { FileCheck, Calendar, Briefcase, File, CheckCircle, Clock } from 'lucide-react';


function CandidateApplications() {
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [currentPage, setCurrentPage] = useState(1);
  const itemsPerPage = 3; // Show 3 applications per page
  const navigate = useNavigate();

  useEffect(() => {
    fetchApplications();
  }, []);

  const fetchApplications = () => {
    setLoading(true);
    axios.get('/api/jobs/applications/me')
      .then(res => {
        setApplications(res.data);
      })
      .catch(err => console.error("Error fetching applications", err))
      .finally(() => setLoading(false));
  };

  if (loading) return (
    <main className="main-wrapper">
      <div className="loading-container" style={{ margin: 'auto' }}>
        <div className="spinner"></div>
        <p>Loading your applications...</p>
      </div>
    </main>
  );

  return (
    <main className="main-wrapper">
      <div className="dashboard-header" style={{ borderBottom: '1px solid var(--panel-border)', paddingBottom: '16px', marginBottom: '24px' }}>
        <div>
          <h1 style={{ fontSize: '1.75rem', fontWeight: 700, color: 'var(--text-title)', marginBottom: '4px' }}>My Applications</h1>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>Track the status of your job applications</p>
        </div>
      </div>

      {applications.length === 0 ? (
        <div className="glass-panel" style={{ textAlign: 'center', padding: '64px 24px' }}>
          <FileCheck size={64} style={{ color: 'var(--text-muted)', opacity: 0.3, margin: '0 auto 24px' }} />
          <h3 style={{ color: 'var(--text-title)', marginBottom: '8px' }}>No applications yet</h3>
          <p style={{ color: 'var(--text-body)', marginBottom: '24px' }}>You haven't applied to any jobs yet. Check out the Job Portal!</p>
          <button className="btn btn-primary" onClick={() => navigate('/jobs')}>
            Browse Jobs
          </button>
        </div>
      ) : (
        <div className="grid-container" style={{ gridTemplateColumns: '1fr' }}>
          {(() => {
            const sortedApplications = [...applications].sort((a, b) => new Date(b.appliedAt) - new Date(a.appliedAt));
            const indexOfLastItem = currentPage * itemsPerPage;
            const indexOfFirstItem = indexOfLastItem - itemsPerPage;
            const currentApplications = sortedApplications.slice(indexOfFirstItem, indexOfLastItem);
            const totalPages = Math.ceil(sortedApplications.length / itemsPerPage);
            
            return (
              <>
                {currentApplications.map(app => {
            const stages = [
              "Applied", 
              "AI Analysis", 
              "Recruiter Assigned", 
              "Pending Recruiter", 
              "Pending HR", 
              "Shortlisted"
            ];
            
            let currentStage = 0;
            let isRejected = app.status === 'REJECTED';
            let isHold = app.status === 'HOLD';
            
            switch(app.status) {
              case 'APPLIED': 
                currentStage = 0; break;
              case 'AI_ANALYSIS': 
                currentStage = 1; break;
              case 'RECRUITER_REVIEW': 
              case 'UNDER_REVIEW':
              case 'MORE_INFO_REQUESTED':
              case 'INTERVIEWING': 
                currentStage = 3; break; // Currently AT Recruiter Review
              case 'HR_REVIEW': 
                currentStage = 4; break; // Currently AT HR Decision
              case 'SHORTLISTED':
              case 'OFFERED':
              case 'HIRED': 
                currentStage = 5; break; 
              default: currentStage = isRejected ? -1 : 0;
            }
            
            return (
            <div key={app.id} className="glass-panel" style={{ padding: 0, overflow: 'hidden' }}>
              <div style={{ padding: '20px', borderBottom: '1px solid var(--panel-border)', background: 'rgba(255,255,255,0.02)', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <h3 className="panel-title" style={{ display: 'flex', alignItems: 'center', gap: '10px', margin: 0 }}>
                  <Briefcase size={20} color="var(--accent-indigo)" />
                  {app.jobTitle}
                </h3>
                <div style={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '6px', color: 'var(--text-muted)', fontSize: '0.85rem' }}>
                    <Calendar size={14} />
                    <span>Applied: {new Date(app.appliedAt).toLocaleDateString()}</span>
                  </div>
                  <button className="btn btn-secondary" onClick={() => navigate(`/jobs/${app.jobId}`)} style={{ padding: '6px 12px', fontSize: '0.85rem' }}>
                    View Job
                  </button>
                </div>
              </div>
              <div style={{ padding: '24px' }}>
                
                {/* Visual Timeline */}
                <div style={{ padding: '1rem 1rem 2rem 1rem', position: 'relative' }}>
                  {/* Connecting Line Background */}
                  <div style={{ position: 'absolute', top: '2rem', left: '10%', right: '10%', height: '4px', background: 'var(--panel-border)', zIndex: 0 }}></div>
                  
                  {/* Active Connecting Line */}
                  {!isRejected && currentStage >= 0 && (
                    <div style={{ position: 'absolute', top: '2rem', left: '10%', width: `${(currentStage / (stages.length - 1)) * 80}%`, height: '4px', background: 'var(--accent-indigo)', zIndex: 1, transition: 'width 0.5s ease-in-out' }}></div>
                  )}
                  {isRejected && (
                    <div style={{ position: 'absolute', top: '2rem', left: '10%', width: '100%', height: '4px', background: 'var(--accent-rose)', zIndex: 1 }}></div>
                  )}

                  <div style={{ display: 'flex', justifyContent: 'space-between', position: 'relative', zIndex: 2 }}>
                    {stages.map((stageName, index) => {
                      const isPast = !isRejected && index < currentStage;
                      const isCurrent = !isRejected && index === currentStage;
                      const isFuture = !isRejected && index > currentStage;
                      
                      let dotColor = 'var(--panel-bg)';
                      let borderColor = 'var(--panel-border)';
                      let icon = null;
                      
                      if (isPast) {
                        dotColor = 'var(--accent-indigo)';
                        borderColor = 'var(--accent-indigo)';
                        icon = <CheckCircle size={14} color="white" />;
                      } else if (isCurrent) {
                        dotColor = 'rgba(99, 102, 241, 0.2)';
                        borderColor = 'var(--accent-indigo)';
                        icon = <Clock size={14} color="var(--accent-indigo)" />;
                      } else if (isRejected) {
                        dotColor = 'var(--accent-rose)';
                        borderColor = 'var(--accent-rose)';
                        icon = <CheckCircle size={14} color="white" />;
                      }
                      
                      return (
                        <div key={index} style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', width: '100px' }}>
                          <div style={{ 
                            width: '28px', height: '28px', borderRadius: '50%', background: dotColor, 
                            border: `2px solid ${borderColor}`,
                            boxShadow: isCurrent ? '0 0 0 4px rgba(99, 102, 241, 0.1)' : 'none',
                            marginBottom: '12px',
                            display: 'flex', alignItems: 'center', justifyContent: 'center',
                            transition: 'var(--transition)'
                          }}>
                            {icon}
                          </div>
                          <span style={{ fontSize: '0.75rem', fontWeight: isCurrent ? '700' : '500', color: isPast || isCurrent || isRejected ? 'var(--text-title)' : 'var(--text-muted)', textAlign: 'center' }}>
                            {stageName}
                          </span>
                        </div>
                      );
                    })}
                  </div>
                </div>

                {app.status === 'SHORTLISTED' && (
                  <div style={{ marginTop: '1rem', padding: '20px', background: 'rgba(16, 185, 129, 0.1)', borderRadius: '12px', border: '1px solid rgba(16, 185, 129, 0.2)' }}>
                    <h4 style={{ margin: '0 0 16px 0', display: 'flex', alignItems: 'center', gap: '8px', color: 'var(--accent-emerald)', fontSize: '1.1rem' }}>
                      <CheckCircle size={20} /> Congratulations! You are Shortlisted!
                    </h4>
                    <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px', color: 'var(--text-title)' }}>
                      <div style={{ background: 'rgba(255,255,255,0.02)', padding: '12px', borderRadius: '8px' }}>
                        <strong style={{ fontSize: '0.8rem', color: 'var(--text-muted)', textTransform: 'uppercase' }}>Interview Time</strong>
                        <p style={{ margin: '4px 0 0 0', fontWeight: 600 }}>{app.interviewTime || 'TBD'}</p>
                      </div>
                      <div style={{ background: 'rgba(255,255,255,0.02)', padding: '12px', borderRadius: '8px' }}>
                        <strong style={{ fontSize: '0.8rem', color: 'var(--text-muted)', textTransform: 'uppercase' }}>HR WhatsApp</strong>
                        <p style={{ margin: '4px 0 0 0', fontWeight: 600 }}>{app.hrContactNumber || 'N/A'}</p>
                      </div>
                      <div style={{ gridColumn: 'span 2', background: 'rgba(255,255,255,0.02)', padding: '12px', borderRadius: '8px' }}>
                        <strong style={{ fontSize: '0.8rem', color: 'var(--text-muted)', textTransform: 'uppercase' }}>HR Email</strong>
                        <p style={{ margin: '4px 0 0 0', fontWeight: 600 }}>{app.hrEmail || 'N/A'}</p>
                      </div>
                    </div>
                  </div>
                )}

                {isRejected && (
                  <div style={{ marginTop: '1rem', padding: '16px', background: 'rgba(239, 68, 68, 0.1)', borderRadius: '12px', color: 'var(--accent-rose)', textAlign: 'center', fontWeight: '500', border: '1px solid rgba(239, 68, 68, 0.2)' }}>
                    Unfortunately, we have decided to move forward with other candidates at this time.
                  </div>
                )}
                {isHold && (
                  <div style={{ marginTop: '1rem', padding: '16px', background: 'rgba(245, 158, 11, 0.1)', borderRadius: '12px', color: 'var(--accent-amber)', textAlign: 'center', fontWeight: '500', border: '1px solid rgba(245, 158, 11, 0.2)' }}>
                    Your application is currently on hold. We will get back to you soon.
                  </div>
                )}
              </div>
            </div>
            );
            })}
            
            {/* Pagination Controls */}
            {applications.length > itemsPerPage && (
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '16px', background: 'rgba(255,255,255,0.02)', border: '1px solid var(--panel-border)', borderRadius: '12px', marginTop: '16px' }}>
                <span style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>
                  Showing {Math.min((currentPage - 1) * itemsPerPage + 1, applications.length)} to {Math.min(currentPage * itemsPerPage, applications.length)} of {applications.length}
                </span>
                <div style={{ display: 'flex', gap: '8px' }}>
                  <button 
                    className="btn btn-outline" 
                    disabled={currentPage === 1} 
                    onClick={() => setCurrentPage(prev => Math.max(prev - 1, 1))}
                    style={{ padding: '6px 12px', fontSize: '0.85rem' }}
                  >
                    Previous
                  </button>
                  <button 
                    className="btn btn-outline" 
                    disabled={currentPage >= Math.ceil(applications.length / itemsPerPage)} 
                    onClick={() => setCurrentPage(prev => Math.min(prev + 1, Math.ceil(applications.length / itemsPerPage)))}
                    style={{ padding: '6px 12px', fontSize: '0.85rem' }}
                  >
                    Next
                  </button>
                </div>
              </div>
            )}
            </>
            );
          })()}
        </div>
      )}
    </main>
  );
}

export default CandidateApplications;
