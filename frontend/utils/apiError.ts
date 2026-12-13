/** Extract the HTTP status from an ofetch/$fetch error, if any. */
export function getErrorStatus(error: any): number | null {
  const status = error?.status ?? error?.response?.status ?? error?.statusCode
  return typeof status === 'number' ? status : null
}

/** Backend error message (`{ error: "..." }`), if the response carried one. */
export function getBackendError(error: any): string | null {
  const message = error?.data?.error || error?.response?._data?.error
  return typeof message === 'string' && message.trim() ? message : null
}

/**
 * Human-readable message for a failed request.
 * A failure without any HTTP status means the request never reached the
 * server (offline / DNS / connection refused) and must not be reported as
 * e.g. a wrong-password error.
 */
export function getErrorMessage(error: any, fallback: string): string {
  const backend = getBackendError(error)
  if (backend) return backend
  if (getErrorStatus(error) === null) {
    return '网络连接失败，请检查网络后重试'
  }
  return fallback
}
