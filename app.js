const nav = document.getElementById("nav");
const menuToggle = document.getElementById("menuToggle");
menuToggle?.addEventListener("click", () => nav.classList.toggle("open"));
nav?.querySelectorAll("a").forEach(link => link.addEventListener("click", () => nav.classList.remove("open")));

let authMode = "signin";
const tabs = document.querySelectorAll(".auth-tab");
const submit = document.getElementById("authSubmit");
const message = document.getElementById("formMessage");
const form = document.getElementById("authForm");
const supabaseReady = Boolean(window.supabase?.createClient && window.KVAS_SUPABASE_URL && window.KVAS_SUPABASE_PUBLISHABLE_KEY);
const supabase = supabaseReady
  ? window.supabase.createClient(window.KVAS_SUPABASE_URL, window.KVAS_SUPABASE_PUBLISHABLE_KEY, {
      auth: { autoRefreshToken: true, persistSession: true, detectSessionInUrl: true }
    })
  : null;

function setMessage(text, isError = false) {
  if (!message) return;
  message.textContent = text;
  message.dataset.state = isError ? "error" : "normal";
}

tabs.forEach(tab => tab.addEventListener("click", () => {
  authMode = tab.dataset.tab;
  tabs.forEach(item => item.classList.toggle("active", item === tab));
  submit.innerHTML = authMode === "signin" ? 'Sign in <span>↗</span>' : 'Create account <span>↗</span>';
  setMessage(authMode === "signup" ? "Use a unique password with at least 12 characters." : "");
}));

function addAccountPanel(user) {
  let panel = document.getElementById("kvasAccountPanel");
  if (!panel) {
    panel = document.createElement("section");
    panel.id = "kvasAccountPanel";
    panel.className = "auth-card";
    panel.style.marginTop = "18px";
    form?.parentElement?.appendChild(panel);
  }
  panel.replaceChildren();
  const heading = document.createElement("h3");
  heading.textContent = "KVAS Account";
  const email = document.createElement("p");
  email.textContent = user.email || "Signed in";
  const status = document.createElement("p");
  status.textContent = "Loading account information…";
  const signOut = document.createElement("button");
  signOut.className = "btn btn-quiet";
  signOut.type = "button";
  signOut.textContent = "Sign out";
  signOut.addEventListener("click", async () => {
    const { error } = await supabase.auth.signOut();
    if (error) setMessage(error.message, true);
    else { panel.remove(); form.hidden = false; setMessage("Signed out."); }
  });
  panel.append(heading, email, status, signOut);
  form.hidden = true;

  (async () => {
    const [licenseResult, purchases, devices] = await Promise.all([
      supabase.functions.invoke("kvas-license", { body: { action: "list" } }),
      supabase.from("kvas_purchases").select("product_code,status,amount_minor,currency,created_at").order("created_at", { ascending: false }),
      supabase.from("kvas_devices").select("device_label,product_code,last_seen_at,revoked_at").is("revoked_at", null)
    ]);
    const licenses = licenseResult.data?.licenses || [];
    const summary = document.createElement("p");
    summary.textContent = "Licenses: " + (licenseResult.error ? "—" : String(licenses.length)) +
      " · Purchases: " + (purchases.error ? "—" : String(purchases.data?.length ?? 0)) +
      " · Devices: " + (devices.error ? "—" : String(devices.data?.length ?? 0));
    status.replaceWith(summary);
    for (const license of licenses) {
      const row = document.createElement("div");
      row.style.cssText = "display:flex;flex-wrap:wrap;gap:8px;align-items:center;margin:10px 0;padding:10px;border:1px solid rgba(255,255,255,.12);border-radius:10px";
      const label = document.createElement("span");
      label.textContent = license.product_code.toUpperCase() + " · " + license.status.toUpperCase();
      const key = document.createElement("code");
      key.textContent = license.key || (license.key_prefix + "••••");
      row.append(label, key);
      if (license.key) {
        const copy = document.createElement("button");
        copy.type = "button";
        copy.className = "text-link";
        copy.textContent = "Copy key";
        copy.addEventListener("click", async () => {
          try { await navigator.clipboard.writeText(license.key); copy.textContent = "Copied"; }
          catch { copy.textContent = "Copy unavailable"; }
        });
        row.append(copy);
      }
      panel.insertBefore(row, signOut);
    }
    if (licenseResult.error || purchases.error || devices.error) {
      const note = document.createElement("p");
      note.textContent = "Some account sections are not available yet. Your sign-in is active.";
      panel.insertBefore(note, signOut);
    }
  })();
}

form?.addEventListener("submit", async event => {
  event.preventDefault();
  if (!supabase) {
    setMessage("Account service is not configured. Please try again later.", true);
    return;
  }
  const email = document.getElementById("email").value.trim();
  const password = document.getElementById("password").value;
  if (password.length < 12) {
    setMessage("Use a password with at least 12 characters.", true);
    return;
  }
  submit.disabled = true;
  submit.textContent = "Please wait…";
  try {
    if (authMode === "signup") {
      const { data, error } = await supabase.auth.signUp({
        email, password,
        options: { emailRedirectTo: window.location.origin + window.location.pathname + "#account" }
      });
      if (error) throw error;
      if (data.session && data.user) {
        setMessage("Account created successfully.");
        addAccountPanel(data.user);
      } else {
        setMessage("Registration started. Check your email and confirm your address before signing in.");
      }
    } else {
      const { data, error } = await supabase.auth.signInWithPassword({ email, password });
      if (error) throw error;
      setMessage("Signed in successfully.");
      if (data.user) addAccountPanel(data.user);
    }
  } catch (error) {
    setMessage(error.message || "Authentication failed.", true);
  } finally {
    submit.disabled = false;
    submit.innerHTML = authMode === "signin" ? 'Sign in <span>↗</span>' : 'Create account <span>↗</span>';
  }
});

const resetButton = document.createElement("button");
resetButton.type = "button";
resetButton.className = "text-link";
resetButton.textContent = "Forgot password?";
resetButton.style.marginTop = "12px";
resetButton.addEventListener("click", async () => {
  if (!supabase) return setMessage("Account service is not configured.", true);
  const email = document.getElementById("email").value.trim();
  if (!email) return setMessage("Enter your email address first.", true);
  const { error } = await supabase.auth.resetPasswordForEmail(email, {
    redirectTo: window.location.origin + window.location.pathname + "#account"
  });
  setMessage(error ? error.message : "If the address exists, a password reset email has been sent.", Boolean(error));
});
form?.appendChild(resetButton);

if (supabase) {
  supabase.auth.getSession().then(({ data, error }) => {
    if (error) setMessage("Could not restore your session.", true);
    if (data.session?.user) addAccountPanel(data.session.user);
  });
  supabase.auth.onAuthStateChange((event, session) => {
    if (event === "SIGNED_OUT") {
      document.getElementById("kvasAccountPanel")?.remove();
      if (form) form.hidden = false;
    }
  });
} else {
  setMessage("Account services are temporarily unavailable.", true);
}
