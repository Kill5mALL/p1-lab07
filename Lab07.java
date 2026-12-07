import java.util.Comparator;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeSet;

// Природний порядок працівників — за прізвищем, потім за ім'ям (Comparable)
class Employee implements Comparable<Employee> {
    String firstName;
    String lastName;
    double salary;

    Employee(String firstName, String lastName, double salary) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.salary = salary;
    }

    public int compareTo(Employee other) {
        int result = lastName.compareTo(other.lastName);
        if (result == 0) {
            result = firstName.compareTo(other.firstName);
        }
        return result;
    }

    public String toString() {
        return firstName + " " + lastName + " (" + salary + ")";
    }
}

// Відділи впорядковуються за назвою (Comparator)
class DepartmentComparator implements Comparator<Department> {
    public int compare(Department a, Department b) {
        return a.name.compareTo(b.name);
    }
}

class Department {
    String name;
    Employee head;
    Set<Employee> employees = new TreeSet<Employee>();

    Department(String name, Employee head) {
        this.name = name;
        this.head = head;
    }

    public String toString() {
        return name;
    }
}

class Firm {
    String name;
    Employee director;
    Set<Department> departments = new TreeSet<Department>(new DepartmentComparator());

    Firm(String name, Employee director) {
        this.name = name;
        this.director = director;
    }
}

public class Lab07 {
    public static void main(String[] args) {
        Firm firm = new Firm("Roga i Kopyta", new Employee("Ivan", "Petrenko", 50000));

        Department it = new Department("IT", new Employee("Olena", "Shevchenko", 40000));
        it.employees.add(new Employee("Taras", "Bondar", 35000));
        it.employees.add(new Employee("Maria", "Koval", 55000));
        it.employees.add(new Employee("Maria", "Koval", 55000)); // дублікат — не додасться

        Department sales = new Department("Sales", new Employee("Petro", "Melnyk", 30000));
        sales.employees.add(new Employee("Anna", "Tkachenko", 25000));
        sales.employees.add(new Employee("Oleh", "Kravets", 28000));

        Department hr = new Department("HR", new Employee("Andrii", "Hnatiuk", 30000));
        hr.employees.add(new Employee("Sofiia", "Moroz", 32000));

        firm.departments.add(sales);
        firm.departments.add(it);
        firm.departments.add(hr);

        System.out.println("=== Test 1: " + firm.name + " ===");
        System.out.println("IT employees after adding a duplicate: " + it.employees.size());
        printReport(firm);

        // Тест 2 — інша фірма з іншими даними
        Firm small = new Firm("Mala Firma", new Employee("Iryna", "Lysenko", 60000));
        Department dev = new Department("Dev", new Employee("Yurii", "Savchuk", 45000));
        dev.employees.add(new Employee("Roman", "Hrytsenko", 42000));
        dev.employees.add(new Employee("Daria", "Bilyk", 47000));
        Department qa = new Department("QA", new Employee("Viktor", "Kuzmenko", 35000));
        qa.employees.add(new Employee("Nazar", "Zinchenko", 33000));
        small.departments.add(qa);
        small.departments.add(dev);

        System.out.println();
        System.out.println("=== Test 2: " + small.name + " ===");
        printReport(small);
    }

    static void printReport(Firm firm) {
        System.out.println("Departments: " + firm.departments);
        System.out.println("1) Max salary: " + maxSalary(firm));
        System.out.println("2) Departments where someone earns more than head: " + departmentsWithRichEmployee(firm));
        System.out.println("3) All employees:");
        for (Employee e : allEmployees(firm)) {
            System.out.println("   " + e);
        }
    }

    // типізований for-each
    static double maxSalary(Firm firm) {
        double max = firm.director.salary;
        for (Department d : firm.departments) {
            if (d.head.salary > max) {
                max = d.head.salary;
            }
            for (Employee e : d.employees) {
                if (e.salary > max) {
                    max = e.salary;
                }
            }
        }
        return max;
    }

    // типізований ітератор
    static Set<Department> departmentsWithRichEmployee(Firm firm) {
        Set<Department> result = new TreeSet<Department>(new DepartmentComparator());
        Iterator<Department> depIt = firm.departments.iterator();
        while (depIt.hasNext()) {
            Department d = depIt.next();
            Iterator<Employee> empIt = d.employees.iterator();
            while (empIt.hasNext()) {
                Employee e = empIt.next();
                if (e.salary > d.head.salary) {
                    result.add(d);
                    break;
                }
            }
        }
        return result;
    }

    // нетипізований ітератор
    static Set<Employee> allEmployees(Firm firm) {
        Set<Employee> result = new TreeSet<Employee>();
        result.add(firm.director);
        Iterator depIt = firm.departments.iterator();
        while (depIt.hasNext()) {
            Department d = (Department) depIt.next();
            result.add(d.head);
            Iterator empIt = d.employees.iterator();
            while (empIt.hasNext()) {
                result.add((Employee) empIt.next());
            }
        }
        return result;
    }
}
