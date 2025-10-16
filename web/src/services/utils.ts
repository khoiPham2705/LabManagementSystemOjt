import { EventEmitter } from "events";
import axios, { AxiosError, type AxiosInstance } from "axios";

import type { I_StatusableService, T_ServiceStatus, T_Subscription } from "./data/type";

export class EmittableService {
  emitter: EventEmitter;

  constructor() {
    this.emitter = new EventEmitter();
  }
}

export class CustomRequesterService extends EmittableService {
  requester: AxiosInstance;

  constructor(serverOrigin: string) {
    super();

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

    this.requester = requester;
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
        if (!(err instanceof AxiosError)) {
          return;
        }

        // if (err.code !== "ERR_NETWORK") {
        //   return;
        // }

        this.setStatus("OFFLINE");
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
