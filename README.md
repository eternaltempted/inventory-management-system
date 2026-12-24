<div align="center">
    <img src="assets/images/logo/logo.svg" alt="IMS Logo" width="150" height="auto" />
    <h1>Inventory Management System</h1>
    <p>Open Source Inventory Management System</p>
    <h3>English • <a href="/README_UK.md">Українська</a></h3>
</div>

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.1-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-4169E1?logo=postgresql&logoColor=white)
![Hibernate](https://img.shields.io/badge/Hibernate-ORM-59666C?logo=hibernate&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-Build-02303A?logo=gradle&logoColor=white)

![GitHub last commit](https://img.shields.io/github/last-commit/eternaltempted/inventory-management-system)
![GitHub repo size](https://img.shields.io/github/repo-size/eternaltempted/inventory-management-system)
![GitHub issues](https://img.shields.io/github/issues/eternaltempted/inventory-management-system)
![GitHub stars](https://img.shields.io/github/stars/eternaltempted/inventory-management-system)

## About the Project 📦
IMS (or Inventory Management System) is an open-source inventory management system that provides the ability to flexibly manage warehouse inventory and documentation processes. The main part of the system is the developed backend application built with Java/Spring Boot and based on the PostgreSQL 18.7 relational database. The frontend of the application is implemented using React with DaisyUI and Tailwind CSS as ready-to-use libraries for styling the web interface.

The frontend communicates with the backend application through a REST API and uses endpoints to send HTTP requests to the backend in JSON format. To send requests to the server, users must be authenticated in the system; otherwise, the request will be rejected with a `401 Unauthorized` status.

Application documentation is available here: **soon**

## Usage 🕹️

> [!WARNING]
> ## Product Usage Warning
> The software product is under active development, so some features or components may not work or display correctly on the pages. If you encounter any issues, please visit the <a href="https://github.com/eternaltempted/inventory-management-system/issues/new">Issues page</a> and report the problem.

To start using the application, you need to perform several actions that require the proper initialization of individual system components:

1. Download and install PostgreSQL Server, Node.js, and JDK 21 on your computer.
2. Create a database server to provide the data required for the server configuration in `application.properties`.
3. Fill in the `application.properties` server configuration with the following information:

```yaml
# PostgreSQL Configuration
spring.datasource.url=jdbc:postgresql://<address>:<port>/<database_name>
spring.datasource.username=<username>
spring.datasource.password=<password>

# JWT Secret Key (32 bytes)
security.jwt.secret=<key>
```

4. Open a terminal in the backend application directory and enter the command `./gradlew bootRun (Linux/MacOS)` or `.\gradlew bootRun (Windows)`.
5. After the server has been successfully initialized, open a terminal in the frontend application directory `/inventory-frontend` and enter the following commands: `npm ci` and `npm run dev`.
6. Open the website at `http://localhost:5173` and enter the administrator credentials. The administrator credentials are displayed in the terminal during the first successful server startup. After that, the product is ready to use.

## Features 🎯
Using the application, you can perform many important operations related to warehouse inventory management and business document management. The current features of the web application are listed below.

- Registration of incoming goods receipts into the warehouse
- Registration of goods shipment documents from the warehouse
- Creation of reference information for product items
- Management of warehouse product items
- Management of warehouse inventory and batches
- Management of system users
- Management of business counterparties

## Technology Stack 🏗️

### Backend
The software product is implemented using **Java 21, Spring Boot, and Gradle.** **Spring Cache** is used for caching business reference information and automatically clearing the cache when data is updated. **Spring Security** is used to provide system security mechanisms, such as restricting access to specific endpoints for other system users. **Spring Data JPA** and **Hibernate** are used to work with the relational database through Java objects. **Flyway** is used to manage database SQL migration versions. **JJWT** is used to generate authentication tokens using payload data. **PostgreSQL** was selected as the database.

### Frontend
The software product is implemented using web standards **HTML, CSS, JavaScript**, and the **React** library for building the interface. **Vite** is used for project development and building, while **Node.js** is used to run development tools and the `npm` package manager. Component styling is provided by **Tailwind CSS** and **DaisyUI** libraries, which provide ready-to-use components.

## License ⚠️
The software product is distributed under the <a href="https://choosealicense.com/licenses/mit/">MIT</a> license. See <a href="/LICENSE.txt">LICENSE.txt</a> for more information.

## Author 🧑🏼‍🦱
The product is developed and maintained by the developer eternaltempted.

GitHub: https://github.com/eternaltempted