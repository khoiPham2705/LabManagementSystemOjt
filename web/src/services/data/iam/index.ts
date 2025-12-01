import { getEncryptor } from "@utils/cryptor";
import { sleep } from "@utils/timing";

import { StatusableService } from "@services/utils";

import type { T_Subscription } from "../type";

import type {
  I_IAMService as I_IAMService,
  T_AuthState,
  T_CreateUserProps,
  T_EditUserProps,
  T_Page,
  T_RoleBasic,
  T_UserBasic,
  T_UserDetails,
  T_UserQueryProps,
} from "./type";

export default class IAMService extends StatusableService implements I_IAMService {
  user: T_UserBasic | null = null;

  private cachedUser: T_UserDetails[] = [];

  constructor(serverOrigin: string) {
    super(serverOrigin);
    this.authState = "INITIAL";
  }

  getAuthState() {
    return this.__authState;
  }

  private __authState: T_AuthState = "INITIAL";

  private set authState(value: T_AuthState) {
    this.__authState = value;
    this.emitter.emit("authchanged", this.__authState);
  }

  onAuthStateChange(callback: (state: T_AuthState) => void): T_Subscription {
    this.emitter.addListener("authchanged", callback);

    const unsubscribe = () => {
      this.emitter.removeListener("authchange", callback);
    };

    return { unsubscribe };
  }

  getFullUrl(path: string) {
    // Ensure consistent path formatting
    return path.startsWith("/") ? path : "/" + path;
  }

  isAuthorized(): boolean {
    return !!this.user;
  }

  async login(email: string, password: string) {
    const encryptor = await getEncryptor(5);
    const encrypted = encryptor.encrypt(password);
    const body = { email, password: encrypted };

    //? Manual login should not trigger states changes
    // this.authState = "SIGNING_IN";

    const res = await this.requester.post<{ data: { user: T_UserBasic; token: string } }>(
      this.getFullUrl("/auth/login"),
      body
    );

    this.authState = "SIGNED_IN";

    this.user = res.data.data.user;

    // Note: Backend sets HttpOnly cookie automatically via Set-Cookie header
    // No need to manually set cookie in JavaScript
    console.log("[Auth] Login successful, token set by backend");

    return res.data.data.user;
  }

  async logout(): Promise<void> {
    const res = await this.requester.post("/auth/logout");
    this.authState = "NO_AUTH";
    
    // Note: Backend clears HttpOnly cookie automatically
    console.log("[Auth] Logout successful");
    
    return res.data;
  }

  getSession(): Promise<{}> {
    throw new Error("Method not implemented.");
  }

  async getMe(): Promise<T_UserBasic> {
    this.authState = "SIGNING_IN";

    await sleep(500);

    try {
      const res = await this.requester.get<{ data: T_UserBasic }>(
        this.getFullUrl("/auth/me")
      );

      this.authState = "SIGNED_IN";
      this.user = res.data.data;

      return res.data.data;
    } catch (err) {
      this.authState = "NO_AUTH";
      // console.log(err);
      throw err;
    }
  }

  async createUser(props: T_CreateUserProps) {
    const body = props;
    const res = await this.requester.post<{ message: string }>("/users", body);

    return res.data;
  }

  async editUser(props: T_EditUserProps) {
    const body = props;
    const res = await this.requester.put<{ message: string }>(`/users/${props.id}`, body);

    return res.data;
  }

  getUserCached(id: string) {
    const user = this.cachedUser.find((u) => u.id === id);
    return user ?? null;
  }

  async getUser(id: string) {
    const res = await this.requester.get<{ data: T_UserDetails }>("/users/" + id);
    return res.data.data;
  }

  async getAllUsers(props?: T_UserQueryProps) {
    const { query: _ = "" } = props ?? {};

    const res = await this.requester.get<{ data: T_Page<T_UserDetails> }>(
      "/users/query?size=100"
    );

    this.cachedUser = res.data.data.content;

    return res.data.data;
  }

  async getAllRoles() {
    // throw new Error("(503 Service Unavailable) API not yet supported");

    const res = await this.requester.get<{ data: { content: T_RoleBasic[] } }>("/roles");
    return res.data.data.content;
  }
}
