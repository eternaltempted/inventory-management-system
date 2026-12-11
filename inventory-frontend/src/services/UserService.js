import ApiService from "./ApiService";
import { jwtDecode } from "jwt-decode";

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

  async getAllUsers() {
    return ApiService.get();
  }

  async editUser(body) {
    const userId = this.#getUserId();
    return ApiService.patch(`${this.#endpoint}/${userId}`, body);
  }
}

export default new UserService();
