import menu.Menu;

public class Main {
    public static void main(String[] args) {
        System.out.println("Запуск банковской системы...");

        Menu menu = new Menu();
        menu.show();

        System.out.println("Программа завершена.");
    }
}