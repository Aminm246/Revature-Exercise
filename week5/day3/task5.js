// Task 5: Factorial using a loop
function factorial(n) {
  if (n < 0) return "Factorial not defined for negative numbers";
  let result = 1;
  for (let i = 2; i <= n; i++) {
    result *= i; // multiply result by each number up to n
  }
  return result;
}

console.log("Factorial of 5 is", factorial(5));
console.log("Factorial of 0 is", factorial(0));
