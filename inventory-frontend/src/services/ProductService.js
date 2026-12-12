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

  editProduct(productId, body) {
    return ApiService.patch(`${this.#productEndpoint}/${productId}`, body);
  }

  deleteProduct(productId) {
    return ApiService.delete(`${this.#productEndpoint}/${productId}`);
  }

  createCategory(body) {
    return ApiService.post(this.#categoryEndpoint, body);
  }

  getCategories() {
    return ApiService.get(this.#categoryEndpoint);
  }

  getCategory(categoryId) {
    return ApiService.get(`${this.#categoryEndpoint}/${categoryId}`);
  }

  editCategory(categoryId, body) {
    return ApiService.patch(`${this.#categoryEndpoint}/${categoryId}`, body);
  }

  deleteCategory(categoryId) {
    return ApiService.delete(`${this.#categoryEndpoint}/${categoryId}`);
  }

  getUnitMeasures() {
    return ApiService.get(this.#measuresEndpoint);
  }
}

export default new ProductService();
