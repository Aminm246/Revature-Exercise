// Task 2: Valid or Invalid JSON?

function isValidJSON(text) {
  try {
    JSON.parse(text); // throws an error if the text is not valid JSON
    return true;
  } catch (error) {
    console.log("Error message:", error.message);
    return false;
  }
}

// Test 1: valid
console.log(isValidJSON('{"name": "Asha", "age": 25}')); // true

// Test 2: invalid
// Rule broken: strings and keys must use DOUBLE quotes, not single quotes.
console.log(isValidJSON("{'name': 'Asha'}")); // false

// Test 3: invalid
// Rule broken: no trailing comma is allowed after the last property.
console.log(isValidJSON('{"name": "Asha", "age": 25,}')); // false

// Test 4: valid (a JSON array is also valid JSON)
console.log(isValidJSON('[1, 2, 3]')); // true

// Test 5: invalid
// Rule broken: keys must be written as strings in double quotes ("name").
console.log(isValidJSON('{name: "Asha"}')); // false
