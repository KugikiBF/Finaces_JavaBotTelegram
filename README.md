# 💰 Personal Finance Telegram Bot

![Java 21](https://img.shields.io/badge/Java-21-blue) ![Railway](https://img.shields.io/badge/Deploy-Railway-green)

A robust and resilient Telegram bot for personal financial management. Built with **Java 21**, designed to run 24/7 on the cloud.

---

## 🚀 Key Features

* **Financial Control:** Register incomes (`/ganhei`) and expenses (`/gastei`) in seconds.
* **Data Integrity:** Automated balance calculation and transaction history management.
* **Cloud Ready:** Dockerized architecture.
* **Fault Tolerance:** Designed for 24/7 uptime with database connection handling.
* **Reports:** Export your full financial history as a file (`/historico`).

---

## 🏗️ Technical Architecture

* **Language:** Java 21 (LTS)
* **Database:** MySQL (Aiven Cloud)
* **Cloud Platform:** Railway
* **API:** Telegram Bots Long Polling Library

---

## 🛠️ Environment Setup

To run this bot, you must set the following environment variables in your deployment environment (e.g., Railway):

| Variable | Description |
| :--- | :--- |
| `TELEGRAM_BOT_TOKEN` | Your Telegram API Token |
| `TELEGRAM_BOT_USERNAME` | Your Bot's Username |
| `DB_URL` | MySQL Connection URL |
| `DB_USER` | Database User |
| `DB_PASSWORD` | Database Password |

---

## 🇧🇷 Versão em Português (PT-BR)

Este é um bot de gestão financeira pessoal operado via Telegram. Ele permite o registro de movimentações, consulta de saldo, extrato e geração de relatórios detalhados em arquivo. O sistema foi desenvolvido com foco em **resiliência**, utilizando tratamento robusto de exceções e variáveis de ambiente para garantir a estabilidade 24/7.

---

## 📄 License
This project is licensed under the **MIT License**. See the `LICENSE` file for details.
