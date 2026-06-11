import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import { fetchMe } from '../services/userService'
import { getWatchlist, addWatchlistItem, deleteWatchlistItem } from '../services/watchlistService'
import type { WatchlistItem } from '../types/watchlist'

const MARKETS = ['NASDAQ', 'NYSE', 'KOSPI', 'KOSDAQ']

export default function WatchlistPage() {
  const [userId, setUserId]     = useState<number | null>(null)
  const [items, setItems]       = useState<WatchlistItem[]>([])
  const [loading, setLoading]   = useState(true)
  const [error, setError]       = useState<string | null>(null)

  const [ticker, setTicker]     = useState('')
  const [stockName, setStockName] = useState('')
  const [market, setMarket]     = useState('NASDAQ')
  const [adding, setAdding]     = useState(false)
  const [addError, setAddError] = useState<string | null>(null)

  const tickerRef = useRef<HTMLInputElement>(null)

  useEffect(() => {
    fetchMe()
      .then(user => {
        setUserId(user.id)
        return getWatchlist(user.id)
      })
      .then(data => setItems(data))
      .catch(err => setError(err.message))
      .finally(() => setLoading(false))
  }, [])

  async function handleAdd() {
    if (!userId || !ticker.trim()) return
    setAdding(true)
    setAddError(null)
    try {
      const newItem = await addWatchlistItem(userId, {
        ticker: ticker.trim().toUpperCase(),
        stockName: stockName.trim() || ticker.trim().toUpperCase(),
        market,
      })
      setItems(prev => [newItem, ...prev])
      setTicker('')
      setStockName('')
      tickerRef.current?.focus()
    } catch (err: unknown) {
      setAddError(err instanceof Error ? err.message : '추가 실패')
    } finally {
      setAdding(false)
    }
  }

  async function handleDelete(item: WatchlistItem) {
    if (!userId) return
    try {
      await deleteWatchlistItem(userId, item.ticker)
      setItems(prev => prev.filter(i => i.id !== item.id))
    } catch (err: unknown) {
      alert(err instanceof Error ? err.message : '삭제 실패')
    }
  }

  function handleKeyDown(e: React.KeyboardEvent) {
    if (e.key === 'Enter') handleAdd()
  }

  return (
    <div className="min-h-screen bg-gray-50 p-8">
      <div className="max-w-2xl mx-auto">
        <h1 className="text-2xl font-bold text-gray-900 mb-6">관심종목</h1>

        {/* 추가 폼 */}
        <div className="bg-white border border-gray-200 rounded-2xl p-5 mb-6 shadow-sm">
          <div className="flex gap-2 flex-wrap">
            <input
              ref={tickerRef}
              type="text"
              placeholder="티커 (예: AAPL)"
              value={ticker}
              onChange={e => setTicker(e.target.value)}
              onKeyDown={handleKeyDown}
              className="flex-1 min-w-0 border border-gray-200 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-gray-300"
            />
            <input
              type="text"
              placeholder="종목명 (선택)"
              value={stockName}
              onChange={e => setStockName(e.target.value)}
              onKeyDown={handleKeyDown}
              className="flex-1 min-w-0 border border-gray-200 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-gray-300"
            />
            <select
              value={market}
              onChange={e => setMarket(e.target.value)}
              className="border border-gray-200 rounded-lg px-3 py-2 text-sm bg-white focus:outline-none focus:ring-2 focus:ring-gray-300"
            >
              {MARKETS.map(m => <option key={m} value={m}>{m}</option>)}
            </select>
            <button
              onClick={handleAdd}
              disabled={adding || !ticker.trim()}
              className="px-4 py-2 rounded-lg bg-gray-900 text-white text-sm font-medium hover:bg-gray-700 transition-colors disabled:opacity-40 disabled:cursor-not-allowed"
            >
              {adding ? '추가 중…' : '추가'}
            </button>
          </div>
          {addError && (
            <p className="mt-2 text-xs text-red-500">{addError}</p>
          )}
        </div>

        {/* 목록 */}
        {loading && (
          <div className="space-y-3">
            {[...Array(3)].map((_, i) => (
              <div key={i} className="bg-white border border-gray-200 rounded-2xl p-4 animate-pulse">
                <div className="flex justify-between items-center">
                  <div className="space-y-2">
                    <div className="h-4 bg-gray-200 rounded w-24" />
                    <div className="h-3 bg-gray-100 rounded w-16" />
                  </div>
                  <div className="h-8 w-12 bg-gray-100 rounded-lg" />
                </div>
              </div>
            ))}
          </div>
        )}

        {error && (
          <div className="rounded-2xl border border-red-200 bg-red-50 p-5 text-red-500 text-sm">
            {error}
          </div>
        )}

        {!loading && !error && items.length === 0 && (
          <div className="rounded-2xl border border-gray-200 bg-white p-10 text-center text-gray-400 text-sm">
            관심종목이 없습니다. 위에서 종목을 추가해보세요.
          </div>
        )}

        {!loading && items.length > 0 && (
          <ul className="space-y-3">
            {items.map(item => (
              <li
                key={item.id}
                className="bg-white border border-gray-200 rounded-2xl px-5 py-4 flex items-center justify-between shadow-sm"
              >
                <div className="flex items-center gap-4">
                  <div>
                    <Link
                      to={`/news/${item.ticker}?stockName=${encodeURIComponent(item.stockName)}`}
                      className="text-sm font-semibold text-gray-900 hover:text-blue-600 transition-colors"
                    >
                      {item.stockName}
                    </Link>
                    <p className="text-xs text-gray-400 mt-0.5">{item.ticker}</p>
                  </div>
                  <span className="text-xs font-medium bg-gray-100 text-gray-500 rounded-full px-2 py-0.5">
                    {item.market}
                  </span>
                </div>
                <button
                  onClick={() => handleDelete(item)}
                  className="text-xs text-gray-400 hover:text-red-500 px-3 py-1.5 rounded-lg hover:bg-red-50 transition-colors"
                >
                  삭제
                </button>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  )
}
