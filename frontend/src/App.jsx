import { useState, useEffect } from 'react'

import {
  Routes,
  Route,
  Link,
  Navigate,
  useNavigate,
} from 'react-router'

// 상품 관련 페이지
import ProductList from './pages/ProductList'

// [STEP 5-4-1 | 추가]
import ProductDetail from './pages/ProductDetail'

// 회원 관련 페이지
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'

// [STEP 5-4-2 | 추가]
import OrderList from './pages/OrderList'
import OrderDetail from './pages/OrderDetail'

// [STEP 5-5-1 | 추가]
import AdminProductPage from './pages/AdminProductPage'

// [STEP 5-5-2 | 추가]
// 관리자 매출 통계 페이지
import AdminSalesPage from './pages/AdminSalesPage'

import {
  getSession,
  saveSession,
  clearSession,
  SESSION_EVENT,
} from './auth/tokenStorage'

import api, {
  beginLogout,
  endLogout,
} from './api/axios'

import './App.css'

function App() {

  const [session, setSession] = useState(getSession)

  const [loggingOut, setLoggingOut] = useState(false)

  const navigate = useNavigate()

  // ==========================================
  // [STEP 5-3-2 | 추가]
  // 로그인 상태 동기화
  // ==========================================

  useEffect(() => {

    const syncSession = () => {
      setSession(getSession())
    }

    window.addEventListener(
      SESSION_EVENT,
      syncSession
    )

    // 새로고침 시 인증 상태 확인
    if (getSession()) {

      api.get('/auth/me')
        .catch(() => {
          console.warn('회원 인증 상태 확인 실패')
        })
    }

    return () => {

      window.removeEventListener(
        SESSION_EVENT,
        syncSession
      )
    }

  }, [])

  // ==========================================
  // 로그인 성공 처리
  // ==========================================

  const handleLogin = loginSession => {

    saveSession(loginSession)
    setSession(loginSession)
  }

  // ==========================================
  // 로그아웃 처리
  // ==========================================

  const handleLogout = async () => {

    if (!session || loggingOut) {
      return
    }

    setLoggingOut(true)

    try {

      // 재발급이 진행 중이면 완료 후
      // 최신 로그인 정보를 가져옴
      const currentSession = await beginLogout()

      if (currentSession) {

        try {

          await api.post('/auth/logout', {

            refreshToken: currentSession.refreshToken,

          }, {

            headers: {
              Authorization:
                `Bearer ${currentSession.accessToken}`,
            },

          })

        } catch (err) {

          if (err.response?.status !== 401) {
            throw err
          }

          // Access Token을 사용할 수 없다면
          // Refresh Token만으로 로그아웃
          await api.post('/auth/logout', {

            refreshToken: currentSession.refreshToken,

          })
        }
      }

      clearSession()
      setSession(null)

      navigate('/login')

    } catch {

      alert(
        '로그아웃에 실패했습니다. 다시 시도해 주세요.'
      )

    } finally {

      endLogout()
      setLoggingOut(false)
    }
  }

  // [STEP 5-5-1 | 추가]
  // 관리자 권한 확인
  const isAdmin = session?.user?.role === 'ADMIN'

  return (
    <>

      <header className="header">

        <Link to="/" className="brand">
          MINI SHOP
        </Link>

        <nav className="navigation">

          <Link to="/">상품 목록</Link>

          {/* 로그인 회원 메뉴 */}

          {session && (
            <Link to="/orders">
              내 주문 내역
            </Link>
          )}

          {/* [STEP 5-5-2 | 수정]
              관리자 메뉴에 매출 통계 추가 */}

          {isAdmin && (

            <>

              <Link to="/admin/products">
                상품 관리
              </Link>

              <Link to="/admin/sales">
                매출 통계
              </Link>

            </>

          )}

          {session ? (

            <>

              <span>
                {session.user.name}님
              </span>

              <span className="role">
                {session.user.role}
              </span>

              <button
                onClick={handleLogout}
                disabled={loggingOut}
              >
                {loggingOut
                  ? '처리 중...'
                  : '로그아웃'}
              </button>

            </>

          ) : (

            <>

              <Link to="/login">
                로그인
              </Link>

              <Link to="/register">
                회원가입
              </Link>

            </>

          )}

        </nav>

      </header>

      <main className="container">

        <Routes>

          {/* 상품 목록 */}

          <Route
            path="/"
            element={<ProductList />}
          />

          {/* 상품 상세 및 주문 등록 */}

          <Route
            path="/products/:id"
            element={
              <ProductDetail session={session} />
            }
          />

          {/* 주문 목록 */}

          <Route
            path="/orders"
            element={
              session
                ? <OrderList key={session.user.id} />
                : <Navigate to="/login" replace />
            }
          />

          {/* 주문 상세 및 취소 */}

          <Route
            path="/orders/:id"
            element={
              session
                ? <OrderDetail key={session.user.id} />
                : <Navigate to="/login" replace />
            }
          />

          {/* 관리자 상품 관리 */}

          <Route
            path="/admin/products"
            element={
              !session
                ? <Navigate to="/login" replace />
                : isAdmin
                  ? <AdminProductPage
                      key={session.user.id}
                    />
                  : <Navigate to="/" replace />
            }
          />

          {/* [STEP 5-5-2 | 추가]
              관리자 매출 통계 페이지 */}

          <Route
            path="/admin/sales"
            element={
              !session
                ? <Navigate to="/login" replace />
                : isAdmin
                  ? <AdminSalesPage
                      key={session.user.id}
                    />
                  : <Navigate to="/" replace />
            }
          />

          {/* 로그인 */}

          <Route
            path="/login"
            element={
              session
                ? <Navigate to="/" replace />
                : <LoginPage onLogin={handleLogin} />
            }
          />

          {/* 회원가입 */}

          <Route
            path="/register"
            element={
              session
                ? <Navigate to="/" replace />
                : <RegisterPage />
            }
          />

          {/* 존재하지 않는 주소 처리 */}

          <Route
            path="*"
            element={<Navigate to="/" replace />}
          />

        </Routes>

      </main>

    </>
  )
}

export default App