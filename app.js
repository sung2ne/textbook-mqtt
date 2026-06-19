const loginView = document.getElementById("login");
const chatView = document.getElementById("chat");
const loginForm = document.getElementById("login-form");
const loginError = document.getElementById("login-error");
const currentUserLabel = document.getElementById("current-user");

const state = {
  token: null,
  username: null,
  room: "general",
  mqttClient: null,
};

function showLogin() {
  loginView.classList.remove("hidden");
  chatView.classList.add("hidden");
}

function showChat() {
  loginView.classList.add("hidden");
  chatView.classList.remove("hidden");
  currentUserLabel.textContent = state.username;
}

loginForm.addEventListener("submit", async (e) => {
  e.preventDefault();
  loginError.textContent = "";
  const form = new FormData(loginForm);
  const username = form.get("username");
  const password = form.get("password");
  try {
    const res = await fetch("/api/login", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ username, password }),
    });
    if (!res.ok) throw new Error("로그인 실패");
    const data = await res.json();
    state.token = data.token;
    state.username = data.user.username;
    state.mqttConfig = data.mqtt;
    showChat();
    // mqtt 연결은 다음 절에서 붙인다
  } catch (err) {
    loginError.textContent = err.message;
  }
});

showLogin();
