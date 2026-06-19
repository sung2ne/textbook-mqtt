import "dotenv/config";
import bcrypt from "bcrypt";
import { pool } from "../db.js";

const users = [
  { username: "alice", password: "alice-pass" },
  { username: "bob",   password: "bob-pass" },
];

for (const u of users) {
  const hash = await bcrypt.hash(u.password, 10);
  await pool.query(
    "INSERT INTO users (username, password_hash) VALUES ($1, $2) ON CONFLICT DO NOTHING",
    [u.username, hash],
  );
}
console.log("seeded");
process.exit(0);
