# TaskBoard - React 학습용 Kanban 보드

React 18, Spring Boot 3, PostgreSQL을 활용한 학습용 Kanban 보드 서비스입니다. 실제 운영까지 고려한 확장 가능한 모노레포 구조로 설계되었습니다.

## 🎯 프로젝트 목적

- **React 학습**: 최신 React 생태계 기술 스택 체험
- **현실적인 개발**: 실제 운영 환경을 고려한 아키텍처
- **확장성**: MVP부터 실서비스까지 단계적 확장 가능

## 🏗️ 기술 스택

### Frontend
- **React 18** - 최신 버전의 React
- **Vite** - 빠른 개발 서버와 빌드 도구
- **TypeScript** - 타입 안정성
- **Tailwind CSS** - 유틸리티 퍼스트 CSS 프레임워크
- **React Router** - SPA 라우팅
- **@tanstack/react-query** - 서버 상태 관리 및 캐싱
- **React Hook Form + Zod** - 폼 관리 및 유효성 검사
- **Axios** - HTTP 클라이언트
- **React Hot Toast** - 알림 시스템

### Backend
- **Spring Boot 3.x** - 최신 스프링 부트
- **Java 17** - LTS 버전 Java
- **Spring Security + JWT** - 인증/인가
- **Spring Data JPA** - ORM
- **PostgreSQL** - 관계형 데이터베이스
- **Flyway** - 데이터베이스 마이그레이션
- **Gradle** - 빌드 도구
- **Lombok** - 보일러플레이트 코드 감소

### Infrastructure
- **Docker + docker-compose** - 컨테이너화
- **PostgreSQL** - 데이터베이스
- **Multi-stage Dockerfile** - 최적화된 이미지

## 🚀 빠른 시작

### 1. 환경 설정

```bash
# 프로젝트 클론 (만약 git 저장소라면)
git clone <repository-url>
cd TaskBoard

# 환경변수 설정
cp .env.example .env
```

### 2. Docker로 실행 (권장)

```bash
# 모든 서비스 실행
docker-compose up -d

# 로그 확인
docker-compose logs -f

# 서비스 중지
docker-compose down
```

### 3. 서비스 접속

- **Frontend**: http://localhost:5173
- **Backend API**: http://localhost:8080
- **PostgreSQL**: localhost:5432

### 4. 테스트 계정

초기 데이터로 다음 계정이 생성됩니다:
- **이메일**: admin@example.com
- **비밀번호**: password

## 🔧 개발 환경 설정

### Backend 로컬 실행

```bash
cd backend

# 의존성 설치 및 빌드
./gradlew build

# 애플리케이션 실행
./gradlew bootRun
```

### Frontend 로컬 실행

```bash
cd frontend

# 의존성 설치
npm install

# 개발 서버 실행
npm run dev

# 빌드
npm run build
```

## 📁 프로젝트 구조

```
TaskBoard/
├── backend/                 # Spring Boot 백엔드
│   ├── src/main/java/com/example/taskboard/
│   │   ├── TaskboardApplication.java
│   │   ├── config/         # 설정 (Security, CORS, JWT)
│   │   ├── auth/          # 인증 관련
│   │   ├── domain/        # 엔티티 및 리포지토리
│   │   │   ├── user/
│   │   │   ├── board/
│   │   │   ├── column/
│   │   │   └── task/
│   │   ├── dto/           # 요청/응답 DTO
│   │   └── controller/    # REST API 컨트롤러
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── db/migration/  # Flyway 마이그레이션
│   ├── build.gradle
│   └── Dockerfile
├── frontend/               # React 프론트엔드
│   ├── src/
│   │   ├── components/ui/ # 재사용 컴포넌트
│   │   ├── features/      # 기능별 컴포넌트
│   │   │   ├── auth/
│   │   │   ├── boards/
│   │   │   └── tasks/
│   │   ├── lib/          # API 클라이언트, 유틸리티
│   │   └── routes/       # 라우팅 관련
│   ├── package.json
│   └── Dockerfile
├── docker-compose.yml
├── .env.example
└── README.md
```

## 🎨 주요 기능

