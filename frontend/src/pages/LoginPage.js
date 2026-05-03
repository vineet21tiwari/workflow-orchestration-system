import React, { useState } from "react";
import "../styles/login.css";
import { Helmet } from "react-helmet";
import { useNavigate } from "react-router-dom";
import { login } from "../services/Api";

export default function LoginPage() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [role, setRole] = useState("Admin"); // Admin is default role
  const [error, setError] = useState(null);
  const navigate = useNavigate();

  const handleLogin = async (e) => {
    e.preventDefault();
    try {
      const data = await login(email, password); // Call login API
      localStorage.setItem('token', data.token); // Store the token in localStorage
      localStorage.setItem('role', role); // Store the role for reference

      navigate("/dashboard"); // Redirect to dashboard
    } catch (error) {
      setError("Login failed. Please check your credentials.");
    }
  };

  return (
    <div className="login-container">
      <Helmet>
        <title>Login - Access Your Account | RosterMechanic</title>
        <meta
          name="description"
          content="Welcome to RosterMechanic. Please login here to access your admin or employee account."
        />
      </Helmet>

      {/* Left side with image */}
      <div className="login-image">
        <img src="images/img_rectangle.svg" alt="Login Image" />
      </div>

      {/* Right side with form */}
      <div className="login-form">
        <img src="images/Group 53.svg" alt="Logo" className="login-logo" />

        {/* Role Selection */}
        <div className="login-buttons">
          <button
            className={`role-button ${role === "Admin" ? "active" : ""}`}
            onClick={() => setRole("Admin")}
          >
            Admin
          </button>
          <button
            className={`role-button ${role === "Employee" ? "active" : ""}`}
            onClick={() => setRole("Employee")}
          >
            Employee
          </button>
        </div>

        <h1 className="welcome-text">Welcome 👋</h1>
        <p className="subtext">Please login here</p>

        {/* Form */}
        <form onSubmit={handleLogin}>
          <div className="input-container">
            <input
              type="email"
              id="email"
              placeholder=" "
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="input-field"
              required
            />
            <label htmlFor="email" className="floating-label">Email Address</label>
          </div>

          <div className="input-container">
            <input
              type="password"
              id="password"
              placeholder=" "
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className="input-field"
              required
            />
            <label htmlFor="password" className="floating-label">Password</label>
          </div>

          {/* Error message */}
          {error && <p style={{ color: "red" }}>{error}</p>}

          {/* Remember Me and Forgot Password */}
          <div className="form-footer">
            <label className="remember-me">
              <input type="checkbox" />
              Remember Me
            </label>
            <a href="#" className="forgot-password">Forgot Password?</a>
          </div>

          <button type="submit" className="login-button">Login</button>
        </form>

        <div className="or-container">
          <hr className="line" />
          <span className="or-text">OR</span>
          <hr className="line" />
        </div>

        <div className="social-icons">
          <img src="images/google-icon.svg" alt="Google" />
          <img src="images/facebook-icon.svg" alt="Facebook" />
          <img src="images/linkedin-icon.svg" alt="LinkedIn" />
        </div>
      </div>
    </div>
  );
}
