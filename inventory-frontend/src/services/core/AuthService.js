/**
 * Сервіс для формування HTTP-запитів до серверної частини для автентифікації користувачів системи та збереження JWT-токена під час успішної автентифікації.
 */
class AuthService {
  #url = "http://localhost:8080/auth/login";

  async login(email, password) {
    const response = await fetch(this.#url, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({ email, password }),
    });

    if (!response.ok) {
      throw new Error("Неправильний логін або пароль");
    }

    const data = await response.json();
    localStorage.setItem("token", data.accessToken);

    return data;
  }

  logout() {
    localStorage.removeItem("token");
  }

  isAuthenticated() {
    return !!localStorage.getItem("token");
  }
}

export default new AuthService();
