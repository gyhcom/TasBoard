import axios from 'axios';
import toast from 'react-hot-toast';

/**
 * Axios 인스턴스 설정
 * - 환경변수에서 baseURL 읽어옴
 * - JWT 토큰 자동 첨부
 * - 에러 처리 인터셉터
 */
const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  headers: {
    'Content-Type': 'application/json',
  },
});

// 토큰 관리 유틸리티
export const tokenStorage = {
  get: () => localStorage.getItem('accessToken'),
  set: (token: string) => localStorage.setItem('accessToken', token),
  remove: () => localStorage.removeItem('accessToken'),
};

// 요청 인터셉터: JWT 토큰 자동 첨부
api.interceptors.request.use(
  (config) => {
    const token = tokenStorage.get();
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// 응답 인터셉터: 에러 처리
api.interceptors.response.use(
  (response) => response,
  (error) => {
    console.error('API Error:', error);
    
    // 401 에러시 토큰 제거 및 로그인 페이지로 리다이렉트
    if (error.response?.status === 401) {
      tokenStorage.remove();
      window.location.href = '/login';
      toast.error('로그인이 만료되었습니다. 다시 로그인해주세요.');
    } else if (error.response?.status >= 500) {
      toast.error('서버 오류가 발생했습니다. 잠시 후 다시 시도해주세요.');
    } else if (error.response?.data?.error) {
      toast.error(error.response.data.error);
    }
    
    return Promise.reject(error);
  }
);

export default api;