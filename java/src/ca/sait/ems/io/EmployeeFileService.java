package ca.sait.ems.io;

import ca.sait.ems.exceptions.InvalidDataException;
import ca.sait.ems.exceptions.InvalidSalaryException;
import ca.sait.ems.model.*;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Persists employee records to a pipe-delimited text file and reads them back.
 * Exposes Runnable classes so a Main program can write and read on separate
 * threads (demonstrating MULTITHREADING + FILE PERSISTENCE).
 *
 * Record format:
 *   TYPE|firstName|lastName|yyyy-MM-dd|id|position|department|extraFields...
 */
public class EmployeeFileService {

    private final Path file;

    public EmployeeFileService(Path file) {
        this.file = file;
    }

    public synchronized void writeAll(List<Employee> employees) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(file)) {
            for (Employee e : employees) {
                w.write(serialize(e));
                w.newLine();
            }
        }
    }

    public synchronized List<Employee> readAll() throws IOException {
        List<Employee> out = new ArrayList<>();
        if (!Files.exists(file)) return out;
        try (BufferedReader r = Files.newBufferedReader(file)) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.isBlank()) continue;
                try {
                    out.add(deserialize(line));
                } catch (InvalidDataException | InvalidSalaryException ex) {
                    System.err.println("Skipping bad record: " + ex.getMessage());
                }
            }
        }
        return out;
    }

    private String serialize(Employee e) {
        String base = String.join("|",
                e.getFirstName(), e.getLastName(),
                e.getDateOfBirth().toString(),
                e.getEmployeeId(), e.getCurrentPosition(),
                e.getDepartment().name());
        // Order matters: more specific types first (e.g. FullTimeInstructor
        // before FullTimeEmployee) because they are subclasses.
        if (e instanceof FullTimeInstructor fti) {
            return "FT_INSTR|" + base + "|" + fti.getAnnualSalary() + "|" + fti.getCourseCode();
        } else if (e instanceof PartTimeInstructor pti) {
            return "PT_INSTR|" + base + "|" + pti.getHourlyRate() + "|"
                    + pti.getHoursWorked() + "|" + pti.getCourseCode();
        } else if (e instanceof PayrollEmployee p) {
            return "PAYROLL|" + base + "|" + p.getAnnualSalary();
        } else if (e instanceof ITEmployee it) {
            return "IT|" + base + "|" + it.getAnnualSalary() + "|" + it.getSpecialization();
        } else if (e instanceof AdministrationEmployee a) {
            return "ADMIN|" + base + "|" + a.getAnnualSalary() + "|" + a.getOfficeLocation();
        } else if (e instanceof Manager m) {
            return "MANAGER|" + base + "|" + m.getAnnualSalary();
        } else if (e instanceof FullTimeEmployee ft) {
            return "FT|" + base + "|" + ft.getAnnualSalary();
        } else if (e instanceof PartTimeEmployee pt) {
            return "PT|" + base + "|" + pt.getHourlyRate() + "|" + pt.getHoursWorked();
        }
        throw new IllegalStateException("Unknown employee type: " + e.getClass());
    }

    private Employee deserialize(String line)
            throws InvalidDataException, InvalidSalaryException {
        String[] p = line.split("\\|");
        String type = p[0];
        String first = p[1], last = p[2];
        LocalDate dob = LocalDate.parse(p[3]);
        String id = p[4], pos = p[5];
        Department dept = Department.valueOf(p[6]);
        switch (type) {
            case "PAYROLL":
                return new PayrollEmployee(first, last, dob, id, pos,
                        Double.parseDouble(p[7]));
            case "IT":
                return new ITEmployee(first, last, dob, id, pos,
                        Double.parseDouble(p[7]), p[8]);
            case "ADMIN":
                return new AdministrationEmployee(first, last, dob, id, pos,
                        Double.parseDouble(p[7]), p[8]);
            case "MANAGER":
                return new Manager(first, last, dob, id, pos, dept,
                        Double.parseDouble(p[7]));
            case "FT":
                return new FullTimeEmployee(first, last, dob, id, pos, dept,
                        Double.parseDouble(p[7]));
            case "PT":
                return new PartTimeEmployee(first, last, dob, id, pos, dept,
                        Double.parseDouble(p[7]), Double.parseDouble(p[8]));
            case "FT_INSTR":
                return new FullTimeInstructor(first, last, dob, id, pos, dept,
                        Double.parseDouble(p[7]), p[8]);
            case "PT_INSTR":
                return new PartTimeInstructor(first, last, dob, id, pos, dept,
                        Double.parseDouble(p[7]), Double.parseDouble(p[8]), p[9]);
            default:
                throw new InvalidDataException("Unknown record type: " + type);
        }
    }

    // ---------- Runnable tasks (multithreading) ----------

    public class WriteTask implements Runnable {
        private final List<Employee> snapshot;
        public WriteTask(List<Employee> snapshot) {
            this.snapshot = new CopyOnWriteArrayList<>(snapshot);
        }
        @Override
        public void run() {
            try {
                writeAll(snapshot);
                System.out.println("[writer] wrote " + snapshot.size() + " records.");
            } catch (IOException ex) {
                System.err.println("[writer] failed: " + ex.getMessage());
            }
        }
    }

    public class ReadTask implements Runnable {
        private final java.util.function.Consumer<List<Employee>> onLoad;
        public ReadTask(java.util.function.Consumer<List<Employee>> onLoad) {
            this.onLoad = onLoad;
        }
        @Override
        public void run() {
            try {
                List<Employee> loaded = readAll();
                System.out.println("[reader] loaded " + loaded.size() + " records.");
                onLoad.accept(loaded);
            } catch (IOException ex) {
                System.err.println("[reader] failed: " + ex.getMessage());
            }
        }
    }
}
