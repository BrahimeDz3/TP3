<?php

declare(strict_types=1);

class Students
{
    public function __construct(private PDO $pdo)
    {
    }

    public static function connect(): PDO
    {
        return new PDO('pgsql:host=localhost;port=5432;dbname=tp', 'postgres', 'postgres', [
            PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
        ]);
    }

    public function add(string $name, float $grade): int
    {
        $st = $this->pdo->prepare('INSERT INTO students (name, grade) VALUES (?, ?) RETURNING id');
        $st->execute([$name, $grade]);

        return (int) $st->fetchColumn();
    }

    public function get(int $id): ?array
    {
        $st = $this->pdo->prepare('SELECT name, grade FROM students WHERE id = ?');
        $st->execute([$id]);
        $row = $st->fetch(PDO::FETCH_ASSOC);

        return $row === false ? null : ['name' => $row['name'], 'grade' => (float) $row['grade']];
    }

    public function average(): ?float
    {
        $average = $this->pdo->query('SELECT AVG(grade) FROM students')->fetchColumn();

        return $average === null ? null : (float) $average;
    }
}
