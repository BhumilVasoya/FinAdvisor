import React from 'react';
import { MdDarkMode, MdLightMode } from 'react-icons/md';
import { useTheme } from '../context/ThemeContext';
import '../styles/components.css'; // Ensure we can add specific styles here or inline

const ThemeToggle = () => {
    const { theme, toggleTheme } = useTheme();

    return (
        <button
            onClick={toggleTheme}
            className="theme-toggle"
            aria-label={`Switch to ${theme === 'light' ? 'dark' : 'light'} mode`}
            title={`Switch to ${theme === 'light' ? 'dark' : 'light'} mode`}
        >
            <div className={`toggle-track ${theme}`}>
                <div className="toggle-thumb">
                    {theme === 'light' ? (
                        <MdLightMode className="toggle-icon sun" size={16} />
                    ) : (
                        <MdDarkMode className="toggle-icon moon" size={16} />
                    )}
                </div>
            </div>
            <style>{`
        .theme-toggle {
          background: none;
          border: none;
          cursor: pointer;
          padding: 0;
          margin-left: 1rem;
          outline: none;
        }

        .toggle-track {
          width: 50px;
          height: 26px;
          background-color: var(--border-color);
          border-radius: 30px;
          position: relative;
          transition: background-color 0.3s ease;
          display: flex;
          align-items: center;
          padding: 2px;
        }

        .toggle-track.dark {
          background-color: var(--primary-color);
        }

        .toggle-thumb {
          width: 22px;
          height: 22px;
          background-color: white;
          border-radius: 50%;
          position: absolute;
          left: 2px;
          transition: transform 0.3s cubic-bezier(0.4, 0.0, 0.2, 1);
          display: flex;
          align-items: center;
          justify-content: center;
          box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
        }

        .toggle-track.dark .toggle-thumb {
          transform: translateX(24px);
          background-color: var(--bg-color);
        }

        .toggle-icon {
          color: var(--warning-color);
          animation: fade-in 0.3s ease;
        }

        .toggle-icon.moon {
          color: var(--primary-color);
        }

        @keyframes fade-in {
          from { opacity: 0; transform: scale(0.5) rotate(-90deg); }
          to { opacity: 1; transform: scale(1) rotate(0); }
        }
      `}</style>
        </button>
    );
};

export default ThemeToggle;
