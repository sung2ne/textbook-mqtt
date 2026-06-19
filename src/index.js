import "dotenv/config";
import express from "express";
import bcrypt from "bcrypt";
import { pool } from "./db.js";
import { signToken, requireAuth } from "./auth.js";

const app = express();
app.use(express.json());

app.post("/api/login", async (req, res) => {
  const { username, password } = req.body || {};
  if (!username || !password) {
    return res.status(400).json({ error: "missing fields" });
  }
  const { rows } = await pool.query(
    "SELECT username, password_hash FROM users WHERE username = $1",
    [username],
  );
  if (rows.length === 0) return res.status(401).json({ error: "invalid" });
  const ok = await bcrypt.compare(password, rows[0].password_hash);
  if (!ok) return res.status(401).json({ error: "invalid" });

  const token = signToken({ sub: rows[0].username });
  res.json({
    token,
    user: { username: rows[0].username },
    mqtt: {
      url: process.env.PUBLIC_MQTT_URL || "wss://localhost/mqtt",
      username: rows[0].username,
      password: password,
    },
  });
});

app.get("/api/me", requireAuth, (req, res) => {
  res.json({ username: req.user.sub });
});

const port = Number(process.env.PORT || 4000);
app.listen(port, () => console.log(`backend listening on ${port}`));
