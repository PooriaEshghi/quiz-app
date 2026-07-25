-- Eseguito solo al primo avvio del volume Postgres (docker compose).
-- Se il volume esiste già, crea il DB a mano:
--   docker exec -it hibproject-pgvector psql -U postgres -c "CREATE DATABASE quizapp;"
CREATE DATABASE quizapp;
