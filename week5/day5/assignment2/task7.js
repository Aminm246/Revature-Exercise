// Task 7: Fetch with Error Handling

function getPost(id) {
  const result = document.getElementById("result");
  result.textContent = "Loading...";

  fetch("https://jsonplaceholder.typicode.com/posts/" + id)
    .then(function (res) {
      // If res.ok is false (404, 500...), throw an error ourselves
      if (!res.ok) {
        throw new Error("HTTP error, status " + res.status);
      }
      return res.json();
    })
    .then(function (post) {
      result.textContent = "";

      const title = document.createElement("h3");
      title.textContent = post.title;

      const body = document.createElement("p");
      body.textContent = post.body;

      result.appendChild(title);
      result.appendChild(body);
    })
    .catch(function (error) {
      if (error.message.includes("404")) {
        result.textContent = "Post not found (404)";
      } else {
        result.textContent = "Error: " + error.message;
      }
      console.log(error.message);
    });
}

document.getElementById("getBtn").addEventListener("click", function () {
  const id = document.getElementById("postId").value;
  getPost(id);
});

// Test with IDs 1 and 50 (found) and 999 (404 Not Found).

/*
  Why does fetch() not reject on a 404?
  fetch() only rejects (goes to .catch) when the request itself fails,
  for example no internet connection or the server cannot be reached.
  A 404 is still a valid HTTP response that the server sent back, so
  the promise resolves normally. That is why we must check res.ok
  (or res.status) ourselves and throw an error if it is false.
*/
