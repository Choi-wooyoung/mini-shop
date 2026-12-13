// [STEP 5-4-2 | 추가]

import { useState, useEffect } from 'react'
import { Link } from 'react-router'
import api from '../api/axios'

function OrderList() {

  // 현재 페이지 번호
  // 백엔드에서는 0부터 시작
  const [page, setPage] = useState(0)

  // 한 페이지에 표시할 주문 개수
  const size = 10

  // 백엔드에서 반환한 페이지 정보
  const [orderPage, setOrderPage] = useState(null)

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  // page 값이 변경될 때마다 주문 목록 재조회
  useEffect(() => {

    // AbortController:
    // 페이지 이동 시 기존 조회 요청을 취소하기 위해 사용
    const controller = new AbortController()

    const fetchOrders = async () => {

      try {

        // params:
        // URL 뒤에 Query Parameter를 추가하는 기능
        // GET /api/orders?page=0&size=10
        const response = await api.get('/orders', {
          params: {
            page,
            size,
          },
          signal: controller.signal,
        })

        if (!controller.signal.aborted) {
          setOrderPage(response.data)
          setError('')
        }

      } catch (err) {

        if (!controller.signal.aborted) {
          setError(
            err.response?.data?.message
            ?? '주문 내역을 불러오지 못했습니다.'
          )
        }

      } finally {

        if (!controller.signal.aborted) {
          setLoading(false)
        }
      }
    }

    fetchOrders()

    return () => controller.abort()

    // page가 변경되면 useEffect 다시 실행
  }, [page])

  // 페이지 이동 함수
  const changePage = nextPage => {

    setLoading(true)
    setError('')
    setPage(nextPage)
  }

  return (
    <section>

      <h2>내 주문 내역</h2>

      {loading && <p>주문 내역을 불러오는 중...</p>}

      {error && <p className="error">{error}</p>}

      {!loading && !error && orderPage && (

        <>

          <p>전체 주문: {orderPage.totalElements}건</p>

          {orderPage.content.length === 0 ? (

            <p>주문 내역이 없습니다.</p>

          ) : (

            <div className="table-wrapper">

              <table className="data-table">

                <thead>
                  <tr>
                    <th>주문 번호</th>
                    <th>주문 일시</th>
                    <th>주문 금액</th>
                    <th>상태</th>
                    <th>상세</th>
                  </tr>
                </thead>

                <tbody>

                  {/* content:
                      현재 페이지에 포함된 주문 목록 */}

                  {orderPage.content.map(order => (

                    <tr key={order.id}>

                      <td>#{order.id}</td>

                      <td>
                        {order.createdAt
                          .replace('T', ' ')
                          .slice(0, 19)}
                      </td>

                      <td>
                        {order.totalAmount.toLocaleString()}원
                      </td>

                      <td>

                        <span className={
                          order.status === 'ORDERED'
                            ? 'status-ordered'
                            : 'status-canceled'
                        }>

                          {order.status === 'ORDERED'
                            ? '주문 완료'
                            : '주문 취소'}

                        </span>

                      </td>

                      <td>

                        <Link to={`/orders/${order.id}`}>
                          상세 보기
                        </Link>

                      </td>

                    </tr>

                  ))}

                </tbody>

              </table>

            </div>

          )}

          {/* 페이지 이동 영역 */}
          {orderPage.totalPages > 0 && (

            <div className="pagination">

              <button
                disabled={!orderPage.hasPrevious}
                onClick={() => changePage(page - 1)}
              >
                이전
              </button>

              <span>
                {page + 1} / {orderPage.totalPages} 페이지
              </span>

              <button
                disabled={!orderPage.hasNext}
                onClick={() => changePage(page + 1)}
              >
                다음
              </button>

            </div>

          )}

        </>

      )}

    </section>
  )
}

export default OrderList