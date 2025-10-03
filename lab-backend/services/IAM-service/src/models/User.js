import mongoose from "mongoose";

const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const idNumberRegex = /^\d{9,12}$/;
const phoneRegex = /^(\+84|0)\d{9,10}$/;
const UserSchema = new mongoose.Schema({
  fullName:   { type: String, required: [true, "Name is required"], trim: true },
  email:      { 
    type: String, required: [true, "Email is required"], unique: true, index: true, trim: true, lowercase: true,
    match: [emailRegex, 'Email is invalid']
  },
  passwordHash: { type: String, required: [true, "Password is required"], trim: true },
  identifyNumber: { 
    type: String, unique: true, sparse: true, trim: true, required: [true, "identifyNumber is required"],
    validate: {
      validator: v => !v || idNumberRegex.test(v),
      message: props => `${props.value} is not a valid ID number (9-12 digits)`
    }
  }, 
  gender:     { type: String, enum: { values: ["MALE", "FEMALE"], message: "gender must be either MALE or FEMALE" }, 
              required: [true, "Gender is required"] }
    ,
  phoneNumber:    { 
    type: String, index: true, trim: true, unique: true, sparse: true, required: [true, "phoneNumber is required"],
    validate: {
      validator: v => !v || phoneRegex.test(v),
      message: props => `${props.value} is not a valid phone number`
    }
  },
  dateOfBirth: {
    type: Date,
    required: [true, "dateOfBirth is required"],
    validate: {
      validator: (v) => {
        if (!v) return false;
        const now = new Date();
        const year = v.getFullYear();
        return v <= now && year >= 1900;
      },
      message: "dateOfBirth is invalid"
    }
  },
  address: {
    type: String,
    required: [true, "address is required"],
    trim: true,
    maxlength: [200, "address must not exceed 200 characters"]
  },
  role: { type: mongoose.Schema.Types.ObjectId, ref: "Role", required: true },
  loginfailCount: { type: Number, default: 0 },
  lastLoginFailAt: { type: Date },
  lastLoginAt: { type: Date, required: false, default: null },
  passwordChangedAt: { type: Date },
  isLocked:    { type: Boolean, default: false },
  isActive:    { type: Boolean, default: true },
}, { timestamps: true });
export default mongoose.model("User", UserSchema);
