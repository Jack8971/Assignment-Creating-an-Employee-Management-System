using EmployeeManagementSystem.Exceptions;

namespace EmployeeManagementSystem.Model;

// An instructor who can be full-time or part-time, set by EmploymentType.
public class Instructor : Employee
{
    public EmploymentType EmploymentType { get;} // full-time or part-time, cannot change after creation
    public string CourseCode { get; set; }       // course this instructor teaches
    public double Rate { get; }                  // yearly salary if full-time, hourly rate if part-time
    
    // Creates an instructor; the rate cannot be negative.
    public Instructor(string firstName, string lastName, DateOnly dob, string id, string position, Department department, EmploymentType employmentType, double rate, string courseCode)
    : base(firstName, lastName, dob, id, position, department)
    {
        if(rate < 0)
        throw new InvalidSalaryException("Instructor rate cannot be negative");
        EmploymentType = employmentType;
        CourseCode = courseCode;
        Rate = rate;
    }

    // Pay for one pay period, based on employment type.
    public override double CalculatePay() =>
    EmploymentType == EmploymentType.FullTime
            ? Rate / 26.0  // full-time: yearly salary split into 26 bi-weekly periods
            : Rate * 30.0; // part-time: hourly rate x 30 hours

    // Message saying who this instructor reports to.
    public override string ReportToManager() =>
        $"Instructor {FirstName} ({EmploymentType}) teaching {CourseCode} reports to "
        + (Manager is null ? "Department Head" : Manager.FirstName);
}
