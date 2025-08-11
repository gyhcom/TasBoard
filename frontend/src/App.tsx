import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { QueryClientProvider } from '@tanstack/react-query';
import { ReactQueryDevtools } from '@tanstack/react-query-devtools';
import { Toaster } from 'react-hot-toast';
import { queryClient, enableDevtools } from './lib/queryClient';
import { ProtectedRoute } from './routes/ProtectedRoute';
import { LoginForm } from './features/auth/LoginForm';
import { RegisterForm } from './features/auth/RegisterForm';
import { BoardList } from './features/boards/BoardList';

/**
 * 메인 앱 컴포넌트
 * - React Router로 페이지 라우팅
 * - React Query Provider 설정
 * - Toast 알림 시스템
 * - 개발 환경에서 React Query DevTools 활성화
 */
function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <Router>
        <div className="App">
          <Routes>
            {/* 인증이 필요 없는 라우트 */}
            <Route path="/login" element={<LoginForm />} />
            <Route path="/register" element={<RegisterForm />} />
            
            {/* 보호된 라우트 */}
            <Route 
              path="/" 
              element={
                <ProtectedRoute>
                  <BoardList />
                </ProtectedRoute>
              } 
            />
            
            {/* 기본 라우트 리다이렉트 */}
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
          
          {/* 전역 Toast 컴포넌트 */}
          <Toaster
            position="top-right"
            toastOptions={{
              duration: 4000,
              style: {
                background: '#363636',
                color: '#fff',
              },
              success: {
                style: {
                  background: '#10b981',
                },
              },
              error: {
                style: {
                  background: '#ef4444',
                },
              },
            }}
          />
        </div>
      </Router>
      
      {/* React Query DevTools (개발 환경에서만) */}
      {enableDevtools && <ReactQueryDevtools initialIsOpen={false} />}
    </QueryClientProvider>
  );
}

export default App;