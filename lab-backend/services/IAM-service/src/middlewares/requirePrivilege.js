export function requirePrivilege(...need) {
  const required = new Set(need.flat().filter(Boolean).map(String)); // all-of

  return (req, res, next) => {
    if (req.method === "OPTIONS") return next();

    if (!req.user) {
      return res.status(401).json({ status: 401, message: "Unauthorized" });
    }

    const roleCode = req.user.roleCode;
    const userPrivs = new Set(req.user.privileges || []);

    // bypass nếu là ADMIN hoặc có wildcard *
    if (roleCode === "ADMIN" || userPrivs.has("*")) return next();

    const ok = [...required].every(p => userPrivs.has(p));
    if (!ok) {
      return res.status(403).json({
        status: 403,
        message: "Forbidden",
        need: [...required] // (tuỳ chọn) giúp debug khi dev
      });
    }
    next();
  };
}
