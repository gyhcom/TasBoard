import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Plus, Search, Calendar, User, LogOut } from 'lucide-react';
import toast from 'react-hot-toast';
import { Link, useNavigate } from 'react-router-dom';
import api, { tokenStorage } from '../../lib/api';
import { Button } from '../../components/ui/Button';
import { Input } from '../../components/ui/Input';
import { Modal } from '../../components/ui/Modal';
import { CreateBoardForm } from './CreateBoardForm';

interface Board {
  id: number;
  name: string;
  owner: { id: number; email: string };
  createdAt: string;
}

interface BoardsResponse {
  boards: Board[];
  totalElements: number;
  totalPages: number;
  currentPage: number;
  size: number;
}

/**
 * 보드 목록 컴포넌트
 * - 검색, 페이지네이션 지원
 * - 낙관적 업데이트로 UX 개선
 * - React 학습을 위한 핵심 패턴 구현
 */
export const BoardList: React.FC = () => {
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [isCreateModalOpen, setIsCreateModalOpen] = useState(false);
  
  const queryClient = useQueryClient();
  const navigate = useNavigate();

  // 보드 목록 조회 (디바운스된 검색 포함)
  const { data, isLoading, error } = useQuery<BoardsResponse>({
    queryKey: ['boards', search, page],
    queryFn: async () => {
      const response = await api.get('/api/boards', {
        params: { search, page, size: 10, sort: 'createdAt', direction: 'desc' }
      });
      return response.data;
    },
  });

  // 보드 생성 뮤테이션 (낙관적 업데이트)
  const createBoardMutation = useMutation({
    mutationFn: async (boardData: { name: string }) => {
      const response = await api.post('/api/boards', boardData);
      return response.data;
    },
    onMutate: async (newBoard) => {
      // 진행 중인 쿼리 취소
      await queryClient.cancelQueries({ queryKey: ['boards'] });
      
      // 이전 데이터 백업
      const previousData = queryClient.getQueryData<BoardsResponse>(['boards', search, page]);
      
      // 낙관적 업데이트
      if (previousData) {
        queryClient.setQueryData<BoardsResponse>(['boards', search, page], {
          ...previousData,
          boards: [
            {
              id: Date.now(), // 임시 ID
              name: newBoard.name,
              owner: { id: 1, email: 'current@user.com' },
              createdAt: new Date().toISOString(),
            },
            ...previousData.boards,
          ],
          totalElements: previousData.totalElements + 1,
        });
      }
      
      return { previousData };
    },
    onError: (err, newBoard, context) => {
      // 에러 발생시 이전 데이터로 롤백
      if (context?.previousData) {
        queryClient.setQueryData(['boards', search, page], context.previousData);
      }
    },
    onSettled: () => {
      // 성공/실패와 관계없이 최신 데이터로 갱신
      queryClient.invalidateQueries({ queryKey: ['boards'] });
    },
    onSuccess: () => {
      toast.success('보드가 생성되었습니다!');
      setIsCreateModalOpen(false);
    },
  });

  // 로그아웃
  const handleLogout = () => {
    tokenStorage.remove();
    toast.success('로그아웃되었습니다');
    navigate('/login');
  };

  if (error) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="text-center">
          <h2 className="text-2xl font-bold text-red-600">오류 발생</h2>
          <p className="text-gray-600 mt-2">보드 목록을 불러올 수 없습니다.</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50">
      {/* 헤더 */}
      <header className="bg-white border-b border-gray-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex items-center justify-between h-16">
            <div className="flex items-center space-x-4">
              <h1 className="text-2xl font-bold text-gray-900">TaskBoard</h1>
              <span className="text-sm text-gray-500">React 학습용 Kanban</span>
            </div>
            
            <Button
              variant="secondary"
              size="sm"
              onClick={handleLogout}
            >
              <LogOut size={16} className="mr-1" />
              로그아웃
            </Button>
          </div>
        </div>
      </header>

      {/* 메인 컨텐트 */}
      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* 상단 액션바 */}
        <div className="flex items-center justify-between mb-8">
          <div className="flex items-center space-x-4">
            <div className="relative">
              <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" size={18} />
              <input
                type="text"
                placeholder="보드 검색..."
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                className="pl-10 input-field w-80"
              />
            </div>
          </div>
          
          <Button onClick={() => setIsCreateModalOpen(true)}>
            <Plus size={18} className="mr-2" />
            새 보드 만들기
          </Button>
        </div>

        {/* 보드 목록 */}
        {isLoading ? (
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
            {[...Array(6)].map((_, i) => (
              <div key={i} className="card animate-pulse">
                <div className="card-content">
                  <div className="h-6 bg-gray-200 rounded mb-3"></div>
                  <div className="h-4 bg-gray-200 rounded mb-2 w-3/4"></div>
                  <div className="h-4 bg-gray-200 rounded w-1/2"></div>
                </div>
              </div>
            ))}
          </div>
        ) : (
          <>
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
              {data?.boards.map((board) => (
                <Link
                  key={board.id}
                  to={`/boards/${board.id}`}
                  className="card hover:shadow-md transition-shadow duration-200 cursor-pointer"
                >
                  <div className="card-content">
                    <h3 className="text-lg font-semibold text-gray-900 mb-2">
                      {board.name}
                    </h3>
                    <div className="flex items-center text-sm text-gray-500 space-x-4">
                      <div className="flex items-center">
                        <User size={14} className="mr-1" />
                        {board.owner.email}
                      </div>
                      <div className="flex items-center">
                        <Calendar size={14} className="mr-1" />
                        {new Date(board.createdAt).toLocaleDateString('ko-KR')}
                      </div>
                    </div>
                  </div>
                </Link>
              ))}
            </div>

            {/* 페이지네이션 */}
            {data && data.totalPages > 1 && (
              <div className="flex justify-center mt-8 space-x-2">
                {Array.from({ length: data.totalPages }, (_, i) => (
                  <button
                    key={i}
                    onClick={() => setPage(i)}
                    className={`px-3 py-2 rounded-md text-sm font-medium ${
                      page === i
                        ? 'bg-primary-600 text-white'
                        : 'bg-white text-gray-700 hover:bg-gray-50'
                    }`}
                  >
                    {i + 1}
                  </button>
                ))}
              </div>
            )}
          </>
        )}

        {/* 빈 상태 */}
        {!isLoading && data?.boards.length === 0 && (
          <div className="text-center py-12">
            <div className="text-6xl mb-4">📋</div>
            <h3 className="text-lg font-medium text-gray-900 mb-2">
              아직 보드가 없습니다
            </h3>
            <p className="text-gray-500 mb-6">
              첫 번째 보드를 만들어 작업을 시작해보세요!
            </p>
            <Button onClick={() => setIsCreateModalOpen(true)}>
              <Plus size={18} className="mr-2" />
              새 보드 만들기
            </Button>
          </div>
        )}
      </main>

      {/* 보드 생성 모달 */}
      <Modal
        isOpen={isCreateModalOpen}
        onClose={() => setIsCreateModalOpen(false)}
        title="새 보드 만들기"
      >
        <CreateBoardForm
          onSubmit={(data) => createBoardMutation.mutate(data)}
          onClose={() => setIsCreateModalOpen(false)}
          isLoading={createBoardMutation.isPending}
        />
      </Modal>
    </div>
  );
};