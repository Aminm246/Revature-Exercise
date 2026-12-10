// Simple calculator using callback functions and a Higher-Order Function (HOF)

// Callback functions
function addition(a, b) {
  return a + b;
}

function subtraction(a, b) {
  return a - b;
}

function multiplication(a, b) {
  return a * b;
}

function division(a, b) {
  if (b === 0) {
    return "Cannot divide by zero";
  }
  return a / b;
}

// Higher-order function: it accepts another function as an argument
function calculator(a, b, operation) {
  return operation(a, b);
}

// Pass each function one by one
console.log("Addition:", calculator(20, 10, addition));
console.log("Subtraction:", calculator(20, 10, subtraction));
console.log("Multiplication:", calculator(20, 10, multiplication));
console.log("Division:", calculator(20, 10, division));
