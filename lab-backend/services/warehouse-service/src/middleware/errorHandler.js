import mongoose from "mongoose";
export const validateObjectId = (req, res, next) => {
  if (!mongoose.Types.ObjectId.isValid(req.params.id)) {
    return res.status(400).json({ message: "Invalid ID format" });
  }
  next();
};

export const validateArrayObjectIds = (ids, fieldName) => {
  if (!Array.isArray(ids)) {
    throw new Error(`${fieldName} must be an array`);
  }

  if (ids.length === 0) {
    throw new Error(`${fieldName} cannot be empty`);
  }

  const invalid = ids.filter((id) => !mongoose.Types.ObjectId.isValid(id));
  if (invalid.length > 0) {
    throw new Error(`Invalid ${fieldName}`);
  }

  return ids;
};