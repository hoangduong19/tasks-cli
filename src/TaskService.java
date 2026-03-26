import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;


public class TaskService {
    private final String fileName = "tasks.json";
    private File file = new File(fileName);
    private static final ObjectMapper jsonMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    public static long countTask;
    public void addTask(Task task) {
        try {
            checkFileExists();
            List<Task> tasks = loadTasks();
            tasks.add(task);

            jsonMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(file, tasks);
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Adding file error!");
        }
    }

    public List<Task> loadTasks() {
        if (file.length() == 0) {
            return new ArrayList<>();
        }

        try {
            return jsonMapper.readValue(
                    file,
                    jsonMapper.getTypeFactory().constructCollectionType(List.class, Task.class)
            );
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Load Tasks Error!");
        }

        return new ArrayList<>();
    }

    public List<Task> loadTasksByStatus(TaskStatus taskStatus) {
        List<Task> tasks = loadTasks();

        return tasks.stream()
                .filter(t -> t.getTaskStatus() == taskStatus)
                .toList();
    }

    public void deleteTask (long id) {
        try {
            List<Task> tasks = loadTasks();
            boolean removed = tasks.removeIf(task -> task.getId() == id);

            if (!removed) {
                System.out.println("Task not found!");
                return;
            }

            jsonMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(file, tasks);

            System.out.println("Task deleted!");
        } catch (IOException e) {
            System.out.println("Delete task Error");
        }
    }

    public void updateStatus (long id, TaskStatus taskStatus) {
        try {
            List<Task> tasks = loadTasks();

            Task task = tasks.stream()
                    .filter(t -> t.getId() == id)
                    .findFirst()
                    .orElse(null);
            if (task == null) {
                System.out.println("Task not found!");
                return;
            }
            task.setUpdatedAt(LocalDateTime.now());
            task.setTaskStatus(taskStatus);

            jsonMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(file, tasks);

            System.out.println("Task updated!");

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Update error!");
        }
    }

    public void updateDescription (long id, String description) {
        try {
            List<Task> tasks = loadTasks();

            Task task = tasks.stream()
                    .filter(t -> t.getId() == id)
                    .findFirst()
                    .orElse(null);
            if (task == null) {
                System.out.println("Task not found!");
                return;
            }
            task.setUpdatedAt(LocalDateTime.now());
            task.setDescription(description);

            jsonMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(file, tasks);

            System.out.println("Task updated!");

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Update error!");
        }
    }

    public long getNextId() {
        List<Task> tasks = loadTasks();
        return tasks.stream()
                .mapToLong(Task::getId)
                .max()
                .orElse(0) + 1;
    }

    private void checkFileExists() {

        try {
            if (!file.exists()) {
                file.createNewFile() ;
                countTask = 0;
            } else {

            }
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Create New File for todolist!");
        }
    }
}
