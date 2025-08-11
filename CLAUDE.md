# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Universal Development Guidelines

### Code Quality Standards
- Write clean, readable, and maintainable code
- Follow consistent naming conventions across the project
- Use meaningful variable and function names
- Keep functions focused and single-purpose
- Add comments for complex logic and business rules

### Git Workflow
- Use descriptive commit messages following conventional commits format
- Create feature branches for new development
- Keep commits atomic and focused on single changes
- Use pull requests for code review before merging
- Maintain a clean commit history

### Documentation
- Keep README.md files up to date
- Document public APIs and interfaces
- Include usage examples for complex features
- Maintain inline code documentation
- Update documentation when making changes

### Testing Approach
- Write tests for new features and bug fixes
- Maintain good test coverage
- Use descriptive test names that explain the expected behavior
- Organize tests logically by feature or module
- Run tests before committing changes

### Security Best Practices
- Never commit sensitive information (API keys, passwords, tokens)
- Use environment variables for configuration
- Validate input data and sanitize outputs
- Follow principle of least privilege
- Keep dependencies updated

## Project Structure Guidelines

### File Organization
- Group related files in logical directories
- Use consistent file and folder naming conventions
- Separate source code from configuration files
- Keep build artifacts out of version control
- Organize assets and resources appropriately

### Configuration Management
- Use configuration files for environment-specific settings
- Centralize configuration in dedicated files
- Use environment variables for sensitive or environment-specific data
- Document configuration options and their purposes
- Provide example configuration files

## Development Workflow

### Before Starting Work
1. Pull latest changes from main branch
2. Create a new feature branch
3. Review existing code and architecture
4. Plan the implementation approach

### During Development
1. Make incremental commits with clear messages
2. Run tests frequently to catch issues early
3. Follow established coding standards
4. Update documentation as needed

### Before Submitting
1. Run full test suite
2. Check code quality and formatting
3. Update documentation if necessary
4. Create clear pull request description

## Common Patterns

### Error Handling
- Use appropriate error handling mechanisms for the language
- Provide meaningful error messages
- Log errors appropriately for debugging
- Handle edge cases gracefully
- Don't expose sensitive information in error messages

### Performance Considerations
- Profile code for performance bottlenecks
- Optimize database queries and API calls
- Use caching where appropriate
- Consider memory usage and resource management
- Monitor and measure performance metrics

### Code Reusability
- Extract common functionality into reusable modules
- Use dependency injection for better testability
- Create utility functions for repeated operations
- Design interfaces for extensibility
- Follow DRY (Don't Repeat Yourself) principle

## Review Checklist

Before marking any task as complete:
- [ ] Code follows established conventions
- [ ] Tests are written and passing
- [ ] Documentation is updated
- [ ] Security considerations are addressed
- [ ] Performance impact is considered
- [ ] Code is reviewed for maintainability

# TaskBoard 프로젝트 가이드

## 프로젝트 개요
- 서비스명: TaskBoard (React 학습용 Kanban 보드)
- 목적: React 18 생태계 학습 + 실제 운영 고려한 확장 가능한 구조
- 기술 스택: React 18 + Spring Boot 3 + PostgreSQL + Docker

## 실행 방법

### 개발 환경 (Docker 권장)
```bash
# 환경변수 설정
cp .env.example .env

# 전체 서비스 실행
docker-compose up -d

# 접속
# Frontend: http://localhost:5173
# Backend: http://localhost:8080
# 테스트 계정: admin@example.com / password
```

### 로컬 개발
```bash
# 백엔드
cd backend && ./gradlew bootRun

# 프론트엔드  
cd frontend && npm install && npm run dev
```

## 프로젝트 구조
- `backend/` - Spring Boot 3.x + Java 17 + PostgreSQL
- `frontend/` - React 18 + Vite + TypeScript + Tailwind CSS
- `docker-compose.yml` - 전체 서비스 오케스트레이션

## 주요 학습 요소
- JWT 인증 + 보호된 라우팅
- React Query로 서버 상태 관리
- React Hook Form + Zod 폼 유효성 검사  
- 낙관적 업데이트 (Optimistic UI)
- 검색, 페이지네이션, 정렬
- TypeScript + Tailwind CSS

## 확장 계획
현재 MVP는 보드 CRUD + 인증이 완료되었으며, 태스크 관리, 드래그 앤 드롭, 실시간 업데이트 등을 단계별로 추가 예정