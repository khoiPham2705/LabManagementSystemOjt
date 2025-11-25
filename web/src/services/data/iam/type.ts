import type { StatusableService } from "@services/utils";
import type { T_Subscription } from "../type";

export type T_Privilege = {
  id: string;
  name: string;
  code: string;
  description: string;
};

export type T_RoleBasic = {
  id: string;
  name: string;
  code: string;
  description: string;
  privileges: T_Privilege[];
};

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
  id: string;
  fullName: string;
  email: string;
  identifyNumber: string;
  phoneNumber: string;
  gender: string;
  dateOfBirth: string;
  address: string;
  role?: T_RoleBasic;
  lastLoginAt: string;
  privilegeCodes: string[];
}

export type T_AuthState =
  | "INITIAL"
  | "NO_AUTH"
  | "SIGNING_IN"
  | "AUTH_EXPIRED"
  | "SIGNED_IN";

export type T_SessionDetails = {};

export type T_EditUserProps = {
  fullName: string;
  dateOfBirth: string;
  gender: string;

  identifyNumber: string;
  phoneNumber: string;

  address: string;

  email: string;
  roleId: string;

  id: string;
};

export type T_CreateUserProps = {
  // password: string;
  fullName: string;
  dateOfBirth: string;
  gender: string;

  identifyNumber: string;
  phoneNumber: string;

  address: string;

  email: string;
  role: string;
};

export interface T_Page<T> {
  content: T[];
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

export type T_UserQueryProps = {
  query: string;
};

export interface I_IAMService extends StatusableService {
  login(email: string, password: string): Promise<T_UserBasic>;
  logout(): Promise<void>;

  user: T_UserBasic | null;
  getSession(): Promise<T_SessionDetails>;
  getMe(): Promise<T_UserBasic>;

  getUser(id: string): Promise<T_UserDetails>;
  getUserCached(id: string): T_UserDetails | null;

  isAuthorized(): boolean;

  getAuthState(): T_AuthState;
  onAuthStateChange(callback: (state: T_AuthState) => void): T_Subscription;

  createUser(props: T_CreateUserProps): Promise<{ message: string }>;
  editUser(props: T_EditUserProps): Promise<{ message: string }>;

  getAllUsers(props?: T_UserQueryProps): Promise<T_Page<T_UserDetails>>;
  getAllRoles(): Promise<T_RoleBasic[]>;
}
