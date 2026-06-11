export interface UserResponse {
  id: number
  name: string
  email: string
  profileImageUrl: string | null
  provider: string
  createdAt: string
}
