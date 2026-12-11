// Task 4: Create a Promise - Check Stock

const stock = { pen: 10, book: 3, bag: 0 };

function checkStock(item, qty) {
  return new Promise(function (resolve, reject) {
    // setTimeout simulates a 1 second delay
    setTimeout(function () {
      if (stock[item] >= qty) {
        resolve(qty + " " + item + "(s) available");
      } else {
        reject(new Error("Out of stock: " + item));
      }
    }, 1000);
  });
}

console.log("Checking stock...");

// Call 1: enough stock -> resolved
checkStock("pen", 2)
  .then(function (msg) { console.log("Call 1:", msg); })
  .catch(function (err) { console.log("Call 1:", err.message); })
  .finally(function () { console.log("Stock check complete"); });

// Call 2: only 3 books in stock -> rejected
checkStock("book", 5)
  .then(function (msg) { console.log("Call 2:", msg); })
  .catch(function (err) { console.log("Call 2:", err.message); })
  .finally(function () { console.log("Stock check complete"); });

// Call 3: bag stock is 0 -> rejected
checkStock("bag", 1)
  .then(function (msg) { console.log("Call 3:", msg); })
  .catch(function (err) { console.log("Call 3:", err.message); })
  .finally(function () { console.log("Stock check complete"); });

/*
  Order of the output:
  1. "Checking stock..." appears first. JavaScript does not wait for the
     timers; it runs the synchronous code line by line and only continues
     with the promises after the 1 second delay.
  2. After about 1 second the three timers fire (in the order they were
     created). For each call, .then() or .catch() runs first and then
     .finally() runs, because finally always runs last.
*/
