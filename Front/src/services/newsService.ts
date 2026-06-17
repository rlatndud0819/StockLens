export interface NewsArticle {
  title: string
  description: string
  link: string
  pubDate: string
}

export interface NewsResponse {
  ticker: string
  stockName: string
  articles: NewsArticle[]
  aiSummary: string
}

import { API_BASE_URL } from '../config/api'

const BASE_URL = API_BASE_URL

function authHeaders() {
  const token = localStorage.getItem('accessToken')
  return {
    'Content-Type': 'application/json',
    Authorization: `Bearer ${token}`,
  }
}

export async function getNews(ticker: string, stockName: string): Promise<NewsResponse> {
  const params = new URLSearchParams({ stockName })
  const res = await fetch(`${BASE_URL}/api/news/${ticker}?${params}`, {
    headers: authHeaders(),
  })
  if (!res.ok) throw new Error(`뉴스 조회 실패 (${res.status})`)
  return res.json()
}
