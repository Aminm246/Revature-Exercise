// Task 4: Grade Calculator
const marks = 82;
let grade;

if (marks < 0 || marks > 100) {
  grade = "Invalid marks";
} else if (marks >= 90) {
  grade = "A";
} else if (marks >= 75) {
  grade = "B";
} else if (marks >= 50) {
  grade = "C";
} else {
  grade = "Fail";
}

console.log("Marks: " + marks + " -> Grade: " + grade);
