export type T_RoleBasic = string;

export type T_UserDetails = {
  _id: string;
  email: string;
  fullName: string;
  isActive: boolean;
  roles: T_RoleBasic[];
};

export type T_SessionDetails = {};

export interface I_IAMProvider {
  login(email: string, password: string): Promise<void>;
  logout(): Promise<void>;

  getSession(): Promise<T_SessionDetails>;
  getUser(): Promise<T_UserDetails>;

  isAuthorized(): boolean;
}
