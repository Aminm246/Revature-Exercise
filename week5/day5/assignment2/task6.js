// Task 6: Fetch GET - User Directory

function loadUsers() {
  const result = document.getElementById("result");
  result.textContent = "Loading..."; // shown while waiting

  fetch("https://jsonplaceholder.typicode.com/users")
    .then(function (response) {
      // check that the request really succeeded
      if (!response.ok) {
        throw new Error("HTTP error, status " + response.status);
      }
      return response.json(); // convert the response body to JS data
    })
    .then(function (users) {
      result.textContent = ""; // remove "Loading..."

      users.forEach(function (user) {
        // build a card using createElement and textContent (not innerHTML)
        const card = document.createElement("div");
        card.className = "card";

        const name = document.createElement("h3");
        name.textContent = user.name;

        const email = document.createElement("p");
        email.textContent = "Email: " + user.email;

        const city = document.createElement("p");
        city.textContent = "City: " + user.address.city;

        card.appendChild(name);
        card.appendChild(email);
        card.appendChild(city);
        result.appendChild(card);
      });
    })
    .catch(function (error) {
      result.textContent = "Something went wrong: " + error.message;
    });
}

document.getElementById("loadBtn").addEventListener("click", loadUsers);
