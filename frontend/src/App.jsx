import React, { useState, useEffect } from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate, useNavigate } from 'react-router-dom';
import axios from 'axios';

import Login from './pages/Login';
import Register from './pages/Register';
import EmployeeDashboard from './pages/EmployeeDashboard';
import AdminDashboard from './pages/AdminDashboard';
import DocumentDetails from './pages/DocumentDetails';
import Navbar from './components/Navbar';
import AiDashboard from './pages/AiDashboard';
import JobListings from './pages/JobListings';
import JobDetails from './pages/JobDetails';
import ApplyJob from './pages/ApplyJob';
import CandidateApplications from './pages/CandidateApplications';
import CandidateProfile from './pages/CandidateProfile';
import ReviewerWorkspace from './pages/ReviewerWorkspace';
import HrDashboard from './pages/HrDashboard';
import UserManagement from './pages/UserManagement';

// Configure Axios Defaults
axios.defaults.baseURL = 'http://localhost:8080';

function App() {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  // Setup Axios interceptor to add JWT authorization headers
  useEffect(() => {
    const token = localStorage.getItem('token');
    if (token) {
      axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;
      // Verify token/fetch profile
      axios.get('/api/auth/me')
        .then(res => {
          setUser(res.data);
          setLoading(false);
        })
        .catch(() => {
          localStorage.removeItem('token');
          delete axios.defaults.headers.common['Authorization'];
          setUser(null);
          setLoading(false);
        });
    } else {
      setLoading(false);
    }
  }, []);

  const handleLogin = (token, username, role) => {
    localStorage.setItem('token', token);
    axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;
    axios.get('/api/auth/me').then(res => {
      setUser(res.data);
    });
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    delete axios.defaults.headers.common['Authorization'];
    setUser(null);
  };

  if (loading) {
    return (
      <div className="loading-container" style={{ minHeight: '100vh', display: 'flex', justifyContent: 'center', alignItems: 'center' }}>
        <div className="spinner"></div>
        <p>Initializing workspace...</p>
      </div>
    );
  }

  return (
    <Router>
      <div className="app-container">
        {user && <Navbar user={user} onLogout={handleLogout} />}
        <Routes>
          <Route path="/login" element={!user ? <Login onLogin={handleLogin} /> : <Navigate to="/dashboard" />} />
          <Route path="/register" element={!user ? <Register onLogin={handleLogin} /> : <Navigate to="/dashboard" />} />
          
          <Route path="/dashboard" element={
            user ? (
              user.role === 'ADMIN' ? <AdminDashboard user={user} /> :
              user.role === 'REVIEWER' ? <ReviewerWorkspace user={user} /> :
              <EmployeeDashboard user={user} />
            ) : <Navigate to="/login" />
          } />
          
          <Route path="/document/:id" element={user ? <DocumentDetails user={user} /> : <Navigate to="/login" />} />
          <Route path="/ai-dashboard" element={user ? (user.role === 'EMPLOYEE' ? <Navigate to="/dashboard" /> : <AiDashboard user={user} />) : <Navigate to="/login" />} />
          
          {/* Recruitment Workflow Routes */}
          <Route path="/jobs" element={user ? <JobListings user={user} /> : <Navigate to="/login" />} />
          <Route path="/jobs/:id" element={user ? <JobDetails user={user} /> : <Navigate to="/login" />} />
          <Route path="/jobs/:id/apply" element={user ? <ApplyJob user={user} /> : <Navigate to="/login" />} />
          <Route path="/jobs/:jobId/applications/:appId" element={user && user.role !== 'EMPLOYEE' ? <CandidateProfile user={user} /> : <Navigate to="/login" />} />
          <Route path="/my-applications" element={user ? <CandidateApplications user={user} /> : <Navigate to="/login" />} />
          
          {/* Recruitment Automation Routes */}
          <Route path="/hr-dashboard" element={user && user.role === 'ADMIN' ? <HrDashboard user={user} /> : <Navigate to="/dashboard" />} />
          <Route path="/user-management" element={user && user.role === 'ADMIN' ? <UserManagement user={user} /> : <Navigate to="/dashboard" />} />

          <Route path="*" element={<Navigate to={user ? "/dashboard" : "/login"} />} />
        </Routes>
      </div>
    </Router>
  );
}

export default App;
