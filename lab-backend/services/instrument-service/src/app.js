import express from 'express';
import cors from 'cors';
import morgan from 'morgan';
import cookieParser from 'cookie-parser';
import helmet from 'helmet';
import swaggerUi from "swagger-ui-express";
import swaggerSpec from "./config/swagger.js";
import reagentRoutes from "./routes/reagent.routes.js";

export const createApp = (clientUrl) => {
  const app = express();

  app.set('trust proxy', 1); // <-- thêm
  app.use(
    helmet({
      crossOriginOpenerPolicy: { policy: 'same-origin-allow-popups' },
      crossOriginEmbedderPolicy: false,
    }),
  );
  app.use(morgan('dev'));
  app.use(express.json());
  app.use(cookieParser());

  app.use(
    cors({
      origin: ['http://localhost:5173', 'http://localhost:3000'], // FE origin
      credentials: true, // cho phép gửi cookie
    }),
  );

  app.get('/api/health', (req, res) => res.json({ ok: true, time: new Date() }));
  app.use("/api/reagent", reagentRoutes);
  app.use("/api/docs", swaggerUi.serve, swaggerUi.setup(swaggerSpec));
   app.use((err, req, res, next) => {
    if (err instanceof SyntaxError && err.status === 400 && "body" in err) {
      return res.status(400).json({
        message: "Invalid styntax",
      });
    }
    next(err);
  });
  return app;
};