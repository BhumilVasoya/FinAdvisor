import React from 'react';
import '../styles/pages.css';

const PlaceholderPage = ({ title }) => {
  return (
    <div className="page-wrap">
      <h1 className="page-title">{title}</h1>
      <div className="card">
        <div className="card-content">
          <p style={{ color: 'var(--text-secondary)' }}>
            This screen is present in your project; its full UI can be restored next.
          </p>
        </div>
      </div>
    </div>
  );
};

export default PlaceholderPage;

