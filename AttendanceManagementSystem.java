import java.util.*;
import java.io.*;

// Main Application Class
public class AttendanceManagementSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        AuthenticationSystem auth = new AuthenticationSystem();
        
        System.out.println("╔═══════════════════════════════════════════╗");
        System.out.println("║   ATTENDANCE MANAGEMENT SYSTEM            ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        
        while (true) {
            System.out.println("\n1. Login");
            System.out.println("2. Register (Students Only)");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");
            
            int choice = sc.nextInt();
            sc.nextLine();
            
            switch (choice) {
                case 1:
                    auth.login();
                    break;
                case 2:
                    auth.registerStudent();
                    break;
                case 3:
                    System.out.println("Thank you for using the system!");
                    System.exit(0);
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}

// User Abstract Class
abstract class User {
    protected String name;
    protected String email;
    protected String password;
    protected String role;
    
    public User(String name, String email, String password, String role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }
    
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getName() { return name; }
    public String getRole() { return role; }
    
    public abstract void displayDashboard();
}

// Student Class
class Student extends User {
    private String studentId;
    
    public Student(String name, String email, String password, String studentId) {
        super(name, email, password, "STUDENT");
        this.studentId = studentId;
    }
    
    public String getStudentId() { return studentId; }
    
    @Override
    public void displayDashboard() {
        Scanner sc = new Scanner(System.in);
        AttendanceManager am = new AttendanceManager();
        
        while (true) {
            System.out.println("\n╔═══════════════════════════════════════════╗");
            System.out.println("║         STUDENT DASHBOARD                 ║");
            System.out.println("╚═══════════════════════════════════════════╝");
            System.out.println("Welcome, " + name + "!");
            System.out.println("\n1. View My Attendance");
            System.out.println("2. View Attendance Statistics");
            System.out.println("3. Logout");
            System.out.print("Enter your choice: ");
            
            int choice = sc.nextInt();
            sc.nextLine();
            
            switch (choice) {
                case 1:
                    am.viewStudentAttendance(this.email);
                    break;
                case 2:
                    am.viewAttendanceStatistics(this.email);
                    break;
                case 3:
                    System.out.println("Logged out successfully!");
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}

// Teacher Class
class Teacher extends User {
    public Teacher(String name, String email, String password) {
        super(name, email, password, "TEACHER");
    }
    
    @Override
    public void displayDashboard() {
        Scanner sc = new Scanner(System.in);
        AttendanceManager am = new AttendanceManager();
        
        while (true) {
            System.out.println("\n╔═══════════════════════════════════════════╗");
            System.out.println("║         TEACHER DASHBOARD                 ║");
            System.out.println("╚═══════════════════════════════════════════╝");
            System.out.println("Welcome, " + name + "!");
            System.out.println("\n1. Mark Attendance");
            System.out.println("2. View All Students Attendance");
            System.out.println("3. View Specific Student Attendance");
            System.out.println("4. Generate Attendance Report");
            System.out.println("5. View All Registered Students");
            System.out.println("6. Delete Attendance Record");
            System.out.println("7. Logout");
            System.out.print("Enter your choice: ");
            
            int choice = sc.nextInt();
            sc.nextLine();
            
            switch (choice) {
                case 1:
                    am.markAttendance();
                    break;
                case 2:
                    am.viewAllAttendance();
                    break;
                case 3:
                    System.out.print("Enter student email: ");
                    String email = sc.nextLine();
                    am.viewStudentAttendance(email);
                    break;
                case 4:
                    am.generateAttendanceReport();
                    break;
                case 5:
                    am.viewAllStudents();
                    break;
                case 6:
                    am.deleteAttendanceRecord();
                    break;
                case 7:
                    System.out.println("Logged out successfully!");
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}

// Authentication System
class AuthenticationSystem {
    private static final String STUDENTS_FILE = "students.txt";
    private static final String TEACHER_EMAIL = "teacher@gmail.com";
    private static final String TEACHER_PASSWORD = "1234";
    
    public void login() {
        Scanner sc = new Scanner(System.in);
        
        System.out.println("\n--- LOGIN ---");
        System.out.print("Enter Email: ");
        String email = sc.nextLine().trim();
        System.out.print("Enter Password: ");
        String password = sc.nextLine().trim();
        
        // Check if teacher
        if (email.equals(TEACHER_EMAIL) && password.equals(TEACHER_PASSWORD)) {
            Teacher teacher = new Teacher("Admin Teacher", TEACHER_EMAIL, TEACHER_PASSWORD);
            System.out.println("\n✓ Login Successful! Welcome Teacher!");
            teacher.displayDashboard();
            return;
        }
        
        // Check if student
        try (BufferedReader br = new BufferedReader(new FileReader(STUDENTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    if (parts[1].equals(email) && parts[2].equals(password)) {
                        Student student = new Student(parts[0], parts[1], parts[2], parts[3]);
                        System.out.println("\n✓ Login Successful! Welcome " + parts[0] + "!");
                        student.displayDashboard();
                        return;
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("No students registered yet!");
        } catch (IOException e) {
            System.out.println("Error reading student data!");
        }
        
        System.out.println("\n✗ Invalid credentials! Please try again.");
    }
    
    public void registerStudent() {
        Scanner sc = new Scanner(System.in);
        
        System.out.println("\n--- STUDENT REGISTRATION ---");
        System.out.print("Enter Full Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Enter Email: ");
        String email = sc.nextLine().trim();
        System.out.print("Enter Password: ");
        String password = sc.nextLine().trim();
        System.out.print("Enter Student ID: ");
        String studentId = sc.nextLine().trim();
        
        // Check if email already exists
        if (isEmailRegistered(email)) {
            System.out.println("\n✗ Email already registered! Please use a different email.");
            return;
        }
        
        // Save to file
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(STUDENTS_FILE, true))) {
            bw.write(name + "," + email + "," + password + "," + studentId);
            bw.newLine();
            System.out.println("\n✓ Registration Successful! You can now login.");
        } catch (IOException e) {
            System.out.println("Error saving student data!");
        }
    }
    
    private boolean isEmailRegistered(String email) {
        try (BufferedReader br = new BufferedReader(new FileReader(STUDENTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 2 && parts[1].equals(email)) {
                    return true;
                }
            }
        } catch (FileNotFoundException e) {
            return false;
        } catch (IOException e) {
            System.out.println("Error checking email!");
        }
        return false;
    }
}

// Attendance Record Class
class AttendanceRecord {
    private String studentEmail;
    private String studentName;
    private String date;
    private String status; // P or A
    
    public AttendanceRecord(String studentEmail, String studentName, String date, String status) {
        this.studentEmail = studentEmail;
        this.studentName = studentName;
        this.date = date;
        this.status = status;
    }
    
    public String getStudentEmail() { return studentEmail; }
    public String getStudentName() { return studentName; }
    public String getDate() { return date; }
    public String getStatus() { return status; }
    
    @Override
    public String toString() {
        return studentEmail + "," + studentName + "," + date + "," + status;
    }
}

// Attendance Manager Class
class AttendanceManager {
    private static final String ATTENDANCE_FILE = "attendance.txt";
    private static final String STUDENTS_FILE = "students.txt";
    
    public void markAttendance() {
        Scanner sc = new Scanner(System.in);
        List<Student> students = getAllStudents();
        
        if (students.isEmpty()) {
            System.out.println("\n✗ No students registered yet!");
            return;
        }
        
        String date = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
        System.out.println("\n--- MARK ATTENDANCE for " + date + " ---");
        
        List<AttendanceRecord> records = new ArrayList<>();
        
        for (Student student : students) {
            System.out.println("\nStudent: " + student.getName() + " (" + student.getEmail() + ")");
            System.out.print("Mark attendance (P for Present / A for Absent): ");
            String status = sc.nextLine().trim().toUpperCase();
            
            while (!status.equals("P") && !status.equals("A")) {
                System.out.print("Invalid input! Enter P or A: ");
                status = sc.nextLine().trim().toUpperCase();
            }
            
            records.add(new AttendanceRecord(student.getEmail(), student.getName(), date, status));
            System.out.println("✓ Marked as " + (status.equals("P") ? "Present" : "Absent"));
        }
        
        // Save to file
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ATTENDANCE_FILE, true))) {
            for (AttendanceRecord record : records) {
                bw.write(record.toString());
                bw.newLine();
            }
            System.out.println("\n✓ Attendance saved successfully!");
        } catch (IOException e) {
            System.out.println("Error saving attendance!");
        }
    }
    
    public void viewStudentAttendance(String email) {
        System.out.println("\n--- ATTENDANCE RECORDS ---");
        boolean found = false;
        
        try (BufferedReader br = new BufferedReader(new FileReader(ATTENDANCE_FILE))) {
            String line;
            System.out.println("\n┌────────────┬──────────────┬──────────┐");
            System.out.println("│    Date    │     Name     │  Status  │");
            System.out.println("├────────────┼──────────────┼──────────┤");
            
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4 && parts[0].equals(email)) {
                    found = true;
                    String status = parts[3].equals("P") ? "Present" : "Absent";
                    System.out.printf("│ %-10s │ %-12s │ %-8s │%n", 
                        parts[2], parts[1], status);
                }
            }
            System.out.println("└────────────┴──────────────┴──────────┘");
            
            if (!found) {
                System.out.println("\nNo attendance records found!");
            }
        } catch (FileNotFoundException e) {
            System.out.println("No attendance records found!");
        } catch (IOException e) {
            System.out.println("Error reading attendance data!");
        }
    }
    
    public void viewAllAttendance() {
        System.out.println("\n--- ALL ATTENDANCE RECORDS ---");
        
        try (BufferedReader br = new BufferedReader(new FileReader(ATTENDANCE_FILE))) {
            String line;
            System.out.println("\n┌──────────────────────────┬──────────────┬────────────┬──────────┐");
            System.out.println("│         Email            │     Name     │    Date    │  Status  │");
            System.out.println("├──────────────────────────┼──────────────┼────────────┼──────────┤");
            
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    String status = parts[3].equals("P") ? "Present" : "Absent";
                    System.out.printf("│ %-24s │ %-12s │ %-10s │ %-8s │%n", 
                        parts[0], parts[1], parts[2], status);
                }
            }
            System.out.println("└──────────────────────────┴──────────────┴────────────┴──────────┘");
        } catch (FileNotFoundException e) {
            System.out.println("No attendance records found!");
        } catch (IOException e) {
            System.out.println("Error reading attendance data!");
        }
    }
    
    public void viewAttendanceStatistics(String email) {
        int present = 0, absent = 0;
        
        try (BufferedReader br = new BufferedReader(new FileReader(ATTENDANCE_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4 && parts[0].equals(email)) {
                    if (parts[3].equals("P")) present++;
                    else absent++;
                }
            }
            
            int total = present + absent;
            if (total > 0) {
                double percentage = (present * 100.0) / total;
                System.out.println("\n╔═══════════════════════════════════════════╗");
                System.out.println("║      ATTENDANCE STATISTICS                ║");
                System.out.println("╚═══════════════════════════════════════════╝");
                System.out.println("Total Classes: " + total);
                System.out.println("Present: " + present);
                System.out.println("Absent: " + absent);
                System.out.printf("Attendance Percentage: %.2f%%\n", percentage);
            } else {
                System.out.println("\nNo attendance records found!");
            }
        } catch (FileNotFoundException e) {
            System.out.println("No attendance records found!");
        } catch (IOException e) {
            System.out.println("Error reading attendance data!");
        }
    }
    
    public void generateAttendanceReport() {
        Map<String, int[]> stats = new HashMap<>();
        
        try (BufferedReader br = new BufferedReader(new FileReader(ATTENDANCE_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    stats.putIfAbsent(parts[0], new int[]{0, 0});
                    if (parts[3].equals("P")) {
                        stats.get(parts[0])[0]++;
                    } else {
                        stats.get(parts[0])[1]++;
                    }
                }
            }
            
            System.out.println("\n╔═══════════════════════════════════════════════════════════════════╗");
            System.out.println("║                    ATTENDANCE REPORT                              ║");
            System.out.println("╚═══════════════════════════════════════════════════════════════════╝");
            System.out.println("\n┌──────────────────────────┬─────────┬────────┬─────────────┐");
            System.out.println("│         Email            │ Present │ Absent │ Percentage  │");
            System.out.println("├──────────────────────────┼─────────┼────────┼─────────────┤");
            
            for (Map.Entry<String, int[]> entry : stats.entrySet()) {
                int present = entry.getValue()[0];
                int absent = entry.getValue()[1];
                int total = present + absent;
                double percentage = (present * 100.0) / total;
                System.out.printf("│ %-24s │   %3d   │  %3d   │   %6.2f%%   │%n", 
                    entry.getKey(), present, absent, percentage);
            }
            System.out.println("└──────────────────────────┴─────────┴────────┴─────────────┘");
        } catch (FileNotFoundException e) {
            System.out.println("No attendance records found!");
        } catch (IOException e) {
            System.out.println("Error reading attendance data!");
        }
    }
    
    public void viewAllStudents() {
        System.out.println("\n--- REGISTERED STUDENTS ---");
        
        try (BufferedReader br = new BufferedReader(new FileReader(STUDENTS_FILE))) {
            String line;
            System.out.println("\n┌──────────────────────────┬──────────────────┬──────────────┐");
            System.out.println("│         Email            │       Name       │  Student ID  │");
            System.out.println("├──────────────────────────┼──────────────────┼──────────────┤");
            
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    System.out.printf("│ %-24s │ %-16s │ %-12s │%n", 
                        parts[1], parts[0], parts[3]);
                }
            }
            System.out.println("└──────────────────────────┴──────────────────┴──────────────┘");
        } catch (FileNotFoundException e) {
            System.out.println("No students registered yet!");
        } catch (IOException e) {
            System.out.println("Error reading student data!");
        }
    }
    
    public void deleteAttendanceRecord() {
        Scanner sc = new Scanner(System.in);
        System.out.print("\nEnter student email to delete records: ");
        String email = sc.nextLine().trim();
        System.out.print("Enter date (yyyy-MM-dd) or 'ALL' for all dates: ");
        String date = sc.nextLine().trim();
        
        List<String> records = new ArrayList<>();
        boolean found = false;
        
        try (BufferedReader br = new BufferedReader(new FileReader(ATTENDANCE_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    if (date.equalsIgnoreCase("ALL")) {
                        if (!parts[0].equals(email)) {
                            records.add(line);
                        } else {
                            found = true;
                        }
                    } else {
                        if (!(parts[0].equals(email) && parts[2].equals(date))) {
                            records.add(line);
                        } else {
                            found = true;
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading attendance data!");
            return;
        }
        
        if (found) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(ATTENDANCE_FILE))) {
                for (String record : records) {
                    bw.write(record);
                    bw.newLine();
                }
                System.out.println("\n✓ Attendance record(s) deleted successfully!");
            } catch (IOException e) {
                System.out.println("Error deleting attendance record!");
            }
        } else {
            System.out.println("\n✗ No matching records found!");
        }
    }
    
    private List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        
        try (BufferedReader br = new BufferedReader(new FileReader(STUDENTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    students.add(new Student(parts[0], parts[1], parts[2], parts[3]));
                }
            }
        } catch (FileNotFoundException e) {
            return students;
        } catch (IOException e) {
            System.out.println("Error reading student data!");
        }
        
        return students;
    }
}