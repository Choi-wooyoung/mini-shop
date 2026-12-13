import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// defineConfig():
// Vite 개발 환경의 설정을 정의하는 함수

export default defineConfig({

  // React를 사용하기 위한 플러그인
  plugins: [react()],

  // [STEP 5-2 | 추가]
  // 개발 서버 설정
  server: {

    port: 5173,

    // proxy:
    // 특정 요청을 다른 서버로 전달하는 기능
    proxy: {

      // /api로 시작하는 요청을 Spring Boot로 전달
      '/api': {

        // 요청을 전달할 서버 주소
        target: 'http://localhost:8080',

        // 요청의 Host 헤더를 대상 서버에 맞게 변경
        changeOrigin: true,
      },
    },
  },
})