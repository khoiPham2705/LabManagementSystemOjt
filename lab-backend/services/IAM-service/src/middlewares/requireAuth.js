// middlewares/requireAuth.js
import jwt from 'jsonwebtoken';
import User from '../models/User.js';
import Privilege from '../models/Privilege.js';

export default async function requireAuth(req, res, next) {
  try {
    const auth = req.headers.authorization || '';
    const bearer = auth.startsWith('Bearer ') ? auth.slice(7) : null;
    const token = req.cookies?.token || bearer;
    if (!token) return res.status(401).json({ status: 401, message: 'Unauthorized' });

    let payload;
    try {
      payload = jwt.verify(token, process.env.JWT_SECRET);
    } catch (e) {
      return res.status(401).json({ status: 401, message: e.name === 'TokenExpiredError' ? 'Token hết hạn' : 'Token không hợp lệ' });
    }

    const user = await User.findById(payload.sub)
      .populate({ path: 'role', select: '_id roleName roleCode privileges isDefault' })
      .select('_id fullName email role isActive isLocked')
      .lean();

    if (!user) return res.status(401).json({ status: 401, message: 'Unauthorized' });
    if (!user.isActive || user.isLocked) {
      return res.status(403).json({ status: 403, message: 'Account disabled' });
    }

    // Lấy tên quyền theo mảng ObjectId trong role.privileges
    const privIds = (user.role?.privileges || []).map(String);
    const privDocs = privIds.length
      ? await Privilege.find({ _id: { $in: privIds } }).select('privilegeName').lean()
      : [];

    const privilegeCodes = privDocs.map(p => p.privilegeName); 

    req.user = {
      id: String(user._id),
      fullName: user.fullName,
      email: user.email,
      roleId: user.role?._id ? String(user.role._id) : null,
      roleCode: user.role?.roleCode,
      roleName: user.role?.roleName,
      privileges: privIds,
      privilegeCodes,
    };
    req.userId = req.user.id;

    next();
  } catch (err) {
    return res.status(500).json({ status: 500, message: 'Internal Server Error' });
  }
}
