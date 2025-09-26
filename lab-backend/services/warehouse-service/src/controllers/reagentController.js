import ReagentData from "../models/Reagent.js";

/**
 * Create a new reagent
 */
export const createReagent = async (req, res) => {
  try {
    const reagent = new ReagentData(req.body);
    const saved = await reagent.save();
    res.status(201).json(saved);
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
};

/**
 * Get all reagents
 */
export const getReagents = async (req, res) => {
  try {
    const reagents = await ReagentData.find();
    res.json(reagents);
  } catch (err) {
    res.status(500).json({ message: err.message });
  }
};

/**
 * Get reagent by ID
 */
export const getReagentById = async (req, res) => {
  try {
    const reagent = await ReagentData.findById(req.params.id);
    if (!reagent) return res.status(404).json({ message: "Reagent not found" });
    res.json(reagent);
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
};

/**
 * Update reagent
 */
export const updateReagent = async (req, res) => {
  try {
    const updated = await ReagentData.findByIdAndUpdate(
      req.params.id,
      req.body,
      { new: true }
    );
    if (!updated) return res.status(404).json({ message: "Reagent not found" });
    res.json(updated);
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
};

/**
 * Delete reagent
 */
export const deleteReagent = async (req, res) => {
  try {
    const deleted = await ReagentData.findByIdAndDelete(req.params.id);
    if (!deleted) return res.status(404).json({ message: "Reagent not found" });
    res.json({ message: "Reagent deleted" });
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
};
