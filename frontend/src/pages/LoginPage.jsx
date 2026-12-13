// [STEP 5-3 | 추가]

import { useState } from 'react'
import { Link, useNavigate } from 'react-router'
import api from '../api/axios'

function LoginPage({ onLogin }) {

  // 사용자가 입력하는 이메일과 비밀번호
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')

  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  // useNavigate():
  // 특정 주소로 화면을 이동시키는 함수
  const navigate = useNavigate()

  const handleLogin = async (event) => {

    // preventDefault():
    // form 제출 시 브라우저가 새로고침되는 기본 동작 방지
    event.preventDefault()

    setError('')
    setLoading(true)

    try {

      // POST /api/auth/login
      const response = await api.post('/auth/login', {
        email,
        password,
      })

      // 백엔드가 발급한 토큰 정보
      const tokens = response.data

      // 발급받은 Access Token으로 회원 정보 조회
      const memberResponse = await api.get('/auth/me', {
          // [STEP 5-3-2 | 추가]
        // 최초 로그인 과정에서는 자동 인증 처리 제외
        skipAuth: true,

        // headers:
        // HTTP 요청에 추가 정보를 전달
        headers: {
          Authorization: `Bearer ${tokens.accessToken}`,
        },
      })

      // onLogin():
      // 부모 컴포넌트인 App에 로그인 정보를 전달
      onLogin({
        ...tokens,
        user: memberResponse.data,
      })

      // 로그인 성공 후 상품 목록으로 이동
      navigate('/')

    } catch (err) {

      // ?. : 값이 존재할 때만 접근
      // ?? : 앞의 값이 null 또는 undefined라면 기본값 사용
      setError(
        err.response?.data?.message
        ?? '로그인에 실패했습니다.'
      )

    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="auth-card">

      <h2>로그인</h2>

      {/* onSubmit:
          로그인 버튼을 누르면 handleLogin 함수 실행 */}
      <form onSubmit={handleLogin}>

        <label>이메일</label>

        <input
          type="email"
          value={email}
          onChange={event => setEmail(event.target.value)}
          required
        />

        <label>비밀번호</label>

        <input
          type="password"
          value={password}
          onChange={event => setPassword(event.target.value)}
          required
        />

        {error && <p className="error">{error}</p>}

        <button type="submit" disabled={loading}>
          {loading ? '로그인 중...' : '로그인'}
        </button>

      </form>

      <p>
        계정이 없나요? <Link to="/register">회원가입</Link>
      </p>

    </section>
  )
}

export default LoginPage