USE fourthdelivery;

CREATE TABLE IF NOT EXISTS mensaje (
    id_mensaje     INT AUTO_INCREMENT PRIMARY KEY,
    tipo_mensaje   ENUM('TEXTO','IMAGEN','VIDEO','AUDIO','DOCUMENTO','MIXTO') NOT NULL,
    fecha_envio    DATE NOT NULL,
    asunto         VARCHAR(200) NOT NULL,
    contenido      TEXT NOT NULL,
    estado         ENUM('ENVIADO','RECIBIDO','LEIDO','ARCHIVADO') NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detalle (
    id_detalle_mensaje INT AUTO_INCREMENT PRIMARY KEY,
    id_mensaje         INT NOT NULL UNIQUE,
    tipo_prioridad     ENUM('BAJA','MEDIA','ALTA','URGENTE','CRITICA') NOT NULL,
    fecha_lectura      DATE NULL,
    hash_contenido     VARCHAR(255) NOT NULL,
    es_cifrado         BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_detalle_mensaje
        FOREIGN KEY (id_mensaje) REFERENCES mensaje(id_mensaje)
        ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS etiqueta (
    id_etiqueta     INT AUTO_INCREMENT PRIMARY KEY,
    tipo_etiqueta   ENUM('CATEGORIA','PRIORIDAD','TEMA','PROYECTO','DEPARTAMENTO') NOT NULL,
    fecha_creacion  DATE NOT NULL,
    nombre_etiqueta VARCHAR(100) NOT NULL,
    color           VARCHAR(20) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS mensajeadjunto (
    id_adjunto      INT AUTO_INCREMENT PRIMARY KEY,
    id_mensaje      INT NOT NULL,
    tipo_adjunto    ENUM('IMAGEN','VIDEO','AUDIO','PDF','DOCUMENTO','COMPRIMIDO') NOT NULL,
    fecha_adjuncion DATE NOT NULL,
    nombre_archivo  VARCHAR(200) NOT NULL,
    tamano_kb       DECIMAL(10,2) NOT NULL,
    CONSTRAINT uq_mensaje_nombre_archivo UNIQUE (id_mensaje, nombre_archivo),
    CONSTRAINT chk_adjunto_size CHECK (tamano_kb >= 0.01),
    CONSTRAINT fk_adjunto_mensaje
        FOREIGN KEY (id_mensaje) REFERENCES mensaje(id_mensaje)
        ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS mensaje_etiqueta (
    id_mensaje_etiqueta INT AUTO_INCREMENT PRIMARY KEY,
    id_mensaje          INT NOT NULL,
    id_etiqueta         INT NOT NULL,
    tipo_asignacion     ENUM('AUTOMATICA','MANUAL','SUGERIDA','IMPORTADA') NOT NULL,
    fecha_asignacion    DATE NOT NULL,
    estado              ENUM('ACTIVA','INACTIVA','PENDIENTE') NOT NULL,
    CONSTRAINT uq_mensaje_etiqueta UNIQUE (id_mensaje, id_etiqueta),
    CONSTRAINT fk_asignacion_mensaje
        FOREIGN KEY (id_mensaje) REFERENCES mensaje(id_mensaje)
        ON DELETE CASCADE,
    CONSTRAINT fk_asignacion_etiqueta
        FOREIGN KEY (id_etiqueta) REFERENCES etiqueta(id_etiqueta)
        ON DELETE CASCADE
) ENGINE=InnoDB;
