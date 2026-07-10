import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import { 
  ResponsiveContainer, PieChart, Pie, Cell, 
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Legend,
  ComposedChart, Line
} from 'recharts';
import { Briefcase, Users, CheckCircle2, Clock, BarChart3, Search, Activity, UserPlus, Eye, Award } from 'lucide-react';

const COLORS = ['#6366f1', '#c084fc', '#22d3ee', '#f472b6', '#3b82f6', '#fbbf24', '#fb923c', '#34d399', '#f87171', '#facc15'];
const FUNNEL_COLORS = ['#94a3b8', '#3b82f6', '#8b5cf6', '#ec4899', '#10b981'];

function AdminDashboard({ user }) {
  const [summary, setSummary] = useState(null);
  const [chartsData, setChartsData] = useState(null);
  const [allApplications, setAllApplications] = useState([]);
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState('overview'); // overview, recent, users
  
  // User Management State
  const [showUserModal, setShowUserModal] = useState(false);
  const [editingUser, setEditingUser] = useState(null);
  const [userForm, setUserForm] = useState({ fullName: '', email: '', password: '', role: 'REVIEWER', active: true });
  
  const navigate = useNavigate();

  const fetchData = () => {
    // Summary
    axios.get('/api/analytics/summary')
      .then(res => setSummary(res.data))
      .catch(err => console.error(err));

    // Charts
    axios.get('/api/analytics/charts')
      .then(res => {
        setChartsData(res.data);
      })
      .catch(err => console.error(err));

    // All Applications (for recent activity)
    axios.get('/api/jobs/applications/all')
      .then(res => {
        setAllApplications(res.data);
      })
      .catch(err => console.error(err));

    // Users (User Management)
    axios.get('/api/users')
      .then(res => {
        setUsers(res.data);
        setLoading(false);
      })
      .catch(err => {
        console.error(err);
        setLoading(false);
      });
  };

  useEffect(() => {
    fetchData();
    const interval = setInterval(fetchData, 10000); // 10s refresh
    return () => clearInterval(interval);
  }, []);

  const parseAi = (jsonStr) => {
    try { return jsonStr ? JSON.parse(jsonStr) : null; } catch (e) { return null; }
  };

  // Recent Activity Calculations
  const recentApps = [...allApplications]
    .sort((a, b) => new Date(b.appliedAt) - new Date(a.appliedAt))
    .slice(0, 5);

  const recentHiringActivity = [...allApplications]
    .filter(a => a.status !== 'APPLIED' && a.status !== 'AI_ANALYSIS' && a.updatedAt)
    .sort((a, b) => new Date(b.updatedAt) - new Date(a.updatedAt))
    .slice(0, 5);

  if (loading) return <div className="loading-container"><div className="spinner"></div><p>Loading global recruitment analytics...</p></div>;

  return (
    <main className="main-wrapper">
      <header className="page-header" style={{ marginBottom: '1.5rem', display: 'flex', justifyContent: 'space-between' }}>
        <div>
          <h1 className="page-title">Analytics Dashboard</h1>
          <p className="page-subtitle">Real-time enterprise recruitment metrics and workflows.</p>
        </div>
        <div style={{ display: 'flex', gap: '8px', background: 'rgba(255, 255, 255, 0.05)', padding: '4px', borderRadius: '10px', border: '1px solid var(--panel-border)', height: 'fit-content' }}>
          <button 
            className={`btn ${activeTab === 'overview' ? 'btn-primary' : ''}`}
            style={{ padding: '6px 12px', fontSize: '0.875rem', background: activeTab === 'overview' ? '#3b82f6' : 'transparent', color: activeTab === 'overview' ? 'white' : '#64748b', border: 'none', boxShadow: 'none' }}
            onClick={() => setActiveTab('overview')}
          >
            <BarChart3 size={16} style={{ marginRight: '6px' }} /> Overview
          </button>
          <button 
            className={`btn ${activeTab === 'recent' ? 'btn-primary' : ''}`}
            style={{ padding: '6px 12px', fontSize: '0.875rem', background: activeTab === 'recent' ? '#3b82f6' : 'transparent', color: activeTab === 'recent' ? 'white' : '#64748b', border: 'none', boxShadow: 'none' }}
            onClick={() => setActiveTab('recent')}
          >
            <Activity size={16} style={{ marginRight: '6px' }} /> Recent Activity
          </button>
          <button 
            className={`btn ${activeTab === 'users' ? 'btn-primary' : ''}`}
            style={{ padding: '6px 12px', fontSize: '0.875rem', background: activeTab === 'users' ? '#3b82f6' : 'transparent', color: activeTab === 'users' ? 'white' : '#64748b', border: 'none', boxShadow: 'none' }}
            onClick={() => setActiveTab('users')}
          >
            <Users size={16} style={{ marginRight: '6px' }} /> User Management
          </button>
        </div>
      </header>

      {summary && activeTab === 'overview' && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
          {/* Top KPIs */}
          <div className="grid-container" style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '1rem' }}>
            <div className="card" style={{ padding: '1.5rem', display: 'flex', alignItems: 'center', gap: '1rem' }}>
              <div style={{ width: '48px', height: '48px', borderRadius: '12px', background: '#e0e7ff', color: '#4f46e5', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                <Briefcase size={24} />
              </div>
              <div>
                <div style={{ fontSize: '1.5rem', fontWeight: 'bold', color: 'var(--text-title)' }}>{summary.openJobs}</div>
                <div style={{ fontSize: '0.875rem', color: '#64748b' }}>Active Jobs ({summary.totalJobs} Total)</div>
              </div>
            </div>
            
            <div className="card" style={{ padding: '1.5rem', display: 'flex', alignItems: 'center', gap: '1rem' }}>
              <div style={{ width: '48px', height: '48px', borderRadius: '12px', background: '#dbeafe', color: '#2563eb', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                <Users size={24} />
              </div>
              <div>
                <div style={{ fontSize: '1.5rem', fontWeight: 'bold', color: 'var(--text-title)' }}>{summary.totalApplications}</div>
                <div style={{ fontSize: '0.875rem', color: '#64748b' }}>Total Applications</div>
              </div>
            </div>

            <div className="card" style={{ padding: '1.5rem', display: 'flex', alignItems: 'center', gap: '1rem' }}>
              <div style={{ width: '48px', height: '48px', borderRadius: '12px', background: '#fef3c7', color: '#d97706', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                <Clock size={24} />
              </div>
              <div>
                <div style={{ fontSize: '1.5rem', fontWeight: 'bold', color: 'var(--text-title)' }}>{summary.pendingReviews}</div>
                <div style={{ fontSize: '0.875rem', color: '#64748b' }}>Pending Reviews</div>
              </div>
            </div>

            <div className="card" style={{ padding: '1.5rem', display: 'flex', alignItems: 'center', gap: '1rem' }}>
              <div style={{ width: '48px', height: '48px', borderRadius: '12px', background: '#dcfce7', color: '#16a34a', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                <CheckCircle2 size={24} />
              </div>
              <div>
                <div style={{ fontSize: '1.5rem', fontWeight: 'bold', color: 'var(--text-title)' }}>{summary.approved}</div>
                <div style={{ fontSize: '0.875rem', color: '#64748b' }}>Hired / Offered</div>
              </div>
            </div>

            <div className="card" style={{ padding: '1.5rem', display: 'flex', alignItems: 'center', gap: '1rem' }}>
              <div style={{ width: '48px', height: '48px', borderRadius: '12px', background: '#fce7f3', color: '#db2777', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                <Award size={24} />
              </div>
              <div>
                <div style={{ fontSize: '1.5rem', fontWeight: 'bold', color: 'var(--text-title)' }}>{summary.avgCandidateScore}</div>
                <div style={{ fontSize: '0.875rem', color: '#64748b' }}>Avg. AI Score</div>
              </div>
            </div>
          </div>

          {chartsData && (
            <div className="grid-container" style={{ gridTemplateColumns: 'repeat(2, 1fr)', gap: '1.5rem' }}>
              
              {/* Hiring Funnel */}
              <div className="card">
                <div className="card-header"><h3 className="card-title">Hiring Funnel</h3></div>
                <div className="card-body" style={{ height: '300px', minHeight: '300px' }}>
                  <ResponsiveContainer width="99%" height="100%">
                    <BarChart data={chartsData.hiringFunnel} layout="vertical" margin={{ left: 20 }}>
                      <CartesianGrid strokeDasharray="3 3" horizontal={false} stroke="#e2e8f0" />
                      <XAxis type="number" stroke="#64748b" />
                      <YAxis dataKey="stage" type="category" stroke="#64748b" width={80} />
                      <Tooltip contentStyle={{ borderRadius: '8px', border: '1px solid #e2e8f0' }} />
                      <Bar dataKey="count" barSize={30}>
                        {chartsData.hiringFunnel && chartsData.hiringFunnel.map((entry, index) => (
                          <Cell key={`cell-${index}`} fill={FUNNEL_COLORS[index % FUNNEL_COLORS.length]} />
                        ))}
                      </Bar>
                    </BarChart>
                  </ResponsiveContainer>
                </div>
              </div>

              {/* Score Distribution */}
              <div className="card">
                <div className="card-header"><h3 className="card-title">Candidate Score Distribution</h3></div>
                <div className="card-body" style={{ height: '300px', minHeight: '300px' }}>
                  <ResponsiveContainer width="99%" height="100%">
                    <BarChart data={chartsData.candidateScoreDist}>
                      <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#e2e8f0" />
                      <XAxis dataKey="range" stroke="#64748b" />
                      <YAxis stroke="#64748b" />
                      <Tooltip contentStyle={{ borderRadius: '8px', border: '1px solid #e2e8f0' }} />
                      <Bar dataKey="count" fill="#8b5cf6" radius={[4, 4, 0, 0]} />
                    </BarChart>
                  </ResponsiveContainer>
                </div>
              </div>

              {/* Apps per Job */}
              <div className="card" style={{ gridColumn: '1 / -1' }}>
                <div className="card-header"><h3 className="card-title">Applications per Job</h3></div>
                <div className="card-body" style={{ height: '350px', minHeight: '350px' }}>
                  <ResponsiveContainer width="99%" height="100%">
                    <BarChart data={chartsData.appsPerJob}>
                      <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#e2e8f0" />
                      <XAxis dataKey="name" stroke="#64748b" angle={-45} textAnchor="end" height={80} />
                      <YAxis stroke="#64748b" />
                      <Tooltip contentStyle={{ borderRadius: '8px', border: '1px solid #e2e8f0' }} />
                      <Bar dataKey="applications" fill="#3b82f6" radius={[4, 4, 0, 0]} />
                    </BarChart>
                  </ResponsiveContainer>
                </div>
              </div>

              {/* Recruiter Performance */}
              <div className="card">
                <div className="card-header"><h3 className="card-title">Recruiter Output</h3></div>
                <div className="card-body" style={{ height: '300px', minHeight: '300px' }}>
                  <ResponsiveContainer width="99%" height="100%">
                    <ComposedChart data={chartsData.recruiterPerformance}>
                      <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#e2e8f0" />
                      <XAxis dataKey="name" stroke="#64748b" />
                      <YAxis stroke="#64748b" />
                      <Tooltip contentStyle={{ borderRadius: '8px', border: '1px solid #e2e8f0' }} />
                      <Legend />
                      <Bar dataKey="Total Assigned" fill="#cbd5e1" radius={[4, 4, 0, 0]} />
                      <Bar dataKey="Approved to HR" fill="#10b981" radius={[4, 4, 0, 0]} />
                    </ComposedChart>
                  </ResponsiveContainer>
                </div>
              </div>

              {/* Job Status Pie */}
              <div className="card">
                <div className="card-header"><h3 className="card-title">Job Status</h3></div>
                <div className="card-body" style={{ height: '300px', minHeight: '300px', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                  <ResponsiveContainer width="99%" height="100%">
                    <PieChart>
                      <Pie
                        data={chartsData.jobStatusDist}
                        cx="50%"
                        cy="50%"
                        innerRadius={60}
                        outerRadius={100}
                        paddingAngle={5}
                        dataKey="value"
                        label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}
                      >
                        {chartsData.jobStatusDist && chartsData.jobStatusDist.map((entry, index) => (
                          <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                        ))}
                      </Pie>
                      <Tooltip contentStyle={{ borderRadius: '8px', border: '1px solid #e2e8f0' }} />
                    </PieChart>
                  </ResponsiveContainer>
                </div>
              </div>

            </div>
          )}
        </div>
      )}

      {activeTab === 'recent' && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
          
          <div className="card">
            <div className="card-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <h3 className="card-title">Latest Hiring Activity</h3>
              <button className="btn btn-secondary" style={{ padding: '0.25rem 0.75rem', fontSize: '0.875rem' }} onClick={() => navigate('/candidate-tracking')}>View All</button>
            </div>
            <div style={{ overflowX: 'auto' }}>
              <table style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'left' }}>
                <thead>
                  <tr style={{ background: 'rgba(255, 255, 255, 0.05)', borderBottom: '1px solid var(--panel-border)' }}>
                    <th style={{ padding: '1rem', fontWeight: '600', color: 'var(--text-muted)' }}>Candidate</th>
                    <th style={{ padding: '1rem', fontWeight: '600', color: 'var(--text-muted)' }}>Job</th>
                    <th style={{ padding: '1rem', fontWeight: '600', color: 'var(--text-muted)' }}>Status</th>
                    <th style={{ padding: '1rem', fontWeight: '600', color: 'var(--text-muted)' }}>AI Score</th>
                    <th style={{ padding: '1rem', fontWeight: '600', color: 'var(--text-muted)', textAlign: 'right' }}>Time</th>
                  </tr>
                </thead>
                <tbody>
                  {recentHiringActivity.length === 0 ? (
                    <tr><td colSpan="5" style={{ padding: '2rem', textAlign: 'center', color: '#64748b' }}>No recent activity.</td></tr>
                  ) : (
                    recentHiringActivity.map(app => {
                      const ai = parseAi(app.aiAnalysisJson);
                      return (
                        <tr key={app.id} style={{ borderBottom: '1px solid var(--panel-border)' }}>
                          <td style={{ padding: '1rem', fontWeight: '500', color: 'var(--text-title)' }}>{ai?.name || app.candidateName}</td>
                          <td style={{ padding: '1rem', color: 'var(--text-body)' }}>{app.jobTitle}</td>
                          <td style={{ padding: '1rem' }}><span className={`status-badge status-${app.status?.toLowerCase() || 'applied'}`}>{app.status}</span></td>
                          <td style={{ padding: '1rem', fontWeight: 'bold', color: 'var(--text-title)' }}>{app.candidateScore || '-'}</td>
                          <td style={{ padding: '1rem', color: '#64748b', fontSize: '0.875rem', textAlign: 'right' }}>
                            {new Date(app.updatedAt).toLocaleString()}
                          </td>
                        </tr>
                      )
                    })
                  )}
                </tbody>
              </table>
            </div>
          </div>

          <div className="card">
            <div className="card-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <h3 className="card-title">Recent Applications</h3>
            </div>
            <div style={{ overflowX: 'auto' }}>
              <table style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'left' }}>
                <thead>
                  <tr style={{ background: 'rgba(255, 255, 255, 0.05)', borderBottom: '1px solid var(--panel-border)' }}>
                    <th style={{ padding: '1rem', fontWeight: '600', color: 'var(--text-muted)' }}>Candidate</th>
                    <th style={{ padding: '1rem', fontWeight: '600', color: 'var(--text-muted)' }}>Job</th>
                    <th style={{ padding: '1rem', fontWeight: '600', color: 'var(--text-muted)' }}>Top Skills</th>
                    <th style={{ padding: '1rem', fontWeight: '600', color: 'var(--text-muted)', textAlign: 'right' }}>Applied On</th>
                  </tr>
                </thead>
                <tbody>
                  {recentApps.length === 0 ? (
                    <tr><td colSpan="4" style={{ padding: '2rem', textAlign: 'center', color: '#64748b' }}>No recent applications.</td></tr>
                  ) : (
                    recentApps.map(app => {
                      const ai = parseAi(app.aiAnalysisJson);
                      return (
                        <tr key={app.id} style={{ borderBottom: '1px solid var(--panel-border)' }}>
                          <td style={{ padding: '1rem', fontWeight: '500', color: 'var(--text-title)' }}>
                            {ai?.name || app.candidateName}
                            {app.candidateScore != null && <span style={{ marginLeft: '8px', fontSize: '0.75rem', padding: '2px 6px', borderRadius: '12px', background: '#dcfce7', color: '#166534', fontWeight: 'bold' }}>{app.candidateScore} Score</span>}
                          </td>
                          <td style={{ padding: '1rem', color: '#334155' }}>{app.jobTitle}</td>
                          <td style={{ padding: '1rem', color: '#64748b', fontSize: '0.875rem' }}>
                            {ai?.skills ? ai.skills.slice(0, 3).join(', ') + (ai.skills.length > 3 ? '...' : '') : '-'}
                          </td>
                          <td style={{ padding: '1rem', color: '#64748b', fontSize: '0.875rem', textAlign: 'right' }}>
                            {new Date(app.appliedAt).toLocaleString()}
                          </td>
                        </tr>
                      )
                    })
                  )}
                </tbody>
              </table>
            </div>
          </div>

        </div>
      )}

      {activeTab === 'users' && (
        <div className="card">
          <div className="card-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <h3 className="card-title">Manage Recruiters & HR Admins</h3>
            <button className="btn btn-primary" onClick={() => {
              setEditingUser(null);
              setUserForm({ fullName: '', email: '', password: '', role: 'REVIEWER', active: true });
              setShowUserModal(true);
            }}>
              <UserPlus size={16} style={{ marginRight: '8px' }} /> Add User
            </button>
          </div>
          <div className="card-body" style={{ overflowX: 'auto' }}>
            <table style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'left' }}>
              <thead>
                <tr style={{ background: 'rgba(255, 255, 255, 0.05)', borderBottom: '1px solid var(--panel-border)' }}>
                  <th style={{ padding: '1rem', fontWeight: '600', color: 'var(--text-muted)' }}>Name</th>
                  <th style={{ padding: '1rem', fontWeight: '600', color: 'var(--text-muted)' }}>Email</th>
                  <th style={{ padding: '1rem', fontWeight: '600', color: 'var(--text-muted)' }}>Role</th>
                  <th style={{ padding: '1rem', fontWeight: '600', color: 'var(--text-muted)' }}>Status</th>
                  <th style={{ padding: '1rem', fontWeight: '600', color: 'var(--text-muted)', textAlign: 'right' }}>Actions</th>
                </tr>
              </thead>
              <tbody>
                {users.filter(u => u.role !== 'EMPLOYEE').map(u => (
                  <tr key={u.id} style={{ borderBottom: '1px solid var(--panel-border)' }}>
                    <td style={{ padding: '1rem', fontWeight: '500', color: 'var(--text-title)' }}>{u.fullName}</td>
                    <td style={{ padding: '1rem', color: '#64748b' }}>{u.email}</td>
                    <td style={{ padding: '1rem' }}><span className={`status-badge status-${u.role.toLowerCase()}`}>{u.role}</span></td>
                    <td style={{ padding: '1rem' }}>
                      <span style={{ padding: '2px 8px', borderRadius: '12px', fontSize: '0.75rem', fontWeight: 'bold', background: u.active ? '#dcfce7' : '#fee2e2', color: u.active ? '#166534' : '#991b1b' }}>
                        {u.active ? 'Active' : 'Inactive'}
                      </span>
                    </td>
                    <td style={{ padding: '1rem', textAlign: 'right' }}>
                      <button className="btn btn-secondary" style={{ padding: '4px 8px', fontSize: '0.75rem', marginRight: '8px' }} onClick={() => {
                        setEditingUser(u);
                        setUserForm({ fullName: u.fullName, email: u.email, password: '', role: u.role, active: u.active });
                        setShowUserModal(true);
                      }}>Edit</button>
                      {u.active && u.id !== user.id && (
                        <button className="btn btn-secondary" style={{ padding: '4px 8px', fontSize: '0.75rem', color: '#ef4444' }} onClick={() => {
                          if (window.confirm(`Deactivate user ${u.fullName}?`)) {
                            axios.delete(`/api/users/${u.id}`).then(() => fetchData()).catch(err => console.error(err));
                          }
                        }}>Deactivate</button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {showUserModal && (
        <div className="modal-overlay">
          <div className="modal-content" style={{ maxWidth: '500px' }}>
            <div className="modal-header">
              <h2>{editingUser ? 'Edit User' : 'Add New User'}</h2>
              <button className="close-btn" onClick={() => setShowUserModal(false)}>&times;</button>
            </div>
            <div className="modal-body">
              <div className="form-group">
                <label className="form-label">Full Name</label>
                <input type="text" className="form-control" value={userForm.fullName} onChange={(e) => setUserForm({...userForm, fullName: e.target.value})} />
              </div>
              <div className="form-group">
                <label className="form-label">Email</label>
                <input type="email" className="form-control" value={userForm.email} onChange={(e) => setUserForm({...userForm, email: e.target.value})} disabled={!!editingUser} />
              </div>
              <div className="form-group">
                <label className="form-label">Password {editingUser && '(Leave blank to keep current)'}</label>
                <input type="password" className="form-control" value={userForm.password} onChange={(e) => setUserForm({...userForm, password: e.target.value})} />
              </div>
              <div className="form-group">
                <label className="form-label">Role</label>
                <select className="form-control" value={userForm.role} onChange={(e) => setUserForm({...userForm, role: e.target.value})}>
                  <option value="REVIEWER">Recruiter</option>
                  <option value="ADMIN">HR Admin</option>
                </select>
              </div>
              {editingUser && (
                <div className="form-group" style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                  <input type="checkbox" checked={userForm.active} onChange={(e) => setUserForm({...userForm, active: e.target.checked})} id="activeCheck" />
                  <label htmlFor="activeCheck" style={{ margin: 0 }}>Active Account</label>
                </div>
              )}
            </div>
            <div className="modal-footer">
              <button className="btn btn-secondary" onClick={() => setShowUserModal(false)}>Cancel</button>
              <button className="btn btn-primary" onClick={() => {
                const req = editingUser ? axios.put(`/api/users/${editingUser.id}`, userForm) : axios.post('/api/users', userForm);
                req.then(() => {
                  fetchData();
                  setShowUserModal(false);
                }).catch(err => alert('Error saving user'));
              }}>Save User</button>
            </div>
          </div>
        </div>
      )}

    </main>
  );
}

export default AdminDashboard;
