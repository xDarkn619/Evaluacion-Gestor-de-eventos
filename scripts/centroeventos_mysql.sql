

DROP DATABASE IF EXISTS centroeventos;
CREATE DATABASE centroeventos CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE centroeventos;

CREATE TABLE tipo_evento (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_evento PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_evento_descripcion UNIQUE (descripcion)
);

CREATE TABLE espacio (
    id_espacio   INT          NOT NULL,
    nombre       VARCHAR(40)  NOT NULL,
    recargo      INT          NOT NULL,
    CONSTRAINT pk_espacio PRIMARY KEY (id_espacio),
    CONSTRAINT uq_espacio_nombre UNIQUE (nombre),
    CONSTRAINT ck_espacio_recargo CHECK (recargo >= 0)
);

CREATE TABLE evento (
    id            INT           NOT NULL AUTO_INCREMENT,
    id_tipo       INT           NOT NULL,
    cliente       VARCHAR(100)  NOT NULL,
    fecha         DATE          NOT NULL,
    hora_inicio   TIME          NOT NULL,
    hora_fin      TIME          NOT NULL,
    invitados     INT           NOT NULL,
    incluye_dj    BOOLEAN       NULL,
    CONSTRAINT pk_evento PRIMARY KEY (id),
    CONSTRAINT fk_evento_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_evento (id_tipo),
    CONSTRAINT ck_evento_invitados CHECK (invitados > 0),
    CONSTRAINT ck_evento_horario CHECK (hora_fin <> hora_inicio)
);

CREATE TABLE evento_espacio (
    id_evento    INT NOT NULL,
    id_espacio   INT NOT NULL,
    CONSTRAINT pk_evento_espacio PRIMARY KEY (id_evento, id_espacio),
    CONSTRAINT fk_evento_espacio_evento FOREIGN KEY (id_evento)
        REFERENCES evento (id) ON DELETE CASCADE,
    CONSTRAINT fk_evento_espacio_espacio FOREIGN KEY (id_espacio)
        REFERENCES espacio (id_espacio)
);

INSERT INTO tipo_evento (id_tipo, descripcion) VALUES (1, 'Matrimonio');
INSERT INTO tipo_evento (id_tipo, descripcion) VALUES (2, 'Fiesta Comercial');

INSERT INTO espacio (id_espacio, nombre, recargo) VALUES (1, 'Salón', 0);
INSERT INTO espacio (id_espacio, nombre, recargo) VALUES (2, 'La Pirca', 250000);
INSERT INTO espacio (id_espacio, nombre, recargo) VALUES (3, 'Terraza Este', 300000);
