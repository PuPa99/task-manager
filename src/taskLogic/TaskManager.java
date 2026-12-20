package taskLogic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class TaskManager {

    private static final String NL = System.lineSeparator();

    public void addTask(Task task) throws TaskAlreadyExistsException, SQLException {
        String checkSql = "SELECT COUNT(*) FROM tasks WHERE title = ?";
        String insertSql = "INSERT INTO tasks (title, priority, is_completed) VALUES (?, ?, ?)";

        try (Connection connection = DbConfig.getConnection();
             PreparedStatement checkStmt = connection.prepareStatement(checkSql)) {

            checkStmt.setString(1, task.getTitle());
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new TaskAlreadyExistsException("Задача \"" + task.getTitle() + "\" уже добавлена");
                }
            }

            try (PreparedStatement insertStmt = connection.prepareStatement(insertSql)) {
                insertStmt.setString(1, task.getTitle());
                insertStmt.setInt(2, task.getPriority());
                insertStmt.setBoolean(3, task.isCompleted());
                insertStmt.executeUpdate();
            }
        }
    }

    public void removeTask(String title) throws TaskNotFoundException, SQLException {
        String sql = "DELETE FROM tasks WHERE title = ?";

        try (Connection connection = DbConfig.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, title);
            int deleted = stmt.executeUpdate();
            if (deleted == 0) {
                throw new TaskNotFoundException("Задача \"" + title + "\" не найдена");
            }
        }
    }

    public void markCompleted(String title) throws TaskNotFoundException, SQLException {
        String sql = "UPDATE tasks SET is_completed = TRUE WHERE title = ?";

        try (Connection connection = DbConfig.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, title);
            int updated = stmt.executeUpdate();
            if (updated == 0) {
                throw new TaskNotFoundException("Задача \"" + title + "\" не найдена");
            }
        }
    }

    public List<Task> findAll() throws SQLException {
        String sql = "SELECT * FROM tasks ORDER BY id";
        List<Task> result = new ArrayList<>();

        try(Connection connection = DbConfig.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet rs = statement.executeQuery()){
            while(rs.next()){
                String title = rs.getString("title");
                int priority = rs.getInt("priority");
                boolean is_completed = rs.getBoolean("is_completed");
                result.add(new Task(title,priority,is_completed));
            }
        }
        return result;
    }

    public void printAll() throws SQLException {
        System.out.println("=== Все задачи ===");
        for(Task task : findAll()){
            task.printInfo();
        }
    }

    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM tasks";
        try (Connection connection = DbConfig.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public String buildReport() throws SQLException {
        StringBuilder sb = new StringBuilder(250);
        List<Task> tasks = findAll();
        sb.append("=== ОТЧЁТ ПО ЗАДАЧАМ ===").append(NL).append(NL);
        sb.append("Всего задач: ").append(count());

        int done = 0;
        for(Task task : tasks){
            if(task.isCompleted()){
                done++;
            }
        }
        sb.append(NL).append("Выполнено: ").append(done);
        sb.append(NL).append("Не выполнено: ").append(tasks.size()-done);
        sb.append(NL).append(NL).append("Список задач:").append(NL);

        for(int i = 0; i < tasks.size(); i++){
            sb.append(i+1).append(". ").append(tasks.get(i)).append(NL);
        }
        sb.append(NL).append("=== КОНЕЦ ОТЧЁТА ===");
        return sb.toString();
    }

    public Task findByTitle(String title) throws SQLException{
        String sql = "SELECT * FROM tasks WHERE title = ?";

        try(Connection connection = DbConfig.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setString(1, title);
            try(ResultSet resultSet = statement.executeQuery()){
                if(resultSet.next()){
                    String taskTitle = resultSet.getString("title");
                    int priority  = resultSet.getInt("priority");
                    boolean is_completed = resultSet.getBoolean("is_completed");
                    Task task = new Task(taskTitle,priority,is_completed);
                    return task;
                }
            }
        }
        return null;
    }

    public void printByPriority(String priority)throws SQLException {
        String sql = "SELECT * FROM tasks WHERE priority = ? ORDER by id";
        int priorityNum = switch (priority) {
            case "HIGH" -> 3;
            case "MEDIUM" -> 2;
            case "LOW" -> 1;
            default -> 0;
        };

        try (Connection connection = DbConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, priorityNum);
            try (ResultSet rs = statement.executeQuery()) {
                boolean found = false;
                while(rs.next()) {
                    found = true;
                    String title = rs.getString("title");
                    int prior = rs.getInt("priority");
                    boolean is_completed = rs.getBoolean("is_completed");
                    int id = rs.getInt("id");
                    System.out.println(id + ". " + title + ". Приоритет - " + prior + ". Статус выполнения - " + is_completed);
                }
                if(!found){
                    System.out.println("Задач с приоритетом " + priority + " нет.");
                }
            }

        }
    }

    public void changePriority(String title, int priority) throws SQLException, TaskNotFoundException {
        String sql = "UPDATE tasks SET priority = ? WHERE title = ?";

        try(Connection connection = DbConfig.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setInt(1, priority);
            statement.setString(2,title);

            int updated = statement.executeUpdate();

            if( updated == 0){
                throw new TaskNotFoundException("Задача \"" + title + "\" не найдена.");
            }
        }
    }

    public void printCompleted() throws SQLException{
        String sql = "SELECT * FROM tasks WHERE is_completed = TRUE";
        List<Task> tasks = new ArrayList<>();
        try(Connection connection = DbConfig.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet rs = statement.executeQuery()){
            while(rs.next()){
                String title = rs.getString("title");
                int priority = rs.getInt("priority");
                boolean completed = rs.getBoolean("is_completed");
                tasks.add(new Task(title,priority,completed));
            }
        }
        int i = 1;
        for(Task task : tasks){
            System.out.println(i + ". " + task.getTitle());
            i++;
        }
    }

    public int getMaxPriority() throws SQLException {
        String sql = "SELECT MAX(priority) FROM tasks";
        try (Connection connection = DbConfig.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            rs.next();
            return rs.getInt(1); // если таблица пуста, вернёт 0
        }
    }

    public int countByPriority(String priority) throws SQLException {
        int priorityNum = switch (priority) {
            case "HIGH" -> 3;
            case "MEDIUM" -> 2;
            case "LOW" -> 1;
            default -> 0;
        };

        String sql = "SELECT COUNT(*) FROM tasks WHERE priority = ?";
        try (Connection connection = DbConfig.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, priorityNum);
            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
