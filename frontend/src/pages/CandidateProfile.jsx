import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import { 
  ArrowLeft, User, Mail, Phone, Award, CheckCircle, XCircle, 
  FileText, Download, Briefcase, GraduationCap, Sparkles 
} from 'lucide-react';

function CandidateProfile({ user }) {
  const { jobId, appId } = useParams();
  const navigate = useNavigate();
  const [app, setApp] = useState(null);
  const [loading, setLoading] = useState(true);
  const [comments, setComments] = useState('');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    axios.get(`/api/jobs/applications/${appId}`)
      .then(res => {
        setApp(res.data);
      })
      .catch(err => console.error(err))
      .finally(() => setLoading(false));
  }, [appId]);

  const handleAction = (action) => {
    setSubmitting(true);
    axios.post(`/api/workflow/recruiter/${appId}`, {
      action,
      comments
    }).then(() => {
      axios.get(`/api/jobs/applications/${appId}`).then(res => setApp(res.data));
    }).catch(err => console.error(err))
      .finally(() => setSubmitting(false));
  };

  if (loading) return (
    <main className="main-wrapper">
      <div className="loading-container" style={{ margin: 'auto' }}>
        <div className="spinner"></div>
        <p>Loading candidate profile...</p>
      </div>
    </main>
  );
  
  if (!app) return (
    <main className="main-wrapper">
      <div className="glass-panel" style={{ textAlign: 'center', padding: '48px 0' }}>
        <h2>Application not found</h2>
      </div>
    </main>
  );

  let ai = null;
  try {
    if (app.aiAnalysisJson) {
      ai = JSON.parse(app.aiAnalysisJson);
    }
  } catch (e) {
    console.error("Error parsing AI JSON", e);
  }

  const getStatusBadgeClass = (status) => {
    return status?.toLowerCase() || '';
  };

  return (
    <main className="main-wrapper">
      <div className="dashboard-header" style={{ borderBottom: '1px solid var(--panel-border)', paddingBottom: '16px', marginBottom: '24px' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
          <button className="btn btn-outline" style={{ padding: '8px' }} onClick={() => navigate(-1)}>
            <ArrowLeft size={18} />
          </button>
          <div>
            <h1 style={{ fontSize: '1.4rem', color: 'var(--text-title)' }}>{ai?.name || app.candidateName}</h1>
            <span className={`badge ${getStatusBadgeClass(app.status)}`} style={{ marginTop: '4px' }}>
              {app.status.replace(/_/g, ' ')}
            </span>
          </div>
        </div>
        <div className="header-actions">
          {app.resume && (
            <button className="btn btn-secondary" onClick={() => window.open(`/api/documents/${app.resume.id}/download`, '_blank')}>
              <Download size={16} />
              <span>Download Resume</span>
            </button>
          )}
        </div>
      </div>

      {ai ? (
        <div className="details-grid">
          
          {/* Left Column */}
          <div className="details-left">
            <div className="glass-panel" style={{ border: '1px solid rgba(139, 92, 246, 0.3)' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '16px' }}>
                <Sparkles size={20} style={{ color: 'var(--accent-violet)' }} />
                <h3 className="panel-title" style={{ color: 'var(--text-title)' }}>AI Resume Summary</h3>
              </div>
              
              <div style={{ marginBottom: '24px' }}>
                <h4 style={{ fontSize: '0.85rem', color: 'var(--text-muted)', textTransform: 'uppercase', marginBottom: '8px' }}>Professional Summary</h4>
                <p style={{ color: 'var(--text-body)', lineHeight: '1.6', fontSize: '0.95rem' }}>{ai.professionalSummary}</p>
              </div>
              
              <div style={{ marginBottom: '24px' }}>
                <h4 style={{ fontSize: '0.85rem', color: 'var(--text-muted)', textTransform: 'uppercase', marginBottom: '8px' }}>Technical Summary</h4>
                <p style={{ color: 'var(--text-body)', lineHeight: '1.6', fontSize: '0.95rem' }}>{ai.technicalSummary}</p>
              </div>
              
              <div>
                <h4 style={{ fontSize: '0.85rem', color: 'var(--text-muted)', textTransform: 'uppercase', marginBottom: '8px' }}>Key Highlights</h4>
                <div style={{ background: 'rgba(255,255,255,0.02)', padding: '16px', borderRadius: '12px', borderLeft: '3px solid var(--accent-cyan)' }}>
                  <p style={{ margin: 0, fontStyle: 'italic', color: 'var(--text-title)', fontSize: '0.95rem' }}>"{ai.candidateHighlights}"</p>
                </div>
              </div>
            </div>

            <div className="glass-panel">
              <h3 className="panel-title" style={{ marginBottom: '16px' }}>Background</h3>
              
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '24px' }}>
                <div>
                  <h4 style={{ fontSize: '0.9rem', marginBottom: '12px', color: 'var(--text-title)', display: 'flex', alignItems: 'center', gap: '8px' }}>
                    <Briefcase size={16} color="var(--text-muted)" /> Experience
                  </h4>
                  <ul style={{ listStyle: 'none', padding: 0, margin: 0, display: 'flex', flexDirection: 'column', gap: '12px' }}>
                    {ai.experience?.map((exp, i) => (
                      <li key={i} style={{ paddingLeft: '1.5rem', position: 'relative' }}>
                        <div style={{ position: 'absolute', left: 0, top: '6px', width: '6px', height: '6px', borderRadius: '50%', background: 'var(--accent-indigo)' }}></div>
                        <p style={{ margin: 0, color: 'var(--text-body)', fontSize: '0.9rem' }}>{exp}</p>
                      </li>
                    ))}
                  </ul>
                </div>
                
                <div>
                  <h4 style={{ fontSize: '0.9rem', marginBottom: '12px', color: 'var(--text-title)', display: 'flex', alignItems: 'center', gap: '8px' }}>
                    <GraduationCap size={16} color="var(--text-muted)" /> Education & Certifications
                  </h4>
                  <ul style={{ listStyle: 'none', padding: 0, margin: 0, display: 'flex', flexDirection: 'column', gap: '12px' }}>
                    {ai.education?.map((edu, i) => (
                      <li key={`edu-${i}`} style={{ paddingLeft: '1.5rem', position: 'relative' }}>
                        <div style={{ position: 'absolute', left: 0, top: '6px', width: '6px', height: '6px', borderRadius: '50%', background: 'var(--accent-cyan)' }}></div>
                        <p style={{ margin: 0, color: 'var(--text-body)', fontSize: '0.9rem' }}>{edu}</p>
                      </li>
                    ))}
                    {ai.certifications?.map((cert, i) => (
                      <li key={`cert-${i}`} style={{ paddingLeft: '1.5rem', position: 'relative', marginTop: '4px' }}>
                        <div style={{ position: 'absolute', left: 0, top: '6px', width: '6px', height: '6px', borderRadius: '50%', background: 'var(--accent-amber)' }}></div>
                        <p style={{ margin: 0, color: 'var(--text-body)', fontSize: '0.9rem' }}>{cert}</p>
                      </li>
                    ))}
                  </ul>
                </div>
              </div>
            </div>
            
            {ai.projects && ai.projects.length > 0 && (
              <div className="glass-panel">
                <h3 className="panel-title" style={{ marginBottom: '16px' }}>Projects</h3>
                <ul style={{ paddingLeft: '1.5rem', color: 'var(--text-body)', display: 'flex', flexDirection: 'column', gap: '8px', fontSize: '0.9rem' }}>
                  {ai.projects.map((proj, i) => (
                    <li key={i}>{proj}</li>
                  ))}
                </ul>
              </div>
            )}
          </div>

          {/* Right Column */}
          <div className="details-right">
            
            {/* AI Evaluation */}
            <div className="glass-panel" style={{ border: `1px solid ${ai.recommendation?.toLowerCase().includes('highly') ? 'rgba(16, 185, 129, 0.3)' : 'rgba(99, 102, 241, 0.3)'}` }}>
              <h3 className="panel-title" style={{ marginBottom: '20px' }}>AI Match Ratings</h3>
              
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px', marginBottom: '24px' }}>
                <div style={{ background: 'rgba(255,255,255,0.02)', padding: '16px', borderRadius: '12px', border: '1px solid var(--panel-border)', textAlign: 'center' }}>
                  <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)', textTransform: 'uppercase', display: 'block', marginBottom: '8px' }}>Candidate Score</span>
                  <div style={{ fontSize: '2rem', fontWeight: 'bold', color: 'var(--accent-indigo)' }}>
                    {ai.candidateScore}
                  </div>
                </div>
                
                <div style={{ background: 'rgba(255,255,255,0.02)', padding: '16px', borderRadius: '12px', border: '1px solid var(--panel-border)', textAlign: 'center' }}>
                  <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)', textTransform: 'uppercase', display: 'block', marginBottom: '8px' }}>JD Match</span>
                  <div style={{ fontSize: '2rem', fontWeight: 'bold', color: 'var(--accent-cyan)' }}>
                    {ai.matchPercentage}%
                  </div>
                </div>
              </div>

              <div>
                <h4 style={{ fontSize: '0.85rem', color: 'var(--text-muted)', textTransform: 'uppercase', marginBottom: '8px' }}>AI Recommendation</h4>
                <div style={{ background: 'rgba(255,255,255,0.02)', padding: '12px', borderRadius: '10px', border: '1px solid var(--panel-border)' }}>
                  <div style={{ fontSize: '1.1rem', fontWeight: 'bold', color: 'var(--text-title)', display: 'flex', alignItems: 'center', gap: '8px' }}>
                    <Award size={20} style={{ color: ai.recommendation?.toLowerCase().includes('highly') ? 'var(--accent-emerald)' : 'var(--accent-amber)' }} />
                    {ai.recommendation}
                  </div>
                </div>
              </div>
            </div>

            {/* Skill Match */}
            <div className="glass-panel">
              <h3 className="panel-title" style={{ marginBottom: '16px' }}>Skill Match Analysis</h3>
              
              <div style={{ marginBottom: '16px' }}>
                <h4 style={{ fontSize: '0.85rem', marginBottom: '8px', color: 'var(--accent-emerald)', display: 'flex', alignItems: 'center', gap: '6px' }}>
                  <CheckCircle size={16} /> Matching Skills ({ai.matchingSkills?.length || 0})
                </h4>
                <div style={{ display: 'flex', flexWrap: 'wrap', gap: '6px' }}>
                  {ai.matchingSkills?.map((skill, i) => (
                    <span key={i} className="badge" style={{ background: 'rgba(16, 185, 129, 0.1)', color: 'var(--accent-emerald)', border: '1px solid rgba(16, 185, 129, 0.2)' }}>
                      {skill}
                    </span>
                  ))}
                  {(!ai.matchingSkills || ai.matchingSkills.length === 0) && <span style={{ color: 'var(--text-muted)', fontSize: '0.85rem' }}>No matching skills found</span>}
                </div>
              </div>
              
              <div style={{ marginBottom: '16px' }}>
                <h4 style={{ fontSize: '0.85rem', marginBottom: '8px', color: 'var(--accent-rose)', display: 'flex', alignItems: 'center', gap: '6px' }}>
                  <XCircle size={16} /> Missing Skills ({ai.missingSkills?.length || 0})
                </h4>
                <div style={{ display: 'flex', flexWrap: 'wrap', gap: '6px' }}>
                  {ai.missingSkills?.map((skill, i) => (
                    <span key={i} className="badge" style={{ background: 'rgba(239, 68, 68, 0.1)', color: 'var(--accent-rose)', border: '1px solid rgba(239, 68, 68, 0.2)' }}>
                      {skill}
                    </span>
                  ))}
                  {(!ai.missingSkills || ai.missingSkills.length === 0) && <span style={{ color: 'var(--text-muted)', fontSize: '0.85rem' }}>All required skills matched!</span>}
                </div>
              </div>

              <div>
                <h4 style={{ fontSize: '0.85rem', marginBottom: '8px', color: 'var(--text-muted)' }}>Other Extracted Skills</h4>
                <div style={{ display: 'flex', flexWrap: 'wrap', gap: '6px' }}>
                  {ai.skills?.filter(s => !ai.matchingSkills?.includes(s)).map((skill, i) => (
                    <span key={i} className="badge uploaded" style={{ padding: '2px 8px' }}>
                      {skill}
                    </span>
                  ))}
                </div>
              </div>
            </div>
            
            {/* Recruiter Decision Panel */}
            {user?.role === 'REVIEWER' && app.status === 'RECRUITER_REVIEW' && (
              <div className="glass-panel" style={{ border: '1px solid rgba(59, 130, 246, 0.4)', background: 'rgba(59, 130, 246, 0.05)' }}>
                <h3 className="panel-title" style={{ marginBottom: '16px' }}>Evaluation Controls</h3>
                
                <div className="form-group" style={{ marginBottom: '16px' }}>
                  <label className="form-label" style={{ display: 'block', marginBottom: '8px' }}>
                    Review Comments & Notes
                  </label>
                  <textarea 
                    className="form-control" 
                    rows="4" 
                    placeholder="Provide detailed feedback, recommendations, or note changes required..."
                    value={comments}
                    onChange={(e) => setComments(e.target.value)}
                    style={{ resize: 'none' }}
                    disabled={submitting}
                  ></textarea>
                </div>

                <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
                  <button 
                    className="btn btn-primary" 
                    onClick={() => handleAction('APPROVE')} 
                    disabled={submitting}
                    style={{ background: '#16a34a', borderColor: '#16a34a', width: '100%', padding: '10px', fontSize: '0.95rem', justifyContent: 'center' }}
                  >
                    <CheckCircle size={18} style={{ marginRight: '6px' }} /> Approve to HR
                  </button>
                  
                  <button 
                    className="btn btn-secondary" 
                    onClick={() => handleAction('MORE_INFO')} 
                    disabled={submitting}
                    style={{ color: '#f59e0b', borderColor: 'rgba(245, 158, 11, 0.3)', width: '100%', padding: '10px', fontSize: '0.95rem', justifyContent: 'center' }}
                  >
                    Request More Information
                  </button>
                  
                  <button 
                    className="btn btn-secondary" 
                    onClick={() => handleAction('REJECT')} 
                    disabled={submitting}
                    style={{ color: '#ef4444', borderColor: 'rgba(239, 68, 68, 0.3)', width: '100%', padding: '10px', fontSize: '0.95rem', justifyContent: 'center' }}
                  >
                    <XCircle size={18} style={{ marginRight: '6px' }} /> Reject Candidate
                  </button>
                </div>
              </div>
            )}
            
          </div>
        </div>
      ) : (
        <div className="glass-panel" style={{ padding: '48px 0', textAlign: 'center' }}>
          <FileText size={48} color="var(--text-muted)" style={{ margin: '0 auto 16px', opacity: 0.5 }} />
          <h3 style={{ color: 'var(--text-title)' }}>AI Analysis Pending</h3>
          <p style={{ color: 'var(--text-body)', marginTop: '8px' }}>The AI recruitment engine is currently processing this candidate's resume. Please check back in a few moments.</p>
        </div>
      )}
    </main>
  );
}

export default CandidateProfile;
