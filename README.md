# Monevo – Personal Finance Tracker

**Take control of your finances. Understand your spending. Build better financial habits.**

Monevo is a personal finance tracking web application designed to make everyday money management simpler, more organized and more insightful. It provides a centralized dashboard where users can record their income and expenses, monitor monthly budgets, review spending patterns and understand their overall financial activity.

Managing personal finances becomes easier when income, expenses and savings can be viewed together. Monevo brings these essential features into one interactive platform, helping users keep track of their transactions and make more informed financial decisions.

Built using Java and Spring Boot, Monevo combines backend development, database management and a responsive frontend interface to deliver a practical finance-tracking experience.

## Features

- **Dashboard Overview:** View total income, expenses and available balance.
- **Monthly Overview:** Track monthly income, expenses and savings.
- **Transaction Management:** Add, edit and delete income and expense records.
- **Smart Budget Tracker:** Set monthly budgets and monitor spending.
- **Financial Insights:** View top spending categories, largest expenses and savings rate.
- **Interactive Charts:** Visualize income, expenses and spending categories.
- **Transaction Filters:** Search and filter transactions by month, type and category.
- **Export Options:** Download transaction records as CSV and PDF.
- **Responsive Design:** Access the dashboard on desktop and mobile devices.

## Technologies Used

- Java
- Spring Boot
- Spring Data JPA
- MySQL
- HTML
- CSS
- JavaScript
- Thymeleaf
- Chart.js
- Maven
- Apache PDFBox

## Installation and Setup

Follow these steps to run Monevo locally.

**Prerequisites**
- Java JDK
- Maven
- MySQL
- IntelliJ IDEA or another Java IDE

**Steps**

1. Clone the repository:
   ```bash
   git clone https://github.com/rishikaagowda/monevo-personal-finance-tracker.git
   ```

2. Open the project in IntelliJ IDEA.

3. Create a MySQL database for Monevo.

4. Configure the following environment variables in your Run Configuration:
   - `DB_USERNAME` – Your MySQL username
   - `DB_PASSWORD` – Your MySQL password

5. Run `MonevoApplication.java`.

6. Open your browser and visit:
   `http://localhost:8080`

**Note:** Keep your database credentials private. Do not upload passwords to GitHub.

## Project Structure

```text
monevo/
├── src/
│   └── main/
│       ├── java/com/monevo/
│       │   ├── controller/
│       │   ├── model/
│       │   ├── repository/
│       │   └── service/
│       └── resources/
│           ├── static/
│           └── templates/
├── pom.xml
└── README.md
```

## Purpose

Monevo was developed as a learning project to gain practical experience in Java, Spring Boot, database connectivity, backend development and frontend design.

## Future Scope

- User authentication
- Multiple user accounts
- Advanced financial reports
- Additional budgeting insights

---

**Developed as a personal full-stack development project.**


## Project Screenshots

### Dashboard
![Monevo Dashboard](screenshots/monevo-1.png.png)

### Screenshot 2
![Monevo Screenshot 2](screenshots/monevo-2.png.png)

### Screenshot 3
![Monevo Screenshot 3](screenshots/monevo-3.png.png)

### Screenshot 4
![Monevo Screenshot 4](screenshots/monevo-4.png.png)

### Screenshot 5
![Monevo Screenshot 5](screenshots/monevo-5.png.png)

### Screenshot 6
![Monevo Screenshot 6](screenshots/monevo-6.png.png)

## Author

**Rishika A Gowda**

BSc PMCS Student | Aspiring Software Developer

- GitHub: [@rishikaagowda](https://github.com/rishikaagowda)
- Project: [Monevo – Personal Finance Tracker](https://github.com/rishikaagowda/monevo-personal-finance-tracker)

Built as a personal project to strengthen my skills in Java, Spring Boot, web development and database management.
