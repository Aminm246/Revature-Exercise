// Task 9: Student Object
const student = {
  name: "Aman",
  rollNo: 101,
  marks: [78, 85, 92], // marks of 3 subjects

  // Method that returns the average of the marks
  getAverage: function () {
    let total = 0;
    for (const m of this.marks) {
      total += m;
    }
    return total / this.marks.length;
  }
};

console.log("Name:", student.name);
console.log("Roll No:", student.rollNo);
console.log("Marks:", student.marks);
console.log("Average:", student.getAverage().toFixed(2));
