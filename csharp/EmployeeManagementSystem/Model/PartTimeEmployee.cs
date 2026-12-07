using EmployeeManagementSystem.Exceptions;
using InvalidDataException = EmployeeManagementSystem.Exceptions.InvalidDataException;

namespace EmployeeManagementSystem.Model;

public class PartTimeEmployee : Employee
{
    private double _hourlyRate;
    private double _hoursWorked;

    public double HourlyRate
    {
        get => _hourlyRate;
        set
        {
            if (value < 15.00)
                throw new InvalidSalaryException($"Hourly rate below minimum wage: {value}");
            _hourlyRate = value;
        }
    }

    public double HoursWorked
    {
        get => _hoursWorked;
        set
        {
            if (value < 0 || value > 80)
                throw new InvalidDataException("Hours per period must be between 0 and 80.");
            _hoursWorked = value;
        }
    }

    public PartTimeEmployee(string firstName, string lastName, DateOnly dob,
                            string id, string position, Department department,
                            double hourlyRate, double hoursWorked)
        : base(firstName, lastName, dob, id, position, department)
    {
        HourlyRate = hourlyRate;
        HoursWorked = hoursWorked;
    }

    public override double CalculatePay() => HourlyRate * HoursWorked;

    public override string ReportToManager() =>
        $"{FirstName} (part-time) logs {HoursWorked} hours to "
        + (Manager is null ? "CEO" : Manager.FirstName);
}
