import React, { useState } from "react";
import { FiBell } from "react-icons/fi";
import { useNavigate } from "react-router-dom";
import "../styles/navbar.css";

const Navbar = () => {
  const [isDropdownOpen, setIsDropdownOpen] = useState(false);
  const navigate = useNavigate();

  const handleLogout = () => {
    localStorage.removeItem("token");
    navigate("/login");
  };

  return (
    <div className="navbar-container">
      <h1 className="navbar-title">Hello, Sourabh 👋</h1>
      <div className="navbar-right">
        <FiBell className="bell-icon" />
        <div className="profile-section" onClick={() => setIsDropdownOpen(!isDropdownOpen)}>
          <img src="images/user.png" alt="User" className="profile-pic" />
          <span className="profile-name">Sourabh</span>
          <span className="profile-role">Admin</span>
          {isDropdownOpen && (
            <div className="dropdown-menu">
              <ul>
                <li onClick={() => navigate("/profile")}>My Profile</li>
                <li onClick={() => navigate("/settings")}>Settings</li>
                <li onClick={handleLogout}>Logout</li>
              </ul>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default Navbar;
