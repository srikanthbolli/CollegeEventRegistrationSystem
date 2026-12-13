package com.collegeeventregistration.service;

import com.collegeeventregistration.entity.CollegeEvent;
import com.collegeeventregistration.entity.Registration;
import com.collegeeventregistration.entity.RegistrationStatus;
import com.collegeeventregistration.entity.Student;
import com.collegeeventregistration.storagefile.FileManager;

import java.io.IOException;
import java.time.LocalDate;
import java.util.*;


/* performing student, event, registration, and reporting business rules. */
public class EventService {
    private final ArrayList<Student> students;
    private final ArrayList<CollegeEvent> events;
    private final ArrayList<Registration> registrations;
    private final FileManager fileManager;
    private int nextStudentId;
    private int nextEventId;
    private int nextRegistrationId;

    public EventService(FileManager fileManager) throws IOException {
        this.fileManager = fileManager;
        this.students = new ArrayList<>(fileManager.loadStudents());
        this.events = new ArrayList<>(fileManager.loadEvents());
        this.registrations = new ArrayList<>(
                fileManager.loadRegistrations(this.students, this.events));
        this.nextStudentId = nextId(students.stream().mapToInt(Student::getId).toArray());
        this.nextEventId = nextId(events.stream().mapToInt(CollegeEvent::getId).toArray());
        this.nextRegistrationId = nextId(registrations.stream()
                .mapToInt(Registration::getId).toArray());
    }

    private int nextId(int[] ids) {
        int max = 0;
        for (int id : ids) {
            if (id > max) {
                max = id;
            }
        }
        return max + 1;
    }

    public Student addStudent(String name, String department) throws IOException {
        validateText(name, "Name");
        validateText(department, "Department");
        Student student = new Student(nextStudentId, name.trim(), department.trim());
        students.add(student);
        try {
            fileManager.saveStudents(students);
            nextStudentId++;
            return student;
        } catch (IOException ex) {
            students.remove(student);
            throw ex;
        }
    }

    public CollegeEvent addEvent(String title, LocalDate date,
                                 String category, int capacity) throws IOException {
        validateText(title, "Title");
        if (date == null) {
            throw new IllegalArgumentException("Event date is required.");
        }
        if (!CollegeEvent.isValidCategory(category)) {
            throw new IllegalArgumentException("Invalid category.");
        }
        if (capacity < 1 || capacity > 1000) {
            throw new IllegalArgumentException("Capacity must be from 1 to 1000.");
        }
        CollegeEvent event = new CollegeEvent(nextEventId, title.trim(),
                date, category, capacity);
        events.add(event);
        try {
            fileManager.saveEvents(events);
            nextEventId++;
            return event;
        } catch (IOException ex) {
            events.remove(event);
            throw ex;
        }
    }

    private void validateText(String value, String field) {
        if (value == null || value.isBlank() || value.contains("|")
                || value.contains("\n") || value.contains("\r")) {
            throw new IllegalArgumentException(field
                    + " cannot be blank or contain | or line breaks.");
        }
    }

    public Student findStudent(int id) {
        for (Student s : students) {
            if (s.getId() == id) {
                return s;
            }
        }
        return null;
    }

    public CollegeEvent findEvent(int id) {
        for (CollegeEvent e : events) {
            if (e.getId() == id) {
                return e;
            }
        }
        return null;
    }

    public Registration findRegistration(int id) {
        for (Registration r : registrations) {
            if (r.getId() == id) {
                return r;
            }
        }
        return null;
    }

    public List<Student> getStudents() {
        return Collections.unmodifiableList(students);
    }

    public List<CollegeEvent> getEvents() {
        return Collections.unmodifiableList(events);
    }

    public List<Registration> getRegistrations() {
        return Collections.unmodifiableList(registrations);
    }

    public int countActive(int eventId) {
        int count = 0;
        for (Registration r : registrations) {
            if (r.getEventId() == eventId
                    && r.getStatus() == RegistrationStatus.ACTIVE) {
                count++;
            }
        }
        return count;
    }

