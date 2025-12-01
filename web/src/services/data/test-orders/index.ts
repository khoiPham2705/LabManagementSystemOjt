import { StatusableService } from "@services/utils";
import type {
  I_TestOrderService,
  T_CatalogueDetails,
  T_TestOrderDetails,
  T_TestOrderProps,
  T_TestResultDetails,
} from "./type";

export default class TestOrderService
  extends StatusableService
  implements I_TestOrderService
{
  async createTestOrder(props: T_TestOrderProps): Promise<T_TestOrderDetails> {
    const data = await this.requester.post<T_TestOrderDetails>("", props);
    return data.data;
  }

  async editTestOrder(id: string, props: T_TestOrderProps): Promise<T_TestOrderDetails> {
    const data = await this.requester.patch<T_TestOrderDetails>("" + id, props);
    return data.data;
  }

  async getOrderStatus(id: string): Promise<{ hasActiveOrders: boolean }> {
    const data = await this.requester.get("/status/check-active", {
      params: { mrCode: id },
    });

    return data.data;
  }

  cachedCatalogues: T_CatalogueDetails[] = [];

  async getAllTestOrders(): Promise<T_TestOrderDetails[]> {
    const data = await this.requester.get<{ records: T_TestOrderDetails[] }>("");

    return data.data.records;
  }

  async getTestOrder(id: string): Promise<T_TestOrderDetails> {
    const data = await this.requester.get<T_TestOrderDetails>("/" + id);
    return data.data;
  }

  async getTestResultsBatch(...ids: string[]): Promise<T_TestResultDetails[]> {
    const str = ids.join(",");
    const data = await this.requester.get<T_TestResultDetails[]>(
      `../test-results/batch?ids=${str}`
    );
    return data.data;
  }

  async getTestCatalogues(cached = false): Promise<T_CatalogueDetails[]> {
    if (!cached) {
      const data = await this.requester.get<T_CatalogueDetails[]>("../test-catalogue");
      this.cachedCatalogues = data.data;
    }

    return this.cachedCatalogues;
  }

  getTestCatalogue(type: string): T_CatalogueDetails | null {
    return this.cachedCatalogues.find((c) => c.abbreviation === type) ?? null;
  }

  getPDFDownloadLink(id: string): string {
    return `${this.baseURL}/${id}/print-pdf`;
  }
}
