namespace EmployeeManagementSystem.Model;

/// <summary>
/// Role interface implemented by every Employee who teaches a course.
/// Implementing it as an interface lets both FullTimeInstructor and
/// PartTimeInstructor share the course-teaching role without either of
/// them leaving its employment-type branch of the hierarchy
/// </summary>
public interface IInstructable
{
    string CourseCode { get; set; }
}
