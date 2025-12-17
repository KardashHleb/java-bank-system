package menu;

import model.Account;
import model.Customer;
import model.DebitAccount;
import model.CreditAccount;
import model.Transaction;
import service.Bank;
import java.util.List;
import java.util.Scanner;

public class Menu {
    private final Scanner scanner;
    private final Bank bank;

    public Menu() {
        this.scanner = new Scanner(System.in);
        this.bank = new Bank();
    }

    public void show() {
        boolean exit = false;

        while (!exit) {
            printMenu();
            int choice = getIntInput("Выберите пункт меню: ");

            switch (choice) {
                case 1:
                    createCustomer();
                    break;
                case 2:
                    openDebitAccount();
                    break;
                case 3:
                    openCreditAccount();
                    break;
                case 4:
                    deposit();
                    break;
                case 5:
                    withdraw();
                    break;
                case 6:
                    transfer();
                    break;
                case 7:
                    showCustomerAccounts();
                    break;
                case 8:
                    showTransactions();
                    break;
                case 9:
                    showBankReport();
                    break;
                case 10:
                    exit = true;
                    System.out.println("Выход из программы...");
                    break;
                default:
                    System.out.println("Неверный пункт меню. Попробуйте снова.");
            }

            if (!exit) {
                System.out.println("\nНажмите Enter для продолжения...");
                scanner.nextLine();
            }
        }

        scanner.close();
    }

    private void printMenu() {
        System.out.println("\n=== БАНКОВСКАЯ СИСТЕМА ===");
        System.out.println("1. Создать клиента");
        System.out.println("2. Открыть дебетовый счёт");
        System.out.println("3. Открыть кредитный счёт");
        System.out.println("4. Пополнить");
        System.out.println("5. Снять");
        System.out.println("6. Перевести");
        System.out.println("7. Показать счета клиента");
        System.out.println("8. Показать транзакции");
        System.out.println("9. Отчёт банка");
        System.out.println("10. Выход");
        System.out.println("==========================");
    }

    private int getIntInput(String message) {
        System.out.print(message);
        while (!scanner.hasNextInt()) {
            System.out.print("Ошибка! Введите число: ");
            scanner.next();
        }
        int input = scanner.nextInt();
        scanner.nextLine(); // очистка буфера
        return input;
    }

    private String getStringInput(String message) {
        System.out.print(message);
        return scanner.nextLine();
    }

    private double getDoubleInput(String message) {
        System.out.print(message);
        while (!scanner.hasNextDouble()) {
            System.out.print("Ошибка! Введите число: ");
            scanner.next();
        }
        double input = scanner.nextDouble();
        scanner.nextLine(); // очистка буфера
        return input;
    }

    // 1. Создать клиента
    private void createCustomer() {
        System.out.println("\n--- Создание клиента ---");
        String fullName = getStringInput("Введите ФИО клиента: ");

        Customer customer = bank.createCustomer(fullName);
        System.out.printf("Клиент создан успешно!%nID: %d, ФИО: %s%n",
                customer.getId(), customer.getFullName());
    }

    // 2. Открыть дебетовый счёт
    private void openDebitAccount() {
        System.out.println("\n--- Открытие дебетового счёта ---");

        // Показать существующих клиентов
        List<Customer> customers = bank.getCustomers();
        if (customers.isEmpty()) {
            System.out.println("Нет зарегистрированных клиентов. Сначала создайте клиента.");
            return;
        }

        System.out.println("Существующие клиенты:");
        for (Customer customer : customers) {
            System.out.printf("ID: %d, ФИО: %s%n", customer.getId(), customer.getFullName());
        }

        int customerId = getIntInput("\nВведите ID клиента: ");
        DebitAccount account = bank.openDebitAccount(customerId);

        if (account != null) {
            System.out.println("Дебетовый счёт открыт успешно!");
            System.out.printf("Номер счёта: %s%n", account.getAccountNumber());
            System.out.printf("Владелец: %s%n", account.getOwner().getFullName());
        } else {
            System.out.println("Ошибка: Клиент с ID=" + customerId + " не найден.");
        }
    }

