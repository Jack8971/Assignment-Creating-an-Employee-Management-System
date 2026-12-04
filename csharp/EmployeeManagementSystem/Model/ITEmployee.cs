namespace EmployeeManagementSystem.Model;

public class ITEmployee : FullTimeEmployee
{
    public string Specialization { get; set; }

    public ITEmployee(string firstName, string lastName, DateOnly dob,
                      string id, string position, double annualSalary,
                      string specialization)
        : base(firstName, lastName, dob, id, position, Department.IT, annualSalary)
    {
        Specialization = specialization;
    }

    public override string ReportToManager() =>
        $"IT staff {FirstName} ({Specialization}) files tickets to "
        + (Manager is null ? "IT Director" : Manager.FirstName);
}
