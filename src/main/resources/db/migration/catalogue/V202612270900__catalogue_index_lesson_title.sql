-- Index demandé par CAT-04 sur le titre des leçons.
-- Il sert au tri et à la recherche par début de titre, pas à un LIKE '%mot%'.
CREATE INDEX idx_lesson_title ON lesson (title);
