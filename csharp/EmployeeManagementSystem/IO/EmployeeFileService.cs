using EmployeeManagementSystem.Exceptions;
using EmployeeInvalidDataException = EmployeeManagementSystem.Exceptions.InvalidDataException;
using System.IO;
using System.Collections.Generic;


namespace EmployeeManagementSystem.Model;
/**
 * Persists employee records to a pipe-delimited text file and reads them back.
 * Exposes Runnable classes so a Main program can write and read on separate
 * threads (demonstrating MULTITHREADING + FILE PERSISTENCE).
 *
 * Record format:
 *   TYPE|firstName|lastName|yyyy-MM-dd|id|position|department|extraFields...
 */
public class EmployeeFileService
{
  private readonly string _file;
  private readonly object _lock = new();

  //Constructor 
  public EmployeeFileService(string file)
  {
    _file = file;
  }

  //File persistence methods
  //WriteAll()
  public void WriteAll(List<Employee> employees)
  {
    lock (_lock) //synchornization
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
  //ReadAll()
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

  //Conversion methods  
  //Serialize
  private string Serialize(Employee e)
  {
    string baseFields = string.Join("|", e.FirstName, e.LastName,
    e.DateOfBirth.ToString(), e.EmployeeId, e.CurrentPosition, e.Department.ToString());
    if (e is FullTimeInstructor fti)
    {
      return $"FT_INSTR|{baseFields}|{fti.AnnualSalary}|{fti.CourseCode}";
    }
    else if (e is PartTimeInstructor pti)
    {
      return $"PT_INSTR|{baseFields}|{pti.HourlyRate}|{pti.HoursWorked}|{pti.CourseCode}";
    }
    else if (e is PayrollEmployee p)
    {
      return $"PAYROLL|{baseFields}|{p.AnnualSalary}";
    }
    else if (e is ITEmployee it)
    {
      return $"IT|{baseFields}|{it.AnnualSalary}|{it.Specialization}";
    }
    else if (e is AdministrationEmployee a)
    {
      return $"ADMIN|{baseFields}|{a.AnnualSalary}|{a.OfficeLocation}";
    }
    else if (e is Manager m)
    {
      return $"MANAGER|{baseFields}|{m.AnnualSalary}";
    }
    else if (e is FullTimeEmployee ft)
    {
      return $"FT|{baseFields}|{ft.AnnualSalary}";
    }
    else if (e is PartTimeEmployee pt)
    {
      return $"PT|{baseFields}|{pt.HourlyRate}|{pt.HoursWorked}";
    }
    throw new InvalidOperationException(
        $"Unknown employee type: {e.GetType()}");
  }

  //Deserialize
  private Employee Deserialize(string line)
  {
    string[] p = line.Split('|');

    string type = p[0];
    string first = p[1];
    string last = p[2];
    DateOnly dob = DateOnly.Parse(p[3]);
    string id = p[4];
    string pos = p[5];
    Department dept = Enum.Parse<Department>(p[6]);

    switch (type)
    {
      case "FT_INSTR":
        return new FullTimeInstructor(
            first, last, dob, id, pos, dept,
            double.Parse(p[7]), p[8]);
      case "PT_INSTR":
        return new PartTimeInstructor(
            first, last, dob, id, pos, dept,
            double.Parse(p[7]),
            double.Parse(p[8]), p[9]);
      case "PAYROLL":
        return new PayrollEmployee(
              first, last, dob, id, pos,
              double.Parse(p[7]));
      case "IT":
        return new ITEmployee(
            first, last, dob, id, pos,
            double.Parse(p[7]), p[8]);
      case "ADMIN":
        return new AdministrationEmployee(
            first, last, dob, id, pos,
            double.Parse(p[7]), p[8]);
      case "MANAGER":
        return new Manager(
            first, last, dob, id, pos, dept,
            double.Parse(p[7]));
      case "FT":
        return new FullTimeEmployee(
            first, last, dob, id, pos, dept,
            double.Parse(p[7]));
      case "PT":
        return new PartTimeEmployee(
            first, last, dob, id, pos, dept,
            double.Parse(p[7]),
            double.Parse(p[8]));
      default:
        throw new EmployeeInvalidDataException(
            $"Unknown record type: {type}");
    }
  }

  //Multithreading
  //WriteTask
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
        //Use EmployeeFileService instance towrite employeedata to the file
        _service.WriteAll(_snapshot);
        Console.WriteLine($"[writer] wrote {_snapshot.Count} records.");
      }
      catch (IOException ex)
      {
        Console.WriteLine($"[writer] failed: {ex.Message}");
      }
    }
  }
  //ReadTask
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
        //Load employees using EmployeeFileService
        List<Employee> loaded = _service.ReadAll();

        Console.WriteLine(
            $"[reader] loaded {loaded.Count} records.");

        _onLoad(loaded);
      }
      catch (IOException ex)
      {
        Console.WriteLine($"[reader] failed: {ex.Message}");
      }
    }
  }
}

