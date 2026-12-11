interface ErrorBannerProps {
  message: string | null
  onClose?: () => void
}

export function ErrorBanner({ message, onClose }: ErrorBannerProps) {
  if (!message) return null

  return (
    <div role="alert" className="error-banner">
      <span>{message}</span>
      {onClose && (
        <button type="button" className="btn-link" onClick={onClose} aria-label="Cerrar error">
          ×
        </button>
      )}
    </div>
  )
}
