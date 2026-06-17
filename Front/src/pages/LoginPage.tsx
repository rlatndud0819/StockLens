import { API_BASE_URL } from '../config/api'

export default function LoginPage() {
  return (
    <div className="flex min-h-screen items-center justify-center">
      <div className="flex flex-col items-center gap-6">
        <h1 className="text-3xl font-bold">StockLens</h1>
        <p className="text-gray-500">소셜 계정으로 로그인하세요</p>
        <div className="flex flex-col gap-3 w-64">
          <a
            href={`${API_BASE_URL}/oauth2/authorization/google`}
            className="flex items-center justify-center gap-2 rounded-lg border px-4 py-3 hover:bg-gray-50 transition-colors"
          >
            Google로 로그인
          </a>
          <a
            href={`${API_BASE_URL}/oauth2/authorization/naver`}
            className="flex items-center justify-center gap-2 rounded-lg bg-green-500 text-white px-4 py-3 hover:bg-green-600 transition-colors"
          >
            네이버로 로그인
          </a>
        </div>
      </div>
    </div>
  )
}
