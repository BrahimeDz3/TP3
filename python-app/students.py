"""Gestion des étudiants dans une table PostgreSQL."""
import psycopg2


def connect():
    """Ouvre une connexion à la base tp."""
    return psycopg2.connect(
        host="localhost", dbname="tp", user="postgres", password="postgres"
    )


def add_student(conn, name, grade):
    """Ajoute un étudiant et retourne son id."""
    with conn.cursor() as cur:
        cur.execute(
            "INSERT INTO students (name, grade) VALUES (%s, %s) RETURNING id",
            (name, grade),
        )
        student_id = cur.fetchone()[0]
    conn.commit()
    return student_id


def get_student(conn, student_id):
    """Retourne (nom, note), ou None si l'étudiant n'existe pas."""
    with conn.cursor() as cur:
        cur.execute("SELECT name, grade FROM students WHERE id = %s", (student_id,))
        row = cur.fetchone()
    if row is None:
        return None
    return row[0], float(row[1])


def average_grade(conn):
    """Retourne la moyenne des notes, ou None si la table est vide."""
    with conn.cursor() as cur:
        cur.execute("SELECT AVG(grade) FROM students")
        average = cur.fetchone()[0]
    if average is None:
        return None
    return float(average)
