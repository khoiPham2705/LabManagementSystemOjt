export default class HttpError extends Error {
  constructor(status = 500, message = 'Internal Server Error') {
    super(message);
    this.status = status;
  }
  static badRequest(msg) { return new HttpError(400, msg); }
  static unauthorized(msg = 'Unauthorized') { return new HttpError(401, msg); }
  static forbidden(msg = 'Forbidden') { return new HttpError(403, msg); }
  static notFound(msg = 'Not Found') { return new HttpError(404, msg); }
  static conflict(msg = 'Conflict') { return new HttpError(409, msg); }
}