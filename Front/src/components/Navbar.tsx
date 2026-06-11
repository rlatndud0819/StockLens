import { useEffect, useState } from 'react'
import { NavLink, useNavigate } from 'react-router-dom'
import { fetchMe } from '../services/userService'
import type { UserResponse } from '../types/user'

const NAV_ITEMS = [
  { label: '대시보드',   to: '/' },
  { label: '관심종목',   to: '/watchlist' },
  { label: '포트폴리오', to: '/portfolio' },
]

export default function Navbar() {
  const navigate = useNavigate()
  const [user, setUser] = useState<UserResponse | null>(null)

  useEffect(() => {
    fetchMe()
      .then(setUser)
      .catch(() => setUser(null))
  }, [])

  function handleLogout() {
    localStorage.removeItem('accessToken')
    localStorage.removeItem('refreshToken')
    navigate('/login')
  }

  return (
    <nav className="sticky top-0 z-50 border-b border-gray-200 bg-white">
      <div className="max-w-4xl mx-auto flex items-center justify-between px-8 h-14">

        <div className="flex items-center gap-1">
          <span className="text-base font-bold text-gray-900 mr-4">StockLens</span>
          {NAV_ITEMS.map(({ label, to }) => (
            <NavLink
              key={to}
              to={to}
              end={to === '/'}
              className={({ isActive }) =>
                `px-3 py-1.5 rounded-lg text-sm font-medium transition-colors ${
                  isActive
                    ? 'bg-gray-100 text-gray-900'
                    : 'text-gray-500 hover:text-gray-900 hover:bg-gray-50'
                }`
              }
            >
              {label}
            </NavLink>
          ))}
        </div>

        <div className="flex items-center gap-3">
          {user && (
            <>
              {user.profileImageUrl ? (
                <img
                  src={user.profileImageUrl}
                  alt={user.name}
                  className="w-7 h-7 rounded-full object-cover"
                />
              ) : (
                <div className="w-7 h-7 rounded-full bg-gray-200 flex items-center justify-center text-xs font-bold text-gray-600">
                  {user.name.charAt(0)}
                </div>
              )}
              <span className="text-sm text-gray-700">{user.name}</span>
            </>
          )}
          <button
            onClick={handleLogout}
            className="text-sm font-medium text-gray-500 hover:text-gray-900 px-3 py-1.5 rounded-lg hover:bg-gray-50 transition-colors"
          >
            로그아웃
          </button>
        </div>

      </div>
    </nav>
  )
}
