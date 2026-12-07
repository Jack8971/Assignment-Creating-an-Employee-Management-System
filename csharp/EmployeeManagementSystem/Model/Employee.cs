using EmployeeManagementSystem.Exceptions;
using InvalidDataException = EmployeeManagementSystem.Exceptions.InvalidDataException;

namespace EmployeeManagementSystem.Model;

/// <summary>
/// Abstract base class for everyone the system tracks.
/// Demonstrates ABSTRACTION and ENCAPSULATION.
/// </summary>
public abstract class Employee
{
    private string _firstName = string.Empty;
    private string _lastName = string.Empty;
    private DateOnly _dateOfBirth;
    private string _currentPosition = string.Empty;
    private Department _department;

    public string EmployeeId { get; } // read-only once set

    protected Employee(string firstName, string lastName, DateOnly dob,
                       string employeeId, string currentPosition, Department department)
    {
        if (string.IsNullOrWhiteSpace(employeeId))
            throw new InvalidDataException("Employee ID cannot be blank.");
        EmployeeId = employeeId;
        FirstName = firstName;
        LastName = lastName;
        DateOfBirth = dob;
        CurrentPosition = currentPosition;
        Department = department;
    }

    public string FirstName
    {
        get => _firstName;
        set
        {
            if (string.IsNullOrWhiteSpace(value))
                throw new InvalidDataException("First name cannot be blank.");
            _firstName = value;
        }
    }

    public string LastName
    {
        get => _lastName;
        set
        {
            if (string.IsNullOrWhiteSpace(value))
                throw new InvalidDataException("Last name cannot be blank.");
            _lastName = value;
        }
    }

    public DateOnly DateOfBirth
    {
        get => _dateOfBirth;
        set
        {
            var today = DateOnly.FromDateTime(DateTime.Today);
            if (value >= today)
                throw new InvalidDataException("Date of birth must be a past date.");
            var age = today.Year - value.Year -
                      (today < value.AddYears(today.Year - value.Year) ? 1 : 0);
            if (age < 16 || age > 100)
                throw new InvalidDataException("Employee age must be between 16 and 100.");
            _dateOfBirth = value;
        }
    }

    public string CurrentPosition
    {
        get => _currentPosition;
        set
        {
            if (string.IsNullOrWhiteSpace(value))
                throw new InvalidDataException("Current position cannot be blank.");
            _currentPosition = value;
        }
    }

    public Department Department
    {
        get => _department;
        set
        {
            if (!Enum.IsDefined(typeof(Department), value))
                throw new InvalidDataException($"Invalid department value: {value}");
            _department = value;
        }
    }

    public Manager? Manager { get; set; }

    // Abstract operations — each subclass must provide its own
    public abstract double CalculatePay();
    public abstract string ReportToManager();

    public override string ToString() =>
        $"{FirstName} {LastName} [{EmployeeId}] - {CurrentPosition}, {Department}";
}