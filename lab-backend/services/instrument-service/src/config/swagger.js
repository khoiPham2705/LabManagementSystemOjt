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

  components: {
      schemas: {
        Reagent: {
          type: "object",
          properties: {
            _id: {
              type: "string",
              example: "651234abcd1234abcd5678ef",
            },
            name: {
              type: "string",
              description: "Reagent name",
              example: "Blood Glucose Reagent",
            },
            description: {
              type: "string",
              description: "Short description of the reagent",
              example: "Used for glucose testing",
            },
            catalogNumber: {
              type: "string",
              description: "Catalog number provided by manufacturer",
              example: "CAT-12345",
            },
            manufacturer: {
              type: "string",
              description: "Manufacturer's name",
              example: "Roche",
            },
            lotNumber: {
              type: "string",
              description: "Batch/lot number of reagent",
              example: "LOT-2025-01A",
            },
            expirationDate: {
              type: "string",
              format: "date",
              description: "Expiration Date (YYYY/MM/DD)",
              example: "2025-12-31",
            },
            createdAt: {
              type: "string",
              format: "date-time",
            },
            updatedAt: {
              type: "string",
              format: "date-time",
            },
          },
        },
        // Schema for inputting
        ReagentInput: {
          type: "object",
          required: ["name", "description", "catalogNumber", "manufacturer", "lotNumber", "expirationDate"],
          properties: {
            name: {
              type: "string",
              example: "Blood Glucose Reagent",
            },
            description: {
              type: "string",
              example: "Used for glucose testing",
            },
            catalogNumber: {
              type: "string",
              example: "CAT-12345",
            },
            manufacturer: {
              type: "string",
              example: "Roche",
            },
            lotNumber: {
              type: "string",
              example: "LOT-2025-01A",
            },
            expirationDate: {
              type: "string",
              format: "date",
              example: "2025-12-31",
            },
          },
        },
      },
    },

  },

  apis: ["./instrument-service/src/routes/*.js"],
};

const swaggerSpec = swaggerJsdoc(options);

console.log("Swagger scanning:", options.apis);

export default swaggerSpec;
