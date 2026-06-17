import type { UserResponse } from '../types/user'
import { API_BASE_URL } from '../config/api'

const BASE_URL = API_BASE_URL

export async function fetchMe(): Promise<UserResponse> {
  const token = localStorage.getItem('accessToken')
  const res = await fetch(`${BASE_URL}/api/users/me`, {
    headers: { Authorization: `Bearer ${token}` },
  })
  if (!res.ok) throw new Error(`사용자 정보 조회 실패 (${res.status})`)
  return res.json()
}
