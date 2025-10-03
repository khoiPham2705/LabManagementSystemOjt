export function notFoundHandler(req, res, next) {
  return res.status(404).json({ status: 404, message: 'Not Found' });
}

export function errorHandler(err, req, res, next) {
  let status  = err.status || 500;
  let message = err.message || 'Internal Server Error';
  let error   = undefined; // per-field map

  if (err?.error && typeof err.error === 'object') {
    error = err.error;
  }

  if (err?.name === 'ValidationError' && err.errors) {
    status = status === 500 ? 400 : status;
    message = 'Validation failed';
    error = error || {};
    for (const [field, e] of Object.entries(err.errors)) {
      error[field] = e.message || 'Invalid value';
    }
  }

  if (err?.code === 11000) {
    status = 409;
    message = 'Conflict';
    error = error || {};
    for (const k of Object.keys(err.keyValue || {})) {
      error[k] = `${k} is already in use`;
    }
  }

  // JWT errors
  if (err?.name === 'TokenExpiredError') {
    status = 401; message = 'Token hết hạn';
  }
  if (err?.name === 'JsonWebTokenError') {
    status = 401; message = 'Token không hợp lệ';
  }

  if (res.headersSent) return next(err);
  res.setHeader('Cache-Control', 'no-store');

  const payload = { status, message };
  if (error) payload.error = error;

  return res.status(status).json(payload);
}
