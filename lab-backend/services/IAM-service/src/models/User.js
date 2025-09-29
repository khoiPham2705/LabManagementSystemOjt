import mongoose from "mongoose";

const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const idNumberRegex = /^\d{9,12}$/;            // CMND/CCCD: 9-12 chữ số
const phoneRegex = /^(\+84|0)\d{9,10}$/;       // +84xxxxxxxxx hoặc 0xxxxxxxxx (9-10 chữ số sau)
const UserSchema = new mongoose.Schema({
  fullName:   { type: String, required: [true, "Họ và tên không được rỗng"], trim: true },
  email:      { 
    type: String, required: [true, "Email không được rỗng"], unique: true, index: true, trim: true, lowercase: true,
    match: [emailRegex, 'Email không hợp lệ']
  },
  passwordHash: { type: String, required: [true, "Mật khẩu không được rỗng"], trim: true },
  identifyNumber: { 
    type: String, unique: true, sparse: true, trim: true,
    validate: {
      validator: v => !v || idNumberRegex.test(v),
      message: props => `${props.value} không phải số CMND/CCCD hợp lệ (9-12 chữ số)`
    }
  }, 
  phoneNumber:    { 
    type: String, index: true, trim: true, unique: true, sparse: true,
    validate: {
      validator: v => !v || phoneRegex.test(v),
      message: props => `${props.value} không phải số điện thoại hợp lệ`
    }
  },
  // Ngày sinh & tuổi (tuổi tự tính từ dob)
  dateOfBirth: {
    type: Date,
    required: [true, "dateOfBirth là bắt buộc"],
    validate: {
      validator: (v) => {
        if (!v) return false;
        const now = new Date();
        const year = v.getFullYear();
        return v <= now && year >= 1900;
      },
      message: "dateOfBirth không hợp lệ"
    }
  },

  age: {
    type: Number,
    min: [0, "age không hợp lệ"],
    max: [130, "age không hợp lệ"],
  },

  // Address là string
  address: {
    type: String,
    required: [true, "address là bắt buộc"],
    trim: true,
    maxlength: [200, "address quá dài (<=200 ký tự)"]
  },

  role: { type: mongoose.Schema.Types.ObjectId, ref: "Role", required: true },
  loginfailCount: { type: Number, default: 0 },
  lastLoginFailAt: { type: Date },
  lastLoginAt: { type: Date, required: false, default: null },
  passwordChangedAt: { type: Date },
  isLocked:    { type: Boolean, default: false },
  isActive:    { type: Boolean, default: true },
  lastActivityAt: { type: Date, default: null },
  passwordChangedAt : { type: Date, default: null },
}, { timestamps: true });


// Tự động tính age từ dateOfBirth
function calcAge(dob) {
  const today = new Date();
  let age = today.getFullYear() - dob.getFullYear();
  const m = today.getMonth() - dob.getMonth();
  if (m < 0 || (m === 0 && today.getDate() < dob.getDate())) age--;
  return age;
}
UserSchema.pre("validate", function(next) {
  if (this.dateOfBirth) this.age = calcAge(this.dateOfBirth);
  next();
});
export default mongoose.model("User", UserSchema);
