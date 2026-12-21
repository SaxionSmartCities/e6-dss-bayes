create table dss_user
(
    id            bigint                                             not null,
    email_address character varying(64) COLLATE pg_catalog."default" NOT NULL,
    issuer        character varying(64) COLLATE pg_catalog."default" NOT NULL,
    subject       character varying(64) COLLATE pg_catalog."default" NOT NULL,
    creation_time timestamp(6) with time zone                        NOT NULL,
    primary key (id),
    CONSTRAINT
);

ALTER TABLE ONLY public.dss_user
    ADD CONSTRAINT unique_issuer_email UNIQUE (issuer, email),
    ADD CONSTRAINT unique_issuer_subject UNIQUE (issuer, subject);

alter table dss_user
    owner to dss;

CREATE SEQUENCE public.user_seq
    START WITH 50
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.user_seq OWNER TO dss;
