FROM node:18-alpine

WORKDIR /app

# 의존성 파일 복사 및 설치
COPY package.json package-lock.json* ./
RUN npm ci

# 소스 코드 복사
COPY . .

EXPOSE 5173

# 개발 서버 실행 (모든 호스트에서 접근 가능하도록 설정)
CMD ["npm", "run", "dev", "--", "--host", "0.0.0.0"]