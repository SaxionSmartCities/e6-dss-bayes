--
-- PostgreSQL database dump
--

--

-- Dumped from database version 17.10
-- Dumped by pg_dump version 17.10

-- Started on 2026-12-10 10:35:27

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 225 (class 1259 OID 72633)
-- Name: brand; Type: TABLE; Schema: public; Owner: dss
--

CREATE TABLE public.brand (
    id bigint NOT NULL,
    display_name character varying(64) NOT NULL,
    name character varying(64) NOT NULL,
    brand_category character varying(255),
    CONSTRAINT brand_brand_category_check CHECK (((brand_category)::text = ANY ((ARRAY['A'::character varying, 'B'::character varying, 'C'::character varying])::text[])))
);


ALTER TABLE public.brand OWNER TO dss;

--
-- TOC entry 226 (class 1259 OID 72641)
-- Name: brand_category_model; Type: TABLE; Schema: public; Owner: dss
--

CREATE TABLE public.brand_category_model (
    weibull_scale_factor double precision NOT NULL,
    weibull_shape_factor double precision NOT NULL,
    end_time timestamp(6) with time zone,
    id bigint NOT NULL,
    start_time timestamp(6) with time zone NOT NULL,
    brand_category character varying(255),
    CONSTRAINT brand_category_model_brand_category_check CHECK (((brand_category)::text = ANY ((ARRAY['A'::character varying, 'B'::character varying, 'C'::character varying])::text[])))
);


ALTER TABLE public.brand_category_model OWNER TO dss;

--
-- TOC entry 217 (class 1259 OID 72625)
-- Name: brand_category_model_seq; Type: SEQUENCE; Schema: public; Owner: dss
--

CREATE SEQUENCE public.brand_category_model_seq
    START WITH 50
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.brand_category_model_seq OWNER TO dss;

--
-- TOC entry 218 (class 1259 OID 72626)
-- Name: brand_seq; Type: SEQUENCE; Schema: public; Owner: dss
--

CREATE SEQUENCE public.brand_seq
    START WITH 50
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.brand_seq OWNER TO dss;

--
-- TOC entry 234 (class 1259 OID 72761)
-- Name: daily_sequence; Type: TABLE; Schema: public; Owner: dss
--

CREATE TABLE public.daily_sequence (
    date_prefix character varying(5) NOT NULL,
    counter integer NOT NULL
);


ALTER TABLE public.daily_sequence OWNER TO dss;

--
-- TOC entry 227 (class 1259 OID 72647)
-- Name: device; Type: TABLE; Schema: public; Owner: dss
--

CREATE TABLE public.device (
    intake_duration_secs integer,
    production_date date,
    production_date_estimated boolean,
    brand bigint NOT NULL,
    category bigint NOT NULL,
    entry_time timestamp(6) with time zone NOT NULL,
    expert_review_time timestamp(6) with time zone,
    id bigint NOT NULL,
    usage_intensity character varying(16),
    visual_condition character varying(16),
    model_type character varying(32),
    serial_nr character varying(64),
    expert_explanation character varying(256),
    notes character varying(1024),
    expert_decision character varying(255),
    device_type bigint,
    tracker_id character varying(10) NOT NULL,
    brand_category character varying(1) NOT NULL,
    age_category character varying(8),
    created_by bigint NOT NULL,
    CONSTRAINT device_age_category_check CHECK (((age_category)::text = ANY (ARRAY[('YOUNG'::character varying)::text, ('MIDLIFE'::character varying)::text, ('AGING'::character varying)::text, ('OLD'::character varying)::text, ('ANTIQUE'::character varying)::text]))),
    CONSTRAINT device_brand_category_check CHECK (((brand_category)::text = ANY (ARRAY[('A'::character varying)::text, ('B'::character varying)::text, ('C'::character varying)::text]))),
    CONSTRAINT device_expert_decision_check CHECK (((expert_decision)::text = ANY ((ARRAY['REUSE'::character varying, 'SPARE_PARTS'::character varying, 'RECYCLE'::character varying])::text[]))),
    CONSTRAINT device_usage_intensity_check CHECK (((usage_intensity)::text = ANY ((ARRAY['HARDLY_USED'::character varying, 'LIGHT'::character varying, 'MODERATE'::character varying, 'HEAVY'::character varying])::text[]))),
    CONSTRAINT device_visual_condition_check CHECK (((visual_condition)::text = ANY ((ARRAY['AS_NEW'::character varying, 'GOOD'::character varying, 'FAIR'::character varying, 'POOR'::character varying])::text[])))
);


