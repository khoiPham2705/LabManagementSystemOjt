import 'dotenv/config';
import bcrypt from 'bcrypt';
import jwt from 'jsonwebtoken';
import User from '../models/User.js';
const TOKEN_AGE = 60 * 60 * 24 * 7; // 7 ngày

export const login = async ({ email, password }) => {
  const user = await User.findOne({ email });
  if (!user) {
    const err = new Error('Sai email hoặc mật khẩu');
    err.status = 401;
    throw err;
  }

  if (user.status !== 'active') {
    // <-- thêm
    const err = new Error('Tài khoản bị khóa');
    err.status = 403;
    throw err;
  }

  const ok = await bcrypt.compare(password, user.passwordHash);
  if (!ok) {
    const err = new Error('Sai email hoặc mật khẩu');
    err.status = 401;
    throw err;
  }

  const token = jwt.sign({ sub: user._id, role: user.role }, process.env.JWT_SECRET, {
    expiresIn: TOKEN_AGE,
  });
  return { token, user: sanitize(user) };
};


console.log('PROVIDER=', process.env.EMAIL_PROVIDER);
console.log('MAILTRAP_USER exists?', !!process.env.MAILTRAP_USER);
console.log('MAILTRAP_PASS exists?', !!process.env.MAILTRAP_PASS);

export const sanitize = (u) => ({
  id: u._id,
  fullName: u.fullName,
  email: u.email,
  role: u.role,
  isActive: u.isActive,
  createdAt: u.createdAt,
  updatedAt: u.updatedAt,
});