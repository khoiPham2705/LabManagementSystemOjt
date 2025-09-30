import 'dotenv/config';
import bcrypt from 'bcrypt';
import jwt from 'jsonwebtoken';
import User from '../models/User.js';
import Role from "../models/Role.js";
import Otp from '../models/Otp.js';
import HttpError from '../ultis/HttpError.js';
import { sendMail } from '../services/mail.service.js';
import { randomBytes } from 'crypto';
const TOKEN_AGE = 60 * 60 * 24 * 7; // 7 ngày
const LOCK_THRESHOLD = 5;
const LOCK_DURATION_MS = 24 * 60 * 60 * 1000; // 1 ngày
const PASSWORD_MAX_AGE_DAYS = 90;
const INACTIVITY_LOCK_DAYS = 30;
const PASSWORD_MAX_AGE_MS   = PASSWORD_MAX_AGE_DAYS * 24 * 60 * 60 * 1000;
const INACTIVITY_LOCK_MS    = INACTIVITY_LOCK_DAYS * 24 * 60 * 60 * 1000;

console.log('PROVIDER=', process.env.EMAIL_PROVIDER);
console.log('MAILTRAP_USER exists?', !!process.env.MAILTRAP_USER);
console.log('MAILTRAP_PASS exists?', !!process.env.MAILTRAP_PASS);


//tính tuổi theo dob
export const calculateAge = (dob) => {
  if (!dob) return null;
  const diffMs = Date.now() - new Date(dob).getTime();
  const ageDt = new Date(diffMs);
  return Math.abs(ageDt.getUTCFullYear() - 1970);
};

export const sanitize = (u) => ({
  id: u._id,
  fullName: u.fullName,
  email: u.email,
  identifyNumber: u.identifyNumber,
  phoneNumber: u.phoneNumber, 
  role: u.role,
  gender: u.gender,
  dateOfBirth: u.dateOfBirth,
  age: calculateAge(u.dateOfBirth),
  address: u.address,
  isactive: u.isactive,
  isPasswordExpired: u.isPasswordExpired,
});


//=============================== LOGIN =============================//
export const login = async ({ email, password, remember = false }) => {
  if (!email) {
    const err = new Error('Please enter email');
    err.status = 401;
    throw err;
  }
  if (!password) {
    const err = new Error('Please enter password');
    err.status = 401;
    throw err;
  }

  const user = await User.findOne({ email });
  if (!user) {
    const err = new Error('Invalid email');
    err.status = 401;
    throw err;
  }

  // Nếu đang bị khóa -> kiểm tra đã đủ 24h chưa
  if (user.isLocked) {
    if (user.lastLoginFailAt) {
      const lockedAt = new Date(user.lastLoginFailAt);
      const now = new Date();
      if (now - lockedAt >= LOCK_DURATION_MS) {
        user.isLocked = false;
        user.loginfailCount = 0;
        user.lastLoginFailAt = null;
        await user.save();
      } else {
        const err = new Error('Account is locked. Please try again after 24 hours.');
        err.status = 403;
        throw err;
      }
    }
  }

  // Kiểm tra mật khẩu
  //giờ cái password đã hash ở frontend rồi thì so sánh sao?


  const ok = await bcrypt.compare(password, user.passwordHash);
  if (!ok) {
    user.loginfailCount = (user.loginfailCount || 0) + 1;
    user.lastLoginFailAt = new Date();

    if (user.loginfailCount >= LOCK_THRESHOLD) {
      user.isLocked = true;
      await user.save();
      const err = new Error('Account is locked due to too many failed login attempts. Please try again after 24 hours.');
      err.status = 403;
      throw err;
    } else {
      await user.save();
      const err = new Error('Invalid password');
      err.status = 401;
      throw err;
    }
  }

  // ===== TÍNH CỜ HẾT HẠN MẬT KHẨU (90 ngày) – VẪN CHO LOGIN =====
  const lastChange = user.passwordChangedAt ?? user.createdAt;
  const isPasswordExpired =
    lastChange ? (Date.now() - new Date(lastChange).getTime() >= PASSWORD_MAX_AGE_MS) : false;

  //check không hoạt động 30 ngày
  if (user.lastLoginAt) {
    if (Date.now() - new Date(user.lastLoginAt).getTime() >= INACTIVITY_LOCK_MS) {
      user.isLocked = true;
      await user.save();
      const err = new Error('Account is locked due to 30 days of inactivity. Please contact admin to unlock.');
      err.status= 403
      throw err
    }
  }
  // Đăng nhập thành công: reset counters & cập nhật thời gian
  user.loginfailCount = 0;
  user.lastLoginFailAt = null;
  user.isLocked = false;
  user.lastLoginAt = new Date();
  await user.save();

  const token = jwt.sign(
    { sub: user._id, role: user.role },
    process.env.JWT_SECRET,
    { expiresIn: remember ? '30d' : '7d' }
  );

  return { token, user: sanitize(user), isPasswordExpired };
};


