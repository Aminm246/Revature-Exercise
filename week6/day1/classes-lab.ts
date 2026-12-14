export {};

// Task 1: A basic class
class Book {
  title: string;
  author: string;

  constructor(title: string, author: string) {
    this.title = title;
    this.author = author;
  }

  getInfo(): string {
    return this.title + " by " + this.author;
  }
}

const book = new Book("TypeScript Basics", "Asha");
console.log("1. " + book.getInfo());

// Task 2: Access modifiers and readonly
class LibraryMember {
  readonly memberId: string;
  private borrowedCount = 0;

  constructor(memberId: string) {
    this.memberId = memberId;
  }

  borrow(): void {
    if (this.borrowedCount >= 3) {
      console.log("2. Limit reached: you can borrow only 3 books");
    } else {
      this.borrowedCount = this.borrowedCount + 1;
    }
  }

  getBorrowedCount(): number {
    return this.borrowedCount;
  }
}

const member = new LibraryMember("M-101");
member.borrow();
member.borrow();
member.borrow();
member.borrow();
console.log("2. " + member.memberId + " has borrowed " + member.getBorrowedCount());

// member.memberId = "M-102";
// Error: Cannot assign to 'memberId' because it is a read-only property.

// console.log(member.borrowedCount);
// Error: Property 'borrowedCount' is private and only accessible within class 'LibraryMember'.

// Task 3: Parameter properties
class Laptop {
  constructor(public brand: string, private price: number) {}

  priceAfterDiscount(percent: number): number {
    return this.price - (this.price * percent) / 100;
  }
}

const laptop = new Laptop("Dell", 50000);
console.log("3. " + laptop.brand + " after 10% discount: " + laptop.priceAfterDiscount(10));

// Task 4: Getters and setters
class Result {
  private _score = 0;

  set score(value: number) {
    if (value < 0 || value > 100) {
      console.log("4. Invalid score: " + value);
    } else {
      this._score = value;
    }
  }

  get grade(): string {
    if (this._score >= 90) {
      return "A";
    } else if (this._score >= 75) {
      return "B";
    } else if (this._score >= 50) {
      return "C";
    } else {
      return "F";
    }
  }
}

const result = new Result();
result.score = 120;
result.score = 82;
console.log("4. Grade: " + result.grade);

// Task 5: Static members
class IdGenerator {
  static nextId = 1;

  static generate(): string {
    const id = "EMP-" + IdGenerator.nextId;
    IdGenerator.nextId = IdGenerator.nextId + 1;
    return id;
  }
}

const id1 = IdGenerator.generate();
const id2 = IdGenerator.generate();
const id3 = IdGenerator.generate();
console.log("5. " + id1 + " " + id2 + " " + id3);

// Task 6: Inheritance with extends and super
class Employee {
  name: string;
  salary: number;

  constructor(name: string, salary: number) {
    this.name = name;
    this.salary = salary;
  }

  describe(): string {
    return this.name + " earns ₹" + this.salary;
  }
}

class Manager extends Employee {
  teamSize: number;

  constructor(name: string, salary: number, teamSize: number) {
    super(name, salary);
    this.teamSize = teamSize;
  }

  override describe(): string {
    return super.describe() + " and manages " + this.teamSize + " people";
  }
}

const employee = new Employee("Ravi", 40000);
const manager = new Manager("Meera", 90000, 5);
console.log("6. " + employee.describe());
console.log("6. " + manager.describe());

// Task 7: Abstract classes
abstract class Vehicle {
  name: string;

  constructor(name: string) {
    this.name = name;
  }

  abstract wheels(): number;

  info(): string {
    return this.name + " has " + this.wheels() + " wheels";
  }
}

class Car extends Vehicle {
  wheels(): number {
    return 4;
  }
}

class Bike extends Vehicle {
  wheels(): number {
    return 2;
  }
}

const vehicles: Vehicle[] = [new Car("Swift"), new Bike("Pulsar")];
for (const vehicle of vehicles) {
  console.log("7. " + vehicle.info());
}

// const test = new Vehicle("Test");
// Error: Cannot create an instance of an abstract class.

// Task 8: Implementing an interface
interface Payable {
  pay(amount: number): string;
}

class UpiPayment implements Payable {
  upiId: string;

  constructor(upiId: string) {
    this.upiId = upiId;
  }

  pay(amount: number): string {
    return "Paid ₹" + amount + " using UPI (" + this.upiId + ")";
  }
}

class CardPayment implements Payable {
  lastFourDigits: string;

  constructor(lastFourDigits: string) {
    this.lastFourDigits = lastFourDigits;
  }

  pay(amount: number): string {
    return "Paid ₹" + amount + " using card ending " + this.lastFourDigits;
  }
}

const payments: Payable[] = [new UpiPayment("asha@okbank"), new CardPayment("4321")];
for (const payment of payments) {
  console.log("8. " + payment.pay(500));
}

// Think about it:
// An abstract class can contain real code (like info() in Vehicle) and also
// abstract methods. An interface only lists what a class must have, with no code.
// A class can extend only one abstract class, but it can implement many interfaces.
