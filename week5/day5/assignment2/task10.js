// Task 10: Parallel Requests with Promise.all - User Dashboard

const base = "https://jsonplaceholder.typicode.com";

// small helper: fetch a URL, check res.ok and return the JSON
async function getJSON(url) {
  const res = await fetch(url);
  if (!res.ok) {
    throw new Error("HTTP error " + res.status + " for " + url);
  }
  return res.json();
}

async function showDashboard() {
  const result = document.getElementById("result");
  const id = document.getElementById("userId").value;
  result.textContent = "Loading...";

  try {
    // All three requests start at the same time
    console.time("Promise.all");
    const results = await Promise.all([
      getJSON(base + "/users/" + id),
      getJSON(base + "/posts?userId=" + id),
      getJSON(base + "/todos?userId=" + id)
    ]);
    console.timeEnd("Promise.all");

    const user = results[0];
    const posts = results[1];
    const todos = results[2];

    // Same three requests, one after the other, for comparison
    console.time("Sequential");
    await getJSON(base + "/users/" + id);
    await getJSON(base + "/posts?userId=" + id);
    await getJSON(base + "/todos?userId=" + id);
    console.timeEnd("Sequential");

    // Count completed todos using filter()
    const done = todos.filter(function (t) { return t.completed; }).length;

    // Show everything on the page
    result.textContent = "";

    const h = document.createElement("h2");
    h.textContent = user.name + " (" + user.company.name + ")";
    result.appendChild(h);

    const postInfo = document.createElement("p");
    postInfo.textContent = "Number of posts: " + posts.length;
    result.appendChild(postInfo);

    const list = document.createElement("ul");
    for (let i = 0; i < 3; i++) {
      const li = document.createElement("li");
      li.textContent = posts[i].title;
      list.appendChild(li);
    }
    result.appendChild(list);

    const todoInfo = document.createElement("p");
    todoInfo.textContent = "Todos: " + done + " of " + todos.length + " completed";
    result.appendChild(todoInfo);
  } catch (error) {
    // runs if ANY of the requests fails
    result.textContent = "Could not load dashboard: " + error.message;
  }
}

document.getElementById("showBtn").addEventListener("click", showDashboard);

/*
  Timing result (see the console):
  Promise.all was clearly faster than the three sequential awaits
  (roughly one third of the time in my runs). With Promise.all the three
  requests travel at the same time, so the total time is about the
  slowest single request. With sequential awaits each request waits for
  the previous one, so the times add up.
*/
