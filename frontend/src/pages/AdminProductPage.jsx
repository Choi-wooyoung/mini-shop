// [STEP 5-5-1 | 추가]

import { useState, useEffect, useRef } from 'react'
import api from '../api/axios'

// 신규 상품을 등록할 때 사용할 초기 입력값
const EMPTY_FORM = {
  name: '',
  price: '',
  stockQuantity: '',
  description: '',
}

function AdminProductPage() {

  // 상품 목록
  const [products, setProducts] = useState([])

  // 상품 등록 및 수정에 사용할 입력값
  const [form, setForm] = useState(EMPTY_FORM)

  // 수정 중인 상품 정보
  // null이면 신규 등록 상태
  const [editingProduct, setEditingProduct] = useState(null)

  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)

  const [listError, setListError] = useState('')
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  // 상품 목록을 다시 조회하기 위한 상태
  const [reloadCount, setReloadCount] = useState(0)

  // 연속 클릭으로 인한 중복 요청 방지
  const submitting = useRef(false)

  // ==========================================
  // 1. 상품 목록 조회
  // ==========================================

  useEffect(() => {

    const controller = new AbortController()

    const fetchProducts = async () => {

      try {

        const response = await api.get('/products', {
          signal: controller.signal,
        })

        if (!controller.signal.aborted) {
          setProducts(response.data)
          setListError('')
        }

      } catch (err) {

        if (!controller.signal.aborted) {
          setListError(
            err.response?.data?.message
            ?? '상품 목록을 불러오지 못했습니다.'
          )
        }

      } finally {

        if (!controller.signal.aborted) {
          setLoading(false)
        }
      }
    }

    fetchProducts()

    return () => controller.abort()

  }, [reloadCount])

  // 상품 목록 재조회
  const reloadProducts = () => {

    setLoading(true)
    setListError('')
    setReloadCount(previous => previous + 1)
  }

  // ==========================================
  // 2. 입력값 관리
  // ==========================================

  const handleChange = event => {

    // 구조 분해 할당:
    // 입력 요소에서 name과 value를 가져옴
    const { name, value } = event.target

    setForm(previous => ({

      // 기존 입력값 유지
      ...previous,

      // 변경된 입력 항목만 수정
      [name]: value,
    }))
  }

  // 입력 양식 초기화
  const resetForm = () => {

    setForm(EMPTY_FORM)
    setEditingProduct(null)
  }

  // ==========================================
  // 3. 상품 수정 준비
  // ==========================================

  const handleEdit = product => {

    setEditingProduct(product)

    // 수정할 상품 정보를 입력창에 표시
    setForm({
      name: product.name,
      price: product.price,
      stockQuantity: product.stockQuantity,
      description: product.description ?? '',
    })

    setError('')
    setSuccess('')

    // 화면 상단의 입력 양식으로 이동
    window.scrollTo({
      top: 0,
      behavior: 'smooth',
    })
  }

  // ==========================================
  // 4. 상품 등록 및 수정
  // ==========================================

  const handleSubmit = async event => {

    // form 제출 시 브라우저 새로고침 방지
    event.preventDefault()

    if (submitting.current) {
      return
    }

    setError('')
    setSuccess('')

    // 입력받은 값을 백엔드 DTO 형식에 맞게 변환
    const request = {
      name: form.name.trim(),
      price: Number(form.price),
      stockQuantity: Number(form.stockQuantity),
      description: form.description,
    }

    // 가격과 재고는 Java int 범위의 정수로 제한
    if (
      !request.name ||
      form.price === '' ||
      form.stockQuantity === '' ||
      !Number.isInteger(request.price) ||
      !Number.isInteger(request.stockQuantity) ||
      request.price < 0 ||
      request.stockQuantity < 0 ||
      request.price > 2147483647 ||
      request.stockQuantity > 2147483647
    ) {

      setError('상품 정보를 올바르게 입력해 주세요.')
      return
    }

    submitting.current = true
    setSaving(true)

    try {

      if (editingProduct) {

        // ==================================
        // 기존 상품 수정
        // ==================================

        // PUT /api/products/{id}
        await api.put(
          `/products/${editingProduct.id}`,
          {
            ...request,

            // 낙관적 락:
            // 처음 조회했던 상품의 버전을 함께 전달
            version: editingProduct.version,
          }
        )

        setSuccess('상품이 수정되었습니다.')

      } else {

        // ==================================
        // 신규 상품 등록
        // ==================================

        // POST /api/products
        await api.post('/products', request)

        setSuccess('상품이 등록되었습니다.')
      }

      // 등록 또는 수정 완료 후 입력값 초기화
      resetForm()

      // 변경된 상품 목록 다시 조회
      reloadProducts()

    } catch (err) {

      if (err.response?.status === 409) {

        // 다른 사용자가 상품을 먼저 수정했을 가능성
        // 기존 입력값과 version은 그대로 유지
        setError(
          '상품 정보가 변경되었거나 충돌이 발생했습니다. ' +
          '최신 상품 정보를 확인한 후 다시 수정해 주세요.'
        )

        reloadProducts()

      } else {

        setError(
          err.response?.data?.message
          ?? '상품 처리 결과를 확인하지 못했습니다. ' +
             '상품 목록을 확인한 후 다시 시도해 주세요.'
        )
      }

    } finally {

      submitting.current = false
      setSaving(false)
    }
  }

  // ==========================================
  // 5. 상품 삭제
  // ==========================================

  const handleDelete = async product => {

    if (submitting.current) {
      return
    }

    const confirmed = window.confirm(
      `${product.name} 상품을 삭제하시겠습니까?`
    )

    if (!confirmed) {
      return
    }

    submitting.current = true
    setSaving(true)

    setError('')
    setSuccess('')

    try {

      // DELETE /api/products/{id}
      await api.delete(`/products/${product.id}`)

      setSuccess('상품이 삭제되었습니다.')

      // 수정 중이던 상품을 삭제했다면 입력창 초기화
      if (editingProduct?.id === product.id) {
        resetForm()
      }

      reloadProducts()

    } catch (err) {

      setError(
        err.response?.data?.message
        ?? '상품 삭제 결과를 확인하지 못했습니다.'
      )

    } finally {

      submitting.current = false
      setSaving(false)
    }
  }

  // ==========================================
  // 6. 화면 출력
  // ==========================================

  return (
    <section>

      <h2>관리자 상품 관리</h2>

      {/* 상품 등록 및 수정 양식 */}
      <div className="admin-form">

        <h3>
          {editingProduct
            ? `상품 수정 - #${editingProduct.id}`
            : '신규 상품 등록'}
        </h3>

        {/* 수정 시 현재 입력 양식의 상품 버전 표시 */}
        {editingProduct && (
          <p>조회 당시 버전: {editingProduct.version}</p>
        )}

        <form onSubmit={handleSubmit}>

          <fieldset disabled={saving}>

            <label htmlFor="name">상품명</label>

            <input
              id="name"
              name="name"
              value={form.name}
              onChange={handleChange}
              maxLength={100}
              required
            />

            <label htmlFor="price">가격</label>

            <input
              id="price"
              name="price"
              type="number"
              min={0}
              max={2147483647}
              step={1}
              value={form.price}
              onChange={handleChange}
              required
            />

            <label htmlFor="stockQuantity">재고 수량</label>

            <input
              id="stockQuantity"
              name="stockQuantity"
              type="number"
              min={0}
              max={2147483647}
              step={1}
              value={form.stockQuantity}
              onChange={handleChange}
              required
            />

            <label htmlFor="description">상품 설명</label>

            {/* textarea:
                여러 줄의 문자열을 입력하는 요소 */}
            <textarea
              id="description"
              name="description"
              value={form.description}
              onChange={handleChange}
              maxLength={500}
              rows={4}
            />

            <div className="admin-actions">

              <button type="submit">

                {saving
                  ? '처리 중...'
                  : editingProduct
                    ? '수정 완료'
                    : '상품 등록'}

              </button>

              {editingProduct && (

                <button
                  type="button"
                  className="secondary-button"
                  onClick={resetForm}
                >
                  수정 취소
                </button>

              )}

            </div>

          </fieldset>

        </form>

      </div>

      {error && <p className="error">{error}</p>}

      {success && <p className="success">{success}</p>}

      {/* 상품 목록 */}
      <div className="admin-list-header">

        <h3>등록된 상품 목록</h3>

        <button
          className="secondary-button"
          onClick={reloadProducts}
          disabled={loading || saving}
        >
          새로고침
        </button>

      </div>

      {loading && <p>상품 정보를 불러오는 중...</p>}

      {listError && <p className="error">{listError}</p>}

      {!loading && !listError && products.length === 0 && (
        <p>등록된 상품이 없습니다.</p>
      )}

      {!listError && (

        <div className="table-wrapper">

          <table className="data-table">

            <thead>

              <tr>
                <th>ID</th>
                <th>상품명</th>
                <th>가격</th>
                <th>재고</th>
                <th>버전</th>
                <th>관리</th>
              </tr>

            </thead>

            <tbody>

              {products.map(product => (

                <tr key={product.id}>

                  <td>{product.id}</td>

                  <td>{product.name}</td>

                  <td>
                    {product.price.toLocaleString()}원
                  </td>

                  <td>{product.stockQuantity}개</td>

                  <td>{product.version}</td>

                  <td>

                    <div className="admin-actions">

                      <button
                        className="edit-button"
                        disabled={saving || loading}
                        onClick={() => handleEdit(product)}
                      >
                        수정
                      </button>

                      <button
                        className="cancel-button"
                        disabled={saving || loading}
                        onClick={() => handleDelete(product)}
                      >
                        삭제
                      </button>

                    </div>

                  </td>

                </tr>

              ))}

            </tbody>

          </table>

        </div>

      )}

    </section>
  )
}

export default AdminProductPage