### 완성된 기능
✅ 사용자 인증 (회원가입/로그인)  
✅ JWT 기반 인증  
✅ 보드 CRUD  
✅ 검색 및 페이지네이션  
✅ 폼 유효성 검사  
✅ 에러 처리 및 토스트 알림  
✅ 낙관적 업데이트  
✅ 보호된 라우팅  

### 확장 예정 기능
🔄 태스크 CRUD 및 드래그 앤 드롭  
🔄 컬럼 관리  
🔄 태스크 검색 및 필터링  
🔄 실시간 업데이트 (WebSocket)  
🔄 파일 첨부  
🔄 댓글 시스템  

## 🔐 API 엔드포인트

### 인증
- `POST /api/auth/register` - 회원가입
- `POST /api/auth/login` - 로그인
- `GET /api/auth/me` - 현재 사용자 정보

### 보드
- `GET /api/boards` - 보드 목록 (검색, 페이지네이션)
- `POST /api/boards` - 보드 생성
- `GET /api/boards/{id}` - 보드 상세
- `PUT /api/boards/{id}` - 보드 수정
- `DELETE /api/boards/{id}` - 보드 삭제

### 컬럼
- `GET /api/columns?boardId={id}` - 컬럼 목록
- `POST /api/columns` - 컬럼 생성
- `PUT /api/columns/{id}` - 컬럼 수정
- `DELETE /api/columns/{id}` - 컬럼 삭제

### 태스크
- `GET /api/tasks?boardId={id}` - 태스크 목록 (검색, 필터링)
- `POST /api/tasks` - 태스크 생성
- `GET /api/tasks/{id}` - 태스크 상세
- `PUT /api/tasks/{id}` - 태스크 수정
- `DELETE /api/tasks/{id}` - 태스크 삭제

## 🎓 React 학습 체크리스트

### ✅ 완료된 학습 요소

#### 기본 개념
- [x] 함수형 컴포넌트
- [x] JSX 문법
- [x] Props 전달
- [x] 상태 관리 (useState)
- [x] 이벤트 처리

#### Hooks
- [x] useState - 컴포넌트 상태
- [x] useEffect - 사이드 이펙트
- [x] useForm - 폼 관리 (React Hook Form)
- [x] useQuery - 서버 상태 관리
- [x] useMutation - 서버 상태 변경

#### 고급 패턴
- [x] 낙관적 업데이트 (Optimistic UI)
- [x] 에러 바운더리 처리
- [x] 조건부 렌더링
- [x] 리스트 렌더링
- [x] 폼 유효성 검사
- [x] 라우팅 및 보호된 라우트
- [x] TypeScript 통합

#### 성능 최적화
- [x] React Query 캐싱
- [x] 디바운스 검색
- [x] 페이지네이션
- [x] 로딩 상태 처리

## 🛠️ 개발 팁

### 환경변수 설정
```bash
# .env 파일
DATABASE_URL=jdbc:postgresql://postgres:5432/projectdb
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=rkddusgh12
JWT_SECRET=mySecretKey123!@#ForTaskBoardApplication
VITE_API_BASE_URL=http://localhost:8080
```

### 유용한 명령어
```bash
# 전체 서비스 재시작
docker-compose down && docker-compose up -d

# 개별 서비스 재빌드
docker-compose up -d --build backend
docker-compose up -d --build frontend

# 데이터베이스 초기화 (주의: 모든 데이터 삭제됨)
docker-compose down -v
docker-compose up -d

# 로그 실시간 모니터링
docker-compose logs -f backend
docker-compose logs -f frontend
```

### 트러블슈팅

#### 포트 충돌
다른 서비스가 포트를 사용 중이라면:
```bash
# 포트 사용 확인
lsof -i :5173
lsof -i :8080
lsof -i :5432

# 필요시 docker-compose.yml에서 포트 변경
```

#### 데이터베이스 연결 오류
```bash
# PostgreSQL 컨테이너 상태 확인
docker-compose ps postgres

# 데이터베이스 재시작
docker-compose restart postgres
```

## 📝 라이선스

이 프로젝트는 학습 목적으로 제작되었으며 MIT 라이선스를 따릅니다.

## 🤝 기여하기

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

**Happy Coding! 🚀**

React 학습 여정에 도움이 되길 바라며, 궁금한 점이 있으면 언제든 Issue를 등록해주세요!