ALTER TABLE public.device OWNER TO dss;

--
-- TOC entry 228 (class 1259 OID 72659)
-- Name: device_analysis; Type: TABLE; Schema: public; Owner: dss
--

CREATE TABLE public.device_analysis (
    device_fail_during_waranty double precision NOT NULL,
    estimated_quality_good double precision NOT NULL,
    real_technical_age_mean double precision NOT NULL,
    real_technical_age_std_dev double precision NOT NULL,
    saleability double precision NOT NULL,
    spare_parts_quality double precision NOT NULL,
    analysis_time timestamp(6) with time zone NOT NULL,
    device bigint NOT NULL,
    id bigint NOT NULL,
    model_version bigint NOT NULL,
    model_decision character varying(255) NOT NULL,
    technical_condition character varying(255) NOT NULL,
    CONSTRAINT device_analysis_model_decision_check CHECK (((model_decision)::text = ANY ((ARRAY['REUSE'::character varying, 'SPARE_PARTS'::character varying, 'RECYCLE'::character varying])::text[]))),
    CONSTRAINT device_analysis_technical_condition_check CHECK (((technical_condition)::text = ANY ((ARRAY['EXCELLENT'::character varying, 'GOOD'::character varying, 'FAIR'::character varying, 'DUBIOUS'::character varying, 'OBSOLETE'::character varying])::text[])))
);


ALTER TABLE public.device_analysis OWNER TO dss;

--
-- TOC entry 219 (class 1259 OID 72627)
-- Name: device_analysis_seq; Type: SEQUENCE; Schema: public; Owner: dss
--

CREATE SEQUENCE public.device_analysis_seq
    START WITH 50
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.device_analysis_seq OWNER TO dss;

--
-- TOC entry 229 (class 1259 OID 72669)
-- Name: device_category; Type: TABLE; Schema: public; Owner: dss
--

CREATE TABLE public.device_category (
    standard boolean NOT NULL,
    id bigint NOT NULL,
    category_eu10 character varying(64) NOT NULL,
    category_eu6 character varying(64) NOT NULL,
    display_name character varying(64) NOT NULL,
    explanation character varying(256) NOT NULL
);


ALTER TABLE public.device_category OWNER TO dss;

--
-- TOC entry 230 (class 1259 OID 72674)
-- Name: device_category_model; Type: TABLE; Schema: public; Owner: dss
--

CREATE TABLE public.device_category_model (
    warranty_months integer,
    weibull_scale double precision NOT NULL,
    weibull_shape double precision NOT NULL,
    device_category bigint NOT NULL,
    end_time timestamp(6) with time zone,
    id bigint NOT NULL,
    start_time timestamp(6) with time zone NOT NULL
);


ALTER TABLE public.device_category_model OWNER TO dss;

--
-- TOC entry 220 (class 1259 OID 72628)
-- Name: device_category_model_seq; Type: SEQUENCE; Schema: public; Owner: dss
--

CREATE SEQUENCE public.device_category_model_seq
    START WITH 50
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.device_category_model_seq OWNER TO dss;

--
-- TOC entry 238 (class 1259 OID 72840)
-- Name: device_image; Type: TABLE; Schema: public; Owner: dss
--

