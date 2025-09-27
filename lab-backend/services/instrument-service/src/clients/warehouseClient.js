import axios from "axios";

const WAREHOUSE_BASE_URL = process.env.WAREHOUSE_URL || "http://localhost:3031/api";

/**
 * Fetch reagent(s) by ID(s) from warehouse-service
 */
export const getReagentsByIds = async (ids) => {
  const { data } = await axios.get(`${WAREHOUSE_BASE_URL}/reagent`, {
    params: { ids: ids.join(",") },
  });
  return data;
};

/**
 * Fetch config(s) by ID(s) from warehouse-service
 */
export const getConfigsByIds = async (ids) => {
  const { data } = await axios.get(`${WAREHOUSE_BASE_URL}/config`, {
    params: { ids: ids.join(",") },
  });
  return data;
};
