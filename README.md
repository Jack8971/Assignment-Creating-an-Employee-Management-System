# Employee Management System

**Course:** CMPP-3020 Advanced Programming Language Concepts
**Institution:** Southern Alberta Institute of Technology (SAIT)
**Semester:** Fall 2026

A prototype Employee Management System implemented in both **Java** and **C#**
so the same object-oriented design can be compared across two mature platforms.


## Project Title

**SAIT Employee Management System — A Java vs C# Comparative Prototype**

---

## Repository Structure

```
ems_submission/
├── README.md                             
├── report/
│   └── CMPP-3020-Report.docx              
├── data/
│   └── employees.sample.txt               # AI was used to provide data
|   └── employeessampleddonottouch.txt               # AI was used to provide data this is a copy of the orinigal that will not get overidden so keep for the data
|
├── docs/
│   └── image.png                          # Png of UML diagram
|
├── java/
│   └── src/
│       └── ca/sait/ems/
│           ├── Main.java                  
│           ├── model/
│           │   ├── Employee.java          
│           │   ├── FullTimeEmployee.java  
│           │   ├── PartTimeEmployee.java  
│           │   ├── Instructable.java      
│           │   ├── FullTimeInstructor.java
│           │   ├── PartTimeInstructor.java
│           │   ├── PayrollEmployee.java   
│           │   ├── ITEmployee.java        
│           │   ├── AdministrationEmployee.java
│           │   ├── Manager.java           
│           │   └── Department.java        
│           ├── exceptions/
│           │   ├── InvalidDataException.java
│           │   └── InvalidSalaryException.java
│           └── io/
│               └── EmployeeFileService.java  
└── csharp/
    └── EmployeeManagementSystem/
        ├── EmployeeManagementSystem.csproj
        ├── Program.cs                     
        ├── Model/
        │   ├── Employee.cs               
        │   ├── FullTimeEmployee.cs
        │   ├── PartTimeEmployee.cs
        │   ├── IInstructable.cs           
        │   ├── FullTimeInstructor.cs
        │   ├── PartTimeInstructor.cs
        │   ├── PayrollEmployee.cs
        │   ├── ITEmployee.cs
        │   ├── AdministrationEmployee.cs
        │   ├── Manager.cs
        │   └── Department.cs
        ├── Exceptions/
        │   ├── InvalidDataException.cs
        │   └── InvalidSalaryException.cs
        └── IO/
            └── EmployeeFileService.cs
```

---

## Requirements

| Tool          | Minimum Version | Verified Version |
| ------------- | --------------- | ---------------- |
| JDK           | 17              | 21               |
| .NET SDK      | 8.0             | 8.0              |
| Disk space    | 200 MB          | —                |
| OS            | Any that runs the above (Windows, macOS, Linux) | — |

No third-party libraries are used. Both programs run entirely on their
standard library.

---

## How to Run the Java Program

From the project root:

```bash
cd java/src
javac ca/sait/ems/model/*.java \
      ca/sait/ems/exceptions/*.java \
      ca/sait/ems/io/*.java \
      ca/sait/ems/Main.java
java ca.sait.ems.Main
```

The program writes `employees.txt` into the current working directory.
Delete this file between runs to re-test the "empty file" edge case.

---

## How to Run the C# Program

From the project root:

```bash
cd csharp/EmployeeManagementSystem
dotnet run
```

`dotnet run` restores dependencies, builds, and launches `Program.Main` in a
single step. The same `employees.txt` output file is produced in the working
directory.
