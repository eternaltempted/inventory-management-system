import ApiService from "./core/ApiService";

/**
 * Клас для централізованого виконання HTTP-запитів до серверної частини.
 */
class VatRateService {
    #endpoint = "/api/rates";

    getRates() {
        return ApiService.get(`${this.#endpoint}`);
    }
}

export default new VatRateService();