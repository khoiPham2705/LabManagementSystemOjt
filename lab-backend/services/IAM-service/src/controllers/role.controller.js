// import Role from '../models/role.model.js'; 
// export const getAllRoles = async (req, res, next) => {
//     try {
//         const roles = await Role.find();
//         return res.json({ success: true, data: roles });
//     }
//     catch (err) {
//         next(err);
//     }
// };

// export const getRoleById = async (req, res, next) => {
//     try {
//         const { id } = req.params;
//         const role= await Role.findById(id);
//         return res.json({ success: true, data: role });
//     } catch (err) {
//         next(err);
//     }
// };