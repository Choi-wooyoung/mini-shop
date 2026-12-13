// [STEP 5-5-2 | 추가]

import { useState, useEffect } from 'react'
import api from '../api/axios'

function AdminSalesPage() {

  // 전체 매출 통계
  const [summary, setSummary] = useState(null)

  // 일별 매출 통계
  const [dailySales, setDailySales] = useState([])

  // 상품별 매출 통계
  const [productSales, setProductSales] = useState([])

  // 사용자가 입력하는 날짜
  const [startDate, setStartDate] = useState('')
  const [endDate, setEndDate] = useState('')

  // 실제 API 조회에 사용할 날짜 조건
  // 입력값과 조회 조건을 분리하여
  // 조회 버튼을 눌렀을 때만 API 요청
  const [filter, setFilter] = useState({
    startDate: '',
    endDate: '',
  })

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [dateError, setDateError] = useState('')

  // ==========================================
  // 1. 매출 통계 조회
  // ==========================================

  useEffect(() => {

    const controller = new AbortController()

    const fetchSales = async () => {

      try {

        // 날짜 조건을 담을 객체
        const params = {}

        // 날짜가 입력된 경우에만 조건 추가
        if (filter.startDate) {
          params.startDate = filter.startDate
        }

        if (filter.endDate) {
          params.endDate = filter.endDate
        }

        // Promise.all():
        // 여러 비동기 요청을 동시에 실행하고
        // 모든 요청이 완료될 때까지 기다림

        const [
          summaryResponse,
          dailyResponse,
          productResponse,
        ] = await Promise.all([

          // 전체 매출 통계
          api.get('/sales/summary', {
            signal: controller.signal,
          }),

          // 일별 매출 통계
          api.get('/sales/daily', {
            params,
            signal: controller.signal,
          }),

          // 상품별 매출 통계
          api.get('/sales/products', {
            params,
            signal: controller.signal,
          }),

        ])

        if (!controller.signal.aborted) {

          setSummary(summaryResponse.data)
          setDailySales(dailyResponse.data)
          setProductSales(productResponse.data)

          setError('')
        }

      } catch (err) {

        if (!controller.signal.aborted) {

          setError(
            err.response?.data?.message
            ?? '매출 통계를 불러오지 못했습니다.'
          )
        }

      } finally {

        if (!controller.signal.aborted) {
          setLoading(false)
        }
      }
    }

    fetchSales()

    return () => controller.abort()

    // 조회 조건이 변경되면 통계 재조회
  }, [filter])

  // ==========================================
  // 2. 기간별 매출 조회
  // ==========================================

  const handleSearch = event => {

    event.preventDefault()

    setDateError('')

    // 시작일이 종료일보다 늦으면 조회하지 않음
    if (startDate && endDate && startDate > endDate) {

      setDateError(
        '시작 날짜는 종료 날짜보다 늦을 수 없습니다.'
      )

      return
    }

    setLoading(true)
    setError('')

    // 조회 조건이 변경되면 useEffect 실행
    setFilter({
      startDate,
      endDate,
    })
  }

  // ==========================================
  // 3. 조회 조건 초기화
  // ==========================================

  const handleReset = () => {

    setStartDate('')
    setEndDate('')

    setDateError('')
    setError('')
    setLoading(true)

    // 날짜 조건 없이 전체 기간 조회
    setFilter({
      startDate: '',
      endDate: '',
    })
  }

  // ==========================================
  // 4. 일별 매출 그래프 계산
  // ==========================================

  // reduce():
  // 배열의 데이터를 순서대로 확인하면서
  // 하나의 결과값을 계산하는 메서드
  // 여기서는 가장 높은 일별 매출액을 구함

  const maxSales = dailySales.reduce(
    (max, item) => Math.max(max, item.totalSales),
    0
  )

  // ==========================================
  // 5. 화면 출력
  // ==========================================

  return (
    <section>

      <h2>관리자 매출 통계</h2>

      {loading && <p>매출 정보를 불러오는 중...</p>}

      {error && <p className="error">{error}</p>}

      {/* 전체 매출 통계 */}

      {!loading && !error && summary && (

        <div className="sales-summary">

          <div className="sales-card">

            <p>전체 매출액</p>

            <h2>
              {summary.totalSales.toLocaleString()}원
            </h2>

          </div>

          <div className="sales-card">

            <p>전체 유효 주문 건수</p>

            <h2>
              {summary.orderCount.toLocaleString()}건
            </h2>

          </div>

        </div>

      )}

      {/* 날짜 조회 조건 */}

      <div className="sales-filter">

        <h3>기간별 조회</h3>

        <p>
          날짜 조건은 일별·상품별 매출에 적용됩니다.
        </p>

        <form
          className="sales-filter-form"
          onSubmit={handleSearch}
        >

          <div>

            <label htmlFor="startDate">
              시작 날짜
            </label>

            {/* type="date":
                날짜를 선택할 수 있는 입력창 */}

            <input
              id="startDate"
              type="date"
              value={startDate}
              onChange={event =>
                setStartDate(event.target.value)
              }
            />

          </div>

          <div>

            <label htmlFor="endDate">
              종료 날짜
            </label>

            <input
              id="endDate"
              type="date"
              value={endDate}
              onChange={event =>
                setEndDate(event.target.value)
              }
            />

          </div>

          <button
            type="submit"
            disabled={loading}
          >
            조회
          </button>

          <button
            type="button"
            className="secondary-button"
            onClick={handleReset}
            disabled={loading}
          >
            초기화
          </button>

        </form>

        {dateError && (
          <p className="error">{dateError}</p>
        )}

      </div>

      {!loading && !error && (

        <>

          {/* 현재 적용된 조회 조건 */}

          <p>
            조회 기간: {
              filter.startDate || '제한 없음'
            } ~ {
              filter.endDate || '제한 없음'
            }
          </p>

          {/* ==================================
              일별 매출 통계
              ================================== */}

          <div className="sales-section">

            <h3>일별 매출 통계</h3>

            {dailySales.length === 0 ? (

              <p>조회된 매출 데이터가 없습니다.</p>

            ) : (

              <>

                {/* 일별 매출 그래프 */}

                <div className="sales-chart">

                  {dailySales.map(item => (

                    <div
                      className="chart-row"
                      key={item.salesDate}
                    >

                      <span className="chart-date">
                        {item.salesDate}
                      </span>

                      <div className="chart-track">

                        {/* 가장 높은 매출액을 100%로 설정
                            나머지 매출액은 비율에 따라 표시 */}

                        <div
                          className="chart-bar"
                          style={{
                            width: `${
                              maxSales === 0
                                ? 0
                                : item.totalSales
                                  / maxSales * 100
                            }%`,
                          }}
                        />

                      </div>

                      <span className="chart-value">
                        {item.totalSales.toLocaleString()}원
                      </span>

                    </div>

                  ))}

                </div>

                {/* 일별 매출 테이블 */}

                <div className="table-wrapper">

                  <table className="data-table">

                    <thead>

                      <tr>
                        <th>날짜</th>
                        <th>주문 건수</th>
                        <th>매출액</th>
                      </tr>

                    </thead>

                    <tbody>

                      {dailySales.map(item => (

                        <tr key={item.salesDate}>

                          <td>{item.salesDate}</td>

                          <td>
                            {item.orderCount.toLocaleString()}건
                          </td>

                          <td>
                            {item.totalSales.toLocaleString()}원
                          </td>

                        </tr>

                      ))}

                    </tbody>

                  </table>

                </div>

              </>

            )}

          </div>

          {/* ==================================
              상품별 매출 통계
              ================================== */}

          <div className="sales-section">

            <h3>상품별 매출 통계</h3>

            {productSales.length === 0 ? (

              <p>조회된 판매 데이터가 없습니다.</p>

            ) : (

              <div className="table-wrapper">

                <table className="data-table">

                  <thead>

                    <tr>
                      <th>상품 ID</th>
                      <th>상품명</th>
                      <th>총 판매 수량</th>
                      <th>총 매출액</th>
                    </tr>

                  </thead>

                  <tbody>

                    {productSales.map(item => (

                      <tr key={item.productId}>

                        <td>{item.productId}</td>

                        <td>{item.productName}</td>

                        <td>
                          {item.totalQuantity.toLocaleString()}개
                        </td>

                        <td>
                          {item.totalSales.toLocaleString()}원
                        </td>

                      </tr>

                    ))}

                  </tbody>

                </table>

              </div>

            )}

          </div>

        </>

      )}

    </section>
  )
}

export default AdminSalesPage