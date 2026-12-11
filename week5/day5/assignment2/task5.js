// Task 5: Promise Chaining - Checkout Flow

// Step 1: login - rejects if the username is empty
function login(username) {
  return new Promise(function (resolve, reject) {
    setTimeout(function () {
      if (username === "") {
        reject(new Error("Login failed: username is empty"));
      } else {
        resolve({ id: 1, name: username });
      }
    }, 500);
  });
}

// Step 2: get the cart items of that user
function getCart(user) {
  return new Promise(function (resolve) {
    setTimeout(function () {
      console.log("Getting cart for " + user.name);
      resolve([
        { item: "Pen", price: 20 },
        { item: "Book", price: 350 },
        { item: "Bag", price: 900 }
      ]);
    }, 500);
  });
}

// Step 3: place the order and return a receipt string
function placeOrder(cart) {
  return new Promise(function (resolve) {
    setTimeout(function () {
      let total = 0;
      for (let i = 0; i < cart.length; i++) {
        total = total + cart[i].price;
      }
      resolve("Receipt: " + cart.length + " items, total = Rs." + total);
    }, 500);
  });
}

// The chain: each .then() uses the result of the previous step
function checkout(username) {
  console.log("--- Checkout for: '" + username + "' ---");
  return login(username)
    .then(function (user) {
      console.log("Logged in as " + user.name);
      return getCart(user);
    })
    .then(function (cart) {
      console.log("Cart has " + cart.length + " items");
      return placeOrder(cart);
    })
    .then(function (receipt) {
      console.log(receipt);
    })
    .catch(function (err) {
      // One single catch for the whole chain
      console.log("Error: " + err.message);
    });
}

// Run with a valid username first, then with an empty one.
// With the empty username login rejects, so getCart and placeOrder
// are skipped (their messages are never printed).
checkout("Asha").then(function () {
  return checkout("");
});
