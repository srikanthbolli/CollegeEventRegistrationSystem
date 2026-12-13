package com.collegeeventregistration.storagefile;

import com.collegeeventregistration.entity.CollegeEvent;
import com.collegeeventregistration.entity.Registration;
import com.collegeeventregistration.entity.RegistrationStatus;
import com.collegeeventregistration.entity.Student;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/*Handles UTF-8 file persistence for students, events, registrations, and reports.*/
public class FileManager {
    private final Path dataDir = Paths.get("data");
    private final Path studentsFile = dataDir.resolve("students.txt");
    private final Path eventsFile = dataDir.resolve("events.txt");
    private final Path registrationsFile = dataDir.resolve("registrations.txt");
    private final Path reportFile = dataDir.resolve("report.txt");

    public FileManager() throws IOException {
        Files.createDirectories(dataDir);
        createIfMissing(studentsFile);
        createIfMissing(eventsFile);
        createIfMissing(registrationsFile);
    }

    private void createIfMissing(Path path) throws IOException {
        if (Files.notExists(path)) {
            Files.createFile(path);
        }
    }

    private List<String> readLines(Path path) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }
        return lines;
    }

    private void atomicWrite(Path target, List<String> lines) throws IOException {
        Path temp = Files.createTempFile(dataDir, "records-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                for (String line : lines) {
                    writer.write(line);
                    writer.newLine();
                }
            }
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private void validateText(String value, String field) {
        if (value == null || value.isBlank() || value.contains("|")
                || value.contains("\n") || value.contains("\r")) {
            throw new IllegalArgumentException(field
                    + " cannot be blank or contain | or line breaks.");
        }
    }

    public List<Student> loadStudents() throws IOException {
        List<Student> result = new ArrayList<>();
        List<String> lines = readLines(studentsFile);
        for (int i = 0; i < lines.size(); i++) {
            String[] fields = lines.get(i).split("\\|", -1);
            try {
                if (fields.length != 3) {
                    throw new IllegalArgumentException();
                }
                int id = Integer.parseInt(fields[0]);
                validateText(fields[1], "Name");
                validateText(fields[2], "Department");
                if (id <= 0 || findStudent(result, id) != null) {
                    throw new IllegalArgumentException();
                }
                result.add(new Student(id, fields[1], fields[2]));
            } catch (RuntimeException ex) {
                throw new IOException("Invalid students.txt line " + (i + 1), ex);
            }
        }
        return result;
    }

    private Student findStudent(List<Student> list, int id) {
        for (Student s : list) {
            if (s.getId() == id) {
                return s;
            }
        }
        return null;
    }

    public List<CollegeEvent> loadEvents() throws IOException {
        List<CollegeEvent> result = new ArrayList<>();
        List<String> lines = readLines(eventsFile);
        for (int i = 0; i < lines.size(); i++) {
            String[] fields = lines.get(i).split("\\|", -1);
            try {
                if (fields.length != 5) {
                    throw new IllegalArgumentException();
                }
                int id = Integer.parseInt(fields[0]);
                validateText(fields[1], "Title");
                LocalDate date = LocalDate.parse(fields[2]);
                if (!CollegeEvent.isValidCategory(fields[3])) {
                    throw new IllegalArgumentException();
                }
                int capacity = Integer.parseInt(fields[4]);
                if (id <= 0 || capacity < 1 || capacity > 1000) {
                    throw new IllegalArgumentException();
                }
                for (CollegeEvent e : result) {
                    if (e.getId() == id) {
                        throw new IllegalArgumentException();
                    }
                }
                result.add(new CollegeEvent(id, fields[1], date, fields[3], capacity));
            } catch (RuntimeException ex) {
                throw new IOException("Invalid events.txt line " + (i + 1), ex);
            }
        }
        return result;
    }

    public List<Registration> loadRegistrations(List<Student> students,
                                                List<CollegeEvent> events)
            throws IOException {
        List<Registration> result = new ArrayList<>();
        List<String> lines = readLines(registrationsFile);
        for (int i = 0; i < lines.size(); i++) {
            String[] fields = lines.get(i).split("\\|", -1);
            try {
                if (fields.length != 4) {
                    throw new IllegalArgumentException();
                }
                int id = Integer.parseInt(fields[0]);
                int studentId = Integer.parseInt(fields[1]);
                int eventId = Integer.parseInt(fields[2]);
                RegistrationStatus status = RegistrationStatus.valueOf(fields[3]);
                if (id <= 0 || findStudent(students, studentId) == null
                        || findEvent(events, eventId) == null) {
                    throw new IllegalArgumentException();
                }
                for (Registration r : result) {
                    if (r.getId() == id) {
                        throw new IllegalArgumentException();
                    }
                }
                if (status == RegistrationStatus.ACTIVE) {
                    for (Registration r : result) {
                        if (r.getStatus() == RegistrationStatus.ACTIVE
                                && r.getStudentId() == studentId
                                && r.getEventId() == eventId) {
                            throw new IllegalArgumentException();
                        }
                    }
                }
                result.add(new Registration(id, studentId, eventId, status));
            } catch (RuntimeException ex) {
                throw new IOException("Invalid registrations.txt line " + (i + 1), ex);
            }
        }
        for (CollegeEvent event : events) {
            long active = result.stream().filter(r -> r.getEventId() == event.getId()
                    && r.getStatus() == RegistrationStatus.ACTIVE).count();
            if (active > event.getCapacity()) {
                throw new IOException("Capacity exceeded for event ID " + event.getId());
            }
        }
        return result;
    }

    private CollegeEvent findEvent(List<CollegeEvent> list, int id) {
        for (CollegeEvent e : list) {
            if (e.getId() == id) {
                return e;
            }
        }
        return null;
    }

    public void saveStudents(List<Student> students) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Student s : students) {
            validateText(s.getName(), "Name");
            validateText(s.getDepartment(), "Department");
            lines.add(s.getId() + "|" + s.getName() + "|" + s.getDepartment());
        }
        atomicWrite(studentsFile, lines);
    }

    public void saveEvents(List<CollegeEvent> events) throws IOException {
        List<String> lines = new ArrayList<>();
        for (CollegeEvent e : events) {
            validateText(e.getTitle(), "Title");
            lines.add(e.getId() + "|" + e.getTitle() + "|" + e.getDate()
                    + "|" + e.getCategory() + "|" + e.getCapacity());
        }
        atomicWrite(eventsFile, lines);
    }

    public void saveRegistrations(List<Registration> registrations) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Registration r : registrations) {
            lines.add(r.getId() + "|" + r.getStudentId() + "|"
                    + r.getEventId() + "|" + r.getStatus());
        }
        atomicWrite(registrationsFile, lines);
    }

    public void saveReport(List<String> reportLines) throws IOException {
        atomicWrite(reportFile, reportLines);
    }
}
