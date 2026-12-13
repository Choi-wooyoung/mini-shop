import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'

// [STEP 5-3 | 추가]
// BrowserRouter:
// 브라우저 주소를 기준으로 화면을 이동할 수 있게 한다.
import { BrowserRouter } from 'react-router'

import './index.css'
import App from './App.jsx'

createRoot(document.getElementById('root')).render(
  <StrictMode>

    {/* App 내부에서 React Router를 사용할 수 있도록 설정 */}
    <BrowserRouter>
      <App />
    </BrowserRouter>

  </StrictMode>,
)