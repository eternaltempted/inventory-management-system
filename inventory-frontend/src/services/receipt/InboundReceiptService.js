import ApiService from "../core/ApiService";

/**
 * Клас для централізованого виконання HTTP-запитів до серверної частини.
 */
class InboundReceiptService {
  #endpoint = "/api/inbound-receipts";

  getReceipts(page, size, search) {
    return ApiService.get(`${this.#endpoint}?page=${page}&size=${size}&search=${search}`);
  }

  getReceipt(receiptId) {
    return ApiService.get(`${this.#endpoint}/${receiptId}`);
  }

  createReceipt(body) {
    return ApiService.post(`${this.#endpoint}`, body);
  }

  editReceipt(receiptId, body) {
    return ApiService.patch(`${this.#endpoint}/${receiptId}`, body);
  }

  deleteReceipt(receiptId) {
    return ApiService.delete(`${this.#endpoint}/${receiptId}`);
  }

  postReceipt(receiptId) {
    return ApiService.post(`${this.#endpoint}/${receiptId}/post`);
  }

  addItem(receiptId, body) {
    return ApiService.post(`${this.#endpoint}/${receiptId}/items`, body);
  }

  getItems(receiptId) {
    return ApiService.get(`${this.#endpoint}/${receiptId}/items`);
  }

  getItemByBatch(receiptId, batchId) {
    return ApiService.get(`${this.#endpoint}/${receiptId}/items/${batchId}`);
  }

  deleteItem(receiptId, batchId) {
    return ApiService.delete(`${this.#endpoint}/${receiptId}/items/${batchId}`);
  }
  
  /**
   * @deprecated Use getReceipts() instead. 
   */
  getAll() {
    return ApiService.get(`${this.#endpoint}/all`)
  }
}

export default new InboundReceiptService();