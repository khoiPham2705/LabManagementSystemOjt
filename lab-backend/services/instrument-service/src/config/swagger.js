// lab-backend/config/swagger.js
import swaggerJsdoc from "swagger-jsdoc";

const options = {
  definition: {
    openapi: "3.0.0",
    info: {
      title: "Laboratory Management API",
      version: "2.0.0",
      description: "API docs for all lab services",
    },
    servers: [
      {
        url: "http://localhost:3030/api", 
      },
    ],

  },

  apis: ["./instrument-service/src/routes/*.js", "./instrument-service/src/config/swagger.schema.js"],
};

const swaggerSpec = swaggerJsdoc(options);

console.log("Swagger scanning:", options.apis);

export default swaggerSpec;
