import ApiService from "../core/ApiService";

/**
 * Клас для централізованого виконання HTTP-запитів до серверної частини.
 */
class StockService {
  #endpoint = "/api";

  getBatches() {
    return ApiService.get(`${this.#endpoint}/batches`);
  }

  getInventory(page, size, search) {
    return ApiService.get(`${this.#endpoint}/inventory?page=${page}&size=${size}&search=${search}`);
  }

  /**
   * 
   * @deprecated Use getInventory() instead.
   */
  getAll() {
    return ApiService.get(`${this.#endpoint}/inventory/all`);
  }
}

export default new StockService();
