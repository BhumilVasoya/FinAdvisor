import React, { useState } from 'react';
import toast from 'react-hot-toast';
import { User, Lock, AtSign, KeyRound } from 'lucide-react';
import { Button, Input } from '../components/UI';
import { useAuth } from '../context/AuthContext';
import { userApi } from '../api/user';
import '../styles/pages.css';

const Profile = () => {
  const { user, setUser } = useAuth();
  const [name, setName] = useState(user?.name || '');
  const [saving, setSaving] = useState(false);

  const [currentPassword, setCurrentPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [changing, setChanging] = useState(false);

  return (
    <div className="profile-page">
      <div className="profile-page-header">
        <h1 className="page-title">My Profile</h1>
        <p className="profile-page-desc">Manage your account details and security settings</p>
      </div>

      <div className="profile-cards-grid">

        {/* ── Profile Details Card ── */}
        <div className="profile-card">
          <div className="profile-card-header blue">
            <div className="profile-card-icon">
              <User size={20} />
            </div>
            <div>
              <h2 className="profile-card-title">Profile Details</h2>
              <p className="profile-card-subtitle">Update your public information</p>
            </div>
          </div>

          <div className="profile-card-body">
            <div className="profile-field-group">
              <label className="profile-label">
                <AtSign size={14} className="label-icon" /> Email Address
              </label>
              <Input value={user?.email || ''} disabled />
              <p className="profile-hint">Email is tied to your account and can't be changed.</p>
            </div>

            <div className="profile-field-group">
              <label className="profile-label">
                <User size={14} className="label-icon" /> Full Name
              </label>
              <Input
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder="Your full name"
              />
            </div>

            <div className="form-actions">
              <Button
                loading={saving}
                className="btn-profile-save blue-btn"
                onClick={async () => {
                  setSaving(true);
                  try {
                    await userApi.updateProfile({ name });
                    setUser((u) => ({ ...u, name }));
                    toast.success('Profile updated');
                  } catch (err) {
                    toast.error(err?.response?.data?.message || 'Update failed');
                  } finally {
                    setSaving(false);
                  }
                }}
              >
                Save Changes
              </Button>
            </div>
          </div>
        </div>

        {/* ── Security Card ── */}
        <div className="profile-card">
          <div className="profile-card-header purple">
            <div className="profile-card-icon">
              <Lock size={20} />
            </div>
            <div>
              <h2 className="profile-card-title">Security</h2>
              <p className="profile-card-subtitle">Keep your account safe</p>
            </div>
          </div>

          <div className="profile-card-body">
            <div className="profile-field-group">
              <label className="profile-label">
                <KeyRound size={14} className="label-icon" /> Current Password
              </label>
              <Input
                type="password"
                value={currentPassword}
                onChange={(e) => setCurrentPassword(e.target.value)}
                placeholder="••••••••"
              />
            </div>

            <div className="profile-field-group">
              <label className="profile-label">
                <KeyRound size={14} className="label-icon" /> New Password
              </label>
              <Input
                type="password"
                value={newPassword}
                onChange={(e) => setNewPassword(e.target.value)}
                placeholder="••••••••"
              />
            </div>

            <div className="form-actions">
              <Button
                loading={changing}
                className="btn-profile-save purple-btn"
                onClick={async () => {
                  setChanging(true);
                  try {
                    await userApi.changePassword({ currentPassword, newPassword });
                    toast.success('Password changed');
                    setCurrentPassword('');
                    setNewPassword('');
                  } catch (err) {
                    toast.error(err?.response?.data?.message || 'Change failed');
                  } finally {
                    setChanging(false);
                  }
                }}
              >
                Update Password
              </Button>
            </div>
          </div>
        </div>

      </div>
    </div>
  );
};

export default Profile;
