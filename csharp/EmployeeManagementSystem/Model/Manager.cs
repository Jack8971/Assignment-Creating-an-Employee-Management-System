namespace EmployeeManagementSystem.Model;

public class Manager : FullTimeEmployee
{
    private readonly List<Employee> _directReports = new();

    public IReadOnlyList<Employee> DirectReports => _directReports.AsReadOnly();

    public Manager(string firstName, string lastName, DateOnly dob,
                   string id, string position, Department department,
                   double annualSalary)
        : base(firstName, lastName, dob, id, position, department, annualSalary)
    {
    }

    public void AddReport(Employee e)
    {
        if (e is null || ReferenceEquals(e, this)) return;
        _directReports.Add(e);
        e.Manager = this;
    }

    public void RemoveReport(Employee e)
    {
        if (_directReports.Remove(e))
            e.Manager = null;
    }

    public override string ReportToManager() =>
        $"Manager {FirstName} ({_directReports.Count} reports) escalates to "
        + (Manager is null ? "Executive" : Manager.FirstName);
}
