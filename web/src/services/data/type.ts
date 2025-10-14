export type T_Subscription = { unsubscribe(): void };

export type T_ServiceStatus = "ONLINE" | "OFFLINE" | "UNKNOWN";

export interface I_StatusableService {
  status: T_ServiceStatus;
  onStatusChange(callback: (state: T_ServiceStatus) => void): T_Subscription;
}
