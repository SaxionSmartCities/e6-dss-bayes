create table dss_user
(
    id            bigint                                             not null,
    email_address character varying(64) COLLATE pg_catalog."default" NOT NULL,
    issuer        character varying(64) COLLATE pg_catalog."default" NOT NULL,
    creation_time timestamp(6) with time zone                        NOT NULL,
    primary key (id)
);

alter table dss_user
    owner to dss;

CREATE SEQUENCE public.user_seq
    START WITH 50
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.user_seq OWNER TO dss;
