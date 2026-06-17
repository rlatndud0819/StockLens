import type { IndexResponse } from '../types/index'
import { API_BASE_URL } from '../config/api'

const BASE_URL = API_BASE_URL

export async function fetchAllIndices(): Promise<IndexResponse[]> {
  const res = await fetch(`${BASE_URL}/api/indices`)
  if (!res.ok) throw new Error(`지수 조회 실패 (${res.status})`)
  return res.json()
}