//Forgot password
export const forgotPassword = async ({ email }) => {
  const user = await User.findOne({ email });
  if (!user) throw new Error('Email does not exist');

  // Rate limit 30s
  const otpDoc = await Otp.findOne({ email });
  if (otpDoc && otpDoc.lastSentAt && Date.now() - otpDoc.lastSentAt.getTime() < 30 * 1000) {
    throw new Error('Please wait 30 seconds before resending OTP');
  }

  const otp = Math.floor(100000 + Math.random() * 900000).toString();
  const otpHash = await bcrypt.hash(otp, 10);
  const expiresAt = new Date(Date.now() + 10 * 60 * 1000); // 10 phút
  const lastSentAt = new Date();

  await Otp.findOneAndUpdate(
    { email },
    { otpHash, expiresAt, lastSentAt, usedAt: null, resetToken: null, resetTokenExpiresAt: null },
    { upsert: true, new: true },
  );

  await sendMail(email, 'OTP Verification', `Your OTP is ${otp}`);

  return { message: 'OTP has been sent to your email' };
};

// Xác thực OTP, trả về resetToken
export const forgotVerify = async ({ email, otp }) => {
  const otpDoc = await Otp.findOne({ email });
  if (!otpDoc || otpDoc.expiresAt < new Date() || otpDoc.usedAt) {
    throw new Error('OTP không hợp lệ hoặc đã hết hạn');
  }
  const ok = await bcrypt.compare(otp, otpDoc.otpHash);
  if (!ok) throw new Error('OTP không hợp lệ hoặc đã hết hạn');

  // Tạo resetToken ngắn hạn (random string)
  const resetToken = randomBytes(32).toString('hex');
  const resetTokenExpiresAt = new Date(Date.now() + 10 * 60 * 1000); // 10 phút

  otpDoc.resetToken = resetToken;
  otpDoc.resetTokenExpiresAt = resetTokenExpiresAt;
  otpDoc.usedAt = new Date(); // đánh dấu đã dùng OTP
  await otpDoc.save();

  return { resetToken };
};

// Đổi mật khẩu bằng resetToken
export const forgotReset = async ({ resetToken, newPassword }) => {
  const otpDoc = await Otp.findOne({ resetToken });
  if (!otpDoc || otpDoc.resetTokenExpiresAt < new Date()) {
    throw new Error('resetToken không hợp lệ hoặc đã hết hạn');
  }

  const user = await User.findOne({ email: otpDoc.email });
  if (!user) throw new Error('User không tồn tại');

  user.passwordHash = newPassword;
  await user.save();

  // Xóa OTP sau khi dùng
  await Otp.deleteOne({ _id: otpDoc._id });

  return { message: 'Đổi mật khẩu thành công' };
};


//-------------------------------CRUD-------------------------------
//  Create new user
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



//  Get all users with filter, paging, sort 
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