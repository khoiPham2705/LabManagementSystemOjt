import Config from "../models/Config.js";
import mongoose from "mongoose";

/**
 * Create new configuration
 */
export const createConfig = async (data) => {
  const config = new Config(data);
  return await config.save();
};

/**
 * Get all configurations
 */
export const getConfigs = async () => {
  return await Config.find();
};

/**
 * Get one configuration by ID
 */
export const getConfigById = async (id) => {
  return await Config.findById(id);
};

/**
 * Update configuration by ID
 */
export const updateConfig = async (id, data) => {
  return await Config.findByIdAndUpdate(id, data, { new: true });
};

/**
 * Delete configuration by ID
 */
export const deleteConfig = async (id) => {
  return await Config.findByIdAndDelete(id);
};

/**
 * Get multiple configurations by IDs
 */
export const getConfigsByIds = async (ids) => {
  const validIds = ids.filter((id) => mongoose.Types.ObjectId.isValid(id));
  return await Config.find({ _id: { $in: validIds } });
};
