import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';
import { Plus, Briefcase, MapPin, DollarSign } from 'lucide-react';

function JobListings({ user }) {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [newJob, setNewJob] = useState({
    title: '', department: '', employmentType: 'Full-time', experienceRequired: '',
    location: '', salaryRange: '', requiredSkills: '', preferredSkills: '',
    description: '', responsibilities: '', hrContactNumber: '', hrEmail: '', interviewTime: ''
  });
  const navigate = useNavigate();

  useEffect(() => {
    fetchJobs();
  }, []);

  const fetchJobs = () => {
    setLoading(true);
    axios.get('/api/jobs')
      .then(res => {
        setJobs(res.data);
      })
      .catch(err => console.error(err))
      .finally(() => setLoading(false));
  };

  const handleCreateJob = (e) => {
    e.preventDefault();
    axios.post('/api/jobs', newJob)
      .then(() => {
        setShowModal(false);
        fetchJobs();
      })
      .catch(err => console.error(err));
  };

  if (loading) return <div className="loading-container"><div className="spinner"></div><p>Loading jobs...</p></div>;

  return (
    <main className="main-content">
      <header className="page-header">
        <div>
          <h1 className="page-title">Job Portal</h1>
          <p className="page-subtitle">Browse and manage recruitment opportunities</p>
        </div>
        {user.role === 'ADMIN' && (
          <button className="btn btn-primary" onClick={() => setShowModal(true)}>
            <Plus size={18} /> Create Job
          </button>
        )}
      </header>

      <div className="grid-container" style={{ gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))' }}>
        {jobs.length === 0 ? (
          <div className="empty-state" style={{ gridColumn: '1 / -1' }}>
            <Briefcase size={48} className="empty-icon" />
            <h3>No jobs available</h3>
            <p>Check back later for new opportunities.</p>
          </div>
        ) : (
          jobs.map(job => (
            <div key={job.id} className="card interactive" onClick={() => navigate(`/jobs/${job.id}`)} style={{ cursor: 'pointer' }}>
              <div className="card-header" style={{ borderBottom: 'none', paddingBottom: 0 }}>
                <h3 className="card-title">{job.title}</h3>
                <span className={`status-badge status-${job.status?.toLowerCase() || 'open'}`}>{job.status}</span>
              </div>
              <div className="card-body">
                <p style={{ color: '#64748b', marginBottom: '1rem' }}>{job.department} • {job.employmentType}</p>
                
                <div style={{ display: 'flex', gap: '1rem', flexWrap: 'wrap', marginBottom: '1rem', fontSize: '0.875rem' }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '4px' }}>
                    <MapPin size={16} color="#64748b" />
                    <span>{job.location}</span>
                  </div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '4px' }}>
                    <DollarSign size={16} color="#64748b" />
                    <span>{job.salaryRange}</span>
                  </div>
                </div>
                
                <p style={{ display: '-webkit-box', WebkitLineClamp: 3, WebkitBoxOrient: 'vertical', overflow: 'hidden', textOverflow: 'ellipsis' }}>
                  {job.description}
                </p>
              </div>
            </div>
          ))
        )}
      </div>

      {showModal && (
        <div className="modal-overlay">
          <div className="modal-content" style={{ maxWidth: '600px' }}>
            <div className="modal-header">
              <h3>Create New Job</h3>
              <button className="modal-close" onClick={() => setShowModal(false)}>&times;</button>
            </div>
            <form onSubmit={handleCreateJob} className="modal-body">
              <div className="form-group">
                <label>Job Title</label>
                <input type="text" className="form-control" value={newJob.title} onChange={e => setNewJob({...newJob, title: e.target.value})} required />
              </div>
              <div style={{ display: 'flex', gap: '1rem' }}>
                <div className="form-group" style={{ flex: 1 }}>
                  <label>Department</label>
                  <input type="text" className="form-control" value={newJob.department} onChange={e => setNewJob({...newJob, department: e.target.value})} required />
                </div>
                <div className="form-group" style={{ flex: 1 }}>
                  <label>Employment Type</label>
                  <select className="form-control" value={newJob.employmentType} onChange={e => setNewJob({...newJob, employmentType: e.target.value})}>
                    <option>Full-time</option>
                    <option>Part-time</option>
                    <option>Contract</option>
                    <option>Internship</option>
                  </select>
                </div>
              </div>
              <div style={{ display: 'flex', gap: '1rem' }}>
                <div className="form-group" style={{ flex: 1 }}>
                  <label>Location</label>
                  <input type="text" className="form-control" value={newJob.location} onChange={e => setNewJob({...newJob, location: e.target.value})} required />
                </div>
                <div className="form-group" style={{ flex: 1 }}>
                  <label>Salary Range</label>
                  <input type="text" className="form-control" value={newJob.salaryRange} onChange={e => setNewJob({...newJob, salaryRange: e.target.value})} placeholder="e.g. $80k - $120k" required />
                </div>
              </div>
              <div className="form-group">
                <label>Experience Required</label>
                <input type="text" className="form-control" value={newJob.experienceRequired} onChange={e => setNewJob({...newJob, experienceRequired: e.target.value})} placeholder="e.g. 3-5 years" required />
              </div>
              <div className="form-group">
                <label>Required Skills (comma separated)</label>
                <input type="text" className="form-control" value={newJob.requiredSkills} onChange={e => setNewJob({...newJob, requiredSkills: e.target.value})} required />
              </div>
              <div className="form-group">
                <label>Job Description</label>
                <textarea className="form-control" rows="4" value={newJob.description} onChange={e => setNewJob({...newJob, description: e.target.value})} required></textarea>
              </div>
              <div className="form-group">
                <label>Responsibilities</label>
                <textarea className="form-control" rows="4" value={newJob.responsibilities} onChange={e => setNewJob({...newJob, responsibilities: e.target.value})} required></textarea>
              </div>
              <div style={{ display: 'flex', gap: '1rem', marginTop: '1rem', padding: '1rem', background: 'rgba(99, 102, 241, 0.05)', borderRadius: '8px', border: '1px dashed var(--panel-border)' }}>
                <div style={{ flex: 1 }}>
                  <h4 style={{ marginBottom: '12px', fontSize: '0.95rem', color: 'var(--accent-indigo)' }}>HR Defaults (Optional)</h4>
                  <div className="form-group">
                    <label>HR Contact Number</label>
                    <input type="text" className="form-control" value={newJob.hrContactNumber} onChange={e => setNewJob({...newJob, hrContactNumber: e.target.value})} placeholder="+1 234 567 8900" />
                  </div>
                  <div className="form-group">
                    <label>HR Email</label>
                    <input type="email" className="form-control" value={newJob.hrEmail} onChange={e => setNewJob({...newJob, hrEmail: e.target.value})} placeholder="hr@enterprise.com" />
                  </div>
                  <div className="form-group">
                    <label>Default Interview Time</label>
                    <input type="text" className="form-control" value={newJob.interviewTime} onChange={e => setNewJob({...newJob, interviewTime: e.target.value})} placeholder="e.g. Rolling Basis or specific date" />
                  </div>
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={() => setShowModal(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary">Create Job</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </main>
  );
}

export default JobListings;
