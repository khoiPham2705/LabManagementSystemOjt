import Config from "../models/Config.js";
import mongoose from "mongoose";

/**
 * Create new configuration
 */
export const createConfig = async (data) => {
 const duplicate = await Config.findOne({ name: data.name });

  if (duplicate) {
    throw new Error("A configuration with the same name already exists");
  }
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
  const config = await Config.findById(id);
  if (!config) throw new Error("Configuration not found");

  if (data.name && data.name !== config.name) {
    const duplicate = await Config.findOne({
      _id: { $ne: id },
      name: data.name,
    });

    if (duplicate) {
      throw new Error("A configuration with the same name already exists");
    }
  }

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
