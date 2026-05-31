import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { ProtectedRoute } from './ProtectedRoute';
import { MainLayout } from '../layouts/MainLayout';

// Pages
import { Login } from '../pages/Login';
import { Register } from '../pages/Register';
import { DeveloperDashboard } from '../pages/DeveloperDashboard';
import { RecommendationsPage } from '../pages/RecommendationsPage';
import { ManagerDashboard } from '../pages/ManagerDashboard';

export const AppRoutes: React.FC = () => {
  const { isAuthenticated, user } = useAuth();

  return (
    <Routes>
      {/* Public Auth routes */}
      <Route 
        path="/login" 
        element={isAuthenticated ? <Navigate to={user?.role === 'MANAGER' ? '/manager' : `/dashboard/${user?.developerId || 1}`} replace /> : <Login />} 
      />
      <Route 
        path="/register" 
        element={isAuthenticated ? <Navigate to={user?.role === 'MANAGER' ? '/manager' : `/dashboard/${user?.developerId || 1}`} replace /> : <Register />} 
      />

      {/* Protected Developer Routes */}
      <Route
        path="/dashboard/:developerId"
        element={
          <ProtectedRoute allowedRoles={['DEVELOPER', 'ADMIN']}>
            <MainLayout>
              <DeveloperDashboard />
            </MainLayout>
          </ProtectedRoute>
        }
      />
      <Route
        path="/recommendations"
        element={
          <ProtectedRoute allowedRoles={['DEVELOPER', 'ADMIN']}>
            <MainLayout>
              <RecommendationsPage />
            </MainLayout>
          </ProtectedRoute>
        }
      />

      {/* Protected Manager Routes */}
      <Route
        path="/manager"
        element={
          <ProtectedRoute allowedRoles={['MANAGER', 'ADMIN']}>
            <MainLayout>
              <ManagerDashboard />
            </MainLayout>
          </ProtectedRoute>
        }
      />

      {/* Fallback routes */}
      <Route
        path="*"
        element={
          isAuthenticated ? (
            user?.role === 'MANAGER' ? (
              <Navigate to="/manager" replace />
            ) : (
              <Navigate to={`/dashboard/${user?.developerId || 1}`} replace />
            )
          ) : (
            <Navigate to="/login" replace />
          )
        }
      />
    </Routes>
  );
};