    public Registration register(int studentId, int eventId) throws IOException {
        if (findStudent(studentId) == null) {
            throw new IllegalArgumentException("Student not found.");
        }
        CollegeEvent event = findEvent(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event not found.");
        }

        for (Registration r : registrations) {
            if (r.getStudentId() == studentId && r.getEventId() == eventId
                    && r.getStatus() == RegistrationStatus.ACTIVE) {
                throw new IllegalArgumentException("You already have an active registration.");
            }
        }
        if (countActive(eventId) >= event.getCapacity()) {
            throw new IllegalArgumentException("This event is full.");
        }

        Registration registration = new Registration(nextRegistrationId,
                studentId, eventId, RegistrationStatus.ACTIVE);
        registrations.add(registration);
        try {
            fileManager.saveRegistrations(registrations);
            nextRegistrationId++;
            return registration;
        } catch (IOException ex) {
            registrations.remove(registration);
            throw ex;
        }
    }

    public void cancel(int studentId, int registrationId) throws IOException {
        Registration r = findRegistration(registrationId);
        if (r == null) {
            throw new IllegalArgumentException("Registration not found.");
        }
        if (r.getStudentId() != studentId) {
            throw new IllegalArgumentException("You can cancel only your own registration.");
        }
        if (r.getStatus() != RegistrationStatus.ACTIVE) {
            throw new IllegalArgumentException("This registration is already cancelled.");
        }

        r.cancel();
        try {
            fileManager.saveRegistrations(registrations);
        } catch (IOException ex) {
            int index = registrations.indexOf(r);
            registrations.set(index, new Registration(r.getId(), r.getStudentId(),
                    r.getEventId(), RegistrationStatus.ACTIVE));
            throw ex;
        }
    }

    public List<Registration> historyForStudent(int studentId) {
        List<Registration> result = new ArrayList<>();
        for (Registration r : registrations) {
            if (r.getStudentId() == studentId) {
                result.add(r);
            }
        }
        return result;
    }

    public List<Registration> participantsForEvent(int eventId) {
        List<Registration> result = new ArrayList<>();
        for (Registration r : registrations) {
            if (r.getEventId() == eventId
                    && r.getStatus() == RegistrationStatus.ACTIVE) {
                result.add(r);
            }
        }
        return result;
    }

    /**
     * Builds the summary report lines using fixed category arrays and HashSet.
     */
    public List<String> showReport() {
        String[] categories = CollegeEvent.getCategories();
        int[] counts = new int[categories.length];
        List<String> lines = new ArrayList<>();
        lines.add("COLLEGE EVENT REGISTRATION REPORT");
        lines.add("--------------------------------");
        lines.add("EVENT COUNTS BY CATEGORY");
        for (CollegeEvent event : events) {
            for (int i = 0; i < categories.length; i++) {
                if (event.getCategory().equals(categories[i])) {
                    counts[i]++;
                }
            }
        }
        for (int i = 0; i < categories.length; i++) {
            lines.add(categories[i] + ": " + counts[i]);
        }

        lines.add("");
        lines.add("ACTIVE REGISTRATIONS PER EVENT");
        for (CollegeEvent event : events) {
            lines.add(event.getTitle() + " (ID " + event.getId() + "): "
                    + countActive(event.getId()));
        }

        Set<String> departments = new HashSet<>();
        int cancelled = 0;
        for (Registration r : registrations) {
            if (r.getStatus() == RegistrationStatus.CANCELLED) {
                cancelled++;
            } else {
                Student s = findStudent(r.getStudentId());
                if (s != null) {
                    departments.add(s.getDepartment().trim().toUpperCase(Locale.ROOT));
                }
            }
        }
        lines.add("");
        lines.add("Distinct participating departments: " + departments.size());
        lines.add("Cancelled registrations: " + cancelled);
        return lines;
    }

    public void saveReport() throws IOException {
        fileManager.saveReport(showReport());
    }
}
