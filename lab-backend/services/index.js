
import { exec } from "child_process";

const services = [
  { name: "instrument-service", path: "./instrument-service/src/server.js" },
  { name: "warehouse-service", path: "./warehouse-service/src/server.js" },
  { name: "IAM-service", path: "./IAM-service/src/server.js" },
  { name: "patient-service", path: "./patient-service/src/server.js" },
  { name: "test-order-service", path: "./test-order-service/src/server.js" },
  // { name: "warehouse-service", path: "./warehouse-service/src/server.js" },


];

services.forEach(({ name, path }) => {
  const child = exec(`nodemon ${path}`, { cwd: process.cwd() });

  child.stdout.on("data", (data) => {
    process.stdout.write(`[${name}] ${data}`);
  });

  child.stderr.on("data", (data) => {
    process.stderr.write(`[${name} ERROR] ${data}`);
  });
});
