package ca.sait.ems;

import ca.sait.ems.exceptions.InvalidDataException;
import ca.sait.ems.exceptions.InvalidSalaryException;
import ca.sait.ems.io.EmployeeFileService;
import ca.sait.ems.model.*;

import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Driver that exercises every rubric item:
 *  - constructs several employee types,
 *  - demonstrates dynamic binding by calling reportToManager() in a loop,
 *  - demonstrates static binding by calling overloaded getPaid(),
 *  - triggers both custom exceptions and catches them,
 *  - persists to and reloads from a file on separate threads.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("==== SAIT Employee Management System ====\n");

        List<Employee> staff = new ArrayList<>();

        try {
            Manager dean = new Manager("Priya", "Shah",
                    LocalDate.of(1975, 4, 12), "M001", "Dean",
                    Department.ADMINISTRATION, 185_000);

            PayrollEmployee payroll = new PayrollEmployee("Alex", "Nguyen",
                    LocalDate.of(1990, 2, 3), "P001", "Payroll Analyst", 72_000);

            ITEmployee itStaff = new ITEmployee("Jordan", "Lee",
                    LocalDate.of(1988, 7, 21), "IT001",
                    "Systems Administrator", 95_000, "Network");

            AdministrationEmployee adminStaff = new AdministrationEmployee(
                    "Sam", "Okafor", LocalDate.of(1992, 11, 30),
                    "A001", "Administrative Assistant", 58_000, "Main Campus");

            PartTimeEmployee ptStaff = new PartTimeEmployee("Riley", "Chen",
                    LocalDate.of(2001, 9, 1), "S001", "Student Help",
                    Department.STAFF, 18.50, 40);

            FullTimeInstructor ftInstructor = new FullTimeInstructor(
                    "Mina", "Patel", LocalDate.of(1983, 1, 15),
                    "I001", "Instructor", Department.IT, 92_000, "CMPP-3020");

            PartTimeInstructor ptInstructor = new PartTimeInstructor(
                    "Chris", "Abebe", LocalDate.of(1979, 6, 6),
                    "I002", "Sessional", Department.IT, 65.00, 30, "CMPP-1012");

            dean.addReport(payroll);
            dean.addReport(itStaff);
            dean.addReport(adminStaff);
            dean.addReport(ptStaff);
            dean.addReport(ftInstructor);
            dean.addReport(ptInstructor);

            staff.add(dean);
            staff.add(payroll);
            staff.add(itStaff);
            staff.add(adminStaff);
            staff.add(ptStaff);
            staff.add(ftInstructor);
            staff.add(ptInstructor);

            // ----- Dynamic binding demo -----
            System.out.println("-- Dynamic binding: each Employee reports in its own way --");
            for (Employee e : staff) {
                System.out.println("  " + e.reportToManager());
            }

            // ----- Static binding demo: compiler picks the overload -----
            // Thanks to the new hierarchy, even a FullTimeInstructor IS a
            // FullTimeEmployee, so the three getPaid() overloads are available
            // on it directly — the whole point of the Instructable refactor.
            System.out.println("\n-- Static binding: FullTimeEmployee.getPaid overloads --");
            FullTimeEmployee fte = ftInstructor;
            System.out.printf("  base pay                      = $%.2f%n", fte.getPaid());
            System.out.printf("  pay + $500 bonus              = $%.2f%n", fte.getPaid(500));
            System.out.printf("  pay + bonus + 1 extra period  = $%.2f%n",
                    fte.getPaid(500, 1));

            // ----- Polymorphism: calculatePay through the base-class reference -----
            System.out.println("\n-- Polymorphism: calculatePay() per employee --");
            for (Employee e : staff) {
                System.out.printf("  %-25s $%.2f%n", e.getFirstName(), e.calculatePay());
            }

            // ----- Interface polymorphism: everyone who teaches a course -----
            System.out.println("\n-- Instructable interface: course assignments --");
            for (Employee e : staff) {
                if (e instanceof Instructable teacher) {
                    System.out.println("  " + e.getFirstName() + " teaches "
                            + teacher.getCourseCode());
                }
            }

        } catch (InvalidDataException | InvalidSalaryException ex) {
            System.err.println("Setup failed: " + ex.getMessage());
            return;
        }

        // ----- Exception handling tests -----
        System.out.println("\n-- Exception handling: invalid data cases --");
        tryInvalid("blank first name",
                () -> new FullTimeEmployee("", "Doe", LocalDate.of(1990, 1, 1),
                        "X001", "Test", Department.STAFF, 50_000));
        tryInvalid("future DOB",
                () -> new FullTimeEmployee("Jane", "Doe", LocalDate.of(2099, 1, 1),
                        "X002", "Test", Department.STAFF, 50_000));
        tryInvalid("negative salary",
                () -> new FullTimeEmployee("Jane", "Doe", LocalDate.of(1990, 1, 1),
                        "X003", "Test", Department.STAFF, -1));
        tryInvalid("hourly below min wage",
                () -> new PartTimeEmployee("Jane", "Doe", LocalDate.of(2000, 1, 1),
                        "X004", "Test", Department.STAFF, 5.00, 20));
        
       

        tryInvalid("invalid salary NaN",
                () -> new FullTimeEmployee("Jane", "Doe",LocalDate.of(1990, 1, 1),
                        "X005", "Test",Department.STAFF, Double.NaN));

        tryInvalid("infinite hourly rate",
                () -> new PartTimeEmployee("Jane", "Doe",LocalDate.of(2000, 1, 1),
                        "X006", "Test",Department.STAFF,Double.POSITIVE_INFINITY, 20));

        tryInvalid("negative working hours",
                () -> new PartTimeEmployee("Jane", "Doe",LocalDate.of(2000, 1, 1),
                        "X007", "Test",
                        Department.STAFF, 20, -5));

        tryInvalid("excessive working hours",
                () -> new PartTimeEmployee("Jane", "Doe",LocalDate.of(2000, 1, 1),
                        "X008", "Test",Department.STAFF, 20, 100));

        tryInvalid("part-time payroll employee",
                () -> new PartTimeEmployee("Jane", "Doe",LocalDate.of(2000, 1, 1),
                        "X009", "Payroll Assistant",Department.PAYROLL, 25, 20));

        tryInvalid("blank employee ID",
                () -> new FullTimeEmployee("Jane", "Doe",LocalDate.of(1990, 1, 1),
                        "", "Test",Department.STAFF, 50_000));

        tryInvalid("invalid department",
                () -> new FullTimeEmployee("Jane", "Doe",LocalDate.of(1990, 1, 1),
                        "X011", "Test", null, 50_000));

        // ----- File persistence + multithreading -----
        System.out.println("\n-- File persistence on separate threads --");
        EmployeeFileService io = new EmployeeFileService(Paths.get("employees.txt"));

        Thread writer = new Thread(io.new WriteTask(staff), "writer-thread");
        writer.start();
        try { writer.join(); } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }

        Thread reader = new Thread(io.new ReadTask(loaded -> {
            System.out.println("-- Reloaded employees --");
            for (Employee e : loaded) {
                System.out.println("  " + e);
            }
        }), "reader-thread");
        reader.start();
        try { reader.join(); } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }

        System.out.println("\nDone.");
    }

    @FunctionalInterface
    private interface ThrowingAction {
        void run() throws InvalidDataException, InvalidSalaryException;
    }

    private static void tryInvalid(String label, ThrowingAction action) {
        try {
            action.run();
            System.out.println("  [" + label + "] UNEXPECTED: no exception thrown");
        } catch (InvalidDataException ex) {
            System.out.println("  [" + label + "] InvalidDataException: " + ex.getMessage());
        } catch (InvalidSalaryException ex) {
            System.out.println("  [" + label + "] InvalidSalaryException: " + ex.getMessage());
        }
    }
}
