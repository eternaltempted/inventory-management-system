import ApiService from "../core/ApiService";

/**
 * Клас для централізованого виконання HTTP-запитів до серверної частини.
 */
class OutboundReceiptService {
  #endpoint = "/api/outbound-receipts";

  getReceipts() {
    return ApiService.get(`${this.#endpoint}`);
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

  assignCourier(receiptId, courierId) {
    return ApiService.patch(`${this.#endpoint}/${receiptId}/courier?courierId=${courierId}`);
  }
}

export default new OutboundReceiptService();
