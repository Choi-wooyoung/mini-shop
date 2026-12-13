# ==========================================
# [STEP 6-4-4 | 추가]
# 1단계: React 애플리케이션 빌드
# ==========================================

# Node.js 22가 설치된 Linux 이미지 사용
FROM node:22-bookworm-slim AS build

# 컨테이너 내부 작업 디렉터리
WORKDIR /app

# 의존성 관리 파일을 먼저 복사
COPY package.json package-lock.json ./

# npm ci:
# package-lock.json에 기록된 버전을 기준으로
# 프로젝트의 의존성을 설치
RUN npm ci

# 나머지 프론트엔드 소스 코드 복사
COPY . .

# React 프로젝트를 배포용 정적 파일로 빌드
# 빌드 결과는 dist 폴더에 생성
RUN npm run build


# ==========================================
# 2단계: Nginx 웹 서버 구성
# ==========================================

# Nginx가 설치된 경량 Linux 이미지
FROM nginx:stable-alpine

# 기존 Nginx 기본 설정을 우리가 작성한 설정으로 교체
COPY nginx.conf /etc/nginx/conf.d/default.conf

# 첫 번째 단계에서 생성한 dist 파일만 복사
COPY --from=build /app/dist/ /usr/share/nginx/html/

# Nginx가 사용하는 컨테이너 내부 포트
EXPOSE 80

# CMD:
# 컨테이너 시작 시 기본적으로 실행할 명령어
#
# daemon off:
# Nginx를 백그라운드가 아닌 포그라운드에서 실행
CMD ["nginx", "-g", "daemon off;"]