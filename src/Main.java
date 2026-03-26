import java.util.List;

public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("No command provided");
            return;
        }

        String command = args[0];

        switch (command) {
            case "add":
                handleAdd(args);
                break;
            case "list":
                handleList(args);
                break;
            case "delete":
                handleDelete(args);
                break;
            case "mark-done":
                handleUpdateStatus(args, TaskStatus.done);
                break;
            case "mark-in-progress":
                handleUpdateStatus(args, TaskStatus.in_progress);
                break;
            case "update":
                handleUpdateDescription(args);
                break;
            default:
                System.out.println("Unknown command");
        }
    }

    private static void handleAdd(String[] args) {
        if (args.length < 2) {
            System.out.println("Missing description");
            return;
        }

        String description = args[1];

        TaskService service = new TaskService();
        long nextId = service.getNextId();
        Task task = new Task(
                nextId,
                description,
                TaskStatus.todo
        );

        service.addTask(task);

        System.out.println("Task added!");
    }

    private static void handleList(String[] args) {
        TaskService service = new TaskService();

        List<Task> tasks;

        if (args.length == 1) {
            tasks = service.loadTasks();
        } else {
            try {
                TaskStatus status = parseStatus(args[1]);
                tasks = service.loadTasksByStatus(status);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid status");
                return;
            }
        }

        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }

        for (Task task : tasks) {
            System.out.println(
                    task.getId() + " | " +
                            task.getDescription() + " | " +
                            task.getTaskStatus()
            );
        }
    }

    private static void handleDelete(String[] args) {
        if (args.length < 2) {
            System.out.println("Missing task id");
            return;
        }

        try {
            long id = Long.parseLong(args[1]);

            TaskService service = new TaskService();
            service.deleteTask(id);

        } catch (NumberFormatException e) {
            System.out.println("Invalid ID format");
        }
    }

    private static void handleUpdateStatus(String[] args, TaskStatus newStatus) {
        if (args.length < 2) {
            System.out.println("Missing task id");
            return;
        }

        try {
            long id = Long.parseLong(args[1]);

            TaskService service = new TaskService();
            service.updateStatus(id, newStatus);

        } catch (NumberFormatException e) {
            System.out.println("Invalid ID format");
        }
    }

    private static void handleUpdateDescription(String[] args) {
        if (args.length < 3) {
            System.out.println("Usage: task-cli update <id> <description>");
            return;
        }

        try {
            long id = Long.parseLong(args[1]);
            String newDescription = args[2];

            TaskService service = new TaskService();
            service.updateDescription(id, newDescription);

            System.out.println("Task updated successfully!");

        } catch (NumberFormatException e) {
            System.out.println("Invalid ID format");
        }
    }

    private static TaskStatus parseStatus(String input) {
        return switch (input.toLowerCase()) {
            case "todo" -> TaskStatus.todo;
            case "done" -> TaskStatus.done;
            case "in-progress" -> TaskStatus.in_progress;
            default -> throw new IllegalArgumentException("Invalid status: " + input);
        };
    }
}
