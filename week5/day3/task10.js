// Task 10: Inheritance with classes
class Employee {
  constructor(name, id, salary) {
    this.name = name;
    this.id = id;
    this.salary = salary;
  }

  displayDetails() {
    console.log("Name: " + this.name);
    console.log("ID: " + this.id);
    console.log("Salary: " + this.salary);
  }
}

class PermanentEmployee extends Employee {
  constructor(name, id, salary, bonus) {
    super(name, id, salary); // call the parent constructor
    this.bonus = bonus;
  }

  // Override displayDetails to also show bonus and total salary
  displayDetails() {
    super.displayDetails();
    console.log("Bonus: " + this.bonus);
    console.log("Total Salary: " + (this.salary + this.bonus));
  }
}

const emp = new Employee("Ravi", 1, 30000);
const permEmp = new PermanentEmployee("Neha", 2, 50000, 8000);

console.log("--- Employee ---");
emp.displayDetails();
console.log("--- Permanent Employee ---");
permEmp.displayDetails();
