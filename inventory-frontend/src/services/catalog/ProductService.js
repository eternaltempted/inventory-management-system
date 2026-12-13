import ApiService from "../core/ApiService";

/**
 * Клас для централізованого виконання HTTP-запитів до серверної частини.
 */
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

  createUnitMeasure(body) {
    return ApiService.post(this.#measuresEndpoint, body);
  }

  getUnitMeasure(measureId) {
    return ApiService.get(`${this.#measuresEndpoint}/${measureId}`);
  }

  editUnitMeasure(measureId, body) {
    return ApiService.patch(`${this.#measuresEndpoint}/${measureId}`, body);
  }

  getUnitMeasures() {
    return ApiService.get(this.#measuresEndpoint);
  }

  deleteUnitMeasure(measureId) {
    return ApiService.delete(`${this.#measuresEndpoint}/${measureId}`);
  }
}

export default new ProductService();
