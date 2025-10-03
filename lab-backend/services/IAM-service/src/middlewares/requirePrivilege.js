export const requirePrivilege = (...codes) => {
  const need = codes.flat().filter(Boolean).map(String);

  return (req, res, next) => {
    if (req.method === 'OPTIONS') return next();
    if (!req.user) return res.status(401).json({ status: 401, message: 'Unauthorized' });
    if (req.user.roleCode === 'ADMIN') return next();

    const have = new Set(req.user.privilegeCodes || []);
    const ok = need.every(c => have.has(c));
    if (!ok) return res.status(403).json({ status: 403, message: 'Forbidden', need });

    next();
  };
};