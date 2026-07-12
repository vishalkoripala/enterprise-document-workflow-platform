import React, { useState, useEffect, Suspense, lazy } from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate, useNavigate } from 'react-router-dom';
import axios from 'axios';

const Login = lazy(() => import('./pages/Login'));
const Register = lazy(() => import('./pages/Register'));
const EmployeeDashboard = lazy(() => import('./pages/EmployeeDashboard'));
const AdminDashboard = lazy(() => import('./pages/AdminDashboard'));
const DocumentDetails = lazy(() => import('./pages/DocumentDetails'));
import Navbar from './components/Navbar';
const AiDashboard = lazy(() => import('./pages/AiDashboard'));
const JobListings = lazy(() => import('./pages/JobListings'));
const JobDetails = lazy(() => import('./pages/JobDetails'));
const ApplyJob = lazy(() => import('./pages/ApplyJob'));
const CandidateApplications = lazy(() => import('./pages/CandidateApplications'));
const CandidateProfile = lazy(() => import('./pages/CandidateProfile'));
const ReviewerWorkspace = lazy(() => import('./pages/ReviewerWorkspace'));
const HrDashboard = lazy(() => import('./pages/HrDashboard'));
const UserManagement = lazy(() => import('./pages/UserManagement'));

// Configure Axios Defaults
axios.defaults.baseURL = ''; // Nginx will proxy /api to the backend

// Simple GET Request Cache to deduplicate rapid fetches
const apiCache = new Map();
axios.interceptors.request.use(config => {
  if (config.method === 'get') {
    const url = config.url;
    const cached = apiCache.get(url);
    if (cached && Date.now() - cached.timestamp < 10000) {
      // Return cached promise if within 10 seconds
      config.adapter = () => Promise.resolve({
        data: cached.data,
        status: 200,
        statusText: 'OK',
        headers: {},
        config: config,
        request: {}
      });
    }
  }
  return config;
});

axios.interceptors.response.use(response => {
  if (response.config.method === 'get') {
    apiCache.set(response.config.url, {
      data: response.data,
      timestamp: Date.now()
    });
  }
  return response;
});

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
        <Suspense fallback={
          <div className="loading-container" style={{ minHeight: '80vh', display: 'flex', justifyContent: 'center', alignItems: 'center' }}>
            <div className="spinner"></div>
            <p style={{marginLeft: '15px', color: '#64748b'}}>Loading page module...</p>
          </div>
        }>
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
        </Suspense>
      </div>
    </Router>
  );
}

export default App;
