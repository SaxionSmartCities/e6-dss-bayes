--
-- PostgreSQL database dump
--

\restrict vjOCPh6WpbbUaXiyCtoRbgHeniXc9hpmPmAkeJknf3EzPkRQdOwBmDSxodObf0G

-- Dumped from database version 17.6
-- Dumped by pg_dump version 17.6

-- Started on 2025-10-06 16:35:54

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
    external_id character varying(64),
    expert_explanation character varying(256),
    notes character varying(1024),
    expert_decision character varying(255),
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
    age_category character varying(255) NOT NULL,
    model_decision character varying(255) NOT NULL,
    technical_condition character varying(255) NOT NULL,
    CONSTRAINT device_analysis_age_category_check CHECK (((age_category)::text = ANY ((ARRAY['YOUNG'::character varying, 'MIDLIFE'::character varying, 'AGING'::character varying, 'OLD'::character varying, 'ANTIQUE'::character varying])::text[]))),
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
-- TOC entry 236 (class 1259 OID 72749)
-- Name: device_type_raw; Type: TABLE; Schema: public; Owner: dss
--

CREATE TABLE public.device_type_raw (
    unu_key bigint NOT NULL,
    device_type character varying(64) NOT NULL
);


ALTER TABLE public.device_type_raw OWNER TO dss;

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
-- TOC entry 234 (class 1259 OID 72698)
-- Name: ords_product_category; Type: TABLE; Schema: public; Owner: dss
--

CREATE TABLE public.ords_product_category (
    device_category bigint NOT NULL,
    id bigint NOT NULL,
    name character varying(64) NOT NULL,
    description character varying(256) NOT NULL
);


ALTER TABLE public.ords_product_category OWNER TO dss;

--
-- TOC entry 235 (class 1259 OID 72738)
-- Name: unu_keys; Type: TABLE; Schema: public; Owner: dss
--

CREATE TABLE public.unu_keys (
    unu_key bigint NOT NULL,
    description character varying(256) NOT NULL,
    category_eu6 character varying(64) NOT NULL,
    category_eu10 character varying(64) NOT NULL,
    shape character varying(8) NOT NULL,
    scale character varying(8) NOT NULL,
    standard character varying(1) NOT NULL
);


ALTER TABLE public.unu_keys OWNER TO dss;

--
-- TOC entry 4806 (class 2606 OID 72646)
-- Name: brand_category_model brand_category_model_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.brand_category_model
    ADD CONSTRAINT brand_category_model_pkey PRIMARY KEY (id);


--
-- TOC entry 4802 (class 2606 OID 72638)
-- Name: brand brand_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.brand
    ADD CONSTRAINT brand_pkey PRIMARY KEY (id);


--
-- TOC entry 4804 (class 2606 OID 72640)
-- Name: brand cs_brand_name_unique; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.brand
    ADD CONSTRAINT cs_brand_name_unique UNIQUE (name);


--
-- TOC entry 4818 (class 2606 OID 72685)
-- Name: device_type cs_device_type_unique; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_type
    ADD CONSTRAINT cs_device_type_unique UNIQUE (name);


--
-- TOC entry 4808 (class 2606 OID 72658)
-- Name: device cs_external_id_unique; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device
    ADD CONSTRAINT cs_external_id_unique UNIQUE (external_id);


--
-- TOC entry 4824 (class 2606 OID 72697)
-- Name: model_version cs_model_version_unique; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.model_version
    ADD CONSTRAINT cs_model_version_unique UNIQUE (version_id);


--
-- TOC entry 4812 (class 2606 OID 72668)
-- Name: device_analysis device_analysis_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_analysis
    ADD CONSTRAINT device_analysis_pkey PRIMARY KEY (id);


--
-- TOC entry 4816 (class 2606 OID 72678)
-- Name: device_category_model device_category_model_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_category_model
    ADD CONSTRAINT device_category_model_pkey PRIMARY KEY (id);


--
-- TOC entry 4814 (class 2606 OID 72673)
-- Name: device_category device_category_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_category
    ADD CONSTRAINT device_category_pkey PRIMARY KEY (id);


--
-- TOC entry 4810 (class 2606 OID 72656)
-- Name: device device_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device
    ADD CONSTRAINT device_pkey PRIMARY KEY (id);


--
-- TOC entry 4820 (class 2606 OID 72683)
-- Name: device_type device_type_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_type
    ADD CONSTRAINT device_type_pkey PRIMARY KEY (id);


--
-- TOC entry 4832 (class 2606 OID 72753)
-- Name: device_type_raw device_type_unique; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_type_raw
    ADD CONSTRAINT device_type_unique UNIQUE (device_type);


--
-- TOC entry 4822 (class 2606 OID 72690)
-- Name: model_parameter_set model_parameter_set_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.model_parameter_set
    ADD CONSTRAINT model_parameter_set_pkey PRIMARY KEY (id);


--
-- TOC entry 4826 (class 2606 OID 72695)
-- Name: model_version model_version_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.model_version
    ADD CONSTRAINT model_version_pkey PRIMARY KEY (id);


--
-- TOC entry 4828 (class 2606 OID 72702)
-- Name: ords_product_category ords_product_category_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.ords_product_category
    ADD CONSTRAINT ords_product_category_pkey PRIMARY KEY (id);


--
-- TOC entry 4830 (class 2606 OID 72742)
-- Name: unu_keys unu_keys_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.unu_keys
    ADD CONSTRAINT unu_keys_pkey PRIMARY KEY (unu_key);


--
-- TOC entry 4835 (class 2606 OID 72718)
-- Name: device_analysis bcm_model_version_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_analysis
    ADD CONSTRAINT bcm_model_version_fk FOREIGN KEY (model_version) REFERENCES public.model_version(id);


--
-- TOC entry 4837 (class 2606 OID 72723)
-- Name: device_category_model dcm_device_category_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_category_model
    ADD CONSTRAINT dcm_device_category_fk FOREIGN KEY (device_category) REFERENCES public.device_category(id);


--
-- TOC entry 4836 (class 2606 OID 72713)
-- Name: device_analysis device_analysis_device_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_analysis
    ADD CONSTRAINT device_analysis_device_fk FOREIGN KEY (device) REFERENCES public.device(id);


--
-- TOC entry 4833 (class 2606 OID 72703)
-- Name: device device_brand_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device
    ADD CONSTRAINT device_brand_fk FOREIGN KEY (brand) REFERENCES public.brand(id);


--
-- TOC entry 4834 (class 2606 OID 72708)
-- Name: device device_category_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device
    ADD CONSTRAINT device_category_fk FOREIGN KEY (category) REFERENCES public.device_category(id);


--
-- TOC entry 4838 (class 2606 OID 72728)
-- Name: device_type device_type_category_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_type
    ADD CONSTRAINT device_type_category_fk FOREIGN KEY (device_category) REFERENCES public.device_category(id);


--
-- TOC entry 4839 (class 2606 OID 72733)
-- Name: ords_product_category ords_product_category_device_category_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.ords_product_category
    ADD CONSTRAINT ords_product_category_device_category_fk FOREIGN KEY (device_category) REFERENCES public.device_category(id);


-- Completed on 2025-10-06 16:35:54

--
-- PostgreSQL database dump complete
--

\unrestrict vjOCPh6WpbbUaXiyCtoRbgHeniXc9hpmPmAkeJknf3EzPkRQdOwBmDSxodObf0G

