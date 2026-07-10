import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import { ArrowLeft, Briefcase, MapPin, DollarSign, Clock, CheckCircle } from 'lucide-react';

function JobDetails({ user }) {
  const { id } = useParams();
  const navigate = useNavigate();
  const [job, setJob] = useState(null);
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchJobDetails();
  }, [id]);

  const fetchJobDetails = () => {
    setLoading(true);
    axios.get(`/api/jobs/${id}`)
      .then(res => {
        setJob(res.data);
        if (user.role === 'ADMIN') {
          fetchApplications();
        } else {
          setLoading(false);
        }
      })
      .catch(err => {
        console.error(err);
        setLoading(false);
      });
  };

  const fetchApplications = () => {
    axios.get(`/api/jobs/${id}/applications`)
      .then(res => {
        setApplications(res.data);
      })
      .catch(err => console.error(err))
      .finally(() => setLoading(false));
  };

  const handleCloseJob = () => {
    axios.post(`/api/jobs/${id}/close`)
      .then(() => fetchJobDetails())
      .catch(err => console.error(err));
  };

  const handleReopenJob = () => {
    axios.post(`/api/jobs/${id}/reopen`)
      .then(() => fetchJobDetails())
      .catch(err => console.error(err));
  };

  if (loading) return <div className="loading-container"><div className="spinner"></div><p>Loading job details...</p></div>;
  if (!job) return <div className="main-content"><h2>Job not found</h2></div>;

  return (
    <main className="main-content">
      <header className="page-header" style={{ alignItems: 'flex-start' }}>
        <div>
          <button className="btn btn-secondary" onClick={() => navigate('/jobs')} style={{ marginBottom: '1rem' }}>
            <ArrowLeft size={16} /> Back to Jobs
          </button>
          <h1 className="page-title">{job.title}</h1>
          <div style={{ display: 'flex', gap: '1rem', marginTop: '0.5rem', color: '#64748b' }}>
            <span style={{ display: 'flex', alignItems: 'center', gap: '4px' }}><Briefcase size={16} /> {job.department}</span>
            <span style={{ display: 'flex', alignItems: 'center', gap: '4px' }}><MapPin size={16} /> {job.location}</span>
            <span style={{ display: 'flex', alignItems: 'center', gap: '4px' }}><DollarSign size={16} /> {job.salaryRange}</span>
            <span style={{ display: 'flex', alignItems: 'center', gap: '4px' }}><Clock size={16} /> {job.employmentType}</span>
          </div>
          <div style={{ marginTop: '0.5rem' }}>
            <span className={`status-badge status-${job.status?.toLowerCase() || 'open'}`}>{job.status}</span>
          </div>
        </div>
        
        <div style={{ display: 'flex', gap: '1rem' }}>
          {user.role === 'ADMIN' ? (
            job.status === 'OPEN' ? (
              <button className="btn btn-secondary" onClick={handleCloseJob} style={{ color: '#ef4444', borderColor: '#fca5a5' }}>Close Job</button>
            ) : (
              <button className="btn btn-secondary" onClick={handleReopenJob}>Reopen Job</button>
            )
          ) : (
            job.status === 'OPEN' && (
              <button className="btn btn-primary" onClick={() => navigate(`/jobs/${id}/apply`)}>
                Apply Now
              </button>
            )
          )}
        </div>
      </header>

      <div style={{ display: 'flex', gap: '2rem', flexWrap: 'wrap' }}>
        <div className="card" style={{ flex: '2', minWidth: '300px' }}>
          <div className="card-header"><h3 className="card-title">Job Description</h3></div>
          <div className="card-body">
            <p style={{ whiteSpace: 'pre-wrap' }}>{job.description}</p>
            
            <h4 style={{ marginTop: '1.5rem', marginBottom: '0.5rem', fontSize: '1rem' }}>Responsibilities</h4>
            <p style={{ whiteSpace: 'pre-wrap' }}>{job.responsibilities}</p>
            
            <h4 style={{ marginTop: '1.5rem', marginBottom: '0.5rem', fontSize: '1rem' }}>Experience Required</h4>
            <p>{job.experienceRequired}</p>
            
            <h4 style={{ marginTop: '1.5rem', marginBottom: '0.5rem', fontSize: '1rem' }}>Required Skills</h4>
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.5rem' }}>
              {job.requiredSkills.split(',').map((skill, i) => (
                <span key={i} style={{ background: '#f1f5f9', padding: '4px 12px', borderRadius: '16px', fontSize: '0.875rem' }}>{skill.trim()}</span>
              ))}
            </div>
            
            {job.preferredSkills && (
              <>
                <h4 style={{ marginTop: '1.5rem', marginBottom: '0.5rem', fontSize: '1rem' }}>Preferred Skills</h4>
                <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.5rem' }}>
                  {job.preferredSkills.split(',').map((skill, i) => (
                    <span key={i} style={{ background: '#f1f5f9', padding: '4px 12px', borderRadius: '16px', fontSize: '0.875rem' }}>{skill.trim()}</span>
                  ))}
                </div>
              </>
            )}
          </div>
        </div>

        {user.role === 'ADMIN' && (
          <div className="card" style={{ flex: '1', minWidth: '300px', height: 'fit-content' }}>
            <div className="card-header"><h3 className="card-title">Applicants ({applications.length})</h3></div>
            <div className="card-body" style={{ padding: 0 }}>
              {applications.length === 0 ? (
                <div className="empty-state" style={{ padding: '2rem' }}>
                  <p>No applications yet.</p>
                </div>
              ) : (
                <ul style={{ listStyle: 'none', margin: 0, padding: 0 }}>
                  {applications.map(app => (
                    <li key={app.id} style={{ padding: '1rem', borderBottom: '1px solid #e2e8f0', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                      <div>
                        <p style={{ fontWeight: '500', color: '#1e293b' }}>{app.candidateUsername}</p>
                        <p style={{ fontSize: '0.875rem', color: '#64748b' }}>{new Date(app.appliedAt).toLocaleDateString()}</p>
                        {app.candidateScore != null && (
                          <div style={{ marginTop: '0.5rem', display: 'flex', alignItems: 'center', gap: '8px' }}>
                            <span style={{ fontWeight: 'bold', color: app.candidateScore >= 80 ? '#16a34a' : (app.candidateScore >= 60 ? '#ca8a04' : '#ef4444') }}>
                              Score: {app.candidateScore}
                            </span>
                            {app.aiAnalysisJson && (
                              <span style={{ fontSize: '0.75rem', padding: '2px 8px', borderRadius: '12px', background: '#e0e7ff', color: '#4338ca' }}>
                                AI Evaluated
                              </span>
                            )}
                          </div>
                        )}
                      </div>
                      <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'flex-end', gap: '0.5rem' }}>
                        <span className={`status-badge status-${app.status?.toLowerCase() || 'applied'}`}>{app.status}</span>
                        <button 
                          onClick={() => navigate(`/jobs/${id}/applications/${app.id}`)} 
                          style={{ background: 'none', border: 'none', color: '#6366f1', fontSize: '0.875rem', cursor: 'pointer', fontWeight: '500' }}
                        >
                          View Profile
                        </button>
                      </div>
                    </li>
                  ))}
                </ul>
              )}
            </div>
          </div>
        )}
      </div>
    </main>
  );
}

export default JobDetails;
