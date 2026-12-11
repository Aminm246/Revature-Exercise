// Task 9: Rewrite with async / await

const result = document.getElementById("result");
const loading = document.getElementById("loading");

// Same as Task 7 but using async / await
async function getPostAsync(id) {
  loading.style.display = "block"; // show "Loading..."
  result.textContent = "";

  try {
    const res = await fetch("https://jsonplaceholder.typicode.com/posts/" + id);

    // same res.ok check as Task 7
    if (!res.ok) {
      throw new Error("HTTP error, status " + res.status);
    }

    const post = await res.json();

    const title = document.createElement("h3");
    title.textContent = post.title;
    const body = document.createElement("p");
    body.textContent = post.body;
    result.appendChild(title);
    result.appendChild(body);
  } catch (error) {
    if (error.message.includes("404")) {
      result.textContent = "Post not found (404)";
    } else {
      result.textContent = "Error: " + error.message;
    }
  } finally {
    // runs whether it worked or failed
    loading.style.display = "none";
  }
}

// Loads posts 1, 2 and 3 one after another (sequentially)
async function loadThreePosts() {
  loading.style.display = "block";
  result.textContent = "";

  try {
    for (const id of [1, 2, 3]) {
      // await waits here before the next loop turn starts
      const res = await fetch("https://jsonplaceholder.typicode.com/posts/" + id);
      if (!res.ok) {
        throw new Error("HTTP error, status " + res.status);
      }
      const post = await res.json();

      console.log("Post " + id + ": " + post.title); // print as it arrives
      const p = document.createElement("p");
      p.textContent = "Post " + id + ": " + post.title;
      result.appendChild(p);
    }
  } catch (error) {
    result.textContent = "Error: " + error.message;
  } finally {
    loading.style.display = "none";
  }
}

document.getElementById("getBtn").addEventListener("click", function () {
  getPostAsync(document.getElementById("postId").value);
});
document.getElementById("loadThreeBtn").addEventListener("click", loadThreePosts);
