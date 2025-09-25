type T_UserDetails = {
  email: string;
  username: string;
};

interface I_AuthProvider {
  login(email: string, password: string): Promise<void>;
  logout(): Promise<void>;

  resetPassword(email: string): Promise<void>;
}

interface I_UserDataProvider {
  getDetails(): T_UserDetails;
}

class DataProvider implements I_AuthProvider {}
