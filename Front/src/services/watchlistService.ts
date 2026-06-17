import type { WatchlistItem, WatchlistRequest } from '../types/watchlist'

import { API_BASE_URL } from '../config/api'

const BASE_URL = API_BASE_URL

function authHeaders() {
  const token = localStorage.getItem('accessToken')
  return {
    'Content-Type': 'application/json',
    Authorization: `Bearer ${token}`,
  }
}

export async function getWatchlist(userId: number): Promise<WatchlistItem[]> {
  const res = await fetch(`${BASE_URL}/api/users/${userId}/watchlist`, {
    headers: authHeaders(),
  })
  if (!res.ok) throw new Error(`관심종목 조회 실패 (${res.status})`)
  return res.json()
}

export async function addWatchlistItem(userId: number, body: WatchlistRequest): Promise<WatchlistItem> {
  const res = await fetch(`${BASE_URL}/api/users/${userId}/watchlist`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify(body),
  })
  if (!res.ok) throw new Error(`관심종목 추가 실패 (${res.status})`)
  return res.json()
}

export async function deleteWatchlistItem(userId: number, ticker: string): Promise<void> {
  const res = await fetch(`${BASE_URL}/api/users/${userId}/watchlist/${ticker}`, {
    method: 'DELETE',
    headers: authHeaders(),
  })
  if (!res.ok) throw new Error(`관심종목 삭제 실패 (${res.status})`)
}
