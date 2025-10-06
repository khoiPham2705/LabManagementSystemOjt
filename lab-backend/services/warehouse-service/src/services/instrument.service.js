import Instrument from "../models/InstrumentData.js";
import instrumentClient from "../clients/instrumentClient.js";
import mongoose from "mongoose";
/**
 * convert Mongoose document to JS object using toObject();
 * 
 */
const attachReagents = (instrument, reagents) => {
const instrumentObj = instrument.toObject({virtuals: true});
instrumentObj.reagents = reagents;
return instrumentObj;

}

const validateObjectIds = (ids, fieldName) => {
  if (!Array.isArray(ids)) {
    throw new Error(`${fieldName} must be an array`);
  }

  if (ids.length === 0) {
    throw new Error(`${fieldName} cannot be empty`);
  }

  const invalid = ids.filter((id) => !mongoose.Types.ObjectId.isValid(id));
  if (invalid.length > 0) {
    throw new Error(`Invalid ${fieldName}`);
  }

  return ids;
};

/**
 * Create a new instrument
 */
export const createInstrument = async (instrumentData) => {
  const existing = await Instrument.findOne({ name: instrumentData.name });
  if (existing) throw new Error("Instrument with this name already exists");

let reagentIds = [];
  let configIds = [];

  if (instrumentData.reagentIds) {
    reagentIds = validateObjectIds(instrumentData.reagentIds, "reagentIds");
  }

  if (instrumentData.configIds) {
    configIds = validateObjectIds(instrumentData.configIds, "configIds");
  }
  
  const instrument = new Instrument({
    name: instrumentData.name,
    status: instrumentData.status || "Ready",
     lastModeChange: {
    previous: null,
    new: instrumentData.status || "Ready",
    reason: "Initial creation",
    user: instrumentData.createdBy || "system",
    time: new Date(),
  },
  });

  await instrument.save();
  return getInstrumentById(instrument._id);
};

/**
 * Get all instruments (with reagent details + populated configs)
 */
export const getInstruments = async () => {
  const instruments = await Instrument.find()
    .sort({ createdAt: -1 })
    .populate("configurations");

  const expandInstruments = await Promise.all(
    instruments.map(async (instrument) => {
      let reagents = [];
      if (instrument.reagentIds?.length > 0) {
        try {
          const response = await instrumentClient.post("/reagent/batch", {
            ids: instrument.reagentIds,
          });
          reagents = response.data;
        } catch (err) {
          console.error(
            `Error fetching reagents for instrument ${instrument._id}:`,
            err.message
          );
        }
      }
      return attachReagents(instrument, reagents);
    })
  );

  return expandInstruments;
};

/**
 * Get one instrument by id (with reagent details + configs)
 */
export const getInstrumentById = async (id) => {
  const instrument = await Instrument.findById(id).populate("configurations");
  if (!instrument) return null;

  let reagents = [];
  if (instrument.reagentIds?.length > 0) {
    try {
      const response = await instrumentClient.post("/reagent/batch", {
        ids: instrument.reagentIds,
      });
      reagents = response.data;
    } catch (err) {
      console.error(
        `Error fetching reagents for instrument ${instrument._id}:`,
        err.message
      );
    }
  }

  return attachReagents(instrument, reagents);
};

/**
 * Update instrument fields (name, status, reagents, configs)
 */
export const updateInstrument = async (id, data) => {
 const instrument = await Instrument.findById(id);
  if (!instrument) throw new Error("Instrument not found");
  if (data.name && data.name !== instrument.name) {
    const duplicate = await Instrument.findOne({
      _id: { $ne: id },
      name: data.name,
    });
    if (duplicate) {
      throw new Error("Instrument with this name already exists");
    }
  }

 if (data.reagentIds) {
    data.reagentIds = validateObjectIds(data.reagentIds, "reagentIds");
  }
  if (data.configIds) {
    data.configIds = validateObjectIds(data.configIds, "configIds");
  }


  // Apply updates
  if (data.name) instrument.name = data.name;
  if (data.status) instrument.status = data.status;
  if (data.reagentIds) instrument.reagentIds = data.reagentIds;
  if (data.configIds) instrument.configurations = data.configIds; 

  await instrument.save();
  return getInstrumentById(instrument._id);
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

  await instrument.save();
  return getInstrumentById(instrument._id);
};

/**
 * Delete instrument
 */
export const deleteInstrument = async (id) => {
  return await Instrument.findByIdAndDelete(id);
};

/**
 * Run blood sample analysis (stub - needs warehouse + reagent data)
 */
export const analyzeSample = async (instrumentId, testOrderId, barcode) => {
  const instrument = await Instrument.findById(instrumentId);
  if (!instrument) throw new Error("Instrument not found");

  // Fetch reagents from reagent-service
  let reagents = [];
  if (instrument.reagentIds?.length > 0) {
    try {
      const response = await instrumentClient.post("/reagent/batch", {
        ids: instrument.reagentIds,
      });
      reagents = response.data;
    } catch (err) {
      console.error(
        `Error fetching reagents for instrument ${instrument._id}:`,
        err.message
      );
    }
  }

  if (!reagents || reagents.length === 0) {
    throw new Error("No reagents linked. Cannot run analysis.");
  }

  return {
    status: "Processing",
    message: `Sample with barcode ${barcode} is being analyzed.`,
    instrument: instrument._id,
    testOrder: testOrderId,
    reagentsUsed: reagents.map((r) => r._id),
  };
};
