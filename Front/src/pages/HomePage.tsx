import { useEffect, useState } from 'react'
import { fetchAllIndices } from '../services/indexService'
import type { IndexResponse } from '../types/index'

const MARKET_ORDER = ['KOSPI', 'KOSDAQ', 'DJI', 'NASDAQ']

type PageState =
  | { status: 'loading' }
  | { status: 'ready'; data: IndexResponse[] }
  | { status: 'error'; message: string }

function IndexCard({ index }: { index: IndexResponse }) {
  const isUp = index.change >= 0
  const sign = isUp ? '+' : ''
  const colorClass = isUp ? 'text-red-500' : 'text-blue-500'
  const badgeClass = isUp ? 'bg-red-50 text-red-500' : 'bg-blue-50 text-blue-500'

  return (
    <div className="rounded-2xl border border-gray-200 bg-white p-6 flex flex-col gap-2 shadow-sm hover:shadow-md transition-shadow">
      <p className="text-sm text-gray-400 font-medium">{index.name}</p>
      <p className="text-2xl font-bold text-gray-900">
        {index.currentPrice.toLocaleString()}
      </p>
      <div className="flex items-center gap-2">
        <span className={`text-sm font-medium ${colorClass}`}>
          {sign}{index.change.toFixed(2)}
        </span>
        <span className={`text-xs font-medium rounded-full px-2 py-0.5 ${badgeClass}`}>
          {sign}{index.changePercent.toFixed(2)}%
        </span>
      </div>
    </div>
  )
}

function SkeletonCard() {
  return (
    <div className="rounded-2xl border border-gray-200 bg-white p-6 flex flex-col gap-2 shadow-sm animate-pulse">
      <div className="h-4 bg-gray-200 rounded w-16" />
      <div className="h-8 bg-gray-200 rounded w-32" />
      <div className="h-4 bg-gray-100 rounded w-24" />
    </div>
  )
}

export default function HomePage() {
  const [state, setState] = useState<PageState>({ status: 'loading' })

  useEffect(() => {
    fetchAllIndices()
      .then(data => {
        const sorted = MARKET_ORDER
          .map(m => data.find(d => d.market === m))
          .filter((d): d is IndexResponse => d !== undefined)
        setState({ status: 'ready', data: sorted })
      })
      .catch(err => setState({ status: 'error', message: err.message }))
  }, [])

  return (
    <div className="min-h-screen bg-gray-50 p-8">
      <div className="max-w-4xl mx-auto">
        <h1 className="text-2xl font-bold text-gray-900 mb-6">대시보드</h1>
        <section>
          <h2 className="text-sm font-semibold text-gray-400 uppercase tracking-wider mb-3">
            주요 지수
          </h2>

          {state.status === 'loading' && (
            <div className="grid grid-cols-2 gap-4 sm:grid-cols-4">
              {MARKET_ORDER.map(m => <SkeletonCard key={m} />)}
            </div>
          )}

          {state.status === 'error' && (
            <div className="rounded-2xl border border-red-200 bg-red-50 p-6 text-red-500 text-sm">
              {state.message}
            </div>
          )}

          {state.status === 'ready' && (
            <div className="grid grid-cols-2 gap-4 sm:grid-cols-4">
              {state.data.map(index => (
                <IndexCard key={index.market} index={index} />
              ))}
            </div>
          )}
        </section>
      </div>
    </div>
  )
}
