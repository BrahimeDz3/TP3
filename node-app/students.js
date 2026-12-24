const { Client } = require("pg");

function createClient() {
  return new Client({
    host: "localhost",
    port: 5432,
    database: "tp",
    user: "postgres",
    password: "postgres",
  });
}

async function addStudent(client, name, grade) {
  const res = await client.query(
    "INSERT INTO students (name, grade) VALUES ($1, $2) RETURNING id",
    [name, grade]
  );
  return res.rows[0].id;
}

async function getStudent(client, id) {
  const res = await client.query("SELECT name, grade FROM students WHERE id = $1", [id]);
  if (res.rows.length === 0) return null;
  // pg renvoie les NUMERIC sous forme de texte : on convertit en nombre
  return { name: res.rows[0].name, grade: Number(res.rows[0].grade) };
}

async function averageGrade(client) {
  const res = await client.query("SELECT AVG(grade) AS average FROM students");
  const { average } = res.rows[0];
  return average === null ? null : Number(average);
}

module.exports = { createClient, addStudent, getStudent, averageGrade };
