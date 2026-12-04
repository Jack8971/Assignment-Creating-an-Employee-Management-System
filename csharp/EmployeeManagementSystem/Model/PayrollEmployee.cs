namespace EmployeeManagementSystem.Model;

public class PayrollEmployee : FullTimeEmployee
{
    public PayrollEmployee(string firstName, string lastName, DateOnly dob,
                           string id, string position, double annualSalary)
        : base(firstName, lastName, dob, id, position,
               Department.Payroll, annualSalary)
    {
    }

    public override string ReportToManager() =>
        $"Payroll officer {FirstName} delivers bi-weekly run to "
        + (Manager is null ? "Finance Director" : Manager.FirstName);
}
