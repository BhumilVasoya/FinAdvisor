import React from 'react';
import '../styles/components.css';

export const Button = ({ children, variant = 'primary', loading, ...props }) => {
    return (
        <button className={`btn btn-${variant}`} disabled={loading} {...props}>
            {loading ? <div className="spinner" /> : children}
        </button>
    );
};

export const Input = ({ label, error, ...props }) => {
    return (
        <div className="input-group">
            {label && <label className="input-label">{label}</label>}
            <input className="input-field" {...props} />
            {error && <span className="input-error">{error}</span>}
        </div>
    );
};

export const Card = ({ title, children, className = '' }) => {
    return (
        <div className={`card ${className}`}>
            {title && (
                <div className="card-header">
                    <h3 className="card-title">{title}</h3>
                </div>
            )}
            <div className="card-content">{children}</div>
        </div>
    );
};
