export interface Portfolio {
  id: number
  userId: number
  name: string
  createdAt: string
  updatedAt: string
}

export interface PortfolioItem {
  id: number
  portfolioId: number
  ticker: string
  stockName: string
  market: string
  quantity: number
  avgPrice: number
  createdAt: string
  updatedAt: string
}

export interface PortfolioItemRequest {
  ticker: string
  stockName: string
  market: string
  quantity: number
  avgPrice: number
}
