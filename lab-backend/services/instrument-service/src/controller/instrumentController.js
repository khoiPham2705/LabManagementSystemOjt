import InstrumentData from'../models/InstrumentData.js';

// Controller function to post new instrument data
export const postInstrumentData = async (req, res) => {
    const data = new InstrumentData({
        instrumentId: req.body.instrumentId,
        testId: req.body.testId,
        result: req.body.result
    });

    try {
        const newData = await data.save();
        res.status(201).json(newData);
    } catch (err) {
        res.status(400).json({ message: err.message });
    }
};