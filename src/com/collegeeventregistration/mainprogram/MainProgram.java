
package com.collegeeventregistration.mainprogram;

import com.collegeeventregistration.entity.*;
import com.collegeeventregistration.service.EventService;
import com.collegeeventregistration.storagefile.FileManager;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

import static java.lang.System.out;

/* entry point and menus for the College Event Registration System.*/
class MainProgram {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            FileManager fileManager = new FileManager();
            EventService service = new EventService(fileManager);
            out.println("Welcome to College Event Registration System");
            mainMenu(service);
        } catch (IOException ex) {
            out.println("Application could not start: " + ex.getMessage());
            out.println("Check the data files and correct the reported error.");
        }
    }

    private static void mainMenu(EventService service) {
        while (true) {
            out.println("\n===== MAIN MENU =====");
            out.println("1. Register student");
            out.println("2. Admin menu");
            out.println("3. Student menu");
            out.println("0. Exit");
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> registerStudent(service);
                case 2 -> showAdminMenu(service);
                case 3 -> studentLogin(service);
                case 0 -> {
                    out.println("Thank you. Goodbye!");
                    return;
                }
                default -> out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void registerStudent(EventService service) {
        String name = readRequiredText("Enter student name: ");
        String department = readRequiredText("Enter department: ");
        try {
            User student = service.addStudent(name, department);
            out.println("Student saved successfully. Your ID is: " + student.getId());
            student.showProfile();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private static void showAdminMenu(EventService service) {
        User admin = new Admin();
        admin.showProfile();
        while (true) {
            out.println("\n===== ADMIN MENU =====");
            out.println("1. Add event");
            out.println("2. View events");
            out.println("3. View students");
            out.println("4. View event participants");
            out.println("5. View reports");
            out.println("0. Back");
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> addEvent(service);
                case 2 -> viewEvents(service);
                case 3 -> viewStudents(service);
                case 4 -> viewParticipants(service);
                case 5 -> viewReports(service);
                case 0 -> {
                    return;
                }
                default -> out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void addEvent(EventService service) {
        String title = readRequiredText("Enter event title: ");
        LocalDate date = readDate("Enter event date (yyyy-MM-dd): ");
        String[] categories = CollegeEvent.getCategories();
        out.println("Categories:");
        for (int i = 0; i < categories.length; i++) {
            out.println((i + 1) + ". " + categories[i]);
        }
        int categoryChoice = readIntInRange("Choose category (1-4): ", 1, categories.length);
        int capacity = readIntInRange("Enter capacity (1-1000): ", 1, 1000);
        try {
            CollegeEvent event = service.addEvent(title, date,
                    categories[categoryChoice - 1], capacity);
            out.println("Event saved successfully. Event ID: " + event.getId());
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private static void studentLogin(EventService service) {
        if (service.getStudents().isEmpty()) {
            out.println("No records found.");
            return;
        }
        while (true) {
            int studentId = readInt("Enter student ID: ");
            if (studentId == 0) {
                return;
            }
            User student = service.findStudent(studentId);
            if (student != null) {
                student.showProfile();
                showStudentMenu(service, studentId);
                return;
            }
            out.println("Student ID not found. Please try again (or enter 0 to go back).");
        }
    }

    private static void showStudentMenu(EventService service, int studentId) {
        while (true) {
            out.println("\n===== STUDENT MENU =====");
            out.println("1. View events");
            out.println("2. Register for event");
            out.println("3. Cancel my registration");
            out.println("4. View my registration history");
            out.println("0. Back");
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> viewEvents(service);
                case 2 -> registerForEvent(service, studentId);
                case 3 -> cancelRegistration(service, studentId);
                case 4 -> showHistory(service, studentId);
                case 0 -> {
                    return;
                }
                default -> out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void viewEvents(EventService service) {
        if (service.getEvents().isEmpty()) {
            out.println("No records found.");
            return;
        }
        for (CollegeEvent event : service.getEvents()) {
            event.showDetails(service.countActive(event.getId()));
        }
    }

    private static void viewStudents(EventService service) {
        if (service.getStudents().isEmpty()) {
            out.println("No records found.");
            return;
        }
        for (User student : service.getStudents()) {
            student.showProfile();
        }
    }

    private static void registerForEvent(EventService service, int studentId) {
        viewEvents(service);
        if (service.getEvents().isEmpty()) {
            return;
        }
        int eventId;
        while (true) {
            eventId = readInt("Enter event ID to register: ");
            if (eventId == 0) {
                return;
            }
            if (service.findEvent(eventId) != null) {
                break;
            }
            out.println("Event ID not found. Please try again (or enter 0 to go back).");
        }
        try {
            Registration r = service.register(studentId, eventId);
            out.println("Registration " + r.getId()
                    + " saved. Status: " + r.getStatus());
            out.println("Places left: "
                    + (service.findEvent(eventId).getCapacity()
                    - service.countActive(eventId)));
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private static void cancelRegistration(EventService service, int studentId) {
        List<Registration> history = service.historyForStudent(studentId);
        if (history.isEmpty()) {
            out.println("No records found.");
            return;
        }
        showHistory(service, studentId);
        int registrationId;
        while (true) {
            registrationId = readInt("Enter registration ID to cancel: ");
            if (registrationId == 0) {
                return;
            }
            if (service.findRegistration(registrationId) != null) {
                break;
            }
            out.println("Registration ID not found. Please try again (or enter 0 to go back).");
        }
        try {
            service.cancel(studentId, registrationId);
            Registration cancelled = service.findRegistration(registrationId);
            out.println("Registration saved. Status: " + cancelled.getStatus());
            CollegeEvent event = service.findEvent(cancelled.getEventId());
            if (event != null) {
                out.println("Places left: "
                        + (event.getCapacity() - service.countActive(event.getId())));
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private static void showHistory(EventService service, int studentId) {
        List<Registration> history = service.historyForStudent(studentId);
        if (history.isEmpty()) {
            out.println("No records found.");
            return;
        }
        for (Registration r : history) {
            CollegeEvent event = service.findEvent(r.getEventId());
            String title = event == null ? "Unknown event" : event.getTitle();
            out.println("Registration ID: " + r.getId()
                    + " | Event: " + title + " | Status: " + r.getStatus());
        }
    }

    private static void viewParticipants(EventService service) {
        viewEvents(service);
        if (service.getEvents().isEmpty()) {
            return;
        }
        int eventId;
        while (true) {
            eventId = readInt("Enter event ID: ");
            if (eventId == 0) {
                return;
            }
            if (service.findEvent(eventId) != null) {
                break;
            }
            out.println("Event ID not found. Please try again (or enter 0 to go back).");
        }
        List<Registration> participants = service.participantsForEvent(eventId);
        if (participants.isEmpty()) {
            out.println("No records found.");
            return;
        }
        for (Registration r : participants) {
            Student s = service.findStudent(r.getStudentId());
            if (s != null) {
                s.showProfile();
            }
        }
    }

    private static void viewReports(EventService service) {
        List<String> report = service.showReport();
        for (String line : report) {
            out.println(line);
        }
        String answer = readLine("Save report to data/report.txt? (y/n): ");
        if (answer.equalsIgnoreCase("y")) {
            try {
                service.saveReport();
                out.println("Report saved successfully.");
            } catch (IOException ex) {
                showError(ex);
            }
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            String value = readLine(prompt);
            try {
                return LocalDate.parse(value);
            } catch (DateTimeParseException ex) {
                out.println("Invalid date. Use yyyy-MM-dd and enter a real date.");
            }
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            String value = readLine(prompt);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException ex) {
                out.println("Please enter a valid number.");
            }
        }
    }

    private static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            out.println("Please enter a number from " + min + " to " + max + ".");
        }
    }

    private static String readRequiredText(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isBlank() && !value.contains("|")
                    && !value.contains("\n") && !value.contains("\r")) {
                return value.trim();
            }
            out.println("Value cannot be blank or contain |.");
        }
    }

    private static String readLine(String prompt) {
        out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static void showError(Exception ex) {
        out.println("Operation failed: " + ex.getMessage());
    }
}
