export {};

// ===== Part A: Numeric enums =====

// Task 1: Default numbering
enum Direction {
  Up,
  Down,
  Left,
  Right,
}

console.log("1.", Direction.Up, Direction.Down, Direction.Left, Direction.Right);

// Task 2: Setting your own numbers
enum Priority {
  Low = 1,
  Medium,
  High,
}

enum HttpStatus {
  OK = 200,
  NotFound = 404,
  ServerError = 500,
}

console.log("2.", Priority.Low, Priority.Medium, Priority.High, "|", HttpStatus.NotFound);

// Task 3: Reverse mapping
console.log("3.", Direction[2]);

const savedPriority = 3;
console.log("3.", `Saved value ${savedPriority} means: ${Priority[savedPriority]}`);

// Task 4: Using a numeric enum in a function
function isUrgent(priority: Priority): boolean {
  return priority >= Priority.High;
}

console.log("4.", isUrgent(Priority.Low), isUrgent(Priority.High));

// isUrgent("High");
// Error: Argument of type '"High"' is not assignable to parameter of type 'Priority'.

// ===== Part B: String enums =====

// Task 5: A string enum
enum OrderStatus {
  Pending = "PENDING",
  Shipped = "SHIPPED",
  Delivered = "DELIVERED",
}

let status: OrderStatus = OrderStatus.Pending;
status = OrderStatus.Shipped;
console.log("5.", status);

// status = "SHIPPED";
// Error: Type '"SHIPPED"' is not assignable to type 'OrderStatus'.

// Task 6: A switch over a string enum
function getMessage(s: OrderStatus): string {
  switch (s) {
    case OrderStatus.Pending:
      return "Your order is being prepared";
    case OrderStatus.Shipped:
      return "Your order is on the way";
    case OrderStatus.Delivered:
      return "Your order has arrived";
  }
}

console.log("6.", getMessage(OrderStatus.Shipped));

// Task 7: Listing the values
console.log("7.", Object.values(OrderStatus));
console.log("7.", Object.keys(Direction));
console.log("7.", Object.keys(Direction).filter((key) => isNaN(Number(key))));

// Task 8: Checking a plain string
function toOrderStatus(input: string): OrderStatus | undefined {
  return Object.values(OrderStatus).find((value) => value === input);
}

console.log("8.", toOrderStatus("DELIVERED"), toOrderStatus("LOST"));

// ===== Think about it =====
// I would choose a numeric enum when the values have an order and need to be
// compared, like Priority (Task 4: priority >= Priority.High). It also supports
// reverse mapping, so a stored number can be turned back into a name (Task 3).
// The downside is that a log file or API response shows only a number, such as 3,
// which means nothing without the enum definition.
//
// I would choose a string enum when the value will be read by people or other
// systems, like OrderStatus. A log file or API response shows "SHIPPED", which
// is clear on its own, and reordering the members does not change their values.
