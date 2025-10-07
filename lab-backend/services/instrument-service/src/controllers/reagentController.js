import * as reagentService from "../services/reagent.service.js";
import mongoose from "mongoose";
export const createReagent = async (req, res) => {
  try {
    const saved = await reagentService.createReagent(req.body);
    res.status(201).json(saved);
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
};

export const getReagents = async (req, res) => {
  try {
    const reagents = await reagentService.getReagents();
    res.json(reagents);
  } catch (err) {
    res.status(500).json({ message: err.message });
  }
};

export const getReagentById = async (req, res) => {
  try {
    const reagent = await reagentService.getReagentById(req.params.id);
    if (!reagent) return res.status(404).json({ message: "Reagent not found" });
    res.json(reagent);
  } catch (err){
    res.status(400).json({ message: err.message });
  }
};

export const updateReagent = async (req, res) => {
  try {
    const updated = await reagentService.updateReagent(req.params.id, req.body);
    if (!updated) return res.status(404).json({ message: "Reagent not found" });
    res.json(updated);
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
};

export const deleteReagent = async (req, res) => {
  try {
    const deleted = await reagentService.deleteReagent(req.params.id);
    if (!deleted) return res.status(404).json({ message: "Reagent not found" });
    res.json({ message: "Reagent deleted" });
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
};

export const getReagentsByIdsController = async (req, res) => {
  try {
    const { ids } = req.body;
 if (typeof ids === "string") {
      ids = ids
        .split(",")                 
        .map((id) => id.trim())   
        .filter((id) => id.length); 
    }

    if (!Array.isArray(ids) || ids.length === 0) {
      return res.status(400).json({ message: "Ids array is required" });
    }
    //Check if user input invalid id
    const invalidIds = ids.filter(
      (id) => !id || !mongoose.Types.ObjectId.isValid(id)
    );

    if (invalidIds.length > 0) {
      return res
        .status(400)
        .json({ message: "Reagent not found" });
    }
    const reagents = await reagentService.getReagentsByIds(ids);
    res.json(reagents);
  } catch (err){
    res.status(500).json({ message: err.message });
  }
};

