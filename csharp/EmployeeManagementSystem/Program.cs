using System;
using System.Collections.Generic;
using System.Threading;
using EmployeeManagementSystem.Exceptions;
using EmployeeManagementSystem.Model;
using EmployeeInvalidDataException = EmployeeManagementSystem.Exceptions.InvalidDataException;

namespace EmployeeManagementSystem;

public static class Program
{
    public static void Main(string[] args)
    {
        Console.WriteLine("==== SAIT Employee Management System ====\n");

        List<Employee> staff = new List<Employee>();

        try
        {
            Manager dean = new Manager(firstName: "Priya", lastName: "Shah",
                dob: new DateOnly(1975, 4, 12), id: "M001", position: "Dean",
                Department.Administration, annualSalary: 185_000);

            PayrollEmployee payroll = new PayrollEmployee(firstName: "Alex", lastName: "Nguyen",
                dob: new DateOnly(1990, 2, 3), id: "P001", position: "Payroll Analyst",
                annualSalary: 72_000);

            ITEmployee itStaff = new ITEmployee(firstName: "Jordan", lastName: "Lee",
                dob: new DateOnly(1988, 7, 21), id: "IT001",
                position: "Systems Administrator", annualSalary: 95_000, specialization: "Network");

            AdministrationEmployee adminStaff = new AdministrationEmployee(
                firstName: "Sam", lastName: "Okafor", dob: new DateOnly(1992, 11, 30),
                id: "A001", position: "Administrative Assistant",
                annualSalary: 58_000, officeLocation: "Main Campus");

            PartTimeEmployee ptStaff = new PartTimeEmployee(firstName: "Riley", lastName: "Chen",
                dob: new DateOnly(2001, 9, 1), id: "S001", position: "Student Help",
                Department.Staff, hourlyRate: 18.50, hoursWorked: 40);

            FullTimeInstructor ftInstructor = new FullTimeInstructor(
                firstName: "Mina", lastName: "Patel", dob: new DateOnly(1983, 1, 15),
                id: "I001", position: "Instructor", Department.IT,
                annualSalary: 92_000, courseCode: "CMPP-3020");

            PartTimeInstructor ptInstructor = new PartTimeInstructor(
                firstName: "Chris", lastName: "Abebe", dob: new DateOnly(1979, 6, 6),
                id: "I002", position: "Sessional", Department.IT,
                hourlyRate: 65.00, hoursWorked: 30, courseCode: "CMPP-1012");

            dean.AddReport(payroll);
            dean.AddReport(itStaff);
            dean.AddReport(adminStaff);
            dean.AddReport(ptStaff);
            dean.AddReport(ftInstructor);
            dean.AddReport(ptInstructor);

            staff.Add(dean);
            staff.Add(payroll);
            staff.Add(itStaff);
            staff.Add(adminStaff);
            staff.Add(ptStaff);
            staff.Add(ftInstructor);
            staff.Add(ptInstructor);

            // Dynamic binding
            Console.WriteLine("-- Dynamic binding: each Employee reports in its own way --");
            foreach (Employee e in staff)
                Console.WriteLine("  " + e.ReportToManager());

            // Static binding
            Console.WriteLine("\n-- Static binding: FullTimeEmployee.getPaid overloads --");
            FullTimeEmployee fte = ftInstructor;
            Console.WriteLine($"  base pay                      = ${fte.GetPaid():F2}");
            Console.WriteLine($"  pay + $500 bonus              = ${fte.GetPaid(500):F2}");
            Console.WriteLine($"  pay + bonus + 1 extra period  = ${fte.GetPaid(500, 1):F2}");

            // Polymorphism
            Console.WriteLine("\n-- Polymorphism: calculatePay() per employee --");
            foreach (Employee e in staff)
                Console.WriteLine($"  {e.FirstName,-25} ${e.CalculatePay():F2}");

            // Interface polymorphism
            Console.WriteLine("\n-- Instructable interface: course assignments --");
            foreach (Employee e in staff)
            {
                if (e is IInstructable teacher)
                    Console.WriteLine($"  {e.FirstName} teaches {teacher.CourseCode}");
            }
        }
        catch (Exception ex)
        {
            Console.WriteLine($"Setup failed: {ex.Message}");
            return;
        }

        // Exception handling tests
        Console.WriteLine("\n-- Exception handling: invalid data cases --");
        TryInvalid("blank first name",
            () => new FullTimeEmployee("", "Doe", new DateOnly(1990, 1, 1),
                "X001", "Test", Department.Staff, 50_000));
        TryInvalid("future DOB",
            () => new FullTimeEmployee("Jane", "Doe", new DateOnly(2099, 1, 1),
                "X002", "Test", Department.Staff, 50_000));
        TryInvalid("negative salary",
            () => new FullTimeEmployee("Jane", "Doe", new DateOnly(1990, 1, 1),
                "X003", "Test", Department.Staff, -1));
        TryInvalid("hourly below min wage",
            () => new PartTimeEmployee("Jane", "Doe", new DateOnly(2000, 1, 1),
                "X004", "Test", Department.Staff, 5.00, 20));

        // File persistence + multithreading
        Console.WriteLine("\n-- File persistence on separate threads --");

        EmployeeFileService io = new EmployeeFileService("employees.txt");

        EmployeeFileService.WriteTask writeTask = new EmployeeFileService.WriteTask(io, staff);
        Thread writer = new Thread(writeTask.Run);
        writer.Start();
        writer.Join();

        EmployeeFileService.ReadTask readTask = new EmployeeFileService.ReadTask(io, loaded =>
        {
            Console.WriteLine("-- Reloaded employees --");
            foreach (Employee e in loaded)
                Console.WriteLine($"  {e}");
        });
        Thread reader = new Thread(readTask.Run);
        reader.Start();
        reader.Join();

        Console.WriteLine("\nDone.");
    }

    private delegate void ThrowingAction();

    private static void TryInvalid(string label, ThrowingAction action)
    {
        try
        {
            action();
            Console.WriteLine($"  [{label}] UNEXPECTED: no exception thrown");
        }
        catch (EmployeeInvalidDataException ex)
        {
            Console.WriteLine($"  [{label}] InvalidDataException: {ex.Message}");
        }
        catch (InvalidSalaryException ex)
        {
            Console.WriteLine($"  [{label}] InvalidSalaryException: {ex.Message}");
        }
    }
}