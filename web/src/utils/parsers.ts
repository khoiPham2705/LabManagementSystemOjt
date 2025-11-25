import axios, { AxiosError } from "axios";

import parsePhoneNumber from "libphonenumber-js/min";

/**
 * Extracts a user-friendly error message from an Axios request error
 * Handles HTTP errors, network errors, timeout errors, and runtime errors
 *
 * @param error - The error object caught from an Axios request
 * @returns A string containing the error message
 */
export function parseErrorMessage(error: unknown): string {
  if (axios.isAxiosError(error) || error instanceof AxiosError) {
    const axiosError = error as AxiosError<{
      message?: string;
      error?: string;
      errors?: string[];
    }>;

    if (axiosError.response) {
      const status = axiosError.response.status;
      const data = axiosError.response.data;

      if (data) {
        if (typeof data === "string") {
          return `Request failed (${status}): ${data}`;
        }
        if (data.message) {
          return `Request failed (${status}): ${data.message}`;
        }
        if (data.error) {
          return `Request failed (${status}): ${data.error}`;
        }
        if (data.errors && Array.isArray(data.errors)) {
          return `Request failed (${status}): ${data.errors.join(", ")}`;
        }
      }

      switch (status) {
        case 400:
          return "Bad Request: The request was invalid";
        case 401:
          return "Unauthorized: Authentication is required";
        case 403:
          return "Forbidden: You do not have permission to access this resource";
        case 404:
          return "Not Found: The requested resource was not found";
        case 408:
          return "Request Timeout: The request took too long to complete";
        case 429:
          return "Too Many Requests: Rate limit exceeded";
        case 500:
          return "Internal Server Error: Something went wrong on the server";
        case 502:
          return "Bad Gateway: The server received an invalid response";
        case 503:
          return "Service Unavailable: The server is temporarily unavailable";
        case 504:
          return "Gateway Timeout: The server did not respond in time";
        default:
          return `Request failed with status ${status}`;
      }
    }

    if (axiosError.request) {
      if (axiosError.code === "ECONNABORTED") {
        return "Request timeout: The request took too long to complete";
      }
      if (axiosError.code === "ERR_NETWORK") {
        return "Network error: Please check your internet connection";
      }
      if (axiosError.code === "ENOTFOUND") {
        return "Network error: Unable to resolve hostname";
      }
      if (axiosError.code === "ECONNREFUSED") {
        return "Connection refused: Unable to connect to the server";
      }
      if (axiosError.message) {
        return `Network error: ${axiosError.message}`;
      }
      return "Network error: No response received from server";
    }

    if (axiosError.message) {
      return `Request setup error: ${axiosError.message}`;
    }
  }

  if (error instanceof Error) {
    return `Runtime error: ${error.message}`;
  }

  if (typeof error === "string") {
    return error;
  }

  return "An unexpected error occurred";
}

export function parsePhoneNum(pn: string): { code: string; number: string } {
  const res = {
    code: "",
    number: "",
  };

  const phone = parsePhoneNumber(pn, "VN");
  if (phone) {
    res.code = phone.countryCallingCode ?? "";
    res.number = phone.nationalNumber.replace(/(.{3})/g, "$1 ");
  }

  return res;
}

export function getResError(error: any) {
  if (error instanceof AxiosError) {
    const { data } = error.response || {};

    if ("message" in data && data.message.trim() === "Validation failed") {
      if ("error" in data) {
        return data.error as any;
      }

      if ("errors" in data) {
        return data.errors as any;
      }
    }
  }

  return null;
}
