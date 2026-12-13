// [STEP 5-3 | 추가]

import { useState } from 'react'
import { Link, useNavigate } from 'react-router'
import api from '../api/axios'

function RegisterPage() {

  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [name, setName] = useState('')

  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const navigate = useNavigate()

  const handleRegister = async (event) => {

    event.preventDefault()

    setError('')
    setLoading(true)

    try {

      // POST /api/auth/register
      // 입력받은 회원 정보를 백엔드에 전달
      await api.post('/auth/register', {
        email,
        password,
        name,
      })

      alert('회원가입이 완료되었습니다.')

      // 회원가입 성공 후 로그인 페이지로 이동
      navigate('/login')

    } catch (err) {

      // 백엔드가 전달한 오류 메시지 사용
      setError(
        err.response?.data?.message
        ?? '회원가입에 실패했습니다.'
      )

    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="auth-card">

      <h2>회원가입</h2>

      <form onSubmit={handleRegister}>

        <label>이름</label>

        <input
          type="text"
          value={name}
          onChange={event => setName(event.target.value)}
          maxLength={50}
          required
        />

        <label>이메일</label>

        <input
          type="email"
          value={email}
          onChange={event => setEmail(event.target.value)}
          maxLength={254}
          required
        />

        <label>비밀번호</label>

        {/* minLength, maxLength:
            입력 가능한 문자열 길이 제한 */}
        <input
          type="password"
          value={password}
          onChange={event => setPassword(event.target.value)}
          minLength={15}
          maxLength={72}
          placeholder="15자 이상 입력"
          required
        />

        {error && <p className="error">{error}</p>}

        <button type="submit" disabled={loading}>
          {loading ? '가입 중...' : '회원가입'}
        </button>

      </form>

      <p>
        이미 계정이 있나요? <Link to="/login">로그인</Link>
      </p>

    </section>
  )
}

export default RegisterPage