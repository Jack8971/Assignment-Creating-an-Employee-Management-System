package ca.sait.ems.model;

/**
 * Represents an employee who teaches a course.
 * Used so instructors can share course-related behavior
 * without affecting the employee class hierarchy.
 */
public interface Instructable {
    String getCourseCode();
    void setCourseCode(String courseCode);
}
