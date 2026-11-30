import { Link } from 'react-router-dom'
import goldenLifeLogo from '@/assets/goldenlife-logo.png'

interface GoldenLifeLogoProps {
  to?: string
  size?: 'sm' | 'md' | 'lg'
  inverted?: boolean
}

const sizeClasses = {
  sm: 'h-9',
  md: 'h-11 sm:h-12',
  lg: 'h-14 sm:h-16',
}

export function GoldenLifeLogo({
  to = '/',
  size = 'md',
  inverted = false,
}: GoldenLifeLogoProps) {
  const image = (
    <div
      className={`inline-flex items-center ${
        inverted ? 'rounded-xl bg-white/95 px-3 py-1.5 shadow-xs' : ''
      }`}
    >
      <img
        src={goldenLifeLogo}
        alt="GoldenLife"
        className={`${sizeClasses[size]} w-auto object-contain select-none`}
      />
    </div>
  )

  return to ? (
    <Link to={to} className="inline-flex items-center transition-opacity hover:opacity-90">
      {image}
    </Link>
  ) : (
    image
  )
}
