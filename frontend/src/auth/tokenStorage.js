// [STEP 5-3 | 기존]
const STORAGE_KEY = 'mini-shop-session'

// [STEP 5-3-2 | 추가]
// 로그인 상태가 변경됐음을 알리는 이벤트 이름
export const SESSION_EVENT = 'mini-shop-session-change'

// 로그인 세션이 바뀌었는지 구분하기 위한 번호
let sessionVersion = 0

export function getSessionVersion() {
  return sessionVersion
}

// [STEP 5-3-2 | 추가]
// CustomEvent:
// 우리가 직접 정의한 이벤트를 생성

// dispatchEvent:
// 생성한 이벤트를 다른 코드에 전달
function notifySessionChange() {
  window.dispatchEvent(new CustomEvent(SESSION_EVENT))
}

// 로그인 정보 저장
export function saveSession(session) {

  // 새로운 로그인 세션을 구분
  sessionVersion++

  sessionStorage.setItem(
    STORAGE_KEY,
    JSON.stringify(session)
  )

  notifySessionChange()
}

// 저장된 로그인 정보 조회
export function getSession() {

  const saved = sessionStorage.getItem(STORAGE_KEY)

  if (!saved) {
    return null
  }

  try {
    return JSON.parse(saved)

  } catch {
    sessionStorage.removeItem(STORAGE_KEY)
    return null
  }
}

// [STEP 5-3-2 | 추가]
// 자동 재발급으로 변경된 토큰 저장
// 기존 로그인 세션은 그대로 유지
export function updateSession(session) {

  sessionStorage.setItem(
    STORAGE_KEY,
    JSON.stringify(session)
  )

  notifySessionChange()
}

// 로그아웃 시 로그인 정보 삭제
export function clearSession() {

  sessionVersion++

  sessionStorage.removeItem(STORAGE_KEY)

  notifySessionChange()
}