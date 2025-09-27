import 'dotenv/config';
import bcrypt from 'bcrypt';
import jwt from 'jsonwebtoken';
import User from '../models/User.js';
import Role from "../models/Role.js";

const TOKEN_AGE = 60 * 60 * 24 * 7; // 7 ngày
const LOCK_THRESHOLD = 5;
const LOCK_DURATION_MS = 24 * 60 * 60 * 1000; // 1 ngày


console.log('PROVIDER=', process.env.EMAIL_PROVIDER);
console.log('MAILTRAP_USER exists?', !!process.env.MAILTRAP_USER);
console.log('MAILTRAP_PASS exists?', !!process.env.MAILTRAP_PASS);

export const sanitize = (u) => ({
  id: u._id,
  fullName: u.fullName,
  email: u.email,
  identifyNumber: u.identifyNumber,
  phoneNumber: u.phoneNumber,
  role: u.role,
  gender: u.gender,
  dateOfBirth: u.dateOfBirth,
  age: u.age, 
  address: u.address,
  isactive: u.isactive,
});


export const login = async ({ email, password }) => {
  if(!email)
  {
    const errro= new Errow('vui ')
    errro.status = 401

  }
  if(!password)
    return Promise.reject(new Error('Mật khẩu là bắt buộc'));
  const user = await User.findOne({ email });
  if (!user) {
    const err = new Error('Sai Email');
    err.status = 401;
    throw err;
  }

  // Nếu đang bị khóa -> kiểm tra đã đủ 24h chưa
  if (user.isLocked) {
    if (user.lastLoginFailAt) {
      const lockedAt = new Date(user.lastLoginFailAt);
      const now = new Date();
      if (now - lockedAt >= LOCK_DURATION_MS) {
        // Mở khóa tự động sau 24h
        user.isLocked = false;
        user.loginfailCount = 0;
        user.lastLoginFailAt = null;
        await user.save();
      } else {
        const err = new Error('Tài khoản bị khóa. Vui lòng thử lại sau 24 giờ.');
        err.status = 403;
        throw err;
      }
    } else {
      // Không có thời điểm khóa -> vẫn từ chối (an toàn)
      const err = new Error('Tài khoản bị khóa.');
      err.status = 403;
      throw err;
    }
  }

  const ok = await bcrypt.compare(password, user.passwordHash);
  if (!ok) {
    // tăng bộ đếm fail và set thời điểm fail cuối
    user.loginfailCount = (user.loginfailCount || 0) + 1;
    user.lastLoginFailAt = new Date();

    if (user.loginfailCount >= LOCK_THRESHOLD) {
      user.isLocked = true;
      await user.save();
      const err = new Error('Tài khoản bị khóa do quá nhiều lần đăng nhập sai. Thử lại sau 24 giờ.');
      err.status = 403;
      throw err;
    } else {
      await user.save();
      const err = new Error('Sai mật khẩu');
      err.status = 401;
      throw err;
    }
  }

  // Đăng nhập thành công: reset counters và cập nhật lastLoginAt
  user.loginfailCount = 0;
  user.lastLoginFailAt = null;
  user.isLocked = false;
  user.lastLoginAt = new Date();
  await user.save();

  const token = jwt.sign(
    { sub: user._id, role: user.role },
    process.env.JWT_SECRET,
    { expiresIn: TOKEN_AGE }
  );

  return { token, user: sanitize(user) };
};


//-------------------------------CRUD-------------------------------

//=============================== Create new user =============================//
export const createUser = async ({ fullName, email, password, identifyNumber, gender, phoneNumber, role, dateOfBirth, address }) => {
  try {
    const passwordHash = await bcrypt.hash(password, 10);
    const newUser = await User.create({
      fullName,
      email,
      passwordHash, 
      identifyNumber,
      phoneNumber,
      gender,
      role,
      address,
      dateOfBirth,
    });
    return newUser;
  } catch (err) {
    if (err.name === 'ValidationError') {
      // gom các message từ validator thành chuỗi ngắn gọn
      const messages = Object.values(err.errors).map(e => e.message).join('; ');
      const error = new Error(messages);
      error.status = 400;
      throw error;
    }
    // duplicate key (unique) -> trả lỗi thân thiện
    if (err.code === 11000) {
      const key = Object.keys(err.keyValue)[0];
      const error = new Error(`${key} đã tồn tại`);
      error.status = 409;
      throw error;
    }
    throw err;
  }
};



//=============================== Get all users with filter, paging, sort =============================//
function parseBool(v) {
  if (v === undefined) return undefined;
  const s = String(v).toLowerCase();
  return s === "true" ? true : s === "false" ? false : undefined;
}

export async function listUsers(params = {}) {
  const {
    page = 1,
    limit = 20,
    q,
    role,           // roleId (ObjectId string)
    roleCode,       // e.g. 'ADMIN'
    gender,         // 'MALE' | 'FEMALE'
    isActive,       // 'true' | 'false'
    sort = "createdAt:desc",
  } = params;

  // ----- filter -----
  const filter = {};

  if (q) {
    const safe = String(q).trim().replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
    const regex = new RegExp(safe, "i");
    filter.$or = [
      { fullName: regex },
      { email: regex },
      { phoneNumber: regex },
      { identifyNumber: regex },
      { address: regex },
    ];
  }

  if (role) filter.role = role;

  //  tra _id theo roleCode
  if (!filter.role && roleCode) {
    const r = await Role.findOne({ code: roleCode }).select("_id").lean();
    if (r) filter.role = r._id; // nếu không tìm thấy thì bỏ qua filter role
  }

  if (gender) filter.gender = gender;

  const active = parseBool(isActive);
  if (active !== undefined) filter.isActive = active;

  // ----- paging & sort -----
  const pageNum  = Math.max(parseInt(page, 10) || 1, 1);
  const limitNum = Math.min(Math.max(parseInt(limit, 10) || 20, 1), 100);
  const skip     = (pageNum - 1) * limitNum;

  const [sortField, sortDirRaw] = String(sort).split(":");
  const sortDir = (sortDirRaw === "asc" || sortDirRaw === "1") ? 1 : -1;
  const sortObj = { [sortField || "createdAt"]: sortDir };

  // ----- query -----
  const projection = "-passwordHash -__v";
  const roleSelect = "_id roleName roleCode roleDescription privileges isDefault";

  const [items, total] = await Promise.all([
    User.find(filter)
      .populate({ path: "role", select: roleSelect })
      .select(projection)
      .sort(sortObj)
      .skip(skip)
      .limit(limitNum)
      .lean(),
    User.countDocuments(filter),
  ]);

  return {
    items,
    pagination: {
      page: pageNum,
      limit: limitNum,
      total,
      pages: Math.ceil(total / limitNum),
    },
  };
}
//=============================== UPDATE USER =============================//