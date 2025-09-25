
import Instrument from "../models/InstrumentData.js";

/**
 * Create a new instrument
 */
export const createInstrument = async (instrumentData) => {
  const existing = await Instrument.findOne({ instrumentId: instrumentData.instrumentId });
  if (existing) {
    throw new Error("Instrument already exists");
  }
  const instrument = new Instrument({
    instrumentId: instrumentData.instrumentId,
    name: instrumentData.name,
    status: "Ready", // default status
    reagents: instrumentData.reagents || [],
    configurations: instrumentData.configurations || [],
  });
  return await instrument.save();
};

/**
 * Get all instruments
 */
export const getInstruments = async () => {
  return await Instrument.find().sort({ createdAt: -1 });
};

/**
 * Get one instrument by id
 */
export const getInstrumentById = async (id) => {
  return await Instrument.findById(id);
};

/**
 * Change instrument mode (Ready, Maintenance, Inactive)
 */
export const changeInstrumentMode = async (id, mode, reason, userId) => {
  const instrument = await Instrument.findById(id);
  if (!instrument) throw new Error("Instrument not found");

  const validModes = ["Ready", "Maintenance", "Inactive"];
  if (!validModes.includes(mode)) {
    throw new Error("Invalid mode");
  }

  instrument.status = mode;
  instrument.lastModeChange = {
    previous: instrument.status,
    new: mode,
    reason,
    user: userId,
    time: new Date(),
  };
  return await instrument.save();
};

/**
 * Update reagents level inside instrument
 */
export const updateReagents = async (id, reagents) => {
  const instrument = await Instrument.findById(id);
  if (!instrument) throw new Error("Instrument not found");

  instrument.reagents = reagents; // replace or merge
  return await instrument.save();
};

/**
 * Update configuration set of instrument
 */
export const updateConfigurations = async (id, configurations) => {
  const instrument = await Instrument.findById(id);
  if (!instrument) throw new Error("Instrument not found");

  instrument.configurations = configurations;
  return await instrument.save();
};

/**
 * Delete instrument (manual delete or auto-delete after inactive for 3 months)
 */
export const deleteInstrument = async (id) => {
  return await Instrument.findByIdAndDelete(id);
};

// services/instrument.service.js (extra functions)

/**
 * Run blood sample analysis (stub - HL7 integration later)
 */
export const analyzeSample = async (instrumentId, testOrderId, barcode) => {
  const instrument = await Instrument.findOne({ instrumentId });
  if (!instrument) throw new Error("Instrument not found");

  // Check reagents before running
  if (!instrument.reagents || instrument.reagents.some(r => r.level <= 0)) {
    throw new Error("Insufficient reagents. Cannot run analysis.");
  }

  // TODO: link with TestOrder Service
  // TODO: generate HL7 message

  return {
    status: "Processing",
    message: `Sample with barcode ${barcode} is being analyzed.`,
    instrument: instrument.instrumentId,
    testOrder: testOrderId,
  };
};

/**
 * Publish results in HL7 format (stub)
 */
export const publishResultsHL7 = async (instrumentId, results) => {
  // TODO: convert results -> HL7 format
  // TODO: publish to TestOrder Service + Monitoring Service
  return {
    status: "Sent",
    instrumentId,
    results,
  };
};

/**
 * Sync test results when requested (stub)
 */
export const syncResults = async (testOrderId) => {
  // TODO: fetch results from DB
  // TODO: respond to Monitoring Service sync requests
  return {
    testOrderId,
    results: [],
  };
};

/**
 * Manual delete raw results (stub)
 */
export const deleteRawResults = async (instrumentId) => {
  // TODO: implement DB cleanup for old results
  return { instrumentId, message: "Raw results deleted" };
};

