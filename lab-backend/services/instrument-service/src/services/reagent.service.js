import Reagent from "../models/Reagent.js";
import mongoose from "mongoose";

/**
 * Create new reagent
 */
export const createReagent = async (data) => {
  const reagent = new Reagent(data);
  return await reagent.save();
};

/**
 * Get all reagents
 */
export const getReagents = async () => {
  return await Reagent.find();
};

/**
 * Get one reagent by ID
 */
export const getReagentById = async (id) => {
  return await Reagent.findById(id);
};

/**
 * Update reagent by ID
 */
export const updateReagent = async (id, data) => {
  return await Reagent.findByIdAndUpdate(id, data, { new: true, runValidators: true });
};

/**
 * Delete reagent by ID
 */
export const deleteReagent = async (id) => {
  return await Reagent.findByIdAndDelete(id);
};

/**
 * Get multiple reagents by IDs
 */
export const getReagentsByIds = async (ids) => {
  const validIds = ids.filter((id) => mongoose.Types.ObjectId.isValid(id));
  return await Reagent.find({ _id: { $in: validIds } });
};
