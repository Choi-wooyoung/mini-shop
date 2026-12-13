import axios from 'axios'

// [STEP 5-3-2 | 추가]
import {
  getSession,
  getSessionVersion,
  updateSession,
  clearSession,
} from '../auth/tokenStorage'

// [STEP 5-2 | 기존]
// 일반 API 요청에 사용하는 Axios 객체
const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
})

// [STEP 5-3-2 | 추가]
// 토큰 재발급에만 사용하는 별도의 Axios 객체
// Interceptor가 반복 실행되는 것을 방지
const refreshApi = axios.create({
  baseURL: '/api',
  timeout: 10000,
})

// 현재 진행 중인 토큰 재발급 작업
let refreshTask = null

// 로그아웃이 진행 중인지 확인
let loggingOut = false

// [STEP 5-3-2 | 추가]
// 인증 헤더를 자동으로 붙이지 않을 API
function skipAuthentication(config) {

  const url = config.url ?? ''

  return (
    config.skipAuth === true ||
    url === '/auth/login' ||
    url === '/auth/register' ||
    url === '/auth/refresh' ||
    url === '/auth/logout' ||
    (
      config.method === 'get' &&
      (url === '/products' || url.startsWith('/products/'))
    )
  )
}

// ============================================
// [STEP 5-3-2 | 추가]
// Request Interceptor
// ============================================

// HTTP 요청을 보내기 직전에 실행되는 함수
api.interceptors.request.use(config => {

  // 공개 API에는 토큰을 자동으로 추가하지 않음
  if (skipAuthentication(config)) {
    return config
  }

  const session = getSession()
  const version = getSessionVersion()

  // 재시도 도중 로그인 사용자가 변경됐다면
  // 이전 사용자의 요청을 다시 보내지 않음
  if (
    config._sessionVersion !== undefined &&
    config._sessionVersion !== version
  ) {
    throw new Error('Login session has changed.')
  }

  if (session?.accessToken) {

    // 요청에 현재 Access Token 추가
    config.headers.Authorization =
      `Bearer ${session.accessToken}`

    // 요청에 사용한 세션과 토큰을 기록
    config._sessionVersion = version
    config._accessToken = session.accessToken
  }

  // 수정된 요청 설정 반환
  return config
})

// ============================================
// [STEP 5-3-2 | 추가]
// 토큰 재발급 함수
// ============================================

async function refreshTokens(session, version) {

  // 이미 동일 세션에서 재발급 중이라면
  // 새로운 요청 대신 기존 작업의 결과를 기다림
  if (refreshTask?.version === version) {
    return refreshTask.promise
  }

  // promise:
  // 아직 완료되지 않은 비동기 작업의 결과를 관리
  const task = {
    version,
    promise: null,
  }

  task.promise = (async () => {

    try {

      // POST /api/auth/refresh
      const response = await refreshApi.post(
        '/auth/refresh',
        {
          refreshToken: session.refreshToken,
        }
      )

      // 재발급 도중 다른 계정으로 로그인했다면
      // 이전 계정의 토큰으로 덮어쓰지 않음
      if (getSessionVersion() !== version) {
        throw new Error('Login session has changed.')
      }

      // 기존 회원 정보는 유지하고
      // 새롭게 발급받은 토큰 정보만 변경
      const nextSession = {
        ...getSession(),
        ...response.data,
      }

      // Access Token과 Refresh Token을 모두 저장
      updateSession(nextSession)

      return nextSession

    } catch (err) {

      // Refresh Token도 만료되었거나 사용할 수 없다면
      // 기존 로그인 정보 삭제
      if (
        getSessionVersion() === version &&
        [401, 403].includes(err.response?.status)
      ) {
        clearSession()
      }

      throw err

    } finally {

      // 재발급 작업 완료 후 초기화
      if (refreshTask === task) {
        refreshTask = null
      }
    }
  })()

  refreshTask = task

  return task.promise
}

// ============================================
// [STEP 5-3-2 | 추가]
// Response Interceptor
// ============================================

api.interceptors.response.use(

  // 정상 응답은 그대로 반환
  response => response,

  // 오류 응답이 발생했을 때 실행
  async error => {

    // 실패한 기존 HTTP 요청 정보
    const originalRequest = error.config

    const session = getSession()
    const version = getSessionVersion()

    // 401 오류이면서 재발급 가능한 요청인지 검사
    if (
      !originalRequest ||
      error.response?.status !== 401 ||
      skipAuthentication(originalRequest) ||
      loggingOut ||
      !session?.refreshToken ||
      originalRequest._sessionVersion !== version
    ) {
      return Promise.reject(error)
    }

    // _retry:
    // 기존 요청을 무한 반복하지 않도록 확인하는 값
    if (originalRequest._retry) {

      if (
        session.accessToken ===
        originalRequest._accessToken
      ) {
        clearSession()
      }

      return Promise.reject(error)
    }

    originalRequest._retry = true

    // 다른 요청에서 이미 토큰을 재발급받았다면
    // 현재 저장된 토큰을 그대로 사용
    if (
      session.accessToken === originalRequest._accessToken
    ) {
      await refreshTokens(session, version)
    }

    // 로그아웃하거나 다른 계정으로 변경됐다면
    // 기존 요청을 재시도하지 않음
    if (
      loggingOut ||
      getSessionVersion() !== version
    ) {
      return Promise.reject(error)
    }

    // 새로운 Access Token으로 기존 요청 재실행
    // Request Interceptor도 다시 실행됨
    return api(originalRequest)
  }
)

// ============================================
// [STEP 5-3-2 | 추가]
// 로그아웃과 토큰 재발급의 충돌 방지
// ============================================

export async function beginLogout() {

  loggingOut = true

  // 진행 중인 재발급이 있다면 완료될 때까지 기다림
  try {
    await refreshTask?.promise
  } catch {
    // 재발급에 실패해도 로그아웃은 계속 진행
  }

  return getSession()
}

export function endLogout() {
  loggingOut = false
}

export default api