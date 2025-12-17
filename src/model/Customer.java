package model;

import java.util.ArrayList;
import java.util.List;

public class Customer {
    private static int idCounter = 1;

    private final int id;
    private final String fullName;
    private final List<Account> accounts;

    public Customer(String fullName) {
        this.id = idCounter++;
        this.fullName = fullName;
        this.accounts = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public List<Account> getAccounts() {
        return new ArrayList<>(accounts);
    }

    public void addAccount(Account account) {
        accounts.add(account);
    }

    @Override
    public String toString() {
        return String.format("ID: %d, ФИО: %s, Количество счетов: %d",
                id, fullName, accounts.size());
    }
}