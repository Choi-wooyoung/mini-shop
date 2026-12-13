// [STEP 5-4-1 | 추가]

import { useState, useEffect, useRef } from 'react'

// useParams:
// URL에 포함된 상품 ID를 가져오기 위한 기능
import { Link, useParams } from 'react-router'

import api from '../api/axios'

// 상품 ID나 로그인 회원이 변경되면
// 상세 화면의 기존 상태를 초기화
function ProductDetail({ session }) {

  const { id } = useParams()

  return (
    <ProductDetailContent
      key={`${id}:${session?.user.id ?? 'guest'}`}
      id={id}
      session={session}
    />
  )
}

function ProductDetailContent({ id, session }) {

  // 상품 정보
  const [product, setProduct] = useState(null)

  const [loading, setLoading] = useState(true)

  // 상품 정보를 다시 조회하기 위한 상태
  const [reloadCount, setReloadCount] = useState(0)

  // 조회 오류와 주문 오류를 따로 관리
  const [error, setError] = useState('')
  const [orderError, setOrderError] = useState('')

  // 주문 처리 상태
  const [ordering, setOrdering] = useState(false)

  // 주문 완료 메시지
  const [success, setSuccess] = useState('')

  // useRef:
  // 화면을 다시 그리지 않고 값을 유지할 수 있는 기능
  // 주문 버튼의 연속 클릭을 즉시 차단하기 위해 사용
  const submitting = useRef(false)

  // 회원과 상품마다 미완료 주문 요청을 구분
  const pendingKey =
    `mini-shop-pending-order:${session?.user.id}:${id}`

  // 이전 주문 요청의 결과가 확인되지 않았다면
  // 새로고침 후에도 동일한 멱등성 키를 사용
  const [pendingOrder, setPendingOrder] = useState(() => {

    if (!session) {
      return null
    }

    try {
      return JSON.parse(
        sessionStorage.getItem(pendingKey)
      )
    } catch {
      return null
    }
  })

  // 주문 수량
  const [quantity, setQuantity] = useState(
    pendingOrder?.quantity ?? 1
  )

  // ==========================================
  // 상품 상세 조회
  // ==========================================

  useEffect(() => {

    // AbortController:
    // 페이지를 벗어났을 때 진행 중인 조회 요청을 취소
    const controller = new AbortController()

    const fetchProduct = async () => {

      try {

        // GET /api/products/{id}
        const response = await api.get(`/products/${id}`, {
          signal: controller.signal,
        })

        setProduct(response.data)
        setError('')

      } catch (err) {

        if (!controller.signal.aborted) {

          setError(
            err.response?.data?.message
            ?? '상품 정보를 불러오지 못했습니다.'
          )
        }

      } finally {

        if (!controller.signal.aborted) {
          setLoading(false)
        }
      }
    }

    fetchProduct()

    return () => controller.abort()

  }, [id, reloadCount])

  // ==========================================
  // 주문 등록
  // ==========================================

  const handleOrder = async () => {

    if (!session || !product || submitting.current) {
      return
    }

    const orderQuantity = Number(quantity)

    // 기존 미완료 요청이 있다면 그대로 재시도
    // 신규 주문일 때만 현재 재고와 수량을 검사
    if (!pendingOrder && (
      !Number.isInteger(orderQuantity) ||
      orderQuantity < 1 ||
      orderQuantity > product.stockQuantity
    )) {

      setOrderError('올바른 주문 수량을 입력해 주세요.')
      return
    }

    submitting.current = true

    setOrdering(true)
    setOrderError('')
    setSuccess('')

    try {

      // crypto.randomUUID():
      // 새로운 주문 요청을 구분할 고유한 UUID 생성

      // 기존 주문의 결과가 불확실한 경우
      // 새로운 UUID를 생성하지 않고 기존 키를 재사용
      const attempt = pendingOrder ?? {
        key: crypto.randomUUID(),
        quantity: orderQuantity,
      }

      // 주문 요청 전에 멱등성 키 저장
      sessionStorage.setItem(
        pendingKey,
        JSON.stringify(attempt)
      )

      setPendingOrder(attempt)

      // POST /api/orders
      const response = await api.post(

        '/orders',

        // 백엔드 OrderCreateRequest 구조에 맞춰 전달
        {
          items: [
            {
              productId: product.id,
              quantity: attempt.quantity,
            },
          ],
        },

        // Idempotency-Key:
        // 동일한 주문의 중복 처리를 방지하는 요청 헤더
        {
          headers: {
            'Idempotency-Key': attempt.key,
          },
        }
      )

      // 주문 성공이 확인됐으므로
      // 다음 주문에서는 새로운 키를 생성할 수 있도록 삭제
      sessionStorage.removeItem(pendingKey)
      setPendingOrder(null)

      setSuccess(
        `주문이 완료되었습니다. 주문 번호: ${response.data.id}`
      )

      setQuantity(1)

      // 변경된 재고 정보를 다시 조회
      setLoading(true)
      setReloadCount(previous => previous + 1)

    } catch (err) {

      const status = err.response?.status

      // 서버가 주문을 명시적으로 거절한 경우
      if ([400, 403, 404, 409].includes(status)) {

        sessionStorage.removeItem(pendingKey)
        setPendingOrder(null)

        setOrderError(
          err.response?.data?.message
          ?? '주문할 수 없습니다.'
        )

        // 재고 부족 등의 상황을 반영하기 위해 재조회
        setLoading(true)
        setReloadCount(previous => previous + 1)

      } else {

        // 네트워크 오류나 서버 오류가 발생하면
        // 주문이 실제로 처리됐는지 확신할 수 없음
        // 기존 멱등성 키를 유지하여 중복 주문 방지
        setOrderError(
          '주문 결과를 확인하지 못했습니다. ' +
          '동일한 주문으로 다시 시도해 주세요.'
        )
      }

    } finally {

      submitting.current = false
      setOrdering(false)
    }
  }

  // 상품 조회 중
  if (loading && !product) {
    return <p>상품 정보를 불러오는 중...</p>
  }

  // 상품이 존재하지 않거나 최초 조회 실패
  if (!product) {
    return (
      <section>
        <Link to="/">← 상품 목록</Link>
        <p className="error">{error}</p>
      </section>
    )
  }

  // 주문 수량에 따른 금액 계산
  const totalPrice = product.price * Number(quantity)

  return (
    <section>

      <Link to="/" className="back-link">
        ← 상품 목록
      </Link>

      <div className="detail-card">

        <h2>{product.name}</h2>

        <p>{product.description}</p>

        <h3>{product.price.toLocaleString()}원</h3>

        <p>남은 재고: {product.stockQuantity}개</p>

        <hr />

        <div className="quantity-row">

          <label htmlFor="quantity">주문 수량</label>

          {/* Number():
              입력된 문자열을 숫자로 변환 */}

          <input
            id="quantity"
            type="number"
            min={1}
            max={Math.max(1, product.stockQuantity)}
            value={quantity}
            disabled={
              ordering ||
              Boolean(pendingOrder) ||
              product.stockQuantity === 0
            }
            onChange={event =>
              setQuantity(Number(event.target.value))
            }
          />

        </div>

        <div className="total-price">

          <span>예상 주문 금액</span>

          <strong>
            {totalPrice.toLocaleString()}원
          </strong>

        </div>

        {/* 로그인 여부에 따라 주문 버튼 구분 */}

        {session ? (

          <button
            className="order-button"
            onClick={handleOrder}
            disabled={
              ordering ||
              loading ||
              Boolean(error) ||
              (
                !pendingOrder &&
                product.stockQuantity === 0
              )
            }
          >
            {ordering
              ? '주문 처리 중...'
              : pendingOrder
                ? '동일 주문 다시 시도'
                : product.stockQuantity === 0
                  ? '품절'
                  : '주문하기'}
          </button>

        ) : (

          <Link to="/login" className="link-button">
            로그인 후 주문하기
          </Link>

        )}

        {loading && <p>상품 정보 갱신 중...</p>}

        {pendingOrder && !ordering && (
          <p>
            이전 주문의 결과가 확인되지 않았습니다.
            동일한 수량으로 다시 시도해 주세요.
          </p>
        )}

        {error && <p className="error">{error}</p>}

        {orderError && (
          <p className="error">{orderError}</p>
        )}

        {success && (
          <p className="success">{success}</p>
        )}

      </div>

    </section>
  )
}

export default ProductDetail