import ConfigData from "../models/Config.js";

/**
 * Create config
 */
export const createConfig = async (req, res) => {
  try {
    const config = new ConfigData(req.body);
    const saved = await config.save();
    res.status(201).json(saved);
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
};

/**
 * Get all configs
 */
export const getConfigs = async (req, res) => {
  try {
    const configs = await ConfigData.find();
    res.json(configs);
  } catch (err) {
    res.status(500).json({ message: err.message });
  }
};

/**
 * Get config by ID
 */
export const getConfigById = async (req, res) => {
  try {
    const config = await ConfigData.findById(req.params.id);
    if (!config) return res.status(404).json({ message: "Config not found" });
    res.json(config);
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
};

/**
 * Update config
 */
export const updateConfig = async (req, res) => {
  try {
    const updated = await ConfigData.findByIdAndUpdate(req.params.id, req.body, {
      new: true,
    });
    if (!updated) return res.status(404).json({ message: "Config not found" });
    res.json(updated);
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
};

/**
 * Delete config
 */
export const deleteConfig = async (req, res) => {
  try {
    const deleted = await ConfigData.findByIdAndDelete(req.params.id);
    if (!deleted) return res.status(404).json({ message: "Config not found" });
    res.json({ message: "Config deleted" });
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
};
