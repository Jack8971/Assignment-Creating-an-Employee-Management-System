using EmployeeManagementSystem.Exceptions;

namespace EmployeeManagementSystem.Model;

public class FullTimeEmployee : Employee
{
    private const int PayPeriodsPerYear = 26;
    private double _annualSalary;

    public double AnnualSalary
    {
        get => _annualSalary;
        set
        {
            if (value < 0)
                throw new InvalidSalaryException($"Annual salary cannot be negative: {value}");
            if (value > 1_000_000)
                throw new InvalidSalaryException($"Annual salary seems unrealistic: {value}");
            _annualSalary = value;
        }
    }

    public FullTimeEmployee(string firstName, string lastName, DateOnly dob,
                            string id, string position, Department department,
                            double annualSalary)
        : base(firstName, lastName, dob, id, position, department)
    {
        AnnualSalary = annualSalary;
    }

    public override double CalculatePay() => AnnualSalary / PayPeriodsPerYear;

    public override string ReportToManager() =>
        $"{FirstName} (full-time) submits timesheet and status to "
        + (Manager is null ? "CEO" : Manager.FirstName);

    // STATIC BINDING: three overloads chosen at compile time.
    public double GetPaid() => CalculatePay();
    public double GetPaid(double bonus) => CalculatePay() + bonus;
    public double GetPaid(double bonus, int extraPeriods) =>
        CalculatePay() * (1 + extraPeriods) + bonus;
}
