import ApiService from "../core/ApiService";

class CounterpartyService {
    #endpoint = "/api/counterparties";

    createCounterparty(body) {
        return ApiService.post(`${this.#endpoint}`, body);
    }

    getCounterparties() {
        return ApiService.get(`${this.#endpoint}`);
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