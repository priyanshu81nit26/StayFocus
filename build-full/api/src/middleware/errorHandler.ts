import { Request, Response, NextFunction } from "express";

export class AppError extends Error {
  constructor(
    public statusCode: number,
    message: string
  ) {
    super(message);
    this.name = "AppError";
  }
}

export function errorHandler(
  err: Error,
  _req: Request,
  res: Response,
  _next: NextFunction
) {
  if (err instanceof AppError) {
    return res.status(err.statusCode).json({
      error: { code: err.statusCode, message: err.message },
    });
  }
  console.error("Unhandled error:", err);
  return res.status(500).json({
    error: { code: 500, message: "Internal server error" },
  });
}
