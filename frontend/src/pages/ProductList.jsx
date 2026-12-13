import { useState, useEffect } from 'react'

// [STEP 5-4-1 | 추가]
// Link: 다른 페이지로 이동하는 컴포넌트
import { Link } from 'react-router'

import api from '../api/axios'

function ProductList() {

  const [products, setProducts] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {

    const fetchProducts = async () => {

      try {

        const response = await api.get('/products')
        setProducts(response.data)

      } catch (err) {

        console.error(err)
        setError('상품 정보를 불러오지 못했습니다.')

      } finally {

        setLoading(false)
      }
    }

    fetchProducts()

  }, [])

  return (
    <section>

      <h2>상품 목록</h2>

      {loading && <p>상품을 불러오는 중...</p>}

      {error && <p className="error">{error}</p>}

      <div className="product-list">

        {products.map(product => (

          <div className="product-card" key={product.id}>

            <h3>{product.name}</h3>

            <p>가격: {product.price.toLocaleString()}원</p>

            <p>재고: {product.stockQuantity}개</p>

            <p>{product.description}</p>

            {/* [STEP 5-4-1 | 추가]
                상품 ID를 이용하여 상세 페이지 이동 */}

            <Link
              className="link-button"
              to={`/products/${product.id}`}
            >
              상세 보기
            </Link>

          </div>

        ))}

      </div>

    </section>
  )
}

export default ProductList