// Task 6: Reverse a String
function reverseString(str) {
  let reversed = "";
  // Walk from the last character to the first
  for (let i = str.length - 1; i >= 0; i--) {
    reversed += str[i];
  }
  return reversed;
}

console.log(reverseString("hello")); // olleh
