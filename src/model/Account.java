package model;

import java.util.ArrayList;
import java.util.List;

public abstract class Account {
    private static long accountCounter = 1000000000L;

    protected final String accountNumber;
    protected double balance;
    protected final Customer owner;
    protected final List<Transaction> transactions;

    public Account(Customer owner) {
        this.accountNumber = generateAccountNumber();
        this.balance = 0.0;
        this.owner = owner;
        this.transactions = new ArrayList<>();
    }

    // Генерация номера счёта
    private String generateAccountNumber() {
        return "ACC" + (accountCounter++);
    }

    // Пополнение счёта
    public boolean deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Ошибка: Сумма пополнения должна быть больше 0");
            return false;
        }

        this.balance += amount;
        Transaction transaction = new Transaction(
                this.accountNumber,
                this.accountNumber,
                amount,
                Transaction.TransactionType.DEPOSIT,
                false, // success = false
                "Сумма пополнения должна быть больше 0"
        );
        transactions.add(transaction);
        System.out.printf("Счёт %s пополнен на %.2f. Новый баланс: %.2f%n",
                accountNumber, amount, balance);
        return true;
    }

    // Снятие со счёта (абстрактный метод - для разных типов счетов разная логика)
    public abstract boolean withdraw(double amount);

    // Перевод на другой счёт
    public boolean transfer(Account toAccount, double amount) {
        if (amount <= 0) {
            System.out.println("Ошибка: Сумма перевода должна быть больше 0");
            return false;
        }

        if (toAccount == null) {
            System.out.println("Ошибка: Счёт получателя не существует");
            return false;
        }

        if (this == toAccount) {
            System.out.println("Ошибка: Нельзя перевести деньги на тот же счёт");
            return false;
        }

        // Пытаемся снять со своего счёта
        if (this.withdraw(amount)) {
            // Если снятие успешно, пополняем счёт получателя
            toAccount.deposit(amount);

            // Создаём транзакцию перевода
            Transaction transaction = new Transaction(
                    this.accountNumber,
                    toAccount.getAccountNumber(),
                    amount,
                    Transaction.TransactionType.TRANSFER,
                    true,      // success = true
                    "OK"       // message = "OK"
            );
            transactions.add(transaction);
            toAccount.addTransaction(transaction);

            System.out.printf("Перевод %.2f со счёта %s на счёт %s выполнен успешно%n",
                    amount, this.accountNumber, toAccount.getAccountNumber());
            return true;
        } else {
            System.out.println("Ошибка: Перевод не выполнен из-за недостатка средств");
            return false;
        }
    }

    // Защищённый метод для добавления транзакции
    protected void addTransaction(Transaction transaction) {
        this.transactions.add(transaction);
    }

    // Геттеры
    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    public Customer getOwner() {
        return owner;
    }

    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }


    // Информация о счёте
    @Override
    public String toString() {
        return String.format("Счёт: %s, Баланс: %.2f, Владелец: %s",
                accountNumber, balance, owner.getFullName());
    }
}