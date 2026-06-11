export interface WatchlistItem {
  id: number
  userId: number
  ticker: string
  stockName: string
  market: string
  createdAt: string
}

export interface WatchlistRequest {
  ticker: string
  stockName: string
  market: string
}