CREATE TABLE public.device_image (
    device_id bigint NOT NULL,
    image_id bigint NOT NULL,
    rating_plate_image boolean NOT NULL
);


ALTER TABLE public.device_image OWNER TO dss;

--
-- TOC entry 221 (class 1259 OID 72629)
-- Name: device_seq; Type: SEQUENCE; Schema: public; Owner: dss
--

CREATE SEQUENCE public.device_seq
    START WITH 50
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.device_seq OWNER TO dss;

--
-- TOC entry 231 (class 1259 OID 72679)
-- Name: device_type; Type: TABLE; Schema: public; Owner: dss
--

CREATE TABLE public.device_type (
    device_category bigint NOT NULL,
    id bigint NOT NULL,
    display_name character varying(64) NOT NULL,
    name character varying(64) NOT NULL
);


ALTER TABLE public.device_type OWNER TO dss;

--
-- TOC entry 222 (class 1259 OID 72630)
-- Name: device_type_seq; Type: SEQUENCE; Schema: public; Owner: dss
--

CREATE SEQUENCE public.device_type_seq
    START WITH 50
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.device_type_seq OWNER TO dss;

--
-- TOC entry 239 (class 1259 OID 81031)
-- Name: dss_user; Type: TABLE; Schema: public; Owner: dss
--

