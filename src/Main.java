import taskLogic.*;

import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        TaskManager manager = new TaskManager();
        Task [] tasks = {
                new Task("Доделать урок", 3),
                new Task("Раслабиться после занятия", 2),
                new Task("Попить чай", 1),
                new Task("Позвонить жене", 3),
                new Task("Закинуть стирку", 2),
                new Task("Помыться", 3),

        };
        try{
            for(Task task : tasks){
                try {
                    manager.addTask(task);
                }
                catch (TaskAlreadyExistsException e) {
                    System.out.println("Ошибка: " + e.getMessage());
                }

            }

            manager.removeTask("Раслабиться после занятия");
            manager.changePriority("Попить чай", 1);
            manager.markCompleted("Попить чай");
            manager.printAll();
            System.out.println("Всего задач: " + manager.count());
            manager.printCompleted();
        } catch (SQLException e) {
            System.out.println("Ошибка БД: " + e.getMessage());
        }
        catch (TaskNotFoundException e){
            System.out.println(e.getMessage());;
        }




    }
}
