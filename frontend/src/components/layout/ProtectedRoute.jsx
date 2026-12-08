import React from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { LoadingSpinner } from '../common/UiComponents';

export function ProtectedRoute({ allowedRoles, children }) {
  const { user, loading } = useAuth();

  if (loading) {
    return <LoadingSpinner label="Verifying session..." />;
  }
  if (!user) {
    return <Navigate to="/login" replace />;
  }
  if (allowedRoles && !allowedRoles.includes(user.role)) {
    const home =
      user.role === 'ADMIN'
        ? '/admin/dashboard'
        : user.role === 'HOSPITAL'
        ? '/hospital/dashboard'
        : '/donor/dashboard';
    return <Navigate to={home} replace />;
  }
  return children;
}
