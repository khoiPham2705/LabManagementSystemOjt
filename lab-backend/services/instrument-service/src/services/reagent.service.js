import Reagent from "../models/Reagent.js";
import mongoose from "mongoose";

/**
 * Create new reagent
 */
export const createReagent = async (data) => {
   const duplicate = await Reagent.findOne({
    name: data.name,
    lotNumber: data.lotNumber,
  });
  if (duplicate) {
    throw new Error("A reagent with the same name and lot number already exists");
  }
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
 const reagent = await Reagent.findById(id);
  if (!reagent) throw new Error("Reagent not found");
  const isNameChanged = data.name && data.name !== reagent.name;
  const isLotChanged = data.lotNumber && data.lotNumber !== reagent.lotNumber;

  if (isNameChanged || isLotChanged) {
    const duplicate = await Reagent.findOne({
      _id: { $ne: id },
      name: data.name || reagent.name,
      lotNumber: data.lotNumber || reagent.lotNumber,
    });

    if (duplicate) {
      throw new Error("A reagent with the same name and lot number already exists");
    }
  }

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
