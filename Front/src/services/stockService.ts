import type { StockResponse } from '../types/stock'
import { API_BASE_URL } from '../config/api'

const BASE_URL = API_BASE_URL

export async function fetchStock(ticker: string, market: string): Promise<StockResponse> {
  const res = await fetch(`${BASE_URL}/api/stocks/${ticker}?market=${market}`)
  if (!res.ok) throw new Error(`${ticker} 조회 실패 (${res.status})`)
  return res.json()
}
