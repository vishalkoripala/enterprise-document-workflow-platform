import React, { useState, useEffect, useRef } from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import axios from 'axios';
import { LayoutDashboard, FileText, Bell, LogOut, ShieldAlert, Award, FileUp, Briefcase, FileCheck, Users } from 'lucide-react';

function Navbar({ user, onLogout }) {
  const [notifications, setNotifications] = useState([]);
  const [unreadCount, setUnreadCount] = useState(0);
  const [showDropdown, setShowDropdown] = useState(false);
  const dropdownRef = useRef(null);
  const navigate = useNavigate();

  const fetchNotifications = () => {
    axios.get('/api/notifications')
      .then(res => {
        setNotifications(res.data);
      })
      .catch(err => console.error(err));

    axios.get('/api/notifications/unread-count')
      .then(res => {
        setUnreadCount(res.data.count);
      })
      .catch(err => console.error(err));
  };

  // Poll notifications every 5 seconds
  useEffect(() => {
    fetchNotifications();
    const interval = setInterval(fetchNotifications, 5000);
    return () => clearInterval(interval);
  }, []);

  // Close dropdown on click outside
  useEffect(() => {
    const handleClickOutside = (e) => {
      if (dropdownRef.current && !dropdownRef.current.contains(e.target)) {
        setShowDropdown(false);
      }
    };
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  const handleMarkAsRead = (id, e) => {
    e.stopPropagation();
    axios.post(`/api/notifications/${id}/read`)
      .then(() => {
        fetchNotifications();
      });
  };

  const handleMarkAllRead = () => {
    axios.post('/api/notifications/read-all')
      .then(() => {
        fetchNotifications();
      });
  };

  const handleNotificationClick = (notification) => {
    setShowDropdown(false);
    // If it has document context, let's extract document ID from message/title if possible, or just navigate to dashboard
    // Our notifications title is "Document Uploaded" or "AI Classified", etc. 
    // We can just go to the dashboard to let them find it, or if we want to be fancy, parse doc details.
    navigate('/dashboard');
  };

  const formatTime = (timeString) => {
    const date = new Date(timeString);
    return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }) + ' - ' + date.toLocaleDateString();
  };

  return (
    <aside className="sidebar">
      <div className="sidebar-logo">
        <ShieldAlert size={26} />
        <span>Workflow AI</span>
      </div>

      <nav className="sidebar-menu">
        <NavLink to="/dashboard" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>
          <LayoutDashboard size={20} />
          <span>Dashboard</span>
        </NavLink>
        {user.role !== 'EMPLOYEE' && (
          <NavLink to="/ai-dashboard" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>
            <Award size={20} />
            <span>AI Dashboard</span>
          </NavLink>
        )}
        {user.role !== 'REVIEWER' && (
          <NavLink to="/jobs" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>
            <Briefcase size={20} />
            <span>Job Portal</span>
          </NavLink>
        )}

        {user.role === 'ADMIN' && (
          <>
            <NavLink to="/hr-dashboard" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>
              <FileCheck size={20} />
              <span>HR Dashboard</span>
            </NavLink>
            <NavLink to="/user-management" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>
              <Users size={20} />
              <span>User Management</span>
            </NavLink>
          </>
        )}
        {user.role === 'EMPLOYEE' && (
          <NavLink to="/my-applications" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>
            <FileCheck size={20} />
            <span>My Applications</span>
          </NavLink>
        )}
      </nav>

      {/* Notification Bell Dropdown in Sidebar */}
      <div style={{ position: 'relative', marginBottom: '24px' }} ref={dropdownRef}>
        <button className="sidebar-link" onClick={() => setShowDropdown(!showDropdown)} style={{ background: 'none', border: 'none', width: '100%', textAlign: 'left' }}>
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', width: '100%' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
              <Bell size={20} />
              <span>Notifications</span>
            </div>
            {unreadCount > 0 && <span className="notification-badge" style={{ position: 'static', boxShadow: 'none' }}>{unreadCount}</span>}
          </div>
        </button>

        {showDropdown && (
          <div className="notification-dropdown" style={{ left: '0', bottom: '50px', top: 'auto', right: 'auto' }}>
            <div className="dropdown-header">
              <span className="dropdown-title">Recent Alerts</span>
              {unreadCount > 0 && (
                <button className="dropdown-clear" onClick={handleMarkAllRead}>
                  Mark all read
                </button>
              )}
            </div>

            <ul className="dropdown-list">
              {notifications.length === 0 ? (
                <div className="dropdown-empty">No notifications found</div>
              ) : (
                notifications.map(n => (
                  <li 
                    key={n.id} 
                    className={`dropdown-item ${!n.read ? 'unread' : ''}`}
                    onClick={() => handleNotificationClick(n)}
                  >
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                      <span className="item-title">{n.title}</span>
                      {!n.read && (
                        <button 
                          onClick={(e) => handleMarkAsRead(n.id, e)}
                          style={{ background: 'none', border: 'none', color: '#6366f1', fontSize: '0.7rem', cursor: 'pointer', fontWeight: 'bold' }}
                        >
                          Dismiss
                        </button>
                      )}
                    </div>
                    <p className="item-message">{n.message}</p>
                    <span className="item-time">{formatTime(n.createdAt)}</span>
                  </li>
                ))
              )}
            </ul>
          </div>
        )}
      </div>

      <div className="sidebar-user">
        <div className="user-avatar">
          {user.fullName.substring(0, 2).toUpperCase()}
        </div>
        <div className="user-details">
          <span className="user-name">{user.fullName}</span>
          <span className="user-role">{user.role}</span>
        </div>
        <button onClick={onLogout} style={{ background: 'none', border: 'none', color: '#64748b', cursor: 'pointer', marginLeft: 'auto', display: 'flex', alignItems: 'center' }} title="Log Out">
          <LogOut size={20} />
        </button>
      </div>
    </aside>
  );
}

export default Navbar;
