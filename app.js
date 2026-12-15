const nav = document.getElementById("nav");
const menuToggle = document.getElementById("menuToggle");
menuToggle?.addEventListener("click", () => nav.classList.toggle("open"));
nav?.querySelectorAll("a").forEach(link => link.addEventListener("click", () => nav.classList.remove("open")));

let authMode = "signin";
const tabs = document.querySelectorAll(".auth-tab");
const submit = document.getElementById("authSubmit");
const message = document.getElementById("formMessage");
tabs.forEach(tab => tab.addEventListener("click", () => {
  authMode = tab.dataset.tab;
  tabs.forEach(item => item.classList.toggle("active", item === tab));
  submit.innerHTML = authMode === "signin" ? 'Sign in <span>↗</span>' : 'Create account <span>↗</span>';
  message.textContent = window.KVAS_API_BASE ? "" : "Account services are not connected yet.";
}));

document.getElementById("authForm")?.addEventListener("submit", async event => {
  event.preventDefault();
  const apiBase = (window.KVAS_API_BASE || "").replace(/\/$/, "");
  if (!apiBase) {
    message.textContent = "KVAS Account is not active yet. The production API has not been configured.";
    return;
  }
  const email = document.getElementById("email").value.trim();
  const password = document.getElementById("password").value;
  submit.disabled = true;
  submit.textContent = "Please wait…";
  try {
    const response = await fetch(apiBase + (authMode === "signin" ? "/api/v1/auth/login" : "/api/v1/auth/register"), {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ email, password })
    });
    const data = await response.json();
    if (!response.ok) throw new Error(data.error || data.message || "Request failed");
    message.textContent = authMode === "signin" ? "Signed in. Account connection received." : "Account created. Check your email if confirmation is required.";
  } catch (error) {
    message.textContent = error.message || "Could not connect to KVAS API.";
  } finally {
    submit.disabled = false;
    submit.innerHTML = authMode === "signin" ? 'Sign in <span>↗</span>' : 'Create account <span>↗</span>';
  }
});
