CREATE TABLE locais (
    id serial PRIMARY KEY,
    nome text NOT NULL,
    latitude double precision NOT NULL CHECK (latitude BETWEEN -90 AND 90),
    longitude double precision NOT NULL CHECK (longitude BETWEEN -180 AND 180)
);

CREATE FUNCTION distancia_km(lat1 float8, lon1 float8, lat2 float8, lon2 float8)
RETURNS float8 LANGUAGE sql IMMUTABLE AS $$
  SELECT 2 * 6371.0088 * asin(sqrt(
           sin(radians(lat2 - lat1) / 2) ^ 2 +
           cos(radians(lat1)) * cos(radians(lat2)) * sin(radians(lon2 - lon1) / 2) ^ 2))
$$;

-- Depois de inserir os pontos gerados pelo aplicativo, use uma consulta como esta:
-- SELECT l.nome,
--        round(distancia_km(r.latitude, r.longitude, l.latitude, l.longitude)::numeric, 2) AS km
-- FROM locais l,
--      (SELECT latitude, longitude FROM locais WHERE id = 1) r
-- WHERE l.id <> 1
-- ORDER BY km
-- LIMIT 2;
