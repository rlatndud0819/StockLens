import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { fetchMe } from '../services/userService'
import {
  getPortfolios,
  createPortfolio,
  deletePortfolio,
  getPortfolioItems,
  addPortfolioItem,
  deletePortfolioItem,
} from '../services/portfolioService'
import type { Portfolio, PortfolioItem } from '../types/portfolio'

const MARKETS = ['NASDAQ', 'NYSE', 'KOSPI', 'KOSDAQ']

const EMPTY_FORM = { ticker: '', stockName: '', market: 'NASDAQ', quantity: '', avgPrice: '' }

export default function PortfolioPage() {
  const [userId, setUserId]             = useState<number | null>(null)
  const [portfolios, setPortfolios]     = useState<Portfolio[]>([])
  const [selectedId, setSelectedId]     = useState<number | null>(null)
  const [items, setItems]               = useState<PortfolioItem[]>([])
  const [pageLoading, setPageLoading]   = useState(true)
  const [itemsLoading, setItemsLoading] = useState(false)
  const [pageError, setPageError]       = useState<string | null>(null)

  // 포트폴리오 생성 폼
  const [newName, setNewName]       = useState('')
  const [creating, setCreating]     = useState(false)
  const [createError, setCreateError] = useState<string | null>(null)

  // 종목 추가 폼
  const [form, setForm]             = useState(EMPTY_FORM)
  const [adding, setAdding]         = useState(false)
  const [addError, setAddError]     = useState<string | null>(null)

  // 초기 로드
  useEffect(() => {
    fetchMe()
      .then(user => {
        setUserId(user.id)
        return getPortfolios(user.id)
      })
      .then(list => {
        setPortfolios(list)
        if (list.length > 0) setSelectedId(list[0].id)
      })
      .catch(err => setPageError(err.message))
      .finally(() => setPageLoading(false))
  }, [])

  // 탭 변경 시 종목 조회
  useEffect(() => {
    if (selectedId == null) return
    setItemsLoading(true)
    getPortfolioItems(selectedId)
      .then(setItems)
      .catch(err => setPageError(err.message))
      .finally(() => setItemsLoading(false))
  }, [selectedId])

  async function handleCreatePortfolio() {
    if (!userId || !newName.trim()) return
    setCreating(true)
    setCreateError(null)
    try {
      const created = await createPortfolio(userId, newName.trim())
      setPortfolios(prev => [...prev, created])
      setSelectedId(created.id)
      setNewName('')
    } catch (err: unknown) {
      setCreateError(err instanceof Error ? err.message : '생성 실패')
    } finally {
      setCreating(false)
    }
  }

  async function handleDeletePortfolio(portfolio: Portfolio) {
    if (!userId) return
    if (!confirm(`'${portfolio.name}' 포트폴리오를 삭제할까요?`)) return
    try {
      await deletePortfolio(userId, portfolio.id)
      const next = portfolios.filter(p => p.id !== portfolio.id)
      setPortfolios(next)
      if (selectedId === portfolio.id) {
        setSelectedId(next.length > 0 ? next[0].id : null)
        setItems([])
      }
    } catch (err: unknown) {
      alert(err instanceof Error ? err.message : '삭제 실패')
    }
  }

  async function handleAddItem() {
    if (!selectedId || !form.ticker.trim()) return
    const qty = parseFloat(form.quantity)
    const avg = parseFloat(form.avgPrice)
    if (isNaN(qty) || isNaN(avg) || qty <= 0 || avg <= 0) {
      setAddError('수량과 평균단가는 0보다 큰 숫자여야 합니다.')
      return
    }
    setAdding(true)
    setAddError(null)
    try {
      const newItem = await addPortfolioItem(selectedId, {
        ticker: form.ticker.trim().toUpperCase(),
        stockName: form.stockName.trim() || form.ticker.trim().toUpperCase(),
        market: form.market,
        quantity: qty,
        avgPrice: avg,
      })
      setItems(prev => [...prev, newItem])
      setForm(EMPTY_FORM)
    } catch (err: unknown) {
      setAddError(err instanceof Error ? err.message : '추가 실패')
    } finally {
      setAdding(false)
    }
  }

  async function handleDeleteItem(item: PortfolioItem) {
    if (!selectedId) return
    try {
      await deletePortfolioItem(selectedId, item.id)
      setItems(prev => prev.filter(i => i.id !== item.id))
    } catch (err: unknown) {
      alert(err instanceof Error ? err.message : '삭제 실패')
    }
  }

  const totalInvestment = items.reduce(
    (sum, item) => sum + item.quantity * item.avgPrice, 0
  )

  if (pageLoading) {
    return (
      <div className="min-h-screen bg-gray-50 p-8">
        <div className="max-w-3xl mx-auto space-y-4 animate-pulse">
          <div className="h-8 bg-gray-200 rounded w-32" />
          <div className="flex gap-2">
            {[...Array(3)].map((_, i) => <div key={i} className="h-9 bg-gray-200 rounded-lg w-24" />)}
          </div>
          <div className="h-64 bg-white border border-gray-200 rounded-2xl" />
        </div>
      </div>
    )
  }

  if (pageError) {
    return (
      <div className="min-h-screen bg-gray-50 p-8">
        <div className="max-w-3xl mx-auto rounded-2xl border border-red-200 bg-red-50 p-6 text-red-500 text-sm">
          {pageError}
        </div>
      </div>
    )
  }

  return (
    <div className="min-h-screen bg-gray-50 p-8">
      <div className="max-w-3xl mx-auto">
        <h1 className="text-2xl font-bold text-gray-900 mb-6">포트폴리오</h1>

        {/* 포트폴리오 생성 */}
        <div className="bg-white border border-gray-200 rounded-2xl p-5 mb-5 shadow-sm">
          <p className="text-sm font-medium text-gray-700 mb-3">새 포트폴리오</p>
          <div className="flex gap-2">
            <input
              type="text"
              placeholder="포트폴리오 이름"
              value={newName}
              onChange={e => setNewName(e.target.value)}
              onKeyDown={e => e.key === 'Enter' && handleCreatePortfolio()}
              className="flex-1 border border-gray-200 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-gray-300"
            />
            <button
              onClick={handleCreatePortfolio}
              disabled={creating || !newName.trim()}
              className="px-4 py-2 rounded-lg bg-gray-900 text-white text-sm font-medium hover:bg-gray-700 transition-colors disabled:opacity-40 disabled:cursor-not-allowed"
            >
              {creating ? '생성 중…' : '생성'}
            </button>
          </div>
          {createError && <p className="mt-2 text-xs text-red-500">{createError}</p>}
        </div>

        {portfolios.length === 0 ? (
          <div className="rounded-2xl border border-gray-200 bg-white p-10 text-center text-gray-400 text-sm">
            포트폴리오가 없습니다. 위에서 먼저 만들어보세요.
          </div>
        ) : (
          <>
            {/* 탭 */}
            <div className="flex items-center gap-2 mb-5 flex-wrap">
              {portfolios.map(p => (
                <div key={p.id} className="flex items-center">
                  <button
                    onClick={() => setSelectedId(p.id)}
                    className={`px-4 py-1.5 rounded-lg text-sm font-medium transition-colors ${
                      selectedId === p.id
                        ? 'bg-gray-900 text-white'
                        : 'bg-white border border-gray-200 text-gray-600 hover:bg-gray-50'
                    }`}
                  >
                    {p.name}
                  </button>
                  <button
                    onClick={() => handleDeletePortfolio(p)}
                    className="ml-1 text-gray-300 hover:text-red-400 text-xs px-1 transition-colors"
                    title="포트폴리오 삭제"
                  >
                    ✕
                  </button>
                </div>
              ))}
            </div>

            {/* 종목 추가 폼 */}
            <div className="bg-white border border-gray-200 rounded-2xl p-5 mb-5 shadow-sm">
              <p className="text-sm font-medium text-gray-700 mb-3">종목 추가</p>
              <div className="grid grid-cols-2 gap-2 sm:grid-cols-3">
                <input
                  type="text"
                  placeholder="티커 (예: AAPL)"
                  value={form.ticker}
                  onChange={e => setForm(f => ({ ...f, ticker: e.target.value }))}
                  className="border border-gray-200 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-gray-300"
                />
                <input
                  type="text"
                  placeholder="종목명 (선택)"
                  value={form.stockName}
                  onChange={e => setForm(f => ({ ...f, stockName: e.target.value }))}
                  className="border border-gray-200 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-gray-300"
                />
                <select
                  value={form.market}
                  onChange={e => setForm(f => ({ ...f, market: e.target.value }))}
                  className="border border-gray-200 rounded-lg px-3 py-2 text-sm bg-white focus:outline-none focus:ring-2 focus:ring-gray-300"
                >
                  {MARKETS.map(m => <option key={m} value={m}>{m}</option>)}
                </select>
                <input
                  type="number"
                  placeholder="수량"
                  value={form.quantity}
                  onChange={e => setForm(f => ({ ...f, quantity: e.target.value }))}
                  className="border border-gray-200 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-gray-300"
                />
                <input
                  type="number"
                  placeholder="평균단가"
                  value={form.avgPrice}
                  onChange={e => setForm(f => ({ ...f, avgPrice: e.target.value }))}
                  className="border border-gray-200 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-gray-300"
                />
                <button
                  onClick={handleAddItem}
                  disabled={adding || !form.ticker.trim()}
                  className="px-4 py-2 rounded-lg bg-gray-900 text-white text-sm font-medium hover:bg-gray-700 transition-colors disabled:opacity-40 disabled:cursor-not-allowed"
                >
                  {adding ? '추가 중…' : '추가'}
                </button>
              </div>
              {addError && <p className="mt-2 text-xs text-red-500">{addError}</p>}
            </div>

            {/* 종목 리스트 */}
            {itemsLoading ? (
              <div className="space-y-3 animate-pulse">
                {[...Array(3)].map((_, i) => (
                  <div key={i} className="bg-white border border-gray-200 rounded-2xl p-4">
                    <div className="flex justify-between">
                      <div className="space-y-2">
                        <div className="h-4 bg-gray-200 rounded w-24" />
                        <div className="h-3 bg-gray-100 rounded w-32" />
                      </div>
                      <div className="h-8 w-12 bg-gray-100 rounded-lg" />
                    </div>
                  </div>
                ))}
              </div>
            ) : items.length === 0 ? (
              <div className="rounded-2xl border border-gray-200 bg-white p-10 text-center text-gray-400 text-sm">
                보유 종목이 없습니다. 위에서 종목을 추가해보세요.
              </div>
            ) : (
              <>
                <ul className="space-y-3 mb-4">
                  {items.map(item => {
                    const invested = item.quantity * item.avgPrice
                    return (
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
                        <div className="flex items-center gap-6 text-right">
                          <div>
                            <p className="text-xs text-gray-400">수량</p>
                            <p className="text-sm font-medium text-gray-900">{item.quantity}</p>
                          </div>
                          <div>
                            <p className="text-xs text-gray-400">평균단가</p>
                            <p className="text-sm font-medium text-gray-900">
                              {item.avgPrice.toLocaleString()}
                            </p>
                          </div>
                          <div>
                            <p className="text-xs text-gray-400">매입금액</p>
                            <p className="text-sm font-medium text-gray-900">
                              {invested.toLocaleString()}
                            </p>
                          </div>
                          <button
                            onClick={() => handleDeleteItem(item)}
                            className="text-xs text-gray-400 hover:text-red-500 px-3 py-1.5 rounded-lg hover:bg-red-50 transition-colors"
                          >
                            삭제
                          </button>
                        </div>
                      </li>
                    )
                  })}
                </ul>

                {/* 총 매입금액 */}
                <div className="bg-white border border-gray-200 rounded-2xl px-5 py-4 flex justify-between items-center shadow-sm">
                  <span className="text-sm font-medium text-gray-500">총 매입금액</span>
                  <span className="text-base font-bold text-gray-900">
                    {totalInvestment.toLocaleString()}
                  </span>
                </div>
              </>
            )}
          </>
        )}
      </div>
    </div>
  )
}
