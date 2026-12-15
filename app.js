(() => {
  "use strict";
  const $ = (id) => document.getElementById(id);
  const form = $("authForm");
  const submit = $("authSubmit");
  const message = $("formMessage");
  const panel = $("accountPanel");
  const tabs = [...document.querySelectorAll(".auth-tab")];
  const confirmWrap = $("confirmWrap");
  let mode = "signup";
  let client = null;
  let pendingConfirmationEmail = "";

  function say(text, kind = "info") {
    if (!message) return;
    message.textContent = text;
    message.dataset.state = kind;
    message.style.color = kind === "error" ? "#ff9b83" : kind === "success" ? "#79dca5" : "";
  }
  function setMode(next) {
    mode = next;
    tabs.forEach(tab => tab.classList.toggle("active", tab.dataset.tab === mode));
    if (confirmWrap) confirmWrap.hidden = mode !== "signup";
    $("password").autocomplete = mode === "signup" ? "new-password" : "current-password";
    $("password").placeholder = mode === "signup" ? "At least 12 characters" : "Your password";
    $("confirmPassword").required = mode === "signup";
    submit.innerHTML = mode === "signup" ? 'Create account <span>↗</span>' : 'Sign in <span>↗</span>';
    say(mode === "signup" ? "Create your KVAS Account below." : "Sign in with your KVAS Account.");
  }
  tabs.forEach(tab => tab.addEventListener("click", () => setMode(tab.dataset.tab)));

  const nav = $("nav"), menu = $("menuToggle");
  menu?.addEventListener("click", () => nav?.classList.toggle("open"));
  nav?.querySelectorAll("a").forEach(a => a.addEventListener("click", () => nav.classList.remove("open")));

  try {
    if (window.supabase?.createClient && window.KVAS_SUPABASE_URL && window.KVAS_SUPABASE_PUBLISHABLE_KEY) {
      client = window.supabase.createClient(window.KVAS_SUPABASE_URL, window.KVAS_SUPABASE_PUBLISHABLE_KEY, {
        auth: { autoRefreshToken: true, persistSession: true, detectSessionInUrl: true }
      });
    }
  } catch (error) {
    console.error("KVAS Supabase initialization failed", error);
  }
  if (!client) say("Account connection could not load. Check your connection and reload the page.", "error");

  let cachedStoreItems = [];
  let activeStoreFilter = "all";
  function showClientWorkspace(user) {
    document.querySelectorAll(".hero-account,.account-section,.ticker,.section,.management-band,.footer").forEach(el => el.hidden = true);
    if (nav) nav.hidden = true;
    $("clientDashboard").hidden = false;
    $("sidebarEmail").textContent = user.email || "KVAS User";
    $("dashboardEmail").textContent = user.email || "—";
    $("settingsEmail").textContent = user.email || "—";
  }
  function showPublicSite() {
    document.querySelectorAll(".hero-account,.account-section,.ticker,.section,.management-band,.footer").forEach(el => el.hidden = false);
    $("clientDashboard").hidden = true;
    if (nav) nav.hidden = false;
  }
  function switchView(view) {
    const titles = {dashboard:"Welcome back.",store:"KVAS Store",inventory:"Your inventory",licenses:"Your licenses",devices:"Your devices",downloads:"Downloads",settings:"Account settings"};
    document.querySelectorAll(".client-nav-item[data-view]").forEach(b => b.classList.toggle("active", b.dataset.view === view));
    document.querySelectorAll(".client-view").forEach(p => p.classList.toggle("active", p.dataset.panel === view));
    $("viewTitle").textContent = titles[view] || "KVAS Client";
    $("viewCrumb").textContent = String(view).toUpperCase();
  }
  document.querySelectorAll(".client-nav-item[data-view]").forEach(b => b.addEventListener("click", () => switchView(b.dataset.view)));
  document.querySelectorAll("[data-go]").forEach(b => b.addEventListener("click", () => switchView(b.dataset.go)));
  document.querySelectorAll(".store-filter").forEach(b => b.addEventListener("click", () => { activeStoreFilter=b.dataset.filter; document.querySelectorAll(".store-filter").forEach(x=>x.classList.toggle("active",x===b)); renderStoreCatalog(); }));
  function renderStoreCatalog() {
    const root=$("storeCatalog"); if(!root)return; root.replaceChildren();
    const builtins=[{item_type:"license",title:"KVAS Android Edition",description:"Mobile License for the Android client."},{item_type:"license",title:"KVAS PC Client",description:"PC License for the desktop client."},{item_type:"license",title:"KVAS Core",description:"Core License for KVAS Core."}];
    const all=[...builtins,...cachedStoreItems];
    const shown=all.filter(x=>activeStoreFilter==="all"||x.item_type===activeStoreFilter);
    if(!shown.length){const e=document.createElement("div");e.className="catalog-empty";e.textContent="No published items in this category yet.";root.append(e);return;}
    shown.forEach(x=>{const c=document.createElement("article");c.className="catalog-card";const t=document.createElement("span");t.className="catalog-type";t.textContent=String(x.item_type||"item").toUpperCase();const h=document.createElement("h3");h.textContent=x.title||"KVAS item";const p=document.createElement("p");p.textContent=x.description||"Community content for KVAS Client.";const price=document.createElement("div");price.className="catalog-price";price.textContent=x.price_minor==null?"Coming soon":(Number(x.price_minor)/100).toFixed(2)+" "+(x.currency||"USD");const b=document.createElement("button");b.className="catalog-buy";b.disabled=true;b.textContent="Purchases not enabled yet";c.append(t,h,p,price,b);root.append(c);});
  }
  function renderDataRows(id,rows,empty) {const root=$(id);if(!root)return;root.replaceChildren();if(!rows.length){const p=document.createElement("p");p.className="muted-line";p.textContent=empty;root.append(p);return;}rows.forEach(x=>{const r=document.createElement("div");r.className="data-row";const l=document.createElement("div");const b=document.createElement("b");b.textContent=x.title;const s=document.createElement("small");s.textContent=x.detail;l.append(b,s);const tag=document.createElement("span");tag.className="data-badge";tag.textContent=x.badge;r.append(l,tag);root.append(r);});}
  async function doSignOut(){const {error}=await client.auth.signOut();if(error)say(error.message,"error");}
  $("dashboardSignOut")?.addEventListener("click",doSignOut); $("settingsSignOut")?.addEventListener("click",doSignOut);
  async function renderAccount(user) {
    showClientWorkspace(user);
    form.hidden = true;
    document.querySelector(".auth-tabs")?.setAttribute("hidden", "");
    document.querySelector(".auth-legal")?.setAttribute("hidden", "");
    panel.hidden = false;
    panel.replaceChildren();
    const heading = document.createElement("h3");
    heading.textContent = "Your KVAS Account";
    const email = document.createElement("p");
    email.textContent = user.email || "Signed in";
    email.style.color = "#a49c95";
    const status = document.createElement("p");
    status.textContent = "Loading account information…";
    status.style.color = "#a49c95";
    const list = document.createElement("div");
    const signOut = document.createElement("button");
    signOut.type = "button";
    signOut.className = "btn btn-quiet";
    signOut.textContent = "Sign out";
    signOut.style.marginTop = "18px";
    signOut.addEventListener("click", async () => {
      signOut.disabled = true;
      const { error } = await client.auth.signOut();
      if (error) { say(error.message, "error"); signOut.disabled = false; }
    });
    panel.append(heading, email, status, list, signOut);

    try {
      const [licenseResult, purchaseResult, deviceResult, inventoryResult, storeResult] = await Promise.all([
        client.functions.invoke("kvas-license", { body: { action: "list" } }),
        client.from("kvas_purchases").select("id", { count: "exact", head: true }),
        client.from("kvas_devices").select("id", { count: "exact", head: true }).is("revoked_at", null),
        client.from("kvas_inventory").select("id", { count: "exact", head: true }),
        client.from("kvas_store_items").select("id,title,description,item_type,price_minor,currency").eq("is_published", true)
      ]);
      const licenses = licenseResult.data?.licenses || licenseResult.data?.data?.licenses || [];
      cachedStoreItems = storeResult.error ? [] : (storeResult.data || []);
      $("statLicenses").textContent = licenseResult.error ? "—" : String(licenses.length);
      $("statPurchases").textContent = purchaseResult.error ? "—" : String(purchaseResult.count ?? 0);
      $("statDevices").textContent = deviceResult.error ? "—" : String(deviceResult.count ?? 0);
      $("statInventory").textContent = inventoryResult.error ? "—" : String(inventoryResult.count ?? 0);
      renderStoreCatalog();
      renderDataRows("licenseList",licenses.map(x=>({title:String(x.product_code||"KVAS").toUpperCase(),detail:"License key · "+String(x.key_prefix||"••••••"),badge:String(x.status||"active").toUpperCase()})),"No licenses are linked to this account yet.");
      const {data:devices}=await client.from("kvas_devices").select("device_label,product_code,created_at,revoked_at");
      renderDataRows("deviceList",(devices||[]).map(x=>({title:x.device_label||"Registered device",detail:String(x.product_code||"KVAS").toUpperCase()+" · "+new Date(x.created_at).toLocaleDateString(),badge:x.revoked_at?"REVOKED":"CONNECTED"})),"No devices are linked to this account yet.");
      const {data:inventory}=await client.from("kvas_inventory").select("acquired_at,kvas_store_items(title,item_type)");
      renderDataRows("inventoryList",(inventory||[]).map(x=>({title:x.kvas_store_items?.title||"KVAS item",detail:String(x.kvas_store_items?.item_type||"ITEM").toUpperCase(),badge:"OWNED"})),"Your inventory is empty. Explore the KVAS Store.");
      status.textContent = "Your KVAS account is active.";
      if (licenses.length) {
        const title = document.createElement("h4");
        title.textContent = "Your licenses";
        list.append(title);
        licenses.forEach(license => {
          const row = document.createElement("div");
          row.style.cssText = "display:flex;justify-content:space-between;gap:12px;flex-wrap:wrap;padding:12px 0;border-top:1px solid #302d2a;font-size:12px";
          const product = document.createElement("b");
          product.textContent = String(license.product_code || "KVAS").toUpperCase();
          const state = document.createElement("span");
          state.textContent = String(license.status || "active").toUpperCase();
          state.style.color = "#ff9a54";
          row.append(product, state);
          list.append(row);
        });
      } else {
        const empty = document.createElement("p");
        empty.textContent = "No licenses are linked to this account yet.";
        empty.style.color = "#8c8178";
        list.append(empty);
      }
      if (licenseResult.error || purchaseResult.error || deviceResult.error) {
        const note = document.createElement("p");
        note.textContent = "Some account data is not available yet. Your sign-in is active.";
        note.style.color = "#ffb18a";
        list.append(note);
      }
    } catch (error) {
      status.textContent = "You are signed in, but account details could not be loaded.";
      console.error("KVAS account data load failed", error);
    }
    say("You are signed in.", "success");
  }

  form?.addEventListener("submit", async event => {
    event.preventDefault();
    if (!client) return say("Account service is unavailable. Please reload and try again.", "error");
    const email = $("email").value.trim();
    const password = $("password").value;
    if (password.length < 12) return say("Password must contain at least 12 characters.", "error");
    if (mode === "signup" && password !== $("confirmPassword").value) return say("The passwords do not match.", "error");
    submit.disabled = true;
    submit.textContent = mode === "signup" ? "Creating account…" : "Signing in…";
    say("");
    try {
      if (mode === "signup") {
        const { data, error } = await client.auth.signUp({
          email, password,
          options: { emailRedirectTo: window.location.origin + window.location.pathname + "#account" }
        });
        if (error) throw error;
        if (data.session && data.user) {
          await renderAccount(data.user);
        } else {
          pendingConfirmationEmail = email;
          $("resendConfirmation").hidden = false;
          say("Registration request accepted. Check your inbox and spam folder. If no email arrives, the project email provider needs SMTP setup.", "success");
          form.reset();
        }
      } else {
        const { data, error } = await client.auth.signInWithPassword({ email, password });
        if (error) throw error;
        pendingConfirmationEmail = "";
        $("resendConfirmation").hidden = true;
        await renderAccount(data.user);
      }
    } catch (error) {
      console.error("KVAS authentication error", error);
      say(error.message || "Authentication failed. Please try again.", "error");
    } finally {
      submit.disabled = false;
      submit.innerHTML = mode === "signup" ? 'Create account <span>↗</span>' : 'Sign in <span>↗</span>';
    }
  });

  $("resendConfirmation")?.addEventListener("click", async () => {
    if (!client || !pendingConfirmationEmail) return;
    const button = $("resendConfirmation");
    button.disabled = true;
    try {
      const { error } = await client.auth.resend({ type: "signup", email: pendingConfirmationEmail });
      if (error) throw error;
      say("If the account is still awaiting confirmation, a new email request has been sent. Check spam as well.", "success");
    } catch (error) {
      say(error.message || "Could not resend the confirmation email.", "error");
    } finally {
      button.disabled = false;
    }
  });

  $("forgotPassword")?.addEventListener("click", async () => {
    if (!client) return say("Account service is unavailable.", "error");
    const email = $("email").value.trim();
    if (!email) return say("Enter your email address first.", "error");
    const button = $("forgotPassword");
    button.disabled = true;
    try {
      const { error } = await client.auth.resetPasswordForEmail(email, {
        redirectTo: window.location.origin + window.location.pathname + "#account"
      });
      if (error) throw error;
      say("If the address is registered, a password reset email has been sent.", "success");
    } catch (error) {
      say(error.message || "Could not send the reset email.", "error");
    } finally {
      button.disabled = false;
    }
  });

  if (client) {
    client.auth.getSession().then(({ data, error }) => {
      if (error) return say(error.message, "error");
      if (data.session?.user) renderAccount(data.session.user);
    }).catch(error => say(error.message || "Could not restore your session.", "error"));

    client.auth.onAuthStateChange((event, session) => {
      if (event === "SIGNED_IN" && session?.user && form && !form.hidden) renderAccount(session.user);
      if (event === "SIGNED_OUT") {
        showPublicSite();
        panel.hidden = true;
        panel.replaceChildren();
        form.hidden = false;
        document.querySelector(".auth-tabs")?.removeAttribute("hidden");
        document.querySelector(".auth-legal")?.removeAttribute("hidden");
        setMode("signin");
        say("You have signed out.", "success");
      }
      if (event === "PASSWORD_RECOVERY") {
        const next = window.prompt("Enter a new password with at least 12 characters:");
        if (!next || next.length < 12) return say("Password was not changed. Use at least 12 characters.", "error");
        client.auth.updateUser({ password: next }).then(({ error }) => {
          say(error ? error.message : "Your password has been updated.", error ? "error" : "success");
        });
      }
    });
  }
  setMode("signup");
})();