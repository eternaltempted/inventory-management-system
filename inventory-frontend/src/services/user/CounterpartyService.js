import ApiService from "../core/ApiService";

/**
 * Клас для централізованого виконання HTTP-запитів до серверної частини.
 */
class CounterpartyService {
    #endpoint = "/api/counterparties";

    createCounterparty(body) {
        return ApiService.post(`${this.#endpoint}`, body);
    }

    getAll(page, size, search) {
        return ApiService.get(`${this.#endpoint}?page=${page}&size=${size}&search=${search}`);
    }

    getCounterparty(counterpartyId) {
        return ApiService.get(`${this.#endpoint}/${counterpartyId}`);
    }

    editCounterparty(counterpartyId, body) {
        return ApiService.patch(`${this.#endpoint}/${counterpartyId}`, body);
    }

    deleteCounterparty(counterpartyId) {
        return ApiService.delete(`${this.#endpoint}/delete/${counterpartyId}`);
    }
}

export default new CounterpartyService();