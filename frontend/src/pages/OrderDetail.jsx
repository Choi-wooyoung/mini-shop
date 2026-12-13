// [STEP 5-4-2 | 추가]

import { useState, useEffect, useRef } from 'react'
import { Link, useParams } from 'react-router'
import api from '../api/axios'

// 주문 번호가 변경되면 화면 상태 초기화
function OrderDetail() {

  const { id } = useParams()

  return <OrderDetailContent key={id} id={id} />
}

function OrderDetailContent({ id }) {

  // 주문 상세 정보
  const [order, setOrder] = useState(null)

  const [loading, setLoading] = useState(true)
  const [canceling, setCanceling] = useState(false)

  const [error, setError] = useState('')
  const [cancelError, setCancelError] = useState('')
  const [success, setSuccess] = useState('')

  // 주문 정보를 다시 조회하기 위한 상태
  const [reloadCount, setReloadCount] = useState(0)

  // 취소 버튼 연속 클릭 방지
  const submitting = useRef(false)

  // ==========================================
  // 주문 상세 조회
  // ==========================================

  useEffect(() => {

    const controller = new AbortController()

    const fetchOrder = async () => {

      try {

        // GET /api/orders/{id}
        const response = await api.get(`/orders/${id}`, {
          signal: controller.signal,
        })

        if (!controller.signal.aborted) {
          setOrder(response.data)
          setError('')
        }

      } catch (err) {

        if (!controller.signal.aborted) {
          setError(
            err.response?.data?.message
            ?? '주문 정보를 불러오지 못했습니다.'
          )
        }

      } finally {

        if (!controller.signal.aborted) {
          setLoading(false)
        }
      }
    }

    fetchOrder()

    return () => controller.abort()

  }, [id, reloadCount])

  // ==========================================
  // 주문 취소
  // ==========================================

  const handleCancel = async () => {

    // 이미 취소되었거나 처리 중인 주문은 요청하지 않음
    if (
      !order ||
      order.status !== 'ORDERED' ||
      submitting.current
    ) {
      return
    }

    // confirm():
    // 사용자에게 확인 또는 취소 선택창을 표시
    const confirmed = window.confirm(
      '정말 주문을 취소하시겠습니까?'
    )

    if (!confirmed) {
      return
    }

    submitting.current = true

    setCanceling(true)
    setCancelError('')
    setSuccess('')

    try {

      // POST /api/orders/{id}/cancel
      // 백엔드에서 주문 취소 및 재고 복구 처리
      const response = await api.post(
        `/orders/${id}/cancel`
      )

      // 취소된 주문 정보로 화면 갱신
      setOrder(response.data)

      setSuccess(
        '주문이 취소되었습니다.'
      )

    } catch (err) {

      setCancelError(
        err.response?.data?.message
        ?? '취소 결과를 확인하지 못했습니다.'
      )

      // 취소가 실제로 처리되었는지 재조회
      setLoading(true)
      setReloadCount(previous => previous + 1)

    } finally {

      submitting.current = false
      setCanceling(false)
    }
  }

  // ==========================================
  // 화면 출력
  // ==========================================

  if (loading && !order) {
    return <p>주문 정보를 불러오는 중...</p>
  }

  if (error || !order) {
    return (
      <section>

        <Link to="/orders">← 주문 내역</Link>

        <p className="error">
          {error || '주문 정보가 없습니다.'}
        </p>

      </section>
    )
  }

  return (
    <section>

      <Link to="/orders" className="back-link">
        ← 주문 내역
      </Link>

      <div className="order-detail">

        <h2>주문 상세 정보</h2>

        <p>주문 번호: #{order.id}</p>

        <p>
          주문 일시: {
            order.createdAt
              .replace('T', ' ')
              .slice(0, 19)
          }
        </p>

        <p>

          주문 상태: {' '}

          <span className={
            order.status === 'ORDERED'
              ? 'status-ordered'
              : 'status-canceled'
          }>

            {order.status === 'ORDERED'
              ? '주문 완료'
              : '주문 취소'}

          </span>

        </p>

        {/* 취소된 주문이면 취소 일시 표시 */}
        {order.canceledAt && (

          <p>
            취소 일시: {
              order.canceledAt
                .replace('T', ' ')
                .slice(0, 19)
            }
          </p>

        )}

        <h3>주문 상품</h3>

        <div className="table-wrapper">

          <table className="data-table">

            <thead>

              <tr>
                <th>상품명</th>
                <th>주문 단가</th>
                <th>수량</th>
                <th>금액</th>
              </tr>

            </thead>

            <tbody>

              {order.items.map(item => (

                <tr key={item.productId}>

                  <td>{item.productName}</td>

                  <td>
                    {item.unitPrice.toLocaleString()}원
                  </td>

                  <td>{item.quantity}개</td>

                  <td>
                    {item.lineAmount.toLocaleString()}원
                  </td>

                </tr>

              ))}

            </tbody>

          </table>

        </div>

        <div className="total-price">

          <span>총 주문 금액</span>

          <strong>
            {order.totalAmount.toLocaleString()}원
          </strong>

        </div>

        {/* 주문 완료 상태일 때만 취소 버튼 표시 */}
        {order.status === 'ORDERED' && (

          <button
            className="cancel-button"
            onClick={handleCancel}
            disabled={canceling || loading}
          >
            {canceling ? '취소 처리 중...' : '주문 취소'}
          </button>

        )}

        {loading && <p>주문 정보 갱신 중...</p>}

        {cancelError && (
          <p className="error">{cancelError}</p>
        )}

        {success && (
          <p className="success">{success}</p>
        )}

      </div>

    </section>
  )
}

export default OrderDetail