import ApiService from "../core/ApiService";
import { jwtDecode } from "jwt-decode";

/**
 * Клас для централізованого виконання HTTP-запитів до серверної частини.
 */
class UserService {
  #endpoint = "/api/users";

  #getUserId() {
    const token = localStorage.getItem("token");
    if (!token) throw new Error("Немає токену");

    const decoded = jwtDecode(token);
    return decoded.sub;
  }

  async getCurrentUser() {
    const userId = this.#getUserId();
    return ApiService.get(`${this.#endpoint}/${userId}`);
  }

  async registerUser(body) {
    return ApiService.post(`${this.#endpoint}`, body);
  }

  async getAllUsers() {
    return ApiService.get(`${this.#endpoint}`);
  }

  async getUser(userId) {
    return ApiService.get(`${this.#endpoint}/${userId}`);
  }

  async deactivateUser(userId) {
    return ApiService.patch(`${this.#endpoint}/${userId}/deactivate`);
  }

  async activateUser(userId) {
    return ApiService.patch(`${this.#endpoint}/${userId}/deactivate`);
  }

  async editCurrentUser(body) {
    const userId = this.#getUserId();
    return ApiService.patch(`${this.#endpoint}/${userId}`, body);
  }

  async editUser(userId, body) {
    return ApiService.patch(`${this.#endpoint}/${userId}`, body);
  }
}

export default new UserService();
