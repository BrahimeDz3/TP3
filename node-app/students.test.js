const { createClient, addStudent, getStudent, averageGrade } = require("./students");

let client;

beforeAll(async () => {
  client = createClient();
  await client.connect();
});

beforeEach(async () => {
  await client.query("TRUNCATE students RESTART IDENTITY");
});

afterAll(async () => {
  await client.end();
});

test("ajouter un étudiant puis le relire", async () => {
  const id = await addStudent(client, "Amel", 15);
  expect(await getStudent(client, id)).toEqual({ name: "Amel", grade: 15 });
});

test("lire un étudiant qui n'existe pas", async () => {
  expect(await getStudent(client, 999)).toBeNull();
});

test("calculer la moyenne", async () => {
  await addStudent(client, "Amel", 10);
  await addStudent(client, "Karim", 14);
  expect(await averageGrade(client)).toBe(12);
});
