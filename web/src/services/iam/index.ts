import type { I_IAMProvider, T_UserDetails } from "./type";

export default class IAMProvider implements I_IAMProvider {
  isAuthorized(): boolean {
    return false;
  }

  login(email: string, password: string): Promise<void> {
    throw new Error("Method not implemented.");
  }
  logout(): Promise<void> {
    throw new Error("Method not implemented.");
  }

  getSession(): Promise<{}> {
    throw new Error("Method not implemented.");
  }
  getUser(): Promise<T_UserDetails> {
    throw new Error("Method not implemented.");
  }
}
