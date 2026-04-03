import React, { useEffect, useRef, useState } from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import {
  MdDashboard,
  MdAttachMoney,
  MdMoneyOff,
  MdPieChart,
  MdBarChart,
  MdChat,
  MdPerson,
  MdExitToApp,
  MdUpload,
  MdInsights,
  MdAccountBalance,
  MdMenu,
  MdClose
} from 'react-icons/md';
import ThemeToggle from './ThemeToggle';
import '../styles/layout.css';

const navSections = [
  {
    title: 'Overview',
    links: [{ to: '/', icon: <MdDashboard size={20} />, label: 'Dashboard' }],
  },
  {
    title: 'Track',
    links: [
      { to: '/incomes', icon: <MdAttachMoney size={20} />, label: 'Incomes' },
      { to: '/expenses', icon: <MdMoneyOff size={20} />, label: 'Expenses' },
      { to: '/budget', icon: <MdPieChart size={20} />, label: 'Budget' },
      { to: '/reports', icon: <MdBarChart size={20} />, label: 'Reports' },
    ],
  },
  {
    title: 'AI & Data',
    links: [
      { to: '/insights', icon: <MdInsights size={20} />, label: 'AI Insights' },
      { to: '/chat', icon: <MdChat size={20} />, label: 'AI Advisor' },
      { to: '/upload', icon: <MdUpload size={20} />, label: 'Upload' },
    ],
  },
  {
    title: 'Account',
    links: [{ to: '/profile', icon: <MdPerson size={20} />, label: 'Profile' }],
  },
];

const Sidebar = ({ isOpen, onClose }) => {
  const { logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <>
      <div className={`sidebar-overlay ${isOpen ? 'open' : ''}`} onClick={onClose} aria-hidden="true" />
      <aside className={`sidebar ${isOpen ? 'open' : ''}`}>
        <div className="sidebar-header-mobile">
          <div className="sidebar-logo">
            <div className="sidebar-logo-icon" aria-hidden>
              <MdAccountBalance size={20} />
            </div>
            <span>FinAdvisor</span>
          </div>
          <button className="close-sidebar-btn" onClick={onClose}>
            <MdClose size={24} />
          </button>
        </div>

        {/* Desktop Logo (hidden in mobile if using header above, or shared) */}
        <div className="sidebar-logo desktop-logo">
          <div className="sidebar-logo-icon" aria-hidden>
            <MdAccountBalance size={20} />
          </div>
          <span>FinAdvisor</span>
        </div>

        <nav>
          {navSections.map((section) => (
            <div key={section.title} className="nav-section">
              <div className="nav-section-title">{section.title}</div>
              <ul className="nav-links">
                {section.links.map((link) => (
                  <li key={link.to}>
                    <NavLink
                      to={link.to}
                      onClick={onClose} // Close on nav click (mobile)
                      className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}
                    >
                      {link.icon}
                      <span>{link.label}</span>
                    </NavLink>
                  </li>
                ))}
              </ul>
            </div>
          ))}
        </nav>

        <div className="sidebar-footer">
          <button type="button" className="nav-item nav-item-logout" onClick={handleLogout}>
            <MdExitToApp size={20} />
            <span>Logout</span>
          </button>
        </div>
      </aside>
    </>
  );
};

const Navbar = ({ user, onProfile, onLogout, onToggleSidebar }) => {
  const [dropdownOpen, setDropdownOpen] = useState(false);
  const dropdownRef = useRef(null);

  useEffect(() => {
    const handleClickOutside = (e) => {
      if (dropdownRef.current && !dropdownRef.current.contains(e.target)) {
        setDropdownOpen(false);
      }
    };
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <div className="navbar-left">
          <button className="menu-btn" onClick={onToggleSidebar} aria-label="Toggle Menu">
            <MdMenu size={26} />
          </button>
        </div>

        <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
          <ThemeToggle />
          <span className="user-menu-welcome">Welcome, {user?.name || 'User'}</span>
          <button
            type="button"
            className="user-avatar-btn"
            onClick={() => setDropdownOpen((o) => !o)}
            aria-haspopup="true"
            aria-expanded={dropdownOpen}
            aria-label="Open profile menu"
          >
            <div className="user-avatar">
              {(user?.name || 'U').charAt(0).toUpperCase()}
            </div>
          </button>

          {dropdownOpen && (
            <div className="profile-dropdown">
              <button type="button" className="profile-dropdown-item" onClick={onProfile}>
                <MdPerson size={20} />
                Profile
              </button>
              <button
                type="button"
                className="profile-dropdown-item profile-dropdown-item-logout"
                onClick={onLogout}
              >
                <MdExitToApp size={20} />
                Logout
              </button>
            </div>
          )}
        </div>
      </div>
    </header>
  );
};

const Layout = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [sidebarOpen, setSidebarOpen] = useState(false);

  return (
    <div className="app-layout">
      <Sidebar isOpen={sidebarOpen} onClose={() => setSidebarOpen(false)} />
      <Navbar
        user={user}
        onProfile={() => navigate('/profile')}
        onLogout={() => {
          logout();
          navigate('/login');
        }}
        onToggleSidebar={() => setSidebarOpen((prev) => !prev)}
      />
      <main className="main-content">
        <div className="main-content-inner">
          <Outlet />
        </div>
      </main>
    </div>
  );
};

export default Layout;

