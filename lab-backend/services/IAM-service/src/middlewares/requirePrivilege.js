export function requirePrivilege(...need) {
  return (req, res, next) => {
    if (!req.user) return res.status(401).json({ message: "Unauthorized" });
    const set = new Set(req.user.privileges || []);
    const ok = need.every(p => set.has(p));
    if (!ok) return res.status(403).json({ message: "Forbidden" });
    next();
  };
}
