import type { Portfolio, PortfolioItem, PortfolioItemRequest } from '../types/portfolio'

import { API_BASE_URL } from '../config/api'

const BASE_URL = API_BASE_URL

function authHeaders() {
  const token = localStorage.getItem('accessToken')
  return {
    'Content-Type': 'application/json',
    Authorization: `Bearer ${token}`,
  }
}

export async function getPortfolios(userId: number): Promise<Portfolio[]> {
  const res = await fetch(`${BASE_URL}/api/users/${userId}/portfolios`, {
    headers: authHeaders(),
  })
  if (!res.ok) throw new Error(`포트폴리오 조회 실패 (${res.status})`)
  return res.json()
}

export async function createPortfolio(userId: number, name: string): Promise<Portfolio> {
  const res = await fetch(`${BASE_URL}/api/users/${userId}/portfolios`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify({ name }),
  })
  if (!res.ok) throw new Error(`포트폴리오 생성 실패 (${res.status})`)
  return res.json()
}

export async function deletePortfolio(userId: number, portfolioId: number): Promise<void> {
  const res = await fetch(`${BASE_URL}/api/users/${userId}/portfolios/${portfolioId}`, {
    method: 'DELETE',
    headers: authHeaders(),
  })
  if (!res.ok) throw new Error(`포트폴리오 삭제 실패 (${res.status})`)
}

export async function getPortfolioItems(portfolioId: number): Promise<PortfolioItem[]> {
  const res = await fetch(`${BASE_URL}/api/portfolios/${portfolioId}/items`, {
    headers: authHeaders(),
  })
  if (!res.ok) throw new Error(`종목 조회 실패 (${res.status})`)
  return res.json()
}

export async function addPortfolioItem(
  portfolioId: number,
  body: PortfolioItemRequest,
): Promise<PortfolioItem> {
  const res = await fetch(`${BASE_URL}/api/portfolios/${portfolioId}/items`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify(body),
  })
  if (!res.ok) throw new Error(`종목 추가 실패 (${res.status})`)
  return res.json()
}

export async function deletePortfolioItem(portfolioId: number, itemId: number): Promise<void> {
  const res = await fetch(`${BASE_URL}/api/portfolios/${portfolioId}/items/${itemId}`, {
    method: 'DELETE',
    headers: authHeaders(),
  })
  if (!res.ok) throw new Error(`종목 삭제 실패 (${res.status})`)
}
