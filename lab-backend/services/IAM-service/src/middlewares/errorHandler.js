export function notFoundHandler(req, res, next) {
  // các route không khớp → 404
  return res.status(404).json({ status: 404, message: 'Not Found' });
}

export function errorHandler(err, req, res, next) {
  // Map một số lỗi phổ biến của Mongo/Mongoose → mã HTTP chuẩn
  let status = err.status || 500;
  let message = err.message || 'Internal Server Error';

  // Mongoose validation
  if (err.name === 'ValidationError') {
    status = 400;
    // gom message ngắn gọn
    message = Object.values(err.errors).map(e => e.message).join('; ');
  }

  // Mongo duplicate key
  if (err.code === 11000) {
  status = 409;
  message = 'Trùng dữ liệu';
  errors = {};
  const key = Object.keys(err.keyValue || {})[0] || 'field';
  const val = err.keyValue?.[key];
  errors[key] = [`${key} "${val}" đã tồn tại`];
}


  // JWT hết hạn/sai
  if (err.name === 'TokenExpiredError') {
    status = 401; message = 'Token hết hạn';
  }
  if (err.name === 'JsonWebTokenError') {
    status = 401; message = 'Token không hợp lệ';
  }

  // Không lộ stack/chi tiết nội bộ
  if (res.headersSent) return next(err);
  res.setHeader('Cache-Control', 'no-store');
  return res.status(status).json({ status, message });
}
