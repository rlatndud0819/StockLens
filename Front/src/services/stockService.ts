import type { StockResponse } from '../types/stock'

const BASE_URL = 'http://localhost:8080'

export async function fetchStock(ticker: string, market: string): Promise<StockResponse> {
  const res = await fetch(`${BASE_URL}/api/stocks/${ticker}?market=${market}`)
  if (!res.ok) throw new Error(`${ticker} 조회 실패 (${res.status})`)
  return res.json()
}
