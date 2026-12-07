namespace EmployeeManagementSystem.Model;

// A part-time instructor: gets hourly pay from PartTimeEmployee and teaches a course.
public class PartTimeInstructor : PartTimeEmployee, IInstructable
{
    public string CourseCode { get; set; } // course this instructor teaches

    // Creates a part-time instructor; rate and hours checks happen in PartTimeEmployee.
    public PartTimeInstructor(string firstName, string lastName, DateOnly dob,string id, string position, Department department,double hourlyRate, double hoursWorked,string courseCode)
        : base(firstName, lastName, dob, id, position, department,
               hourlyRate, hoursWorked)
    {
        CourseCode = courseCode;
    }

    // Message saying who this instructor reports to; uses "Department Head" if no manager is set.
    public override string ReportToManager() =>
        $"Part-time instructor {FirstName} teaching {CourseCode} reports to "
        + (Manager is null ? "Department Head" : Manager.FirstName);
}
