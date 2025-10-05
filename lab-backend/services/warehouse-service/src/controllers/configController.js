import * as configService from "../services/config.service.js";
import mongoose from "mongoose";

/**
 * Create a new config
 */
export const createConfig = async (req, res) => {
  try {
    const saved = await configService.createConfig(req.body);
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
    const configs = await configService.getConfigs();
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
    const config = await configService.getConfigById(req.params.id);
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
    const updated = await configService.updateConfig(req.params.id, req.body);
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
    const deleted = await configService.deleteConfig(req.params.id);
    if (!deleted) return res.status(404).json({ message: "Config not found" });
    res.json({ message: "Config deleted" });
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
};

/**
 * Get multiple configs by IDs
 */
export const getConfigsByIdsController = async (req, res) => {
  try {
    const { ids } = req.body;
    if (!Array.isArray(ids) || ids.length === 0) {
      return res.status(400).json({ message: "ids array is required" });
    }
     const invalidIds = ids.filter(
          (id) => !id || !mongoose.Types.ObjectId.isValid(id)
        );
    
        if (invalidIds.length > 0) {
          return res
            .status(400)
            .json({ message: "Config not found" });
        }
    const configs = await configService.getConfigsByIds(ids);
    res.json(configs);
  } catch (err) {
    console.error("getConfigsByIds error:", err);
    res.status(500).json({ message: err.message });
  }
};
