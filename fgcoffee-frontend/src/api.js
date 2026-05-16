const API_HOST = window.location.hostname
const API_PORT = '8080'
export const API_BASE = `http://${API_HOST}:${API_PORT}/api`

export const IMG_PLACEHOLDER = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDAwIiBoZWlnaHQ9IjMwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iNDAwIiBoZWlnaHQ9IjMwMCIgZmlsbD0iI2U1ZTVlYSIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBmb250LXNpemU9IjE4IiBmaWxsPSIjODY4NjhiIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBkeT0iLjNlbSIgZm9udC1mYW1pbHk9InNhbnMtc2VyaWYiPuWbvueJh+WKoOi9veWksei0pTwvdGV4dD48L3N2Zz4='

export const getImageUrl = (image) => {
  if (!image) return IMG_PLACEHOLDER
  if (image.startsWith('http://') || image.startsWith('https://') || image.startsWith('data:')) return image
  return `http://${API_HOST}:${API_PORT}${image.startsWith('/') ? '' : '/'}${image}`
}
