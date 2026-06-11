export interface StockResponse {
  ticker: string
  stockName: string
  market: string
  currentPrice: number
  previousClose: number
  change: number
  changePercent: number
  currency: string
}
