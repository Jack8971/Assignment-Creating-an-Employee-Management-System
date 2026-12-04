package ca.sait.ems.model;

/**
 * A role interface implemented by any Employee who teaches a course.
 * Because Java allows a class to extend only one superclass but implement
 * many interfaces, splitting the "is a teacher" role out of the inheritance
 * tree lets both FullTimeInstructor (extends FullTimeEmployee) and
 * PartTimeInstructor (extends PartTimeEmployee) share the courseCode slot
 * without either of them leaving its employment-type branch.
 */
public interface Instructable {
    String getCourseCode();
    void setCourseCode(String courseCode);
}
