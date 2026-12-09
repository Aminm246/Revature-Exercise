// Task 1: Simple Interest
const principal = 10000; // P
const rate = 5;          // R (% per year)
const time = 3;          // T (years)

// Formula: SI = (P * R * T) / 100
const simpleInterest = (principal * rate * time) / 100;
const totalAmount = principal + simpleInterest;

console.log("Simple Interest:", simpleInterest);
console.log("Total Amount:", totalAmount);
