// Task 7: Array Operations
const numbers = [12, 5, 8, 21, 3];

// Sum of all elements
let sum = 0;
for (const n of numbers) {
  sum += n;
}

// Largest element
let largest = numbers[0];
for (const n of numbers) {
  if (n > largest) largest = n;
}

// New array with only even numbers (using filter)
const evens = numbers.filter(n => n % 2 === 0);

console.log("Sum:", sum);
console.log("Largest:", largest);
console.log("Even numbers:", evens);
