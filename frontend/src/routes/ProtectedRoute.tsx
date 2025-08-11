import React from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { tokenStorage } from '../lib/api';

interface ProtectedRouteProps {
  children: React.ReactNode;
}

/**
 * 보호된 라우트 컴포넌트
 * - JWT 토큰 존재 여부로 인증 확인
 * - 미인증시 로그인 페이지로 리다이렉트
 */
export const ProtectedRoute: React.FC<ProtectedRouteProps> = ({ children }) => {
  const token = tokenStorage.get();
  const location = useLocation();

  if (!token) {
    // 현재 경로를 state에 저장하여 로그인 후 돌아올 수 있도록 함
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  return <>{children}</>;
};