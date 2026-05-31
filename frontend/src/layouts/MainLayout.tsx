import React, { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import { 
  LayoutDashboard, 
  Lightbulb, 
  Users, 
  LogOut, 
  Menu, 
  X, 
  Sun, 
  Moon, 
  Terminal,
  ChevronRight
} from 'lucide-react';

interface MainLayoutProps {
  children: React.ReactNode;
}

export const MainLayout: React.FC<MainLayoutProps> = ({ children }) => {
  const { user, logout, isDeveloper, isManager, isAdmin } = useAuth();
  const { theme, toggleTheme } = useTheme();
  const location = useLocation();
  const navigate = useNavigate();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  const navigation = [
    { 
      name: 'Developer Dashboard', 
      href: `/dashboard/${user?.developerId || 1}`, 
      icon: LayoutDashboard,
      show: isDeveloper || isAdmin 
    },
    { 
      name: 'Recommendations', 
      href: '/recommendations', 
      icon: Lightbulb, 
      show: isDeveloper || isAdmin 
    },
    { 
      name: 'Manager Dashboard', 
      href: '/manager', 
      icon: Users, 
      show: isManager || isAdmin 
    },
  ];

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const activeClass = (path: string) => {
    return location.pathname === path 
      ? 'bg-indigo-500/10 text-indigo-500 dark:text-indigo-400 border-indigo-500/30' 
      : 'text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-dark-hover hover:text-slate-900 dark:hover:text-white border-transparent';
  };

  return (
    <div className="min-h-screen bg-slate-50 dark:bg-dark-bg bg-grid-pattern flex transition-colors duration-200">
      
      {/* Desktop Sidebar */}
      <aside className="hidden lg:flex flex-col w-64 glass-panel border-r border-slate-200 dark:border-dark-border m-4 mr-0 rounded-2xl p-4 shrink-0">
        {/* Brand header */}
        <div className="flex items-center gap-3 px-3 py-4 mb-6">
          <div className="p-2 bg-indigo-500 rounded-xl text-white shadow-lg shadow-indigo-500/30">
            <Terminal className="w-5 h-5" />
          </div>
          <span className="font-display font-bold text-lg text-slate-800 dark:text-white tracking-tight">
            DevInsights
          </span>
        </div>

        {/* Navigation list */}
        <nav className="flex-1 space-y-1.5">
          {navigation.filter(item => item.show).map((item) => {
            const Icon = item.icon;
            return (
              <Link
                key={item.name}
                to={item.href}
                className={`flex items-center justify-between px-3.5 py-3 text-sm font-semibold rounded-xl border transition-all duration-150 group ${activeClass(item.href)}`}
              >
                <div className="flex items-center gap-3">
                  <Icon className="w-4.5 h-4.5" />
                  {item.name}
                </div>
                <ChevronRight className="w-4 h-4 opacity-0 group-hover:opacity-100 transition-opacity duration-150" />
              </Link>
            );
          })}
        </nav>

        {/* User Card & Footer */}
        <div className="border-t border-slate-200 dark:border-dark-border pt-4 mt-auto">
          {/* Theme switcher */}
          <button
            onClick={toggleTheme}
            className="flex items-center gap-3 w-full px-3.5 py-3 text-sm font-semibold text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-dark-hover rounded-xl mb-3"
          >
            {theme === 'dark' ? <Sun className="w-4.5 h-4.5 text-amber-500" /> : <Moon className="w-4.5 h-4.5" />}
            Toggle Theme
          </button>

          {/* User badge */}
          <div className="flex items-center gap-3 px-3 py-2.5 mb-2 bg-slate-100/50 dark:bg-dark-card/30 rounded-xl border border-slate-200/50 dark:border-dark-border/50">
            <div className="w-9 h-9 rounded-lg bg-indigo-500 flex items-center justify-center font-bold text-white text-sm uppercase">
              {user?.username.substring(0, 2)}
            </div>
            <div className="min-w-0 flex-1">
              <p className="text-xs font-bold text-slate-800 dark:text-white truncate">
                {user?.username}
              </p>
              <p className="text-[10px] text-slate-500 dark:text-slate-400 font-semibold truncate capitalize">
                {user?.role.toLowerCase()}
              </p>
            </div>
          </div>

          <button
            onClick={handleLogout}
            className="flex items-center gap-3 w-full px-3.5 py-3 text-sm font-semibold text-rose-500 hover:bg-rose-500/10 rounded-xl transition-colors duration-150"
          >
            <LogOut className="w-4.5 h-4.5" />
            Logout
          </button>
        </div>
      </aside>

      {/* Main Content Area */}
      <div className="flex-1 flex flex-col min-w-0">
        
        {/* Mobile Header */}
        <header className="lg:hidden flex items-center justify-between px-6 py-4 glass-panel border-b border-slate-200 dark:border-dark-border bg-white dark:bg-dark-card">
          <div className="flex items-center gap-3">
            <div className="p-1.5 bg-indigo-500 rounded-lg text-white">
              <Terminal className="w-4 h-4" />
            </div>
            <span className="font-display font-bold text-base text-slate-800 dark:text-white">
              DevInsights
            </span>
          </div>

          <div className="flex items-center gap-3">
            <button
              onClick={toggleTheme}
              className="p-2 text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-dark-hover rounded-xl"
            >
              {theme === 'dark' ? <Sun className="w-4.5 h-4.5 text-amber-500" /> : <Moon className="w-4.5 h-4.5" />}
            </button>
            <button
              onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
              className="p-2 text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-dark-hover rounded-xl"
            >
              {mobileMenuOpen ? <X className="w-5 h-5" /> : <Menu className="w-5 h-5" />}
            </button>
          </div>
        </header>

        {/* Mobile Sidebar overlay */}
        {mobileMenuOpen && (
          <div className="lg:hidden fixed inset-0 z-50 flex">
            {/* Backdrop */}
            <div className="fixed inset-0 bg-slate-900/40 backdrop-blur-sm" onClick={() => setMobileMenuOpen(false)} />
            
            <div className="relative flex flex-col w-72 max-w-xs bg-white dark:bg-dark-card border-r border-slate-200 dark:border-dark-border p-4 h-full z-50">
              <div className="flex items-center justify-between mb-6 px-2">
                <span className="font-display font-bold text-lg text-slate-800 dark:text-white">
                  DevInsights
                </span>
                <button
                  onClick={() => setMobileMenuOpen(false)}
                  className="p-1.5 text-slate-500 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-dark-hover rounded-lg"
                >
                  <X className="w-5 h-5" />
                </button>
              </div>

              <nav className="space-y-1">
                {navigation.filter(item => item.show).map((item) => {
                  const Icon = item.icon;
                  return (
                    <Link
                      key={item.name}
                      to={item.href}
                      onClick={() => setMobileMenuOpen(false)}
                      className={`flex items-center gap-3 px-3 py-3 text-sm font-semibold rounded-xl border ${activeClass(item.href)}`}
                    >
                      <Icon className="w-4.5 h-4.5" />
                      {item.name}
                    </Link>
                  );
                })}
              </nav>

              <div className="mt-auto border-t border-slate-200 dark:border-dark-border pt-4">
                <button
                  onClick={handleLogout}
                  className="flex items-center gap-3 w-full px-3 py-3 text-sm font-semibold text-rose-500 hover:bg-rose-500/10 rounded-xl"
                >
                  <LogOut className="w-4.5 h-4.5" />
                  Logout
                </button>
              </div>
            </div>
          </div>
        )}

        {/* Dashboard Main container */}
        <main className="flex-1 p-6 lg:p-8 overflow-y-auto">
          {children}
        </main>
      </div>

    </div>
  );
};
