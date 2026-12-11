import ApiService from "./ApiService";

class ProductService {
  #productEndpoint = "/api/products";
  #categoryEndpoint = "/api/categories";
  #measuresEndpoint = "/api/measures";

  getProduct(productId) {
    return ApiService.get(`${this.#productEndpoint}/${productId}`);
  }

  getProducts() {
    return ApiService.get(this.#productEndpoint);
  }

  createProduct(body) {
    return ApiService.post(this.#productEndpoint, body);
  }

  getCategories() {
    return ApiService.get(this.#categoryEndpoint);
  }

  getUnitMeasures() {
    return ApiService.get(this.#measuresEndpoint);
  }
}

export default new ProductService();
