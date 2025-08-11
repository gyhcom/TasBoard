import React from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useMutation } from '@tanstack/react-query';
import { useNavigate, useLocation, Link } from 'react-router-dom';
import toast from 'react-hot-toast';
import api, { tokenStorage } from '../../lib/api';
import { Button } from '../../components/ui/Button';
import { Input } from '../../components/ui/Input';

// Zod 스키마로 폼 유효성 검사
const loginSchema = z.object({
  email: z.string().email('올바른 이메일을 입력해주세요'),
  password: z.string().min(1, '비밀번호를 입력해주세요'),
});

type LoginFormData = z.infer<typeof loginSchema>;

/**
 * 로그인 폼 컴포넌트
 * - React Hook Form + Zod 유효성 검사
 * - React Query로 API 호출 및 낙관적 업데이트
 */
export const LoginForm: React.FC = () => {
  const navigate = useNavigate();
  const location = useLocation();
  
  // 로그인 전 접근하려던 페이지로 리다이렉트
  const from = (location.state as any)?.from?.pathname || '/';

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<LoginFormData>({
    resolver: zodResolver(loginSchema),
  });

  // 로그인 뮤테이션
  const loginMutation = useMutation({
    mutationFn: async (data: LoginFormData) => {
      const response = await api.post('/api/auth/login', data);
      return response.data;
    },
    onSuccess: (data) => {
      // JWT 토큰 저장
      tokenStorage.set(data.accessToken);
      toast.success('로그인되었습니다!');
      navigate(from, { replace: true });
    },
    onError: (error: any) => {
      console.error('Login failed:', error);
      // API 인터셉터에서 이미 에러 토스트를 표시하므로 추가 처리 불필요
    },
  });

  const onSubmit = (data: LoginFormData) => {
    loginMutation.mutate(data);
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50 py-12 px-4 sm:px-6 lg:px-8">
      <div className="max-w-md w-full space-y-8">
        <div>
          <h2 className="mt-6 text-center text-3xl font-extrabold text-gray-900">
            TaskBoard 로그인
          </h2>
          <p className="mt-2 text-center text-sm text-gray-600">
            React 학습용 Kanban 보드 서비스
          </p>
        </div>
        
        <form className="mt-8 space-y-6" onSubmit={handleSubmit(onSubmit)}>
          <div className="space-y-4">
            <Input
              {...register('email')}
              label="이메일"
              type="email"
              placeholder="example@email.com"
              error={errors.email?.message}
            />
            
            <Input
              {...register('password')}
              label="비밀번호"
              type="password"
              placeholder="비밀번호를 입력하세요"
              error={errors.password?.message}
            />
          </div>

          <Button
            type="submit"
            className="w-full"
            loading={loginMutation.isPending}
          >
            로그인
          </Button>
          
          <div className="text-center">
            <Link
              to="/register"
              className="text-primary-600 hover:text-primary-500 text-sm font-medium"
            >
              아직 계정이 없으신가요? 회원가입하기
            </Link>
          </div>
        </form>
      </div>
    </div>
  );
};