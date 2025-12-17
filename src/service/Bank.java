package service;

import model.Account;
import model.Customer;
import model.DebitAccount;
import model.CreditAccount;
import model.Transaction;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Bank {
    private final List<Customer> customers;
    private final Map<String, Account> accounts; // accountNumber -> Account
    private final List<Transaction> allTransactions;

    public Bank() {
        this.customers = new ArrayList<>();
        this.accounts = new HashMap<>();
        this.allTransactions = new ArrayList<>();
    }

    // 1. Создать клиента
    public Customer createCustomer(String fullName) {
        Customer customer = new Customer(fullName);
        customers.add(customer);
        return customer;
    }

    // 2. Открыть дебетовый счёт
    public DebitAccount openDebitAccount(int customerId) {
        Customer customer = findCustomerById(customerId);
        if (customer == null) {
            return null;
        }

        DebitAccount account = new DebitAccount(customer);
        accounts.put(account.getAccountNumber(), account);
        customer.addAccount(account);
        return account;
    }

    // 3. Открыть кредитный счёт
    public CreditAccount openCreditAccount(int customerId, double creditLimit) {
        Customer customer = findCustomerById(customerId);
        if (customer == null) {
            return null;
        }

        CreditAccount account = new CreditAccount(customer, creditLimit);
        accounts.put(account.getAccountNumber(), account);
        customer.addAccount(account);
        return account;
    }

    // 4. Пополнить счёт
    public boolean deposit(String accountNumber, double amount) {
        Account account = findAccountByNumber(accountNumber);
        if (account == null) {
            System.out.println("Счёт не найден: " + accountNumber);
            return false;
        }

        boolean success = account.deposit(amount);
        if (success) {
            addTransactionToHistory(account.getTransactions().getLast());
        }
        return success;
    }

    // 5. Снять со счёта
    public boolean withdraw(String accountNumber, double amount) {
        Account account = findAccountByNumber(accountNumber);
        if (account == null) {
            System.out.println("Счёт не найден: " + accountNumber);
            return false;
        }

        boolean success = account.withdraw(amount);
        if (success) {
            List<Transaction> transactions = account.getTransactions();
            if (!transactions.isEmpty()) {
                addTransactionToHistory(transactions.getLast());
            }
        }
        return success;
    }

    // 6. Перевести между счетами
    public boolean transfer(String fromAccountNumber, String toAccountNumber, double amount) {
        Account fromAccount = findAccountByNumber(fromAccountNumber);
        Account toAccount = findAccountByNumber(toAccountNumber);

        if (fromAccount == null) {
            System.out.println("Счёт отправителя не найден: " + fromAccountNumber);
            return false;
        }

        if (toAccount == null) {
            System.out.println("Счёт получателя не найден: " + toAccountNumber);
            return false;
        }

        boolean success = fromAccount.transfer(toAccount, amount);
        if (success) {
            // Последняя транзакция будет транзакцией перевода
            List<Transaction> transactions = fromAccount.getTransactions();
            if (!transactions.isEmpty()) {
                addTransactionToHistory(transactions.getLast());
            }
        }
        return success;
    }

    // 7. Показать счета клиента
    public List<Account> getCustomerAccounts(int customerId) {
        Customer customer = findCustomerById(customerId);
        if (customer == null) {
            return new ArrayList<>();
        }
        return customer.getAccounts();
    }

    // 8. Получить транзакции
    public List<Transaction> getTransactions(String accountNumber) {
        if (accountNumber == null || accountNumber.isEmpty()) {
            return new ArrayList<>(allTransactions);
        }

        Account account = findAccountByNumber(accountNumber);
        if (account == null) {
            return new ArrayList<>();
        }

        return account.getTransactions();
    }

    // 9. Отчёт банка
    public String generateBankReport() {
        int totalCustomers = customers.size();
        int totalAccounts = accounts.size();
        double totalBalance = accounts.values().stream()
                .mapToDouble(Account::getBalance)
                .sum();

        // Для кредитных счетов нужно учесть кредитные средства
        double totalCreditAvailable = accounts.values().stream()
                .filter(acc -> acc instanceof CreditAccount)
                .mapToDouble(acc -> ((CreditAccount) acc).getAvailableCredit())
                .sum();

        double totalCreditUsed = accounts.values().stream()
                .filter(acc -> acc instanceof CreditAccount)
                .mapToDouble(acc -> ((CreditAccount) acc).getCreditUsed())
                .sum();

        StringBuilder report = new StringBuilder();
        report.append("=== ОТЧЁТ БАНКА ===\n");
        report.append(String.format("Общее количество клиентов: %d%n", totalCustomers));
        report.append(String.format("Общее количество счетов: %d%n", totalAccounts));
        report.append(String.format("  - Дебетовых: %d%n",
                accounts.values().stream().filter(acc -> acc instanceof DebitAccount).count()));
        report.append(String.format("  - Кредитных: %d%n",
                accounts.values().stream().filter(acc -> acc instanceof CreditAccount).count()));
        report.append(String.format("Общий баланс банка: %.2f%n", totalBalance));
        report.append(String.format("Общий кредитный лимит: %.2f%n", totalCreditUsed + totalCreditAvailable));
        report.append(String.format("Использовано кредитов: %.2f%n", totalCreditUsed));
        report.append(String.format("Доступно кредитов: %.2f%n", totalCreditAvailable));

        return report.toString();
    }

    // Вспомогательные методы в том числе реализация findAccount по номеру
    public Customer findCustomerById(int id) {
        return customers.stream()
                .filter(c -> c.getId() == id)
                .findFirst()
                .orElse(null);
    }


    private Account findAccountByNumber(String accountNumber) {
        return accounts.get(accountNumber);
    }

    private void addTransactionToHistory(Transaction transaction) {
        allTransactions.add(transaction);
    }

    public List<Customer> getCustomers() {
        return new ArrayList<>(customers);
    }

}