CREATE TABLE public.dss_user (
    id bigint NOT NULL,
    email_address character varying(64) NOT NULL,
    issuer character varying(64) NOT NULL,
    subject character varying(64) NOT NULL;
    creation_time timestamp(6) with time zone NOT NULL


ALTER TABLE public.dss_user OWNER TO dss;

--
-- TOC entry 237 (class 1259 OID 72793)
-- Name: file_descriptor; Type: TABLE; Schema: public; Owner: dss
--

CREATE TABLE public.file_descriptor (
    file_size integer NOT NULL,
    height integer,
    system_file boolean NOT NULL,
    width integer,
    index_key character varying(4),
    id bigint NOT NULL,
    charset character varying(32),
    checksum character varying(32),
    title character varying(128),
    mime_type character varying(128),
    filename character varying(160) NOT NULL,
    version integer DEFAULT 0 NOT NULL,
    created_at timestamp with time zone NOT NULL,
    temp_file boolean DEFAULT false NOT NULL
);


ALTER TABLE public.file_descriptor OWNER TO dss;

--
-- TOC entry 236 (class 1259 OID 72792)
-- Name: file_descriptor_seq; Type: SEQUENCE; Schema: public; Owner: dss
--

CREATE SEQUENCE public.file_descriptor_seq
    START WITH 50
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.file_descriptor_seq OWNER TO dss;

--
-- TOC entry 235 (class 1259 OID 72767)
-- Name: harmonized_system_codes; Type: TABLE; Schema: public; Owner: dss
--

CREATE TABLE public.harmonized_system_codes (
    hs_code integer NOT NULL,
    hs_description character varying(256) NOT NULL,
    unu_key integer NOT NULL
);


ALTER TABLE public.harmonized_system_codes OWNER TO dss;

--
-- TOC entry 223 (class 1259 OID 72631)
-- Name: model__version_seq; Type: SEQUENCE; Schema: public; Owner: dss
--

CREATE SEQUENCE public.model__version_seq
    START WITH 50
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.model__version_seq OWNER TO dss;

--
-- TOC entry 232 (class 1259 OID 72686)
-- Name: model_parameter_set; Type: TABLE; Schema: public; Owner: dss
--

CREATE TABLE public.model_parameter_set (
    default_warranty_months integer NOT NULL,
    default_weibull_scale double precision NOT NULL,
    default_weibull_shape double precision NOT NULL,
    max_fail_in_warranty_chance double precision NOT NULL,
    min_saleability_good_chance double precision NOT NULL,
    min_spare_parts_good_chance double precision NOT NULL,
    end_time timestamp(6) with time zone,
    id bigint NOT NULL,
    start_time timestamp(6) with time zone NOT NULL
);


ALTER TABLE public.model_parameter_set OWNER TO dss;

--
-- TOC entry 224 (class 1259 OID 72632)
-- Name: model_parameter_set_seq; Type: SEQUENCE; Schema: public; Owner: dss
--

CREATE SEQUENCE public.model_parameter_set_seq
    START WITH 50
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.model_parameter_set_seq OWNER TO dss;

--
-- TOC entry 233 (class 1259 OID 72691)
-- Name: model_version; Type: TABLE; Schema: public; Owner: dss
--

CREATE TABLE public.model_version (
    id bigint NOT NULL,
    model_timestamp timestamp(6) with time zone NOT NULL,
    version_id character varying(32) NOT NULL,
    description character varying(256) NOT NULL
);


ALTER TABLE public.model_version OWNER TO dss;

--
-- TOC entry 240 (class 1259 OID 81036)
-- Name: user_seq; Type: SEQUENCE; Schema: public; Owner: dss
--

CREATE SEQUENCE public.user_seq
    START WITH 50
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.user_seq OWNER TO dss;

--
-- TOC entry 4819 (class 2606 OID 72646)
-- Name: brand_category_model brand_category_model_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.brand_category_model
    ADD CONSTRAINT brand_category_model_pkey PRIMARY KEY (id);


--
-- TOC entry 4815 (class 2606 OID 72638)
-- Name: brand brand_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.brand
    ADD CONSTRAINT brand_pkey PRIMARY KEY (id);


--
-- TOC entry 4817 (class 2606 OID 72640)
-- Name: brand cs_brand_name_unique; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.brand
    ADD CONSTRAINT cs_brand_name_unique UNIQUE (name);


--
-- TOC entry 4829 (class 2606 OID 72685)
-- Name: device_type cs_device_type_unique; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_type
    ADD CONSTRAINT cs_device_type_unique UNIQUE (name);


--
-- TOC entry 4835 (class 2606 OID 72697)
-- Name: model_version cs_model_version_unique; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.model_version
    ADD CONSTRAINT cs_model_version_unique UNIQUE (version_id);


--
-- TOC entry 4839 (class 2606 OID 72765)
-- Name: daily_sequence daily_sequence_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.daily_sequence
    ADD CONSTRAINT daily_sequence_pkey PRIMARY KEY (date_prefix);


--
-- TOC entry 4823 (class 2606 OID 72668)
-- Name: device_analysis device_analysis_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_analysis
    ADD CONSTRAINT device_analysis_pkey PRIMARY KEY (id);


--
-- TOC entry 4827 (class 2606 OID 72678)
-- Name: device_category_model device_category_model_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_category_model
    ADD CONSTRAINT device_category_model_pkey PRIMARY KEY (id);


--
-- TOC entry 4825 (class 2606 OID 72673)
-- Name: device_category device_category_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_category
    ADD CONSTRAINT device_category_pkey PRIMARY KEY (id);


--
-- TOC entry 4847 (class 2606 OID 72844)
-- Name: device_image device_image_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_image
    ADD CONSTRAINT device_image_pkey PRIMARY KEY (device_id, image_id);


--
-- TOC entry 4821 (class 2606 OID 72656)
-- Name: device device_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device
    ADD CONSTRAINT device_pkey PRIMARY KEY (id);


--
-- TOC entry 4831 (class 2606 OID 72683)
-- Name: device_type device_type_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_type
    ADD CONSTRAINT device_type_pkey PRIMARY KEY (id);


--
-- TOC entry 4849 (class 2606 OID 81035)
-- Name: dss_user dss_user_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.dss_user
    ADD CONSTRAINT dss_user_pkey PRIMARY KEY (id);


--
-- TOC entry 4843 (class 2606 OID 72797)
-- Name: file_descriptor file_descriptor_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.file_descriptor
    ADD CONSTRAINT file_descriptor_pkey PRIMARY KEY (id);


--
-- TOC entry 4841 (class 2606 OID 72771)
-- Name: harmonized_system_codes harmonized_system_codes_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.harmonized_system_codes
    ADD CONSTRAINT harmonized_system_codes_pkey PRIMARY KEY (hs_code);


--
-- TOC entry 4845 (class 2606 OID 72799)
-- Name: file_descriptor indexed_file_unique_cs; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.file_descriptor
    ADD CONSTRAINT indexed_file_unique_cs UNIQUE (index_key, filename);


--
-- TOC entry 4833 (class 2606 OID 72690)
-- Name: model_parameter_set model_parameter_set_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.model_parameter_set
    ADD CONSTRAINT model_parameter_set_pkey PRIMARY KEY (id);


--
-- TOC entry 4837 (class 2606 OID 72695)
-- Name: model_version model_version_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.model_version
    ADD CONSTRAINT model_version_pkey PRIMARY KEY (id);


--
-- TOC entry 4854 (class 2606 OID 72718)
-- Name: device_analysis bcm_model_version_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_analysis
    ADD CONSTRAINT bcm_model_version_fk FOREIGN KEY (model_version) REFERENCES public.model_version(id);


--
-- TOC entry 4856 (class 2606 OID 72723)
-- Name: device_category_model dcm_device_category_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_category_model
    ADD CONSTRAINT dcm_device_category_fk FOREIGN KEY (device_category) REFERENCES public.device_category(id);


--
-- TOC entry 4855 (class 2606 OID 72713)
-- Name: device_analysis device_analysis_device_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_analysis
    ADD CONSTRAINT device_analysis_device_fk FOREIGN KEY (device) REFERENCES public.device(id);


--
-- TOC entry 4850 (class 2606 OID 72703)
-- Name: device device_brand_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device
    ADD CONSTRAINT device_brand_fk FOREIGN KEY (brand) REFERENCES public.brand(id);


--
-- TOC entry 4851 (class 2606 OID 72708)
-- Name: device device_category_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device
    ADD CONSTRAINT device_category_fk FOREIGN KEY (category) REFERENCES public.device_category(id);


--
-- TOC entry 4852 (class 2606 OID 81037)
-- Name: device device_created_by_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device
    ADD CONSTRAINT device_created_by_fk FOREIGN KEY (created_by) REFERENCES public.dss_user(id);


--
-- TOC entry 4857 (class 2606 OID 72728)
-- Name: device_type device_type_category_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_type
    ADD CONSTRAINT device_type_category_fk FOREIGN KEY (device_category) REFERENCES public.device_category(id);


--
-- TOC entry 4853 (class 2606 OID 72756)
-- Name: device device_type_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device
    ADD CONSTRAINT device_type_fk FOREIGN KEY (device_type) REFERENCES public.device_type(id) NOT VALID;


--
-- TOC entry 4859 (class 2606 OID 72845)
-- Name: device_image di_device_id; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_image
    ADD CONSTRAINT di_device_id FOREIGN KEY (device_id) REFERENCES public.device(id) ON DELETE RESTRICT;


--
-- TOC entry 4860 (class 2606 OID 72850)
-- Name: device_image di_image_id; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_image
    ADD CONSTRAINT di_image_id FOREIGN KEY (image_id) REFERENCES public.file_descriptor(id) ON DELETE CASCADE;


--
-- TOC entry 4858 (class 2606 OID 72772)
-- Name: harmonized_system_codes hs_unu_ky_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.harmonized_system_codes
    ADD CONSTRAINT hs_unu_ky_fk FOREIGN KEY (unu_key) REFERENCES public.device_category(id);

ALTER TABLE ONLY public.dss_user
    ADD CONSTRAINT unique_issuer_email UNIQUE (issuer, email_address),
    ADD CONSTRAINT unique_issuer_subject UNIQUE (issuer, subject);

-- Completed on 2026-12-10 10:35:27

--
-- PostgreSQL database dump complete
--

--

