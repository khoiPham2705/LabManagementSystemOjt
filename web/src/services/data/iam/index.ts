import { EventEmitter } from "events";
import axios, { type AxiosInstance } from "axios";

import { sleep } from "@utils/timing";

import type {
  I_IAMProvider,
  T_AuthState,
  T_CreateUserProps,
  T_Page,
  T_RoleDetails,
  T_Subscription,
  T_UserBasic,
  T_UserDetails,
} from "./type";

import { getEncryptor } from "@utils/cryptor";

export default class IAMProvider implements I_IAMProvider {
  private emitter = new EventEmitter();

  readonly serverOrigin: string;
  user: T_UserBasic | null = null;

  private requester: AxiosInstance;

  constructor(serverOrigin: string) {
    this.serverOrigin = serverOrigin;
    this.authState = "INITIAL";

    this.requester = axios.create({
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
    return path;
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

    const { data } = await this.requester.post<{ user: T_UserBasic }>(
      this.getFullUrl("/login"),
      body
    );

    this.authState = "SIGNED_IN";

    this.user = data.user;

    return data.user;
  }

  async logout(): Promise<void> {
    const res = await this.requester.post("/logout");
    this.authState = "NO_AUTH";
    return res.data;
  }

  getSession(): Promise<{}> {
    throw new Error("Method not implemented.");
  }

  async getUser(): Promise<T_UserBasic> {
    this.authState = "SIGNING_IN";

    await sleep(500);

    try {
      const { data } = await this.requester.get<{ user: T_UserBasic }>(
        this.getFullUrl("/me")
      );

      this.authState = "SIGNED_IN";
      this.user = data.user;

      return data.user;
    } catch (err) {
      this.authState = "NO_AUTH";
      // console.log(err);
      throw err;
    }
  }

  async createUser(props: T_CreateUserProps) {
    const body = props;
    const res = await this.requester.post<{ message: string }>("/create-user", body);

    return res.data;
  }

  async getAllUsers(): Promise<T_Page<T_UserDetails>> {
    const res = await this.requester.get<{ data: T_Page<T_UserDetails> }>(
      "/getAllUser?limit=40"
    );
    return res.data.data;
  }

  async getAllRoles() {
    const res = await this.requester.get<{ data: T_RoleDetails[] }>("/role");
    return res.data.data;
  }
}
