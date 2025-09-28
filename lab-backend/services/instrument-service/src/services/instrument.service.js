import Instrument from "../models/InstrumentData.js";
import { getConfigsByIds } from "../clients/warehouseClient.js";

/**
 * Link configurations to an instrument (store references only)
 */
export const linkConfigurations = async (id, configIds) => {
  const instrument = await Instrument.findById(id);
  if (!instrument) throw new Error("Instrument not found");

  const configs = await getConfigsByIds(configIds);
  if (!configs || configs.length === 0) throw new Error("No valid configs found");

  instrument.configurations = configIds;
  return await instrument.save();
};

/**
 * Create a new instrument
 */
export const createInstrument = async (instrumentData) => {
  const existing = await Instrument.findOne({ name: instrumentData.name });
  if (existing) throw new Error("Instrument with this name already exists");

  const instrument = new Instrument({
    name: instrumentData.name,
    status: instrumentData.status || "Ready",
    reagents: instrumentData.reagentIds || [],       // must be array of ObjectIds
    configurations: instrumentData.configIds || [],  // must be array of ObjectIds
  });

 await instrument.save();
   return await Instrument.findById(instrument._id)
    .populate("reagents")
    .populate("configurations");
};

/**
 * Get all instruments (populate references)
 */
export const getInstruments = async () => {
  return await Instrument.find()
    .sort({ createdAt: -1 })
    .populate("reagents")
    .populate("configurations");
};

/**
 * Get one instrument by id (populate references)
 */
export const getInstrumentById = async (id) => {
  return await Instrument.findById(id)
    .populate("reagents")
    .populate("configurations");
};

/**
 * Update instrument fields (name, status, reagents, configs)
 */
export const updateInstrument = async (id, updateData) => {
  const updated = await Instrument.findByIdAndUpdate(id, updateData, { new: true });
  if (!updated) return null;


  return await Instrument.findById(updated._id)
    .populate("reagents")
    .populate("configurations");
};

/**
 * Change instrument mode
 */
export const changeInstrumentMode = async (id, mode, reason, userId) => {
  const instrument = await Instrument.findById(id);
  if (!instrument) throw new Error("Instrument not found");

  const validModes = ["Ready", "Maintenance", "Inactive"];
  if (!validModes.includes(mode)) throw new Error("Invalid mode");

  const prevStatus = instrument.status;
  instrument.status = mode;
  instrument.lastModeChange = {
    previous: prevStatus,
    new: mode,
    reason,
    user: userId,
    time: new Date(),
  };

  return await instrument.save();
};

/**
 * Delete instrument
 */
export const deleteInstrument = async (id) => {
  return await Instrument.findByIdAndDelete(id);
};

/**
 * Run blood sample analysis (stub - needs warehouse data)
 */
export const analyzeSample = async (instrumentId, testOrderId, barcode) => {
  const instrument = await Instrument.findById(instrumentId).populate("reagents");
  if (!instrument) throw new Error("Instrument not found");

  // Check reagents exist
  if (!instrument.reagents || instrument.reagents.length === 0) {
    throw new Error("No reagents linked. Cannot run analysis.");
  }

  return {
    status: "Processing",
    message: `Sample with barcode ${barcode} is being analyzed.`,
    instrument: instrument._id,
    testOrder: testOrderId,
  };
};
