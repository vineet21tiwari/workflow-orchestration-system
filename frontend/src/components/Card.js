import React from 'react';
import '../styles/cards.css';

const Card = ({ title, count, status, updateDate, logo }) => {
  return (
    <div className="card">
      <div className="card-title">
        <img src={logo} alt="Icon" />
        {title}
      </div>
      <div className="card-content">
        <h2>{count}</h2>
      </div>
      <div className={`card-status ${status < 0 ? 'negative' : ''}`}>
        <span className="status-icon">{status >= 0 ? '▲' : '▼'}</span>
        {status}%
      </div>
      <div className="card-divider"></div> {/* Divider line */}
      <div className="update-date">
        Update: {updateDate}
      </div>
    </div>
  );
};

export default Card;
