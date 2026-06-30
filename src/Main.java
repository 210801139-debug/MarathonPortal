import database.SampleData;
import menu.MainMenu;

public class Main {
    public static void main(String[] args) {
        SampleData.seed();
        new MainMenu().show();
    }
}