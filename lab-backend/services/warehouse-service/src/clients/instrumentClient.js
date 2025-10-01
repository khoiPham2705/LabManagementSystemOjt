import axios from "axios";

const reagentClient = axios.create({
  baseURL: process.env.INSTRUMENT_SERVICE_URL,
  timeout: 5000,
});


export default reagentClient;
