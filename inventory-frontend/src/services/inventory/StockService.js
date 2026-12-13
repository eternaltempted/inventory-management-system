import ApiService from "../core/ApiService";

/**
 * Клас для централізованого виконання HTTP-запитів до серверної частини.
 */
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
