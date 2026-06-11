import type { IndexResponse } from '../types/index'

const BASE_URL = 'http://localhost:8080'

export async function fetchAllIndices(): Promise<IndexResponse[]> {
  const res = await fetch(`${BASE_URL}/api/indices`)
  if (!res.ok) throw new Error(`지수 조회 실패 (${res.status})`)
  return res.json()
}
