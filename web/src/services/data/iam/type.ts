export type T_RoleBasic = string;

export type T_UserBasic = {
  _id: string;
  email: string;
  fullName: string;
  isActive: boolean;
  roles: T_RoleBasic[];
};

export type T_AuthState =
  | "INITIAL"
  | "NO_AUTH"
  | "SIGNING_IN"
  | "AUTH_EXPIRED"
  | "SIGNED_IN";

export type T_SessionDetails = {};

export type T_Subscription = { unsubscribe(): void };

export interface I_IAMProvider {
  login(email: string, password: string): Promise<T_UserBasic>;
  logout(): Promise<void>;

  user: T_UserBasic | null;
  getSession(): Promise<T_SessionDetails>;
  getUser(): Promise<T_UserBasic>;

  isAuthorized(): boolean;

  getAuthState(): T_AuthState;
  onAuthStateChange(callback: (state: T_AuthState) => void): T_Subscription;
}
