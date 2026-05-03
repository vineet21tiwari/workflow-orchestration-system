import React, { useState } from 'react';
import { FaUsers, FaClock, FaFileAlt, FaChartLine, FaCogs, FaBell } from 'react-icons/fa'; // Import icons
import '../styles/sidebar.css';

const Sidebar = () => {
  const [isOpen, setIsOpen] = useState(false);

  return (
    <div className={`sidebar ${isOpen ? 'open' : ''}`}>
      <div className="sidebar-logo">
        <img src="images/logo.svg" alt="Logo" />
      </div>
      <button className="sidebar-toggle" onClick={() => setIsOpen(!isOpen)}>
        {isOpen ? '❌' : '☰'} {/* Hamburger icon */}
      </button>
      <ul className="sidebar-menu">
        <li><FaClock /> Attendance</li>
        <li><FaUsers /> Employees</li>
        <li><FaFileAlt /> Reports</li>
        <li><FaChartLine /> Analytics</li>
        <li><FaCogs /> Settings</li>
        <li><FaBell /> Notifications</li>
      </ul>
    </div>
  );
};

export default Sidebar;
