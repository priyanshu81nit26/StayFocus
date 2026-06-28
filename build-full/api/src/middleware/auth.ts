import { Request, Response, NextFunction } from "express";
import jwt from "jsonwebtoken";

// --- FIREBASE: uncomment to verify Firebase ID tokens instead of custom JWT ---
// import * as admin from "firebase-admin";
// export async function authMiddleware(req: Request, _res: Response, next: NextFunction) {
//   const token = req.headers.authorization?.replace("Bearer ", "");
//   if (!token) return next(new Error("No token provided"));
//   try {
//     const decoded = await admin.auth().verifyIdToken(token);
//     (req as any).userId = decoded.uid;
//     next();
//   } catch {
//     return next(new Error("Invalid token"));
//   }
// }

export interface AuthRequest extends Request {
  userId?: string;
}

export function authMiddleware(
  req: AuthRequest,
  _res: Response,
  next: NextFunction
) {
  const header = req.headers.authorization;
  if (!header?.startsWith("Bearer ")) {
    return _res.status(401).json({ error: { message: "No token provided" } });
  }

  const token = header.slice("Bearer ".length).trim();
  try {
    const secret = process.env.JWT_ACCESS_SECRET || "dev-secret";
    // Pin the algorithm to prevent "alg: none" / algorithm-confusion attacks.
    const payload = jwt.verify(token, secret, { algorithms: ["HS256"] }) as { sub: string };
    req.userId = payload.sub;
    next();
  } catch {
    return _res.status(401).json({ error: { message: "Invalid or expired token" } });
  }
}
