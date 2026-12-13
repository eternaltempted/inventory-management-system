import ApiService from "../core/ApiService";

class StockService {
  #endpoint = "/api";

  getBatches() {
    return ApiService.get(`${this.#endpoint}/batches`);
  }

  getInventory() {
    return ApiService.get(`${this.#endpoint}/inventory`);
  }
}

export default new StockService();