    // 3. Открыть кредитный счёт
    private void openCreditAccount() {
        System.out.println("\n--- Открытие кредитного счёта ---");

        // Показать существующих клиентов
        List<Customer> customers = bank.getCustomers();
        if (customers.isEmpty()) {
            System.out.println("Нет зарегистрированных клиентов. Сначала создайте клиента.");
            return;
        }

        System.out.println("Существующие клиенты:");
        for (Customer customer : customers) {
            System.out.printf("ID: %d, ФИО: %s%n", customer.getId(), customer.getFullName());
        }

        int customerId = getIntInput("\nВведите ID клиента: ");
        double limit = getDoubleInput("Введите кредитный лимит: ");

        if (limit <= 0) {
            System.out.println("Ошибка: Кредитный лимит должен быть больше 0");
            return;
        }

        CreditAccount account = bank.openCreditAccount(customerId, limit);

        if (account != null) {
            System.out.println("Кредитный счёт открыт успешно!");
            System.out.printf("Номер счёта: %s%n", account.getAccountNumber());
            System.out.printf("Владелец: %s%n", account.getOwner().getFullName());
            System.out.printf("Кредитный лимит: %.2f%n", account.getCreditLimit());
            System.out.printf("Доступный кредит: %.2f%n", account.getAvailableCredit());
        } else {
            System.out.println("Ошибка: Клиент с ID=" + customerId + " не найден.");
        }
    }

    // 4. Пополнить счёт
    private void deposit() {
        System.out.println("\n--- Пополнение счёта ---");
        String accountNumber = getStringInput("Введите номер счёта: ");
        double amount = getDoubleInput("Введите сумму для пополнения: ");

        if (amount <= 0) {
            System.out.println("Ошибка: Сумма должна быть больше 0");
            return;
        }

        boolean success = bank.deposit(accountNumber, amount);
        if (!success) {
            System.out.println("Ошибка при пополнении счёта.");
        }
    }

    // 5. Снять со счёта
    private void withdraw() {
        System.out.println("\n--- Снятие со счёта ---");
        String accountNumber = getStringInput("Введите номер счёта: ");
        double amount = getDoubleInput("Введите сумму для снятия: ");

        if (amount <= 0) {
            System.out.println("Ошибка: Сумма должна быть больше 0");
            return;
        }

        boolean success = bank.withdraw(accountNumber, amount);
        if (!success) {
            System.out.println("Ошибка при снятии со счёта.");
        }
    }

    // 6. Перевести между счетами
    private void transfer() {
        System.out.println("\n--- Перевод между счетами ---");
        String fromAccount = getStringInput("Введите номер счёта отправителя: ");
        String toAccount = getStringInput("Введите номер счёта получателя: ");
        double amount = getDoubleInput("Введите сумму перевода: ");

        if (amount <= 0) {
            System.out.println("Ошибка: Сумма должна быть больше 0");
            return;
        }

        boolean success = bank.transfer(fromAccount, toAccount, amount);
        if (!success) {
            System.out.println("Ошибка при выполнении перевода.");
        }
    }

    // 7. Показать счета клиента
    private void showCustomerAccounts() {
        System.out.println("\n--- Счета клиента ---");

        // Показать существующих клиентов
        List<Customer> customers = bank.getCustomers();
        if (customers.isEmpty()) {
            System.out.println("Нет зарегистрированных клиентов.");
            return;
        }

        System.out.println("Существующие клиенты:");
        for (Customer customer : customers) {
            System.out.printf("ID: %d, ФИО: %s%n", customer.getId(), customer.getFullName());
        }

        int customerId = getIntInput("\nВведите ID клиента: ");
        List<Account> accounts = bank.getCustomerAccounts(customerId);

        if (accounts.isEmpty()) {
            System.out.println("У клиента нет счетов.");
            return;
        }

        System.out.println("\nСчета клиента:");
        for (Account account : accounts) {
            System.out.println(account);

            // Дополнительная информация для кредитных счетов
            if (account instanceof CreditAccount) {
                CreditAccount creditAccount = (CreditAccount) account;
                System.out.printf("   Лимит: %.2f, Использовано: %.2f, Доступно: %.2f%n",
                        creditAccount.getCreditLimit(),
                        creditAccount.getCreditUsed(),
                        creditAccount.getAvailableCredit());
            }
        }
    }

    // 8. Показать транзакции
    private void showTransactions() {
        System.out.println("\n--- Транзакции ---");
        String accountNumber = getStringInput("Введите номер счёта (или оставьте пустым для всех): ");

        List<Transaction> transactions = bank.getTransactions(accountNumber);

        if (transactions.isEmpty()) {
            if (accountNumber.isEmpty()) {
                System.out.println("Нет транзакций в системе.");
            } else {
                System.out.println("Нет транзакций по указанному счёту.");
            }
            return;
        }

        System.out.println("\nТранзакции:");
        for (Transaction transaction : transactions) {
            System.out.println(transaction);
        }
        System.out.printf("Всего транзакций: %d%n", transactions.size());
    }

    // 9. Отчёт банка
    private void showBankReport() {
        System.out.println("\n--- Отчёт банка ---");
        String report = bank.generateBankReport();
        System.out.println(report);
    }
}