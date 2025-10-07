import 'dotenv/config';
import bcrypt from 'bcrypt';
import jwt from 'jsonwebtoken';
import User from '../models/User.js';
import Role from "../models/Role.js";
import Otp from '../models/Otp.js';
import HttpError from '../ultis/HttpError.js';
import { sendMail } from '../services/mail.service.js';
import { randomBytes } from 'crypto';
import mongoose from 'mongoose';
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

  // check password đã quá hạn trong 90 ngày chưa
  const lastChange = user.passwordChangedAt ?? user.createdAt;
  const isPasswordExpired =
    lastChange ? (Date.now() - new Date(lastChange).getTime() >= PASSWORD_MAX_AGE_MS) : false;

  // check không hoạt động 30 ngày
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

export const changePassword = async (id, { oldPassword, newPassword, confirmPassword }) => {
  try {
    if (!mongoose.isValidObjectId(id)) {
      const e = new Error("Invalid user id");
      e.status = 400;
      e.error = { id: "Invalid user id" };
      throw e;
    }

    const user = await User.findById(id);
    if (!user) {
      const e = new Error("User not found");
      e.status = 404;
      e.error = { id: "User not found" };
      throw e;
    }

    if (!oldPassword) {
      const e = new Error("Old password is required");
      e.status = 400;
      e.error = { oldPassword: "Old password is required" };
      throw e;
    }

    if (!newPassword) {
      const e = new Error("New password is required");
      e.status = 400;
      e.error = { newPassword: "New password is required" };
      throw e;
    }

    if (!confirmPassword) {
      const e = new Error("Confirm password is required");
      e.status = 400;
      e.error = { confirmPassword: "Confirm password is required" };
      throw e;
    }

    const passwordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[!@#$%^&*()_\-+={}[\]|\\:;"'<>,.?/~`]).{8,}$/;

    if (!passwordRegex.test(newPassword) || newPassword.length < 8) {
     const e = new Error("Password must include lowercase, uppercase, number, and special character");
     e.status = 400;
     e.error = { newPassword: "Password must be at least 8 character and include lowercase, uppercase, number, and special character" };
     throw e;
    }


    const isCorrectOld = await bcrypt.compare(oldPassword, user.passwordHash);
    if (!isCorrectOld) {
      const e = new Error("Old password is incorrect");
      e.status = 400;
      e.error = { oldPassword: "Old password is incorrect" };
      throw e;
    }

    if (newPassword !== confirmPassword) {
      const e = new Error("Passwords do not match");
      e.status = 400;
      e.error = { confirmPassword: "Confirm password does not match new password" };
      throw e;
    }

    const isSame = await bcrypt.compare(newPassword, user.passwordHash);
    if (isSame) {
      const e = new Error("New password must be different from old password");
      e.status = 400;
      e.error = { newPassword: "New password must be different from old password" };
      throw e;
    }

    user.passwordHash = await bcrypt.hash(newPassword, 10);
    user.passwordChangedAt = new Date();
    await user.save();

    return { message: "Password updated successfully" };
  } catch (err) {
    if (err?.status && err?.error) throw err;
    throw err;
  }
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
export const createUser = async ({
  fullName,
  email,
  password,
  identifyNumber,
  gender,
  phoneNumber,
  role,
  dateOfBirth,
  address,
}) => {
  try {
    const error = {};

    const exist = await User.findOne({ email });
    if (exist) {
      error.email = "Email is already in use";
    }

    const passwordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[!@#$%^&*()_\-+={}[\]|\\:;"'<>,.?/~`]).{8,}$/;

    if (!passwordRegex.test(password)) {
      error.password =
        "Password must be at least 8 characters and include lowercase, uppercase, number, and special character";
    }

    if (!mongoose.isValidObjectId(role)) {
      error.role = "Invalid Role";
    }

    const passwordHash =  await bcrypt.hash(password, 10);

    const user = new User({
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

    // 🔹 Validate schema cục bộ (không insert)
    const validationErr = user.validateSync();
    if (validationErr?.errors) {
      for (const [field, e] of Object.entries(validationErr.errors)) {
        // ✅ Bắt lỗi "CastError" và viết lại thông báo thân thiện
        if (e.name === "CastError") {
          if (field === "role") {
            error[field] = "Invalid role ID format";
          } else if (field === "dateOfBirth") {
            error[field] = "dateOfBirth must be in YYYY-MM-DD format";
          } else {
            error[field] = `Invalid value for ${field}`;
          }
        } else {
          error[field] = e.message || "Invalid value";
        }
      }
    }

    // 🔹 Nếu có lỗi => ném ra
    if (Object.keys(error).length > 0) {
      const e = new Error("Validation failed");
      e.status = 400;
      e.error = error;
      throw e;
    }

    // 🔹 Nếu hợp lệ => lưu DB thật
    await user.save();

    return { message: "User created successfully" };
  } catch (err) {
    // ✅ Bắt lỗi duplicate key (email trùng, v.v.)
    if (err?.code === 11000) {
      const e = new Error("Conflict");
      e.status = 409;
      e.error = {};
      Object.keys(err.keyValue || {}).forEach((k) => {
        e.error[k] = `${k} is already in use`;
      });
      throw e;
    }

    // ✅ Bắt lỗi CastError phát sinh ngoài validateSync (nếu có)
    if (err?.name === "CastError") {
      const e = new Error("Validation failed");
      e.status = 400;
      e.error = {};
      if (err.path === "role") {
        e.error.role = "Invalid role ID format";
      } else if (err.path === "dateOfBirth") {
        e.error.dateOfBirth = "dateOfBirth must be in YYYY-MM-DD format";
      } else {
        e.error[err.path] = `Invalid value for ${err.path}`;
      }
      throw e;
    }

    throw err;
  }
};


export const updateUser = async (
  id,
  { fullName, email, identifyNumber, gender, phoneNumber, dateOfBirth, address }
) => {
  //Trong SRS không có udpate trường Role
  try {
    if (!mongoose.isValidObjectId(id)) {
      const e = new Error("Validation failed");
      e.status = 400;
      e.error = { id: "Invalid id" };
      throw e;
    }

    const user = await User.findById(id);
    if (!user) {
      const e = new Error("User not found");
      e.status = 404;
      e.error = { id: "User not found" };
      throw e;
    }

    if (email !== undefined && email !== user.email) {
      const normalizedEmail = String(email).trim().toLowerCase();
      const exists = await User.exists({
        email: normalizedEmail,
        _id: { $ne: user._id },
      });
      if (exists) {
        const e = new Error("Conflict");
        e.status = 409;
        e.error = { email: "email is already in use" };
        throw e;
      }
      user.email = normalizedEmail;
    }

    if (fullName !== undefined)       user.fullName       = String(fullName).trim();
    if (identifyNumber !== undefined) user.identifyNumber = String(identifyNumber).trim();
    if (gender !== undefined)         user.gender         = gender;
    if (phoneNumber !== undefined)    user.phoneNumber    = String(phoneNumber).trim();
    if (address !== undefined)        user.address        = String(address).trim();

    const manualErrors = {};
    let hasValidDOBToAssign = false;
    let parsedDOB;

    if (dateOfBirth !== undefined) {
      if (!/^\d{4}-\d{2}-\d{2}$/.test(dateOfBirth)) {
        manualErrors.dateOfBirth = "dateOfBirth must be in YYYY-MM-DD format";
      } else {
        parsedDOB = new Date(dateOfBirth);
        if (isNaN(parsedDOB.getTime())) {
          manualErrors.dateOfBirth = "dateOfBirth is invalid date";
        } else {
          hasValidDOBToAssign = true;
        }
      }
    }

    try {
      await user.validate();
    } catch (ve) {
      if (ve?.name === "ValidationError" && ve.errors) {
        for (const [field, e] of Object.entries(ve.errors)) {
          if (!manualErrors[field]) {
            manualErrors[field] = e.message || "Invalid value";
          }
        }
      } else {
        throw ve;
      }
    }

    if (Object.keys(manualErrors).length > 0) {
      const e = new Error("Validation failed");
      e.status = 400;
      e.error = manualErrors;
      throw e;
    }

    if (hasValidDOBToAssign) {
      user.dateOfBirth = parsedDOB;
    }

    await user.save();
    return { message: "User updated successfully" };
  } catch (err) {
    if (err?.error && err?.status) throw err;

    const error = {};
    let status = 400;
    let message = "Validation failed";

    if (err?.name === "ValidationError" && err.errors) {
      for (const [field, e] of Object.entries(err.errors)) {
        error[field] = e.message || "Invalid value";
      }
    } else if (err?.code === 11000) {
      Object.keys(err.keyValue || {}).forEach((k) => {
        error[k] = `${k} is already in use`;
      });
      status = 409;
      message = "Conflict";
    } else if (err?.name === "CastError") {
      if (err.path === "dateOfBirth") {
        error.dateOfBirth = "dateOfBirth must be in YYYY-MM-DD format";
      } else {
        error[err.path || "id"] = `Invalid ${err.path || "id"}`;
      }
    } else {
      throw err;
    }

    const e = new Error(message);
    e.status = status;
    e.error = error;
    throw e;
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
    role,           
    roleCode,       
    gender,         
    isActive,       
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