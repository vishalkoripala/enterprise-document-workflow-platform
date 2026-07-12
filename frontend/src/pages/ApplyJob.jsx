import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import { UploadCloud, File, ArrowLeft } from 'lucide-react';

function ApplyJob({ user }) {
  const { id } = useParams();
  const navigate = useNavigate();
  const [job, setJob] = useState(null);
  const [file, setFile] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(false);

  useEffect(() => {
    axios.get(`/api/jobs/${id}`)
      .then(res => setJob(res.data))
      .catch(err => console.error("Error fetching job details", err));
  }, [id]);

  const handleFileChange = (e) => {
    setFile(e.target.files[0]);
  };

  const handleApply = (e) => {
    e.preventDefault();
    if (!file) return;

    setUploading(true);
    setError(null);
    const formData = new FormData();
    formData.append('file', file);

    const token = localStorage.getItem('token');
    axios.post(`/api/jobs/${id}/apply`, formData, {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })
      .then(res => {
        setSuccess(true);
      })
      .catch(err => {
        console.error(err);
        setError("Failed to submit application. Please try again.");
      })
      .finally(() => setUploading(false));
  };

  if (!job) return <div className="loading-container"><div className="spinner"></div></div>;

  if (success) {
    return (
      <main className="main-content" style={{ display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
        <div className="card" style={{ maxWidth: '500px', textAlign: 'center', padding: '3rem' }}>
          <div style={{ background: '#dcfce7', width: '80px', height: '80px', borderRadius: '50%', display: 'flex', alignItems: 'center', justifyContent: 'center', margin: '0 auto 1.5rem', color: '#16a34a' }}>
            <File size={40} />
          </div>
          <h2 style={{ marginBottom: '1rem', color: '#1e293b' }}>Application Submitted!</h2>
          <p style={{ color: '#64748b', marginBottom: '2rem' }}>You have successfully applied for the <strong>{job.title}</strong> position.</p>
          <button className="btn btn-primary" onClick={() => navigate('/my-applications')}>
            View My Applications
          </button>
        </div>
      </main>
    );
  }

  return (
    <main className="main-content" style={{ display: 'flex', justifyContent: 'center' }}>
      <div style={{ maxWidth: '600px', width: '100%' }}>
        <button className="btn btn-secondary" onClick={() => navigate(`/jobs/${id}`)} style={{ marginBottom: '1.5rem' }}>
          <ArrowLeft size={16} /> Back to Job
        </button>
        
        <div className="card">
          <div className="card-header">
            <h3 className="card-title">Apply for {job.title}</h3>
          </div>
          <div className="card-body">
            <p style={{ color: '#64748b', marginBottom: '2rem' }}>
              Please upload your resume to apply for this position. Your resume will be automatically parsed and evaluated.
            </p>

            {error && <div style={{ padding: '1rem', background: '#fef2f2', color: '#ef4444', borderRadius: '8px', marginBottom: '1.5rem' }}>{error}</div>}

            <form onSubmit={handleApply}>
              <div style={{ border: '2px dashed #cbd5e1', borderRadius: '8px', padding: '3rem', textAlign: 'center', marginBottom: '2rem', background: '#f8fafc' }}>
                <input 
                  type="file" 
                  id="resume-upload" 
                  accept=".pdf,.docx,.txt" 
                  style={{ display: 'none' }} 
                  onChange={handleFileChange} 
                />
                <label htmlFor="resume-upload" style={{ cursor: 'pointer', display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
                  <UploadCloud size={48} color="#94a3b8" style={{ marginBottom: '1rem' }} />
                  {file ? (
                    <span style={{ fontWeight: '500', color: '#3b82f6' }}>{file.name}</span>
                  ) : (
                    <>
                      <span style={{ fontWeight: '500', color: '#1e293b', marginBottom: '0.5rem' }}>Click to upload or drag and drop</span>
                      <span style={{ fontSize: '0.875rem', color: '#64748b' }}>PDF, DOCX up to 10MB</span>
                    </>
                  )}
                </label>
              </div>

              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '1rem' }}>
                <button type="button" className="btn btn-secondary" onClick={() => navigate(`/jobs/${id}`)} disabled={uploading}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary" disabled={!file || uploading}>
                  {uploading ? 'Submitting...' : 'Submit Application'}
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </main>
  );
}

export default ApplyJob;
