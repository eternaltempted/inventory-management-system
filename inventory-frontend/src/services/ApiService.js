class ApiService {
    #baseURL = "http://localhost:8080";

    async request(endpoint, options = {}) {
        const token = localStorage.getItem("token");

        const response = await fetch(`${this.#baseURL}${endpoint}`, {
            ...options,
            headers: {
                "Content-Type": "application/json",
                ...(token && { Authorization: `Bearer ${token}` }),
                ...options.headers
            }
        });

        if (response.status === 401 || response.status === 403) {
            localStorage.removeItem("token");
            localStorage.removeItem("user");

            window.location.href="/login";

            throw new Error("Сесія завершилася. Авторизуйтеся повторно.")
        }

        if (!response.ok) {
            const errorData = await response.json();

            const error = new Error(
                errorData.message || "Помилка запиту"
            );

            error.errors = errorData.errors;

            throw error;
        }



        if (response.status === 204) {
            return null;
        }

        const text = await response.text();

        return text ? JSON.parse(text) : null;
    }

    get(endpoint) {
        return this.request(endpoint);
    }

    post(endpoint, data) {
        return this.request(endpoint, {
            method: "POST",
            body: JSON.stringify(data)
        });
    }

    patch(endpoint, data) {
        return this.request(endpoint, {
            method: "PATCH",
            body: JSON.stringify(data)
        });
    }

    delete(endpoint) {
        return this.request(endpoint, {
            method: "DELETE"
        });
    }
}

export default new ApiService();