// Task 3: Largest of Three Numbers
const a = 25;
const b = 78;
const c = 43;

let largest;
if (a >= b && a >= c) {
  largest = a;
} else if (b >= a && b >= c) {
  largest = b;
} else {
  largest = c;
}

console.log("The largest number is:", largest);
