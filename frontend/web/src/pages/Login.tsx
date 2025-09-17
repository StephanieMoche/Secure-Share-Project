//Login page:
//to be edited :)

import React, { useState } from "react";
import api from "../services/api";

export default function Login() {
  const [email, setEmail] = useState("");
  const [pwd, setPwd] = useState("");

  async function handleLogin() {
    // remove these comments
    // Week 2: simple demo - POST to /auth/login
    // Server (Week 3) will return JWT; for now this is a placeholder.
    const res = await api.post("/auth/login", { email, password: pwd }).catch(() => null);
    if (res?.data?.jwt) {
      sessionStorage.setItem("jwt", res.data.jwt);
      alert("Logged in (demo)");
    } else {
      alert("Login demo — no backend JWT yet");
    }
  }

  return (
    <div className="p-6">
      <h2>Login</h2>
      <input placeholder="Email" value={email} onChange={e=>setEmail(e.target.value)} />
      <input placeholder="Password" type="password" value={pwd} onChange={e=>setPwd(e.target.value)} />
      <button onClick={handleLogin}>Login</button>
    </div>
  );
}
