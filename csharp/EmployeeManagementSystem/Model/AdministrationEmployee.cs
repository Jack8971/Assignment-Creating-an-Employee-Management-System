using EmployeeManagementSystem.Exceptions;


namespace EmployeeManagementSystem.Model;

public class AdministrationEmployee : FullTimeEmployee
{
  private string _officeLocation;

  public string OfficeLocation
  {
    get => _officeLocation;
    set => _officeLocation = value;
  }

  public AdministrationEmployee(string firstName, string lastName, DateOnly dob,
                                string id, string position, double annualSalary,
                                string officeLocation)
    : base(firstName, lastName, dob, id, position, Department.Administration, annualSalary)
  {
    _officeLocation = officeLocation;
  }

  public override string ReportToManager() =>
    $"Admin  {FirstName}  at  {OfficeLocation} reports daily to {(Manager == null ? "Dean" : Manager.FirstName)}";
}