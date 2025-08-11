import { QueryClient } from '@tanstack/react-query';
import toast from 'react-hot-toast';

/**
 * React Query 클라이언트 설정
 * - 전역 에러 처리
 * - 캐시 설정 최적화
 * - 낙관적 업데이트를 위한 기본 설정
 */
export const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      // 5분간 캐시 유지
      staleTime: 1000 * 60 * 5,
      // 10분간 가비지 컬렉션 지연
      gcTime: 1000 * 60 * 10,
      // 윈도우 포커스시 자동 refetch 비활성화
      refetchOnWindowFocus: false,
      // 네트워크 재연결시 자동 refetch
      refetchOnReconnect: true,
      // 재시도 설정
      retry: (failureCount, error: any) => {
        // 4xx 에러는 재시도하지 않음
        if (error?.response?.status >= 400 && error?.response?.status < 500) {
          return false;
        }
        // 3회까지 재시도
        return failureCount < 3;
      },
    },
    mutations: {
      onError: (error: any) => {
        console.error('Mutation error:', error);
        // API 인터셉터에서 이미 처리하므로 추가 토스트는 표시하지 않음
      },
      onSuccess: () => {
        // 성공 처리는 각 컴포넌트에서 개별적으로 처리
      },
    },
  },
});

// React Query DevTools는 개발 환경에서만 활성화
export const enableDevtools = import.meta.env.MODE === 'development';