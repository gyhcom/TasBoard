import React from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Button } from '../../components/ui/Button';
import { Input } from '../../components/ui/Input';

const createBoardSchema = z.object({
  name: z.string().min(1, '보드 이름을 입력해주세요').max(255, '보드 이름은 255자를 초과할 수 없습니다'),
});

type CreateBoardFormData = z.infer<typeof createBoardSchema>;

interface CreateBoardFormProps {
  onSubmit: (data: CreateBoardFormData) => void;
  onClose: () => void;
  isLoading?: boolean;
}

/**
 * 보드 생성 폼 컴포넌트
 */
export const CreateBoardForm: React.FC<CreateBoardFormProps> = ({
  onSubmit,
  onClose,
  isLoading = false,
}) => {
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<CreateBoardFormData>({
    resolver: zodResolver(createBoardSchema),
  });

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
      <Input
        {...register('name')}
        label="보드 이름"
        placeholder="예: 개발 프로젝트, 개인 할 일"
        error={errors.name?.message}
        autoFocus
      />
      
      <div className="flex justify-end space-x-3 pt-4">
        <Button
          type="button"
          variant="secondary"
          onClick={onClose}
        >
          취소
        </Button>
        <Button
          type="submit"
          loading={isLoading}
        >
          보드 생성
        </Button>
      </div>
    </form>
  );
};