using EmployeeManagementSystem.Exceptions;
using EmployeeInvalidDataException = EmployeeManagementSystem.Exceptions.InvalidDataException;
using System.Globalization;
using System.IO;
using System.Collections.Generic;

namespace EmployeeManagementSystem.Model;

/**
 * Persists employee records to a pipe-delimited text file and reads them back.
 * Exposes task classes so a driver program can write and read on separate
 * threads (demonstrating MULTITHREADING + FILE PERSISTENCE).
 *
 * Record format:
 *   TYPE|firstName|lastName|yyyy-MM-dd|id|position|department|extraFields...
 *
 * All dates and doubles are written/read with InvariantCulture so files are
 * portable across machines (otherwise European locales write "12,5" and
 * "07.12.1990" and the round-trip breaks).
 */
public class EmployeeFileService
{
    private const string DateFormat = "yyyy-MM-dd";
    private static readonly CultureInfo Inv = CultureInfo.InvariantCulture;

    private readonly string _file;
    private readonly object _lock = new();

    public EmployeeFileService(string file)
    {
        _file = file;
    }

    // File persistence

    public void WriteAll(List<Employee> employees)
    {
        lock (_lock)
        {
            using (StreamWriter w = new StreamWriter(_file))
            {
                foreach (Employee e in employees)
                {
                    w.Write(Serialize(e));
                    w.WriteLine();
                }
            }
        }
    }

    public List<Employee> ReadAll()
    {
        lock (_lock)
        {
            List<Employee> list = new List<Employee>();
            if (!File.Exists(_file)) return list;

            using (StreamReader r = new StreamReader(_file))
            {
                while (r.ReadLine() is string line)
                {
                    if (string.IsNullOrWhiteSpace(line)) continue;
                    try
                    {
                        list.Add(Deserialize(line));
                    }
                    catch (Exception ex) when (ex is EmployeeInvalidDataException || ex is InvalidSalaryException)
                    {
                        Console.Error.WriteLine($"Skipping bad record: {ex.Message}");
                    }
                }
            }
            return list;
        }
    }

    // Conversion

    private string Serialize(Employee e)
    {
        string baseFields = string.Join("|",
            e.FirstName,
            e.LastName,
            e.DateOfBirth.ToString(DateFormat, Inv),
            e.EmployeeId,
            e.CurrentPosition,
            e.Department.ToString());

        // IMPORTANT: subclasses MUST be checked before their parents, or a
        // Manager / FullTimeInstructor would match the FullTimeEmployee branch
        // first and lose its type-specific fields on reload.
        if (e is FullTimeInstructor fti)
            return $"FT_INSTR|{baseFields}|{fti.AnnualSalary.ToString(Inv)}|{fti.CourseCode}";
        if (e is PartTimeInstructor pti)
            return $"PT_INSTR|{baseFields}|{pti.HourlyRate.ToString(Inv)}|{pti.HoursWorked.ToString(Inv)}|{pti.CourseCode}";
        if (e is PayrollEmployee p)
            return $"PAYROLL|{baseFields}|{p.AnnualSalary.ToString(Inv)}";
        if (e is ITEmployee it)
            return $"IT|{baseFields}|{it.AnnualSalary.ToString(Inv)}|{it.Specialization}";
        if (e is AdministrationEmployee a)
            return $"ADMIN|{baseFields}|{a.AnnualSalary.ToString(Inv)}|{a.OfficeLocation}";
        if (e is Manager m)
            return $"MANAGER|{baseFields}|{m.AnnualSalary.ToString(Inv)}";
        if (e is FullTimeEmployee ft)
            return $"FT|{baseFields}|{ft.AnnualSalary.ToString(Inv)}";
        if (e is PartTimeEmployee pt)
            return $"PT|{baseFields}|{pt.HourlyRate.ToString(Inv)}|{pt.HoursWorked.ToString(Inv)}";

        throw new InvalidOperationException($"Unknown employee type: {e.GetType()}");
    }

    private Employee Deserialize(string line)
    {
        string[] p = line.Split('|');

        string type = p[0];
        string first = p[1];
        string last = p[2];
        DateOnly dob = DateOnly.ParseExact(p[3], DateFormat, Inv);
        string id = p[4];
        string pos = p[5];
        Department dept = Enum.Parse<Department>(p[6]);

        switch (type)
        {
            case "FT_INSTR":
                return new FullTimeInstructor(first, last, dob, id, pos, dept,
                    double.Parse(p[7], Inv), p[8]);
            case "PT_INSTR":
                return new PartTimeInstructor(first, last, dob, id, pos, dept,
                    double.Parse(p[7], Inv), double.Parse(p[8], Inv), p[9]);
            case "PAYROLL":
                return new PayrollEmployee(first, last, dob, id, pos,
                    double.Parse(p[7], Inv));
            case "IT":
                return new ITEmployee(first, last, dob, id, pos,
                    double.Parse(p[7], Inv), p[8]);
            case "ADMIN":
                return new AdministrationEmployee(first, last, dob, id, pos,
                    double.Parse(p[7], Inv), p[8]);
            case "MANAGER":
                return new Manager(first, last, dob, id, pos, dept,
                    double.Parse(p[7], Inv));
            case "FT":
                return new FullTimeEmployee(first, last, dob, id, pos, dept,
                    double.Parse(p[7], Inv));
            case "PT":
                return new PartTimeEmployee(first, last, dob, id, pos, dept,
                    double.Parse(p[7], Inv), double.Parse(p[8], Inv));
            default:
                throw new EmployeeInvalidDataException($"Unknown record type: {type}");
        }
    }

    // Multithreading

    public class WriteTask
    {
        private readonly EmployeeFileService _service;
        private readonly List<Employee> _snapshot;

        public WriteTask(EmployeeFileService service, List<Employee> snapshot)
        {
            _service = service;
            _snapshot = new List<Employee>(snapshot);
        }

        public void Run()
        {
            try
            {
                _service.WriteAll(_snapshot);
                Console.WriteLine($"[writer] wrote {_snapshot.Count} records.");
            }
            catch (IOException ex)
            {
                Console.WriteLine($"[writer] failed: {ex.Message}");
            }
        }
    }

    public class ReadTask
    {
        private readonly EmployeeFileService _service;
        private readonly Action<List<Employee>> _onLoad;

        public ReadTask(EmployeeFileService service, Action<List<Employee>> onLoad)
        {
            _service = service;
            _onLoad = onLoad;
        }

        public void Run()
        {
            try
            {
                List<Employee> loaded = _service.ReadAll();
                Console.WriteLine($"[reader] loaded {loaded.Count} records.");
                _onLoad(loaded);
            }
            catch (IOException ex)
            {
                Console.WriteLine($"[reader] failed: {ex.Message}");
            }
        }
    }
}