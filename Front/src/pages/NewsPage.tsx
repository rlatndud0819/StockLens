import { useEffect, useState } from 'react'
import { useParams, useSearchParams } from 'react-router-dom'
import { getNews } from '../services/newsService'
import type { NewsResponse } from '../services/newsService'

export default function NewsPage() {
  const { ticker } = useParams<{ ticker: string }>()
  const [searchParams] = useSearchParams()
  const stockName = searchParams.get('stockName') || ticker || ''

  const [data, setData] = useState<NewsResponse | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    if (!ticker) return
    setLoading(true)
    setError(null)
    getNews(ticker, stockName)
      .then(setData)
      .catch(err => setError(err.message))
      .finally(() => setLoading(false))
  }, [ticker, stockName])

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-50 p-8">
        <div className="max-w-3xl mx-auto space-y-4 animate-pulse">
          <div className="h-8 bg-gray-200 rounded w-48" />
          <div className="h-24 bg-white border border-gray-200 rounded-2xl" />
          {[...Array(5)].map((_, i) => (
            <div key={i} className="h-20 bg-white border border-gray-200 rounded-2xl" />
          ))}
        </div>
      </div>
    )
  }

  if (error) {
    return (
      <div className="min-h-screen bg-gray-50 p-8">
        <div className="max-w-3xl mx-auto rounded-2xl border border-red-200 bg-red-50 p-6 text-red-500 text-sm">
          {error}
        </div>
      </div>
    )
  }

  return (
    <div className="min-h-screen bg-gray-50 p-8">
      <div className="max-w-3xl mx-auto">
        <div className="mb-6">
          <h1 className="text-2xl font-bold text-gray-900">
            {data?.stockName ?? ticker} 뉴스
          </h1>
          <p className="text-sm text-gray-400 mt-1">{ticker}</p>
        </div>

        {/* AI 요약 */}
        {data?.aiSummary && (
          <div className="bg-white border border-gray-200 rounded-2xl p-5 mb-6 shadow-sm">
            <div className="flex items-center gap-2 mb-3">
              <span className="text-xs font-semibold bg-gray-900 text-white rounded-full px-2.5 py-0.5">
                AI 요약
              </span>
            </div>
            <p className="text-sm text-gray-700 leading-relaxed whitespace-pre-line">
              {data.aiSummary}
            </p>
          </div>
        )}

        {/* 뉴스 목록 */}
        {data?.articles && data.articles.length === 0 ? (
          <div className="rounded-2xl border border-gray-200 bg-white p-10 text-center text-gray-400 text-sm">
            관련 뉴스가 없습니다.
          </div>
        ) : (
          <ul className="space-y-3">
            {data?.articles.map((article, i) => (
              <li key={i} className="bg-white border border-gray-200 rounded-2xl px-5 py-4 shadow-sm">
                <a
                  href={article.link}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="group"
                >
                  <p className="text-sm font-semibold text-gray-900 group-hover:text-blue-600 transition-colors">
                    {article.title}
                  </p>
                  {article.description && (
                    <p className="text-xs text-gray-500 mt-1 line-clamp-2">
                      {article.description}
                    </p>
                  )}
                  <p className="text-xs text-gray-300 mt-2">{article.pubDate}</p>
                </a>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  )
}
