import ApiService from "./core/ApiService";

class VatRateService {
    #endpoint = "/api/rates";

    getRates() {
        return ApiService.get(`${this.#endpoint}`);
    }
}

export default new VatRateService();