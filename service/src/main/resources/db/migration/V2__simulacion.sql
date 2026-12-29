-- Simulaciones evaluadas, aprobadas o rechazadas (secciones 5 y 6 de spec/spec.md).
CREATE TABLE simulacion (
    id               UUID          PRIMARY KEY,
    fecha_radicacion DATE          NOT NULL,
    motivo           VARCHAR(2)    NOT NULL,
    fecha_afiliacion DATE          NOT NULL,
    saldo_disponible NUMERIC(15,2) NOT NULL CHECK (saldo_disponible >= 0),
    valor_embargos   NUMERIC(15,2) NOT NULL CHECK (valor_embargos >= 0),
    valor_matricula  NUMERIC(13,0) NOT NULL CHECK (valor_matricula >= 0),
    monto_solicitado NUMERIC(13,0) NOT NULL,
    codigo_resultado VARCHAR(3)    NOT NULL,
    monto_aprobado   NUMERIC(13,0) NOT NULL CHECK (monto_aprobado >= 0),
    fecha_valoracion DATE,
    creado_en        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);
