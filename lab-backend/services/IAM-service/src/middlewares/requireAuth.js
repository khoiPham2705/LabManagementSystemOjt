import jwt from 'jsonwebtoken';
import User from '../models/User.js';

export default async function requireAuth(req, res, next) {
  try {
    // Lấy token từ Cookie hoặc Header
    const auth = req.headers.authorization || '';
    const bearer = auth.startsWith('Bearer ') ? auth.slice(7) : null;
    const token = req.cookies?.token || bearer; // cookie FE, Bearer cho Postman
    if (!token) return res.status(401).json({ status: 401, message: 'Unauthorized' });

    // Xác thực JWT
    let payload;
    try {
      payload = jwt.verify(token, process.env.JWT_SECRET); // { sub, ... }
    } catch (e) {
      if (e.name === 'TokenExpiredError') {
        return res.status(401).json({ status: 401, message: 'Token hết hạn' });
      }
      return res.status(401).json({ status: 401, message: 'Token không hợp lệ' });
    }

    // Tải user + quyền (từ Role)
    const user = await User.findById(payload.sub)
      .populate({ path: 'role', select: '_id name code privileges isDefault' })
      .select('_id fullName email role isActive isLocked')
      .lean();

    if (!user) return res.status(401).json({ status: 401, message: 'Unauthorized' });
    if (!user.isActive || user.isLocked) {
      return res.status(403).json({ status: 403, message: 'Account disabled' });
    }

    // Gắn thông tin cho downstream middlewares/handlers
    req.user = {
      id: String(user._id),
      fullName: user.fullName,
      email: user.email,
      roleId: user.role?._id ? String(user.role._id) : null,
      roleCode: user.role?.code,
      roleName: user.role?.name,
      privileges: user.role?.privileges || [],  // để requirePrivilege dùng
    };
    req.userId = req.user.id; // tương thích code cũ

    return next();
  } catch (err) {
    // Không lộ lỗi nội bộ
    return res.status(500).json({ status: 500, message: 'Internal Server Error' });
  }
}
