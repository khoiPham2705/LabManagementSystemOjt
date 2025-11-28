import { EventEmitter } from "events";
import axios, { AxiosError, type AxiosInstance } from "axios";
import { setupCache } from "axios-cache-interceptor";

import type { I_StatusableService, T_ServiceStatus, T_Subscription } from "./data/type";

export class EmittableService {
  emitter: EventEmitter;

  constructor() {
    this.emitter = new EventEmitter();
  }
}

export class CustomRequesterService extends EmittableService {
  requester: AxiosInstance;
  baseURL: string;

  constructor(serverOrigin: string) {
    super();
    this.baseURL = serverOrigin;

    const requester = axios.create({
      baseURL: serverOrigin,
      withCredentials: true,
      validateStatus(status) {
        return status < 400;
      },
      headers: {
        Accept: "application/json",
        "Content-Type": "application/json",
      },
      responseType: "json",
    });

    setupCache(requester, { ttl: 3000 });

    // Remove trailing slash if baseURL has one to avoid double slashes
    if (requester.defaults.baseURL?.endsWith("/")) {
      requester.defaults.baseURL = requester.defaults.baseURL.slice(0, -1);
    }

    // Add request interceptor to include JWT token from cookie in Authorization header
    const getToken = () => this.getTokenFromCookie();
    requester.interceptors.request.use(
      (config) => {
        // Get token from cookie
        const token = getToken();
        if (token) {
          config.headers.Authorization = `Bearer ${token}`;
          // console.log("[Auth] Token added to request:", config.url);
        } else {
          // console.warn("[Auth] No token found in cookie for request:", config.url);
        }
        return config;
      },
      (error) => {
        return Promise.reject(error);
      }
    );

    this.requester = requester;
  }

  private getTokenFromCookie(): string | null {
    const name = "token=";
    const decodedCookie = decodeURIComponent(document.cookie);
    const ca = decodedCookie.split(";");
    for (let i = 0; i < ca.length; i++) {
      let c = ca[i];
      while (c.charAt(0) === " ") {
        c = c.substring(1);
      }
      if (c.indexOf(name) === 0) {
        return c.substring(name.length, c.length);
      }
    }
    return null;
  }
}

export class StatusableService
  extends CustomRequesterService
  implements I_StatusableService
{
  constructor(serverOrigin: string) {
    super(serverOrigin);

    this.requester.interceptors.response.use(
      (res) => {
        this.setStatus("ONLINE");
        return res;
      },
      (err) => {
        if (err instanceof AxiosError) {
          let code = err.status ?? 500;

          if (code >= 500) {
            this.setStatus("OFFLINE");
          }
        }

        return Promise.reject(err);
      }
    );
  }

  status: T_ServiceStatus = "UNKNOWN";
  setStatus(s: T_ServiceStatus) {
    this.status = s;
    this.emitter.emit("statuschange", s);
  }
  onStatusChange(callback: (v: T_ServiceStatus) => void): T_Subscription {
    this.emitter.addListener("statuschange", callback);

    const unsubscribe = () => {
      this.emitter.removeListener("statuschange", callback);
    };

    return { unsubscribe };
  }
}
