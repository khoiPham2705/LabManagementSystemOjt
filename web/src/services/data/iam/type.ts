import type { StatusableService } from "@services/utils";
import type { I_StatusableService, T_Subscription } from "../type";

export type T_RoleBasic = string;

export type T_UserBasic = {
  _id: string;
  email: string;
  fullName: string;
  isActive: boolean;
  roles: T_RoleBasic[];
};

export type T_RoleDetails = {
  _id: string;
  roleCode: string;
  roleName: string;
  roleDescription: string;
  privileges: string[];
  isDefault: boolean;
  updatedAt: string;
};

export interface T_UserDetails {
  _id: string;
  fullName: string;
  email: string;
  identifyNumber: string;
  phoneNumber: string;
  dateOfBirth: string;
  address: string;
  role?: T_Role;
  loginfailCount: number;
  lastLoginAt?: string;
  isLocked: boolean;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
  lastLoginFailAt: any;
  lastActivityAt?: string;
  gender: string;
}

export type T_AuthState =
  | "INITIAL"
  | "NO_AUTH"
  | "SIGNING_IN"
  | "AUTH_EXPIRED"
  | "SIGNED_IN";

export type T_SessionDetails = {};

export type T_CreateUserProps = {
  fullName: string;
  dateOfBirth: string;
  gender: string;

  identifyNumber: string;
  phoneNumber: string;

  address: string;

  email: string;
  password: string;
  role: string;
};

export interface T_Page<T> {
  items: T[];
  pagination: T_Pagination;
}

export type T_Role = {
  _id: string;
  roleCode: string;
  roleName: string;
  roleDescription: string;
  privileges: string[];
  isDefault: boolean;
};

export type T_Pagination = {
  page: number;
  limit: number;
  total: number;
  pages: number;
};

export interface I_IAMProvider {
  login(email: string, password: string): Promise<T_UserBasic>;
  logout(): Promise<void>;

  user: T_UserBasic | null;
  getSession(): Promise<T_SessionDetails>;
  getUser(): Promise<T_UserBasic>;

  isAuthorized(): boolean;

  getAuthState(): T_AuthState;
  onAuthStateChange(callback: (state: T_AuthState) => void): T_Subscription;

  createUser(props: T_CreateUserProps): Promise<{ message: string }>;

  getAllUsers(): Promise<T_Page<T_UserDetails>>;
  getAllRoles(): Promise<T_RoleDetails[]>;
}
