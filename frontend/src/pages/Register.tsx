import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';
import { Terminal, Lock, User, Mail, Shield, AlertCircle } from 'lucide-react';
import { motion } from 'framer-motion';

export const Register: React.FC = () => {
  const [username, setUsername] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState('DEVELOPER');
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!username || !email || !password || !role) {
      setError('Please fill in all fields');
      return;
    }

    setError(null);
    setLoading(true);

    try {
      const response = await api.post('/api/auth/register', {
        username,
        email,
        password,
        role,
      });
      login(response.data);
      if (response.data.role === 'MANAGER') {
        navigate('/manager');
      } else {
        navigate(`/dashboard/${response.data.developerId || 1}`);
      }
    } catch (err: any) {
      const msg = err.response?.data?.message || 'Registration failed. Check details.';
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-900 dark:bg-dark-bg bg-grid-pattern flex items-center justify-center p-6 relative overflow-hidden">
      {/* Glow balls */}
      <div className="absolute top-1/4 left-1/4 w-96 h-96 bg-indigo-500/10 rounded-full blur-3xl animate-pulse-slow" />
      <div className="absolute bottom-1/4 right-1/4 w-96 h-96 bg-blue-500/10 rounded-full blur-3xl animate-pulse-slow" />

      <motion.div
        initial={{ opacity: 0, scale: 0.95 }}
        animate={{ opacity: 1, scale: 1 }}
        transition={{ duration: 0.4 }}
        className="w-full max-w-md z-10"
      >
        <div className="flex justify-center items-center gap-3 mb-8">
          <div className="p-3 bg-indigo-500 rounded-2xl text-white shadow-xl shadow-indigo-500/30">
            <Terminal className="w-6 h-6" />
          </div>
          <span className="font-display font-extrabold text-2xl text-white tracking-tight">
            DevInsights
          </span>
        </div>

        <div className="glass-panel dark:bg-dark-card/80 border-slate-700/30 dark:border-dark-border rounded-3xl p-8 backdrop-blur-xl shadow-glass-dark">
          <div className="mb-6">
            <h2 className="text-xl font-bold font-display text-white">Create Account</h2>
            <p className="text-sm text-slate-400 mt-1">Get started with the developer productivity platform.</p>
          </div>

          {error && (
            <div className="flex items-center gap-3 bg-rose-500/10 border border-rose-500/20 rounded-xl p-3.5 mb-5 text-rose-400 text-sm">
              <AlertCircle className="w-5 h-5 shrink-0" />
              <span>{error}</span>
            </div>
          )}

          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label className="block text-xs font-bold text-slate-400 uppercase tracking-wider mb-2">Username</label>
              <div className="relative">
                <span className="absolute inset-y-0 left-0 flex items-center pl-3.5 text-slate-500">
                  <User className="w-4 h-4" />
                </span>
                <input
                  type="text"
                  required
                  placeholder="Choose a username"
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  className="w-full bg-slate-800/40 border border-slate-700/50 focus:border-indigo-500 text-white rounded-xl py-3 pl-10 pr-4 outline-none transition-colors duration-200 placeholder-slate-500 text-sm"
                />
              </div>
            </div>

            <div>
              <label className="block text-xs font-bold text-slate-400 uppercase tracking-wider mb-2">Email Address</label>
              <div className="relative">
                <span className="absolute inset-y-0 left-0 flex items-center pl-3.5 text-slate-500">
                  <Mail className="w-4 h-4" />
                </span>
                <input
                  type="email"
                  required
                  placeholder="Enter your email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  className="w-full bg-slate-800/40 border border-slate-700/50 focus:border-indigo-500 text-white rounded-xl py-3 pl-10 pr-4 outline-none transition-colors duration-200 placeholder-slate-500 text-sm"
                />
              </div>
            </div>

            <div>
              <label className="block text-xs font-bold text-slate-400 uppercase tracking-wider mb-2">Password</label>
              <div className="relative">
                <span className="absolute inset-y-0 left-0 flex items-center pl-3.5 text-slate-500">
                  <Lock className="w-4 h-4" />
                </span>
                <input
                  type="password"
                  required
                  placeholder="Choose a password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  className="w-full bg-slate-800/40 border border-slate-700/50 focus:border-indigo-500 text-white rounded-xl py-3 pl-10 pr-4 outline-none transition-colors duration-200 placeholder-slate-500 text-sm"
                />
              </div>
            </div>

            <div>
              <label className="block text-xs font-bold text-slate-400 uppercase tracking-wider mb-2">Platform Role</label>
              <div className="relative">
                <span className="absolute inset-y-0 left-0 flex items-center pl-3.5 text-slate-500">
                  <Shield className="w-4 h-4" />
                </span>
                <select
                  value={role}
                  onChange={(e) => setRole(e.target.value)}
                  className="w-full bg-slate-800 border border-slate-700 focus:border-indigo-500 text-white rounded-xl py-3 pl-10 pr-4 outline-none transition-colors duration-200 text-sm appearance-none"
                >
                  <option value="DEVELOPER">Developer Profile</option>
                  <option value="MANAGER">Engineering Manager</option>
                </select>
              </div>
            </div>

            <button
              type="submit"
              disabled={loading}
              className="w-full py-3.5 bg-indigo-600 hover:bg-indigo-500 active:bg-indigo-700 text-white rounded-xl font-bold text-sm tracking-wide shadow-lg shadow-indigo-600/20 active:translate-y-0.5 hover:-translate-y-0.5 transition-all duration-150 flex items-center justify-center disabled:opacity-50 disabled:pointer-events-none"
            >
              {loading ? (
                <div className="w-5 h-5 border-2 border-white border-t-transparent rounded-full animate-spin" />
              ) : (
                'Create Account'
              )}
            </button>
          </form>

          <div className="mt-6 text-center text-sm border-t border-slate-800 pt-5">
            <span className="text-slate-400">Already registered?</span>{' '}
            <Link to="/login" className="text-indigo-400 font-bold hover:text-indigo-300">
              Sign in
            </Link>
          </div>
        </div>
      </motion.div>
    </div>
  );
};
