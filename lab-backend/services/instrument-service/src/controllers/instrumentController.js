import * as instrumentService from "../services/instrument.service.js";

/**
 * Create instrument
 */
export const createInstrument = async (req, res) => {
  try {
    const instrument = await instrumentService.createInstrument(req.body);
    res.status(201).json(instrument);
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
};

/**
 * Get instrument by ID
 */
export const getInstrumentById = async (req, res) => {
  try {
    const instrument = await instrumentService.getInstrumentById(req.params.id);
    if (!instrument) return res.status(404).json({ message: "Instrument not found" });
    res.json(instrument);
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
};

/**
 * Get all instruments
 */
export const getInstruments = async (req, res) => {
  try {
    const instruments = await instrumentService.getInstruments();
    res.json(instruments);
  } catch (err) {
    res.status(500).json({ message: err.message });
  }
};

/**
 * Update instrument (generic)
 */
export const updateInstrument = async (req, res) => {
  try {
    const updated = await instrumentService.updateInstrument(req.params.id, req.body);
    if (!updated) return res.status(404).json({ message: "Instrument not found" });
    res.json(updated);
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
};

/**
 * Change mode
 */
export const changeMode = async (req, res) => {
  try {
    const { mode, reason, userId } = req.body;
    const updated = await instrumentService.changeInstrumentMode(req.params.id, mode, reason, userId);
    res.json(updated);
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
};

/**
 * Link reagents
 */
export const linkReagentsController = async (req, res) => {
  try {
    const updated = await instrumentService.linkReagents(req.params.id, req.body.reagentIds);
    res.json(updated);
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
};

/**
 * Link configurations
 */
export const linkConfigurationsController = async (req, res) => {
  try {
    const updated = await instrumentService.linkConfigurations(req.params.id, req.body.configIds);
    res.json(updated);
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
};

/**
 * Delete instrument
 */
export const deleteInstrument = async (req, res) => {
  try {
    await instrumentService.deleteInstrument(req.params.id);
    res.json({ message: "Instrument deleted" });
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
};
