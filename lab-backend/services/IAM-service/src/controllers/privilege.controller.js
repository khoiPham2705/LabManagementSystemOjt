import Privilege from "../models/Privilege.js";


export const getAllPrivileges = async (req, res, next) => {
    try {
        const privileges = await Privilege.find().sort({ privilegeName: 1 });
        res.json({ success: true, data: privileges });
    } catch (err) {
        next(err);
    }
}

export const getPrivilegeById = async (req, res, next) => {
    try {
        const { id } = req.params;
        const privilege = await Privilege.findById(id);
        if (!privilege) {
            return res.status(404).json({ success: false, message: "Privilege not found" });
        }
        res.json({ success: true, data: privilege });
    } catch (err) {
        next(err);
    }
}