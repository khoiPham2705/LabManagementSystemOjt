import mongoose from "mongoose";
import * as auth from "../services/auth.service.js";
import { getCryptor } from "../ultis/CryptrKey.js";

export const COOKIE_NAME = "token";
const ONE_DAY = 1000 * 60 * 60 * 24;
const SEVEN_DAYS = ONE_DAY * 7;
const THIRTY_DAYS = ONE_DAY * 30;

const isProd = process.env.NODE_ENV === "production";

export const baseCookieOpts = {
  httpOnly: true,
  secure: isProd,
  sameSite: isProd ? "none" : "lax",
  path: "/",
};

function setAuthCookie(res, token, maxAge) {
  res.cookie(COOKIE_NAME, token, { ...baseCookieOpts, maxAge });
}

/* -------------------- AUTH CORE -------------------- */

// LOGIN
export const postLogin = async (req, res, next) => {
  try {
    const { email, password: encrypted, remember } = req.body ?? {};
    const cryptor = getCryptor(5);
    const password = cryptor.decrypt(encrypted);

    const { token, user, isPasswordExpired } = await auth.login({
      email,
      password,
      remember,
    });
    setAuthCookie(res, token, remember ? THIRTY_DAYS : SEVEN_DAYS);
    return res.json({ user, isPasswordExpired });
  } catch (e) {
    next(e);
  }
};

// LOGOUT
export const postLogout = async (req, res) => {
  res.cookie(COOKIE_NAME, "", {
    ...baseCookieOpts,
    maxAge: 0,
    expires: new Date(0),
  });
  res.setHeader("Cache-Control", "no-store");
  res.json({ message: "Logged out" });
};

// ME (đã có requireAuth ở routes nên dùng req.user)
export const getMe = async (req, res) => {
  return res.json({ user: req.user });
};

// Forgot password - send OTP
export const postForgetPassword = async (req, res, next) => {
  try {
    const { email } = req.body ?? {};
    const message = await auth.forgotPassword({ email });
    res.json({ message });
  } catch (error) {
    next(error);
  }
};
// Verify OTP - get resetToken
export const postVerifyOTP = async (req, res, next) => {
  try {
    const { email, otp } = req.body ?? {};
    const data = await auth.forgotVerify({ email, otp });
    res.json({ ...data });
  } catch (error) {
    next(error);
  }
};

export const putChangePassword = async (req, res, next) => {
  try {
    const { id } = req.user.id;
    const { oldPassword, newPassword, confirmPassword } = req.body ?? {};
    const result = await auth.changePassword(id, { oldPassword, newPassword, confirmPassword });
    return res.json(result);
  } catch (err) {
    if (err?.error) {
      return res.status(err.status || 400).json({
        message: err.message,
        error: err.error
      });
    }
    next(err);
  }
};


//======================================================================
//CRUD
export const postCreateUser = async (req, res, next) => {
  try {
    const {
      fullName,
      email,
      password,
      identifyNumber,
      phoneNumber,
      gender,
      role,
      dateOfBirth,
      address,
    } = req.body ?? {};
    const message = await auth.createUser({
      fullName,
      email,
      password,
      identifyNumber,
      phoneNumber,
      gender,
      role,
      dateOfBirth,
      address,
    });
    res.json({ message });
  } catch (error) {
    next(error);
  }
};

export const putUpdateUser = async (req, res, next) => {
  try {
    const { id } = req.params || {};
    if (!id) {
      return res.status(400).json({
        message: "Validation failed",
        error: { id: "User id is required" }
      });
    }

    const updates = {};
    if (req.body.fullName !== undefined)      
      updates.fullName= req.body.fullName;
    if (req.body.email !== undefined)         
      updates.email = req.body.email;
    if (req.body.identifyNumber !== undefined)
      updates.identifyNumber = req.body.identifyNumber;
    if (req.body.phoneNumber !== undefined)   
      updates.phoneNumber = req.body.phoneNumber;
    if (req.body.gender !== undefined)        
      updates.gender = req.body.gender;
    if (req.body.dateOfBirth !== undefined)   
      updates.dateOfBirth = req.body.dateOfBirth;
    if (req.body.address !== undefined)       
      updates.address = req.body.address;

    const result = await auth.updateUser(id, updates);
    return res.json(result);
  } catch (err) {
    if (err?.error) {
      return res.status(err.status || 400).json({
        message: err.message || "Validation failed",
        error: err.error
      });
    }
    next(err);
  }
};

export const getAllUser = async (req, res, next) => {
  try {
    const data = await auth.listUsers(req.query);
    return res.json({ success: true, data });
  } catch (err) {
    next(err);
  }
};

export const getUserById= async(req, res, next) => {
  try {
    const { id } = req.params;
    if (!id || id.trim() === '') 
      throw new Errors.status(401).json("Id is null")
    const data = await User.findById(id?.trim()).select('-passwordHash').populate('role');
    return res.json({ success: true, data });
  } catch (err) {
    next(err);
  }
};