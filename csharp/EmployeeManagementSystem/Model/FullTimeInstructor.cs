namespace EmployeeManagementSystem.Model;

// A full-time instructor: gets salary pay from FullTimeEmployee and teaches a course.
public class FullTimeInstructor : FullTimeEmployee, IInstructable
{
    public string CourseCode { get; set; } // course this instructor teaches

    // Creates a full-time instructor; salary checks happen in FullTimeEmployee.
    public FullTimeInstructor(string firstName, string lastName, DateOnly dob,
                              string id, string position, Department department,
                              double annualSalary, string courseCode)
        : base(firstName, lastName, dob, id, position, department, annualSalary)
    {
        CourseCode = courseCode;
    }

    // Message saying who this instructor reports to; uses "Department Head" if no manager is set.
    public override string ReportToManager() =>
        $"Full-time instructor {FirstName} teaching {CourseCode} reports to "
        + (Manager is null ? "Department Head" : Manager.FirstName);
}
