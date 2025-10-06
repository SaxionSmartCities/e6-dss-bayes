--
-- PostgreSQL database dump
--

\restrict Tpf561zzIDhGqidDKEjeMXkWW2LsvhqeVLkN2MamytceV0gGzZr5L9hR2fzaLdX

-- Dumped from database version 17.6 (Ubuntu 17.6-1.pgdg24.04+1)
-- Dumped by pg_dump version 17.6 (Ubuntu 17.6-1.pgdg24.04+1)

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
-- Name: brand; Type: TABLE; Schema: public; Owner: dss
--

CREATE TABLE public.brand (
    id bigint NOT NULL,
    display_name character varying(64) NOT NULL,
    name character varying(64) NOT NULL,
    brand_category character varying(255),
    CONSTRAINT brand_brand_category_check CHECK (((brand_category)::text = ANY (ARRAY[('A'::character varying)::text, ('B'::character varying)::text, ('C'::character varying)::text])))
);


ALTER TABLE public.brand OWNER TO dss;

--
-- Name: brand_category_model; Type: TABLE; Schema: public; Owner: dss
--

CREATE TABLE public.brand_category_model (
    weibull_scale_factor double precision NOT NULL,
    weibull_shape_factor double precision NOT NULL,
    end_time timestamp(6) with time zone,
    id bigint NOT NULL,
    start_time timestamp(6) with time zone NOT NULL,
    brand_category character varying(255),
    CONSTRAINT brand_category_model_brand_category_check CHECK (((brand_category)::text = ANY (ARRAY[('A'::character varying)::text, ('B'::character varying)::text, ('C'::character varying)::text])))
);


ALTER TABLE public.brand_category_model OWNER TO dss;

--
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
    CONSTRAINT device_expert_decision_check CHECK (((expert_decision)::text = ANY (ARRAY[('REUSE'::character varying)::text, ('SPARE_PARTS'::character varying)::text, ('RECYCLE'::character varying)::text]))),
    CONSTRAINT device_usage_intensity_check CHECK (((usage_intensity)::text = ANY (ARRAY[('HARDLY_USED'::character varying)::text, ('LIGHT'::character varying)::text, ('MODERATE'::character varying)::text, ('HEAVY'::character varying)::text]))),
    CONSTRAINT device_visual_condition_check CHECK (((visual_condition)::text = ANY (ARRAY[('AS_NEW'::character varying)::text, ('GOOD'::character varying)::text, ('FAIR'::character varying)::text, ('POOR'::character varying)::text])))
);


ALTER TABLE public.device OWNER TO dss;

--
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
    CONSTRAINT device_analysis_age_category_check CHECK (((age_category)::text = ANY (ARRAY[('YOUNG'::character varying)::text, ('MIDLIFE'::character varying)::text, ('AGING'::character varying)::text, ('OLD'::character varying)::text, ('ANTIQUE'::character varying)::text]))),
    CONSTRAINT device_analysis_model_decision_check CHECK (((model_decision)::text = ANY (ARRAY[('REUSE'::character varying)::text, ('SPARE_PARTS'::character varying)::text, ('RECYCLE'::character varying)::text]))),
    CONSTRAINT device_analysis_technical_condition_check CHECK (((technical_condition)::text = ANY (ARRAY[('EXCELLENT'::character varying)::text, ('GOOD'::character varying)::text, ('FAIR'::character varying)::text, ('DUBIOUS'::character varying)::text, ('OBSOLETE'::character varying)::text])))
);


ALTER TABLE public.device_analysis OWNER TO dss;

--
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
-- Name: device_type_raw; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.device_type_raw (
    unu_key bigint NOT NULL,
    device_type character varying(64) NOT NULL
);


ALTER TABLE public.device_type_raw OWNER TO postgres;

--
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
-- Name: unu_keys; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.unu_keys OWNER TO postgres;

--
-- Data for Name: brand; Type: TABLE DATA; Schema: public; Owner: dss
--

COPY public.brand (id, display_name, name, brand_category) FROM stdin;
50	Acer	acer	B
51	Adler	adler	B
52	AEG	aeg	B
53	AFK	afk	B
54	AIWA	aiwa	B
55	AKA	aka	B
56	AKAI	akai	B
57	AKG	akg	B
58	Alaska	alaska	B
59	Alba	alba	B
60	Alcatel	alcatel	B
61	Aldi	aldi	C
62	Alecto	alecto	B
63	Alessi	alessi	A
64	Alpina	alpina	A
65	Amazon	amazon	B
66	Ambiano	ambiano	B
67	Andrew James	andrewjames	B
68	Anglepoise	anglepoise	B
69	Anker	anker	B
70	ANKO	anko	B
71	Apple	apple	A
72	Argos	argos	B
73	Ariete	ariete	B
74	Aristona	aristona	B
75	Artemide	artemide	B
76	Asda	asda	B
77	Asus	asus	B
78	AudioSonic	audiosonic	B
79	Auna	auna	B
80	BaByliss	babyliss	A
81	Bamix	bamix	B
82	Bang & Olufsen	bang&olufsen	A
83	Batavus	batavus	A
84	Bauknecht	bauknecht	B
85	Beats	beats	B
86	BEEM	beem	B
87	Beko	beko	C
88	Beldray	beldray	B
89	BENQ	benq	B
90	Bernette	bernette	B
91	Bernina	bernina	B
92	Bestron	bestron	B
93	Beurer	beurer	B
94	BHS	bhs	B
95	Bissell	bissell	B
96	Black & Decker	black&decker	B
97	Blaupunkt	blaupunkt	B
98	Blokker	blokker	B
99	Bluesky	bluesky	B
100	Bodum	bodum	B
101	Bomann	bomann	B
102	Boots	boots	B
103	Bosch	bosch	A
104	Bose	bose	A
105	Bosh	bosh	B
106	Bourgini	bourgini	B
107	Bowers & Wilkins	bowers&wilkins	A
108	Brabantia	brabantia	A
109	Brandt	brandt	B
110	Braun	braun	A
111	Breville	breville	B
112	Brio	brio	B
113	Brother	brother	A
114	BT	bt	B
115	Bush	bush	B
116	Calor	calor	B
117	Cambridge Audio	cambridgeaudio	A
118	Candy	candy	B
119	Canon	canon	A
120	Carmen	carmen	B
121	Carrefour	carrefour	B
122	Carrera	carrera	B
123	Casio	casio	A
124	Cecotec	cecotec	B
125	Central Park	centralpark	B
126	Challenge	challenge	B
127	Compaq	compaq	A
128	Cookworks	cookworks	B
129	Coop	coop	B
130	Creative	creative	B
131	Cresta	cresta	B
132	Crosley	crosley	B
133	Cuisinart	cuisinart	A
134	DAB	dab	B
135	Daewoo	daewoo	B
136	Dansette	dansette	B
137	Dell	dell	A
138	DeLonghi	delonghi	A
139	Denon	denon	A
140	Denver	denver	B
141	DeWalt	dewalt	A
142	Digital	digital	B
143	Dimplex	dimplex	B
144	Dirt Devil	dirtdevil	B
145	Dk	dk	B
146	Dolce Gusto	dolcegusto	A
147	Domo	domo	B
148	Douwe Egberts	douweegberts	A
149	Draper	draper	B
150	Dreamland	dreamland	B
151	Dremel	dremel	A
152	Dual	dual	B
153	Dualit	dualit	B
154	Dunelm	dunelm	B
155	Dymo	dymo	B
156	Dyson	dyson	A
157	Einhell	einhell	B
158	Electrolux	electrolux	B
159	Elna	elna	A
160	Elro	elro	B
161	Elta	elta	B
162	Emerio	emerio	B
163	Epson	epson	A
164	ESGE	esge	B
165	Etna	etna	B
166	Eumig	eumig	B
167	Eurom	eurom	B
168	Eva	eva	B
169	EWT	ewt	B
170	Fagor	fagor	B
171	FairPhone	fairphone	B
172	Fellowes	fellowes	B
173	Fender	fender	A
174	Ferguson	ferguson	B
175	Ferm	ferm	C
176	Ferrex	ferrex	B
177	Festool	festool	A
178	Fif	fif	B
179	Fisher-Price	fisher-price	A
180	Fitbit	fitbit	A
181	Florabest	florabest	B
182	Flymo	flymo	B
183	Frifri	frifri	B
184	Fritel	fritel	B
185	Fujifilm	fujifilm	B
186	Fujitsu	fujitsu	A
187	Funai	funai	B
188	Gaggia	gaggia	B
189	Gamma	gamma	B
190	Gardena	gardena	A
191	Garmin	garmin	B
192	Gastroback	gastroback	B
193	Gazelle	gazelle	A
194	General Electric	generalelectric	A
195	Genie	genie	B
196	GHD	ghd	B
197	Giant	giant	A
198	Gigaset	gigaset	A
199	Goblin	goblin	B
200	Goldair	goldair	B
201	Goodman	goodman	B
202	Goodmans	goodmans	B
203	Google	google	B
204	Graef	graef	B
205	Gritzner	gritzner	B
206	Grundig	grundig	B
207	Gtech	gtech	B
208	Habitat	habitat	B
209	Hamilton Beach	hamiltonbeach	B
210	Harman Kardon	harmankardon	A
211	Hema	hema	B
212	Henry	henry	B
213	Hilti	hilti	A
214	Hitachi	hitachi	A
215	Home	home	B
216	Homebase	homebase	B
217	Homedics	homedics	B
218	Honda	honda	A
219	Honeywell	honeywell	A
220	Hoover	hoover	B
221	HP	hp	A
222	HP Compaq	hpcompaq	A
223	HTC	htc	A
224	Huawei	huawei	A
225	Humax	humax	B
226	Husqvarna	husqvarna	A
227	Hyundai	hyundai	A
228	IBM	ibm	A
229	IKEA	ikea	B
230	Illy	illy	B
231	Intertek	intertek	B
232	Inventum	inventum	B
233	Ion	ion	B
234	IPhone	iphone	B
235	iRobot	irobot	A
236	ITT	itt	B
237	Janome	janome	B
238	JBL	jbl	B
239	John Lewis	johnlewis	B
240	Jones	jones	B
241	Junghans	junghans	B
242	jura	jura	B
243	JVC	jvc	B
244	Kärcher	kärcher	B
245	Kalorik	kalorik	B
246	Karcher	karcher	A
247	Karlsson	karlsson	B
248	Kenmore	kenmore	B
249	Kenwood	kenwood	A
250	Kienzle	kienzle	B
251	Kindle	kindle	B
252	Kinzo	kinzo	C
253	Kirby	kirby	B
254	KitchenAid	kitchenaid	A
255	Klarstein	klarstein	B
256	Kobo	kobo	B
257	Kodak	kodak	A
258	Koenic	koenic	A
259	Konig	konig	B
260	KPN	kpn	B
261	Krups	krups	A
262	Lagrange	lagrange	B
263	Lakeland	lakeland	B
264	Lamp	lamp	B
265	Laura Ashley	lauraashley	B
266	LEGO	lego	A
267	Leifheit	leifheit	A
268	Leitz	leitz	B
269	Lenco	lenco	A
270	Lenovo	lenovo	B
271	Lervia	lervia	B
272	Lewenstein	lewenstein	B
273	Lexibook	lexibook	B
274	Lexmark	lexmark	B
275	LG	lg	B
276	Lidl	lidl	B
277	Liebherr	liebherr	A
278	Lifetec	lifetec	B
279	Livarno	livarno	B
280	Loewe	loewe	B
281	Logik	logik	B
282	Logitech	logitech	B
283	Lumie	lumie	B
284	LUNII	lunii	B
285	Luxo	luxo	B
286	MacAllister	macallister	B
287	Magic Bullet	magicbullet	B
288	Magimix	magimix	B
289	Maglite	maglite	B
290	Major	major	B
291	Makita	makita	A
292	Marantz	marantz	B
293	Marshall	marshall	B
294	Massive	massive	B
295	Matsui	matsui	B
296	Meaco	meaco	B
297	Medion	medion	C
298	Medisana	medisana	B
299	Melissa	melissa	B
300	Melitta	melitta	A
301	Metabo	metabo	B
302	Microsoft	microsoft	A
303	Miele	miele	A
304	Mitsubishi	mitsubishi	A
305	Moa	moa	B
306	Moccamaster	moccamaster	B
307	Morphy Richards	morphyrichards	B
308	Morrisons	morrisons	B
309	Motorola	motorola	A
310	Moulinex	moulinex	A
311	MSI	msi	B
312	MT Logic	mtlogic	B
313	Muse	muse	B
314	NAD	nad	A
315	Neato	neato	B
316	Necchi	necchi	B
317	Nescafé Dolce Gusto	nescafédolcegusto	A
318	Nespresso	nespresso	A
319	Next	next	B
320	Nikkei	nikkei	B
321	Nikko	nikko	B
322	Nikon	nikon	A
323	Nilfisk	nilfisk	A
324	NINJA	ninja	B
325	Nintendo	nintendo	A
326	Nivona	nivona	B
327	Nokia	nokia	A
328	Nordmende	nordmende	B
329	NOVA	nova	B
330	Numatic	numatic	B
331	NutriBullet	nutribullet	B
332	OBH Nordica	obhnordica	B
333	Olympia	olympia	B
334	Olympus	olympus	A
335	Omega	omega	B
336	Omron	omron	A
337	Onkyo	onkyo	A
338	Oral-B	oral-b	A
339	Oregon	oregon	B
340	Oster	oster	B
341	Packard Bell	packardbell	B
342	Panasonic	panasonic	B
343	Parkside	parkside	B
344	Pavo	pavo	B
345	Pelgrim	pelgrim	B
346	Petra	petra	B
347	Peugeot	peugeot	B
348	Pfaff	pfaff	A
349	Philips	philips	A
350	Pifco	pifco	B
351	Pioneer	pioneer	B
352	PlayStation	playstation	B
353	Polaroid	polaroid	B
354	Polti	polti	B
355	PowerPlus	powerplus	B
356	Prestige	prestige	B
357	Primo	primo	B
358	Princess	princess	C
359	Privileg	privileg	B
360	Progress	progress	B
361	Prolectrix	prolectrix	B
362	Proline	proline	B
363	prosonic	prosonic	B
364	Pure	pure	B
365	Qualcast	qualcast	B
366	Quartz	quartz	B
367	Quigg	quigg	B
368	Remington	remington	A
369	Revitive	revitive	B
370	Revlon	revlon	B
371	Rexel	rexel	B
372	RFT	rft	B
373	Ricatech	ricatech	B
374	Riccar	riccar	B
375	Riviera & Bar	riviera&bar	B
376	Roberts	roberts	B
377	Roland	roland	B
378	Rollei	rollei	B
379	Roomba	roomba	A
380	Rotel	rotel	B
381	Rowenta	rowenta	B
382	Royal	royal	B
383	Russell Hobbs	russellhobbs	B
384	Ryobi	ryobi	B
385	Saba	saba	B
386	Saeco	saeco	B
387	Sage	sage	B
388	Sainsbury's	sainsbury's	B
389	Salora	salora	B
390	Salter	salter	B
391	Samsung	samsung	A
392	Sangean	sangean	B
393	Sanitas	sanitas	B
394	Sansui	sansui	B
395	Sanyo	sanyo	B
396	Sauber	sauber	B
397	Schneider	schneider	B
398	Scott	scott	B
399	Seagate	seagate	B
400	Seb	seb	B
401	Sebo	sebo	B
402	Sega	sega	B
403	Seiko	seiko	A
404	Sennheiser	sennheiser	A
405	Senseo	senseo	B
406	Severin	severin	B
407	Shark	shark	B
408	Sharp	sharp	B
409	SHG	shg	B
410	Siemens	siemens	A
411	SilverCrest	silvercrest	B
412	Singer	singer	B
413	Skil	skil	B
414	SMC	smc	B
415	SMEG	smeg	B
416	Smiths	smiths	B
417	Sodastream	sodastream	B
418	Soehnle	soehnle	B
419	Solis	solis	B
420	Sonos	sonos	B
421	Sony	sony	A
422	SoundMaster	soundmaster	B
423	Sparta	sparta	B
424	Spear & Jackson	spear&jackson	B
425	Stanley	stanley	A
426	Steepletone	steepletone	B
427	Stelton	stelton	B
428	Stiga	stiga	B
429	Stihl	stihl	A
430	Sunbeam	sunbeam	B
431	Swan	swan	B
432	Swann	swann	B
433	Sylvercrest	sylvercrest	C
434	Taurus	taurus	B
435	Tchibo	tchibo	B
436	TCM	tcm	B
437	TEAC	teac	A
438	Technics	technics	B
439	Technika	technika	B
440	TechniSat	technisat	B
441	Techwood	techwood	B
442	Tefal	tefal	B
443	Telefunken	telefunken	B
444	Terraillon	terraillon	B
445	Tesco	tesco	B
446	Teufel	teufel	B
447	Tevion	tevion	B
448	Texas	texas	B
449	Texet	texet	B
450	Thermomix	thermomix	B
451	Thomas	thomas	B
452	Thomson	thomson	B
453	Tiffany	tiffany	B
454	Titan	titan	B
455	Tivoli	tivoli	B
456	Tomado	tomado	B
457	TomTom	tomtom	A
458	Tomy	tomy	B
459	Tornado	tornado	B
460	Toshiba	toshiba	B
461	Tower	tower	B
462	Toyota	toyota	A
463	Tresemme	tresemme	B
464	Tristar	tristar	B
465	Trust	trust	B
466	Turbotronic	turbotronic	B
467	United Office	unitedoffice	B
468	Universum	universum	B
469	Unold	unold	B
470	Vax	vax	B
471	Vendomatic	vendomatic	B
472	Veritas	veritas	B
473	Victoria	victoria	B
474	Viking	viking	B
475	Vileda	vileda	B
476	Vitamix	vitamix	B
477	VonShef	vonshef	B
478	Vorwerk	vorwerk	B
479	VTech	vtech	B
480	Wahl	wahl	B
481	Waterpik	waterpik	B
482	Watshome	watshome	B
483	Whirlpool	whirlpool	B
484	Wilfa	wilfa	B
485	Wilko	wilko	B
486	WMF	wmf	B
487	Wolf	wolf	B
488	Wolff	wolff	B
489	Woolworths	woolworths	B
490	Workzone	workzone	B
491	Worx	worx	B
492	Xbox	xbox	B
493	Xiaomi	xiaomi	B
494	Xiron	xiron	B
495	Yamaha	yamaha	A
496	Zanussi	zanussi	B
497	Zip	zip	B
\.


--
-- Data for Name: brand_category_model; Type: TABLE DATA; Schema: public; Owner: dss
--

COPY public.brand_category_model (weibull_scale_factor, weibull_shape_factor, end_time, id, start_time, brand_category) FROM stdin;
1.3	1.25	\N	1	2025-10-06 16:47:49.903962+02	A
1	1	\N	2	2025-10-06 16:47:49.910301+02	B
0.77	0.8	\N	3	2025-10-06 16:47:49.913724+02	C
\.


--
-- Data for Name: device; Type: TABLE DATA; Schema: public; Owner: dss
--

COPY public.device (intake_duration_secs, production_date, production_date_estimated, brand, category, entry_time, expert_review_time, id, usage_intensity, visual_condition, model_type, external_id, expert_explanation, notes, expert_decision) FROM stdin;
\.


--
-- Data for Name: device_analysis; Type: TABLE DATA; Schema: public; Owner: dss
--

COPY public.device_analysis (device_fail_during_waranty, estimated_quality_good, real_technical_age_mean, real_technical_age_std_dev, saleability, spare_parts_quality, analysis_time, device, id, model_version, age_category, model_decision, technical_condition) FROM stdin;
\.


--
-- Data for Name: device_category; Type: TABLE DATA; Schema: public; Owner: dss
--

COPY public.device_category (standard, id, category_eu10, category_eu6, display_name, explanation) FROM stdin;
f	1	Large household appliances	Large equipment	Central Heating	(household installed)
f	2	Consumer equipment	Large equipment	Photovoltaic Panels	(incl. inverters)
f	101	Large household appliances	Large equipment	Professional Heating & Ventilation	(excl. cooling equipment)
t	103	Large household appliances	Large equipment	Kitchen equipment	(e.g. large furnaces, ovens, cooking equipment)
t	104	Large household appliances	Large equipment	Washing Machines	(incl. combined dryers)
t	105	Large household appliances	Large equipment	Dryers	(wash dryers, centrifuges)
t	106	Large household appliances	Large equipment	Household Heating & Ventilation	(e.g. hoods, ventilators, space heaters)
t	108	Large household appliances	Temperature exchange equipment	Fridges	(incl. combi-fridges)
t	111	Large household appliances	Temperature exchange equipment	Air Conditioners	(household installed and portable)
t	112	Large household appliances	Temperature exchange equipment	Other cooling equipment	(e.g. dehumidifiers, heat pump dryers)
f	113	Large household appliances	Temperature exchange equipment	Professional cooling equipment	(e.g. large air conditioners, cooling displays)
t	114	Large household appliances	Small equipment	Microwaves	(incl. combined, excl. grills)
t	201	Small household appliances	Small equipment	Other small household equipment	(e.g. small ventilators, irons, clocks, adapters)
t	202	Small household appliances	Small equipment	Equipment for food preparation	(e.g. toaster, grills, food processing, frying pans)
t	203	Small household appliances	Small equipment	Small household equipment for hot water preparation	(e.g. coffee, tea, water cookers)
t	204	Small household appliances	Small equipment	Vacuum Cleaners	(excl. professional)
t	205	Small household appliances	Small equipment	Personal Care equipment	(e.g. toothbrushes, hairdryers, razors)
t	301	IT and telecommunications equipment	Small IT	Small IT equipment	(e.g. routers, mice, keyboards, external drives & accessories)
t	302	IT and telecommunications equipment	Small IT	Desktop PCs	(excl. monitors, accessories)
t	303	IT and telecommunications equipment	Screens and monitors	Laptops	(incl. tablets)
t	304	IT and telecommunications equipment	Small IT	Printers	(e.g. scanners, multi -functionals, faxes)
t	305	IT and telecommunications equipment	Small IT	Telecommunication equipment	(e.g. cordless phones, answering machines)
t	306	IT and telecommunications equipment	Small IT	Mobile Phones	(incl. smartphones, pagers)
f	307	IT and telecommunications equipment	Large equipment	Professional IT equipment	(e.g. servers, routers, data storage, copiers)
t	309	IT and telecommunications equipment	Screens and monitors	Flat Display Panel Monitors	(LCD, LED)
t	401	Consumer equipment	Small equipment	Small Consumer Electronics	(e.g. headphones, remote controls)
t	402	Consumer equipment	Small equipment	Portable Audio & Video	(e.g. MP3, e-readers, car navigation)
t	403	Consumer equipment	Small equipment	Music Instruments, Radio, Hi-Fi	(incl. audio sets)
t	404	Consumer equipment	Small equipment	Video	(e.g. Video recorders, DVD, Blue Ray, set-top boxes) and projectors
t	406	Consumer equipment	Small equipment	Cameras	(e.g. camcorders, photo & digital still cameras)
t	408	Consumer equipment	Screens and monitors	Flat Display Panel TVs	(LCD, LED, Plasma)
t	501	Lighting equipment	Small equipment	Small lighting equipment	(excl. LED & incandescent)
t	502	Lighting equipment	Lamps	Compact Fluorescent Lamps	(incl. retrofit & non-retrofit)
f	504	Lighting equipment	Lamps	Special Lamps	(e.g. professional mercury, high & low pressure sodium)
t	505	Lighting equipment	Lamps	LED Lamps	(incl. retrofit LED lamps)
t	506	Lighting equipment	Small equipment	Household Luminaires	(incl. household incandescent fittings & household LED luminaires)
f	507	Lighting equipment	Small equipment	Professional Luminaires	(offices, public space, industry)
t	601	Electrical and electronic tools	Small equipment	Household Tools	(e.g. drills, saws, high pressure cleaners, lawn mowers)
f	602	Electrical and electronic tools	Large equipment	Professional Tools	(e.g. for welding, soldering, milling)
t	701	Toys	Small equipment	Toys	(e.g. car racing sets, electric trains, music toys, biking computers, drones)
t	703	Toys	Large equipment	Leisure equipment	(e.g. sports equipment, electric bikes, juke boxes)
t	801	Medical devices	Small equipment	Household medical equipment	(e.g. thermometers, blood pressure meters)
f	802	Medical devices	Large equipment	Professional medical equipment	(e.g. hospital, dentist, diagnostics)
t	901	Monitoring and control instruments	Small equipment	Household Monitoring & Control equipment	(alarm, heat, smoke, excl. screens)
f	902	Monitoring and control instruments	Large equipment	Professional Monitoring & Control equipment	(e.g. laboratory, control panels)
f	1001	Automatic dispensers	Large equipment	Non-cooled Dispensers	(e.g. for vending, hot drinks, tickets, money)
f	1002	Automatic dispensers	Temperature exchange equipment	Cooled Dispensers	(e.g. for vending, cold drinks)
t	102	Large household appliances	Large equipment	Dishwashers	
t	109	Large household appliances	Temperature exchange equipment	Freezers	
t	308	IT and telecommunications equipment	Screens and monitors	Cathode Ray Tube Monitors	
t	702	Toys	Small IT	Game Consoles	
t	405	Consumer equipment	Small equipment	Speakers	
t	407	Consumer equipment	Screens and monitors	Cathode Ray Tube TVs	
t	503	Lighting equipment	Lamps	Straight Tube Fluorescent Lamps	
\.


--
-- Data for Name: device_category_model; Type: TABLE DATA; Schema: public; Owner: dss
--

COPY public.device_category_model (warranty_months, weibull_scale, weibull_shape, device_category, end_time, id, start_time) FROM stdin;
\N	14.21	2	1	\N	1	2025-10-06 16:47:49.965825+02
\N	25	3.5	2	\N	2	2025-10-06 16:47:49.965825+02
\N	17.52	1.95	101	\N	101	2025-10-06 16:47:49.965825+02
\N	14.2	1.64	102	\N	102	2025-10-06 16:47:49.965825+02
\N	18.04	2.47	103	\N	103	2025-10-06 16:47:49.965825+02
\N	15.16	2.2	104	\N	104	2025-10-06 16:47:49.965825+02
\N	15.73	2.58	105	\N	105	2025-10-06 16:47:49.965825+02
\N	13.47	2	106	\N	106	2025-10-06 16:47:49.965825+02
\N	16.43	2.2	108	\N	108	2025-10-06 16:47:49.965825+02
\N	24.2	2.74	109	\N	109	2025-10-06 16:47:49.965825+02
\N	14.52	2.69	111	\N	111	2025-10-06 16:47:49.965825+02
\N	13.56	2.39	112	\N	112	2025-10-06 16:47:49.965825+02
\N	20.56	2.44	113	\N	113	2025-10-06 16:47:49.965825+02
\N	14.07	1.9	114	\N	114	2025-10-06 16:47:49.965825+02
\N	8.17	1.25	201	\N	201	2025-10-06 16:47:49.965825+02
\N	11.22	2.06	202	\N	202	2025-10-06 16:47:49.965825+02
\N	7.8	1.73	203	\N	203	2025-10-06 16:47:49.965825+02
\N	10.25	1.45	204	\N	204	2025-10-06 16:47:49.965825+02
\N	10.67	1.26	205	\N	205	2025-10-06 16:47:49.965825+02
\N	5.91	1.25	301	\N	301	2025-10-06 16:47:49.965825+02
\N	8.95	1.58	302	\N	302	2025-10-06 16:47:49.965825+02
\N	6.57	1.6	303	\N	303	2025-10-06 16:47:49.965825+02
\N	9.91	1.68	304	\N	304	2025-10-06 16:47:49.965825+02
\N	7.22	1.24	305	\N	305	2025-10-06 16:47:49.965825+02
\N	6.26	1.56	306	\N	306	2025-10-06 16:47:49.965825+02
\N	7.78	1.46	307	\N	307	2025-10-06 16:47:49.965825+02
\N	12.53	2.41	308	\N	308	2025-10-06 16:47:49.965825+02
\N	7.39	2.33	309	\N	309	2025-10-06 16:47:49.965825+02
\N	9.87	1.3	401	\N	401	2025-10-06 16:47:49.965825+02
\N	7.97	0.79	402	\N	402	2025-10-06 16:47:49.965825+02
\N	15.54	2.09	403	\N	403	2025-10-06 16:47:49.965825+02
\N	10.47	1.67	404	\N	404	2025-10-06 16:47:49.965825+02
\N	10.78	1.49	405	\N	405	2025-10-06 16:47:49.965825+02
\N	8.12	1.41	406	\N	406	2025-10-06 16:47:49.965825+02
\N	12.08	2.49	407	\N	407	2025-10-06 16:47:49.965825+02
\N	11.75	2.01	408	\N	408	2025-10-06 16:47:49.965825+02
\N	8.72	1.42	501	\N	501	2025-10-06 16:47:49.965825+02
\N	8.43	1.6	502	\N	502	2025-10-06 16:47:49.965825+02
\N	8.43	1.93	503	\N	503	2025-10-06 16:47:49.965825+02
\N	6.9	1.6	504	\N	504	2025-10-06 16:47:49.965825+02
\N	11	1.42	505	\N	505	2025-10-06 16:47:49.965825+02
\N	16.59	2.34	506	\N	506	2025-10-06 16:47:49.965825+02
\N	11.84	2	507	\N	507	2025-10-06 16:47:49.965825+02
\N	11.28	1.82	601	\N	601	2025-10-06 16:47:49.965825+02
\N	15.5	2.5	602	\N	602	2025-10-06 16:47:49.965825+02
\N	4.56	1.43	701	\N	701	2025-10-06 16:47:49.965825+02
\N	4.78	1.14	702	\N	702	2025-10-06 16:47:49.965825+02
\N	11.56	2.4	703	\N	703	2025-10-06 16:47:49.965825+02
\N	13.46	1.99	801	\N	801	2025-10-06 16:47:49.965825+02
\N	13.52	2.41	802	\N	802	2025-10-06 16:47:49.965825+02
\N	5.89	1.55	901	\N	901	2025-10-06 16:47:49.965825+02
\N	11.56	1.92	902	\N	902	2025-10-06 16:47:49.965825+02
\N	10.06	2	1001	\N	1001	2025-10-06 16:47:49.965825+02
\N	10.06	2	1002	\N	1002	2025-10-06 16:47:49.965825+02
\.


--
-- Data for Name: device_type; Type: TABLE DATA; Schema: public; Owner: dss
--

COPY public.device_type (device_category, id, display_name, name) FROM stdin;
102	50	Dishwasher	dishwasher
103	51	Boiler	boiler
103	52	Hob (ceramic / induction/ solid plate) 	hob(ceramic/induction/solidplate)
103	53	Oven	oven
103	54	Range (combined stovetop and oven)	range(combinedstovetopandoven)
103	55	Stovetop	stovetop
104	56	Washing machine / Combi dryer	washingmachine/combidryer
105	57	Centrifuge	centrifuge
105	58	Wash dryer (non-heat pump)	washdryer(non-heatpump)
106	59	Heater	heater
106	60	Ventilator	ventilator
108	61	Fridge / combi freezer	fridge/combifreezer
109	62	Freezer	freezer
109	63	Ice cube maker	icecubemaker
111	64	Air conditioner	airconditioner
111	65	Air freshener / Air purifier	airfreshener/airpurifier
112	66	Dehumidifier	dehumidifier
112	67	Wash dryer (heat pump)	washdryer(heatpump)
114	68	Microwave /  Combi oven	microwave/combioven
201	69	Air pump	airpump
201	70	Alarm clock	alarmclock
201	71	Baby monitor	babymonitor
201	72	Battery	battery
201	73	Battery charger	batterycharger
201	74	Bicycle battery	bicyclebattery
201	75	Charger	charger
201	76	Clock	clock
201	77	Cooking timer	cookingtimer
201	78	Cool box	coolbox
201	79	Digital photo frame	digitalphotoframe
201	80	Dimmer	dimmer
201	81	Doorbell	doorbell
201	82	Electric blanket	electricblanket
201	83	Fan	fan
201	84	Heating pad / heat cushion	heatingpad/heatcushion
201	85	Humidifier	humidifier
201	86	Iron	iron
201	87	Laminator	laminator
201	88	Multimeter	multimeter
201	89	Pencil sharpener	pencilsharpener
201	90	Personal scale	personalscale
201	91	Polisher	polisher
201	92	Pond pump	pondpump
201	93	Power cabel	powercabel
201	94	Power cable reel	powercablereel
201	95	Power extension	powerextension
201	96	Power supply	powersupply
201	97	Powerbank	powerbank
201	98	Pruning shears / Garden shears	pruningshears/gardenshears
201	99	Stapler	stapler
201	100	Steam appliance (for textiles)	steamappliance(fortextiles)
201	101	Steam iron / Steam ironing station	steamiron/steamironingstation
201	102	Thermostat	thermostat
201	103	Time switch	timeswitch
201	104	Transformer	transformer
201	105	Travel alarm clock	travelalarmclock
201	106	Typewriter	typewriter
201	107	Ultrasonic cleaner	ultrasoniccleaner
201	108	Water pump	waterpump
201	109	Weather station	weatherstation
201	110	Window wiper	windowwiper
201	111	Wrist watch	wristwatch
202	112	Air fryer	airfryer
202	113	Blender	blender
202	114	Bread maker	breadmaker
202	115	Chopper	chopper
202	116	Citrus press	citruspress
202	117	Coffee grinder	coffeegrinder
202	118	Digital scale	digitalscale
202	119	Electric baking tray	electricbakingtray
202	120	Electric knife	electricknife
202	121	Electric pan	electricpan
202	122	Food processor	foodprocessor
202	123	Fryer	fryer
202	124	Griddle	griddle
202	125	Grill	grill
202	126	Grinding mill	grindingmill
202	127	Hand mixer	handmixer
202	128	Hot plate	hotplate
202	129	Ice cream maker	icecreammaker
202	130	Juice extractor / Juicer	juiceextractor/juicer
202	131	Kitchen scale	kitchenscale
202	132	Meat cutter	meatcutter
202	133	Milk frother	milkfrother
202	134	Pepper mill / Pepper grinder	peppermill/peppergrinder
202	135	Pizza oven	pizzaoven
202	136	Popcorn machine	popcornmachine
202	137	Pressure cooker	pressurecooker
202	138	Raclette	raclette
202	139	Rice cooker	ricecooker
202	140	Rollator	rollator
202	141	Slicer	slicer
202	142	Slow cooker	slowcooker
202	143	Smoothie maker	smoothiemaker
202	144	Soup maker	soupmaker
202	145	Stand mixer	standmixer
202	146	Steamer	steamer
202	147	Stick mixer (immersion blender)	stickmixer(immersionblender)
202	148	Table grill	tablegrill
202	149	Toaster	toaster
202	150	Vacuum sealer	vacuumsealer
202	151	Waffle iron	waffleiron
202	152	Yogurt machine	yogurtmachine
203	153	Drip coffee maker	dripcoffeemaker
203	154	Egg cooker	eggcooker
203	155	Espresso machine	espressomachine
203	156	Kettle	kettle
203	157	Percolator	percolator
203	158	Pod/Capsule machine	pod/capsulemachine
203	159	Teamaker / teasmade	teamaker/teasmade
204	160	Carpet cleaner	carpetcleaner
204	161	Handheld vacuum cleaner	handheldvacuumcleaner
204	162	Robotic vacuum cleaner	roboticvacuumcleaner
204	163	Upright vacuum cleaner	uprightvacuumcleaner
204	164	Vacuum cleaner	vacuumcleaner
204	165	Water vacuum cleaner	watervacuumcleaner
205	166	Beard trimmer	beardtrimmer
205	167	Clipper / trimmer	clipper/trimmer
205	168	Curler set	curlerset
205	169	Curling iron	curlingiron
205	170	Electric hairbrush	electrichairbrush
205	171	Electric toothbrush	electrictoothbrush
205	172	Epilator	epilator
205	173	Foot massage machine	footmassagemachine
205	174	Footbath	footbath
205	175	Hair clippers	hairclippers
205	176	Hair dryer	hairdryer
205	177	Hair straightener	hairstraightener
205	178	Hair styler	hairstyler
205	179	Make-up mirror	make-upmirror
205	180	Massage equipment	massageequipment
205	181	Nail care	nailcare
205	182	Oral shower	oralshower
205	183	Pedicure appliance	pedicureappliance
205	184	Shaver	shaver
205	185	Toothbrush	toothbrush
205	186	Water flosser	waterflosser
301	187	Computer power supply	computerpowersupply
301	188	Extension cord	extensioncord
301	189	External hard drive	externalharddrive
301	190	Hard disk drive	harddiskdrive
301	191	Keyboard (computer)	keyboard(computer)
301	192	Mouse	mouse
301	193	PC accessory	pcaccessory
301	194	PC cable	pccable
301	195	Router	router
301	196	Switch	switch
301	197	Touchpad / trackpad	touchpad/trackpad
302	198	Desktop computer	desktopcomputer
303	199	E-reader / E-book reader	e-reader/e-bookreader
303	200	Laptop	laptop
303	201	Tablet	tablet
304	202	Printer	printer
304	203	Printer / Copier	printer/copier
304	204	Printer / Copier / Scanner	printer/copier/scanner
304	205	Printer / Copier / Scanner / Fax	printer/copier/scanner/fax
305	206	Telephone (not mobile or smartphone)	telephone(notmobileorsmartphone)
306	207	Smart Phone / Pager	smartphone/pager
306	208	Mobile phone / Cell phone	mobilephone/cellphone
401	209	Calculator	calculator
401	210	Earbuds	earbuds
401	211	Headphones	headphones
401	212	Headset	headset
401	213	Hearing aid	hearingaid
401	214	MP3 player	mp3player
401	215	Remote control	remotecontrol
401	216	Voice recorder	voicerecorder
402	217	Alarm clock  / radio	alarmclock/radio
402	218	Car radio	carradio
402	219	DAB radio	dabradio
402	220	Navigation system	navigationsystem
402	221	Portable audio	portableaudio
402	222	Portable cassette player	portablecassetteplayer
402	223	Portable radio	portableradio
402	224	Portable radio / CD player	portableradio/cdplayer
402	225	Portable radio / Tape recorder	portableradio/taperecorder
403	226	Amplifier	amplifier
403	227	Blu Ray Player	blurayplayer
403	228	Cassette player	cassetteplayer
403	229	CD player	cdplayer
403	230	Electric guitar	electricguitar
403	231	Electric piano	electricpiano
403	232	Guitar pedal	guitarpedal
403	233	Karaokeset	karaokeset
403	234	Keyboard (musical instrument)	keyboard(musicalinstrument)
403	235	Microphone	microphone
403	236	Mini stereoset	ministereoset
403	237	Radio / Cassette player	radio/cassetteplayer
403	238	Radio / CD player	radio/cdplayer
403	239	Radio / CD player / Cassette player	radio/cdplayer/cassetteplayer
403	240	Receiver	receiver
403	241	Sound mixer	soundmixer
403	242	Stereoset (hi-fi set)	stereoset(hi-fiset)
403	243	Tape recorder	taperecorder
403	244	Tuner	tuner
403	245	Turntable	turntable
404	246	Beamer	beamer
404	247	Decoder TV	decodertv
404	248	DVD Cinema System	dvdcinemasystem
404	249	DVD player / recorder	dvdplayer/recorder
404	250	Film projector	filmprojector
404	251	Home cinema	homecinema
404	252	Set-top box	set-topbox
404	253	Slide projector	slideprojector
404	254	Video tape player / recorder	videotapeplayer/recorder
405	255	Bluetooth speaker	bluetoothspeaker
405	256	Soundbar	soundbar
405	257	Speaker	speaker
406	258	Digital compact camera	digitalcompactcamera
406	259	Photo camera	photocamera
406	260	Video camera	videocamera
407	261	Tube Television	tubetelevision
408	262	Flat Display Panel Television (LCD, LED, Plasma)	flatdisplaypaneltelevision(lcd,led,plasma)
501	263	Small lighting equipment (excl. LED & incandescent)	smalllightingequipment(excl.led&incandescent)
502	264	Compact Fluorescent Lamp (CFL)	compactfluorescentlamp(cfl)
503	265	Straight Tube Fluorescent Lamp (LFL, TL)	straighttubefluorescentlamp(lfl,tl)
505	266	LED Lamp	ledlamp
506	267	Bicycle light	bicyclelight
506	268	Ceiling lamp	ceilinglamp
506	269	Christmas decoration	christmasdecoration
506	270	Decorative or safety lights	decorativeorsafetylights
506	271	Desk lamp	desklamp
506	272	Fairy lights	fairylights
506	273	Floor lamp	floorlamp
506	274	Magnifier with light	magnifierwithlight
506	275	Night light	nightlight
506	276	Outdoor lamp	outdoorlamp
506	277	Reading light	readinglight
506	278	Solar lamp	solarlamp
506	279	Table lamp	tablelamp
506	280	Torch	torch
601	281	Air compressor	aircompressor
601	282	Angle grinder / Disc cutter	anglegrinder/disccutter
601	283	Bag sewing machine	bagsewingmachine
601	284	Barometer	barometer
601	285	Beer tap	beertap
601	286	Belt sander	beltsander
601	287	Cable reel	cablereel
601	288	Camera, analog	camera,analog
601	289	Chainsaw	chainsaw
601	290	Circular saw	circularsaw
601	291	Cut off saw	cutoffsaw
601	292	Cutting machine	cuttingmachine
601	293	Dremel tool	dremeltool
601	294	Drilling machine	drillingmachine
601	295	Drying hood	dryinghood
601	296	Edge cutter	edgecutter
601	297	Electric bed	electricbed
601	298	Extractor hood	extractorhood
601	299	Fitness machine	fitnessmachine
601	300	Fridge	fridge
601	301	Glue gun	gluegun
601	302	Gourmet set	gourmetset
601	303	Grinding machine	grindingmachine
601	304	Hammer drill	hammerdrill
601	305	Hand drill	handdrill
601	306	Hedge shear / hedge trimmer	hedgeshear/hedgetrimmer
601	307	Jigsaw	jigsaw
601	308	Lawnmower	lawnmower
601	309	Leaf blower	leafblower
601	310	Lighter	lighter
601	311	Milling cutter	millingcutter
601	312	Mobility scooter	mobilityscooter
601	313	Mop machine	mopmachine
601	314	Multitool	multitool
601	315	Nail milling machine	nailmillingmachine
601	316	Oil filled radiator (mobile)	oilfilledradiator(mobile)
601	317	Overlock machine	overlockmachine
601	318	Paint burner	paintburner
601	319	Saber saw / reciprocating saw	sabersaw/reciprocatingsaw
601	320	Sander	sander
601	321	Sawing machine	sawingmachine
601	322	Scarifier	scarifier
601	323	Screwdriver / Drilling machine	screwdriver/drillingmachine
601	324	Sewing machine	sewingmachine
601	325	Shredder	shredder
601	326	Soldering iron	solderingiron
601	327	Steam cleaner	steamcleaner
601	328	Straight grinder	straightgrinder
601	329	Strimmer	strimmer
601	330	Tacker	tacker
601	331	Water blaster / High-pressure cleaner	waterblaster/high-pressurecleaner
601	332	Window washer	windowwasher
701	333	Drone	drone
701	334	Electric train	electrictrain
701	335	Game	game
701	336	Hoverboard	hoverboard
701	337	Music box (toy)	musicbox(toy)
701	338	Racing track	racingtrack
701	339	Remote controlled car	remotecontrolledcar
701	340	Robot	robot
701	341	Singing doll	singingdoll
701	342	Teddy bear	teddybear
701	343	Toy	toy
701	344	Toy piano	toypiano
702	345	Game console	gameconsole
702	346	Playstation	playstation
702	347	Wii	wii
703	348	Electric bicycle	electricbicycle
801	349	Blood pressure monitor	bloodpressuremonitor
801	350	Thermometer	thermometer
901	351	Smoke detector	smokedetector
\.


--
-- Data for Name: device_type_raw; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.device_type_raw (unu_key, device_type) FROM stdin;
102	Dishwasher
103	Boiler
103	Hob (ceramic / induction/ solid plate) 
103	Oven
103	Range (combined stovetop and oven)
103	Stovetop
104	Washing machine / Combi dryer
105	Centrifuge
105	Wash dryer (non-heat pump)
106	Heater
106	Ventilator
108	Fridge / combi freezer
109	Freezer
109	Ice cube maker
111	Air conditioner
111	Air freshener / Air purifier
112	Dehumidifier
112	Wash dryer (heat pump)
114	Microwave /  Combi oven
201	Air pump
201	Alarm clock
201	Baby monitor
201	Battery
201	Battery charger
201	Bicycle battery
201	Charger
201	Clock
201	Cooking timer
201	Cool box
201	Digital photo frame
201	Dimmer
201	Doorbell
201	Electric blanket
201	Fan
201	Heating pad / heat cushion
201	Humidifier
201	Iron
201	Laminator
201	Multimeter
201	Pencil sharpener
201	Personal scale
201	Polisher
201	Pond pump
201	Power cabel
201	Power cable reel
201	Power extension
201	Power supply
201	Powerbank
201	Pruning shears / Garden shears
201	Stapler
201	Steam appliance (for textiles)
201	Steam iron / Steam ironing station
201	Thermostat
201	Time switch
201	Transformer
201	Travel alarm clock
201	Typewriter
201	Ultrasonic cleaner
201	Water pump
201	Weather station
201	Window wiper
201	Wrist watch
202	Air fryer
202	Blender
202	Bread maker
202	Chopper
202	Citrus press
202	Coffee grinder
202	Digital scale
202	Electric baking tray
202	Electric knife
202	Electric pan
202	Food processor
202	Fryer
202	Griddle
202	Grill
202	Grinding mill
202	Hand mixer
202	Hot plate
202	Ice cream maker
202	Juice extractor / Juicer
202	Kitchen scale
202	Meat cutter
202	Milk frother
202	Pepper mill / Pepper grinder
202	Pizza oven
202	Popcorn machine
202	Pressure cooker
202	Raclette
202	Rice cooker
202	Rollator
202	Slicer
202	Slow cooker
202	Smoothie maker
202	Soup maker
202	Stand mixer
202	Steamer
202	Stick mixer (immersion blender)
202	Table grill
202	Toaster
202	Vacuum sealer
202	Waffle iron
202	Yogurt machine
203	Drip coffee maker
203	Egg cooker
203	Espresso machine
203	Kettle
203	Percolator
203	Pod/Capsule machine
203	Teamaker / teasmade
204	Carpet cleaner
204	Handheld vacuum cleaner
204	Robotic vacuum cleaner
204	Upright vacuum cleaner
204	Vacuum cleaner
204	Water vacuum cleaner
205	Beard trimmer
205	Clipper / trimmer
205	Curler set
205	Curling iron
205	Electric hairbrush
205	Electric toothbrush
205	Epilator
205	Foot massage machine
205	Footbath
205	Hair clippers
205	Hair dryer
205	Hair straightener
205	Hair styler
205	Make-up mirror
205	Massage equipment
205	Nail care
205	Oral shower
205	Pedicure appliance
205	Shaver
205	Toothbrush
205	Water flosser
301	Computer power supply
301	Extension cord
301	External hard drive
301	Hard disk drive
301	Keyboard (computer)
301	Mouse
301	PC accessory
301	PC cable
301	Router
301	Switch
301	Touchpad / trackpad
302	Desktop computer
303	E-reader / E-book reader
303	Laptop
303	Tablet
304	Printer
304	Printer / Copier
304	Printer / Copier / Scanner
304	Printer / Copier / Scanner / Fax
305	Telephone (not mobile or smartphone)
306	Smart Phone / Pager
306	Mobile phone / Cell phone
401	Calculator
401	Earbuds
401	Headphones
401	Headset
401	Hearing aid
401	MP3 player
401	Remote control
401	Voice recorder
402	Alarm clock  / radio
402	Car radio
402	DAB radio
402	Navigation system
402	Portable audio
402	Portable cassette player
402	Portable radio
402	Portable radio / CD player
402	Portable radio / Tape recorder
403	Amplifier
403	Blu Ray Player
403	Cassette player
403	CD player
403	Electric guitar
403	Electric piano
403	Guitar pedal
403	Karaokeset
403	Keyboard (musical instrument)
403	Microphone
403	Mini stereoset
403	Radio / Cassette player
403	Radio / CD player
403	Radio / CD player / Cassette player
403	Receiver
403	Sound mixer
403	Stereoset (hi-fi set)
403	Tape recorder
403	Tuner
403	Turntable
404	Beamer
404	Decoder TV
404	DVD Cinema System
404	DVD player / recorder
404	Film projector
404	Home cinema
404	Set-top box
404	Slide projector
404	Video tape player / recorder
405	Bluetooth speaker
405	Soundbar
405	Speaker
406	Digital compact camera
406	Photo camera
406	Video camera
407	Tube Television
408	Flat Display Panel Television (LCD, LED, Plasma)
501	Small lighting equipment (excl. LED & incandescent)
502	Compact Fluorescent Lamp (CFL)
503	Straight Tube Fluorescent Lamp (LFL, TL)
505	LED Lamp
506	Bicycle light
506	Ceiling lamp
506	Christmas decoration
506	Decorative or safety lights
506	Desk lamp
506	Fairy lights
506	Floor lamp
506	Magnifier with light
506	Night light
506	Outdoor lamp
506	Reading light
506	Solar lamp
506	Table lamp
506	Torch
601	Air compressor
601	Angle grinder / Disc cutter
601	Bag sewing machine
601	Barometer
601	Beer tap
601	Belt sander
601	Cable reel
601	Camera, analog
601	Chainsaw
601	Circular saw
601	Cut off saw
601	Cutting machine
601	Dremel tool
601	Drilling machine
601	Drying hood
601	Edge cutter
601	Electric bed
601	Extractor hood
601	Fitness machine
601	Fridge
601	Glue gun
601	Gourmet set
601	Grinding machine
601	Hammer drill
601	Hand drill
601	Hedge shear / hedge trimmer
601	Jigsaw
601	Lawnmower
601	Leaf blower
601	Lighter
601	Milling cutter
601	Mobility scooter
601	Mop machine
601	Multitool
601	Nail milling machine
601	Oil filled radiator (mobile)
601	Overlock machine
601	Paint burner
601	Saber saw / reciprocating saw
601	Sander
601	Sawing machine
601	Scarifier
601	Screwdriver / Drilling machine
601	Sewing machine
601	Shredder
601	Soldering iron
601	Steam cleaner
601	Straight grinder
601	Strimmer
601	Tacker
601	Water blaster / High-pressure cleaner
601	Window washer
701	Drone
701	Electric train
701	Game
701	Hoverboard
701	Music box (toy)
701	Racing track
701	Remote controlled car
701	Robot
701	Singing doll
701	Teddy bear
701	Toy
701	Toy piano
702	Game console
702	Playstation
702	Wii
703	Electric bicycle
801	Blood pressure monitor
801	Thermometer
901	Smoke detector
\.


--
-- Data for Name: model_parameter_set; Type: TABLE DATA; Schema: public; Owner: dss
--

COPY public.model_parameter_set (default_warranty_months, default_weibull_scale, default_weibull_shape, max_fail_in_warranty_chance, min_saleability_good_chance, min_spare_parts_good_chance, end_time, id, start_time) FROM stdin;
6	10	2	0.06	0.5	0.5	\N	50	2025-10-06 16:47:50.029303+02
\.


--
-- Data for Name: model_version; Type: TABLE DATA; Schema: public; Owner: dss
--

COPY public.model_version (id, model_timestamp, version_id, description) FROM stdin;
50	2025-10-06 16:47:50.022964+02	1	Initial version
\.


--
-- Data for Name: ords_product_category; Type: TABLE DATA; Schema: public; Owner: dss
--

COPY public.ords_product_category (device_category, id, name, description) FROM stdin;
111	1	Aircon/dehumidifier	Home/office appliance that adjusts ambient air quality.
201	2	Battery/charger/adapter	e.g. mobile phone charger, portable battery.
506	3	Decorative or safety lights	e.g. bike lights, fairy lights, Christmas lights.
302	4	Desktop computer	e.g. tower, mini tower, midi tower, desktop.
406	5	Digital compact camera	e.g. smaller electronic cameras.
406	6	DSLR/video camera	e.g. larger electronic cameras.
201	7	Fan	e.g. cooling fan, fan heater.
408	8	Flat screen	TVs and monitors.
205	9	Hair & beauty item	e.g. hair straightener, toothbrush, shaver.
401	10	Handheld entertainment device	e.g. iPod, Walkman, Gameboy.
401	11	Headphones	e.g. over-ear, earpods.
403	12	Hi-Fi integrated	e.g. Boombox, stereo.
403	13	Hi-Fi separates	e.g. amplifier, speaker, turntable.
203	14	Kettle	Kitchen appliance for boiling water.
506	15	Lamp	e.g. desk lamp, floor lamp.
303	16	Laptop	Portable computer.
601	17	Large home electrical	e.g lawnmower, fitness machine.
601	18	Misc	Any electronic device that does not fit in another category.
306	19	Mobile	Any hand-held smartphone or other telecommunications device.
403	20	Musical instrument	Any powered instrument e.g. keyboard, guitar.
601	21	Paper shredder	Home/office appliance for shredding documents.
301	22	PC accessory	e.g. mouse, keyboard, webcam.
402	23	Portable radio	e.g. radio alarm, transistor radio.
601	24	Power tool	Any powered DIY or gardening tool, e.g. leaf blower, drill.
304	25	Printer/scanner	Any inkjet, laserjet, scanner, copier or combination appliance.
201	26	Projector	e.g. slide projector, video projector, digital projector.
601	27	Sewing machine	Home appliance for stitching fabric.
201	28	Small home electrical	e.g. baby monitor, doorbell, multimeter.
202	29	Small kitchen item	e.g. breadmaker, rice cooker, popcorn machine.
303	30	Tablet	e.g. Kindle, Fire, satnav.
202	31	Toaster	Kitchen appliance for browning baked goods.
701	32	Toy	Any mains or battery powered toy.
404	33	TV and gaming-related accessories	e.g. set-top box, DVD player, games controller.
204	34	Vacuum	Home appliance for sucking dust and dirt.
201	35	Watch/clock	Any electronic time-keeping or fitness monitoring device.
203	36	Coffee maker	e.g. Nespresso, electronic filter or espresso machine.
202	37	Food processor	e.g. multi processor, blender, juicer, coffee grinder, stick blender, hand mixer.
702	38	Games console	e.g. Playstation, XBox. Note that a small console may be classified as a Hand-held entertainment device.
205	39	Hair dryer	Appliance for hair drying and styling with warm air.
201	40	Iron	e.g. clothes iron, steam iron.
\.


--
-- Data for Name: unu_keys; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.unu_keys (unu_key, description, category_eu6, category_eu10, shape, scale, standard) FROM stdin;
1	 Central Heating (household installed)	 Large equipment	 Large household appliances	2	14,21	N
2	 Photovoltaic Panels (incl. inverters)	 Large equipment	 Consumer equipment	3,5	25	N
101	 Professional Heating & Ventilation (excl. cooling equipment)	 Large equipment	 Large household appliances	1,95	17,52	N
102	 Dishwashers	 Large equipment	 Large household appliances	1,64	14,2	Y
103	 Kitchen equipment (e.g. large furnaces, ovens, cooking equipment)	 Large equipment	 Large household appliances	2,47	18,04	Y
104	 Washing Machines (incl. combined dryers)	 Large equipment	 Large household appliances	2,2	15,16	Y
105	 Dryers (wash dryers, centrifuges)	 Large equipment	 Large household appliances	2,58	15,73	Y
106	 Household Heating & Ventilation (e.g. hoods, ventilators, space heaters)	 Large equipment	 Large household appliances	2	13,47	Y
108	 Fridges (incl. combi-fridges) 	 Temperature exchange equipment	 Large household appliances	2,2	16,43	Y
109	 Freezers 	 Temperature exchange equipment	 Large household appliances	2,74	24,2	Y
111	 Air Conditioners (household installed and portable) 	 Temperature exchange equipment	 Large household appliances	2,69	14,52	Y
112	 Other cooling equipment (e.g. dehumidifiers, heat pump dryers) 	 Temperature exchange equipment	 Large household appliances	2,39	13,56	Y
113	 Professional cooling equipment (e.g. large air conditioners, cooling displays) 	 Temperature exchange equipment	 Large household appliances	2,44	20,56	N
114	 Microwaves (incl. combined, excl. grills) 	 Small equipment	 Large household appliances	1,9	14,07	Y
201	 Other small household equipment (e.g. small ventilators, irons, clocks, adapters) 	 Small equipment	 Small household appliances	1,25	8,17	Y
202	 Equipment for food preparation (e.g. toaster, grills, food processing, frying pans) 	 Small equipment	 Small household appliances	2,06	11,22	Y
203	 Small household equipment for hot water preparation (e.g. coffee, tea, water cookers) 	 Small equipment	 Small household appliances	1,73	7,8	Y
204	 Vacuum Cleaners (excl. professional) 	 Small equipment	 Small household appliances	1,45	10,25	Y
205	 Personal Care equipment (e.g. toothbrushes, hairdryers, razors) 	 Small equipment	 Small household appliances	1,26	10,67	Y
301	 Small IT equipment (e.g. routers, mice, keyboards, external drives & accessories) 	 Small IT	 IT and telecommunications equipment	1,25	5,91	Y
302	 Desktop PCs (excl. monitors, accessories) 	 Small IT	 IT and telecommunications equipment	1,58	8,95	Y
303	 Laptops (incl. tablets) 	 Screens and monitors	 IT and telecommunications equipment	1,6	6,57	Y
304	 Printers (e.g. scanners, multi -functionals, faxes) 	 Small IT	 IT and telecommunications equipment	1,68	9,91	Y
305	 Telecommunication equipment (e.g. cordless phones, answering machines) 	 Small IT	 IT and telecommunications equipment	1,24	7,22	Y
306	 Mobile Phones (incl. smartphones, pagers) 	 Small IT	 IT and telecommunications equipment	1,56	6,26	Y
307	 Professional IT equipment (e.g. servers, routers, data storage, copiers)	 Large equipment	 IT and telecommunications equipment	1,46	7,78	N
308	 Cathode Ray Tube Monitors 	 Screens and monitors	 IT and telecommunications equipment	2,41	12,53	Y
309	 Flat Display Panel Monitors (LCD, LED) 	 Screens and monitors	 IT and telecommunications equipment	2,33	7,39	Y
401	 Small Consumer Electronics (e.g. headphones, remote controls) 	 Small equipment	 Consumer equipment	1,3	9,87	Y
402	 Portable Audio & Video (e.g. MP3, e-readers, car navigation) 	 Small equipment	 Consumer equipment	0,79	7,97	Y
403	 Music Instruments, Radio, Hi-Fi (incl. audio sets) 	 Small equipment	 Consumer equipment	2,09	15,54	Y
404	 Video (e.g. Video recorders, DVD, Blue Ray, set-top boxes) and projectors 	 Small equipment	 Consumer equipment	1,67	10,47	Y
405	 Speakers 	 Small equipment	 Consumer equipment	1,49	10,78	Y
406	 Cameras (e.g. camcorders, photo & digital still cameras) 	 Small equipment	 Consumer equipment	1,41	8,12	Y
407	 Cathode Ray Tube TVs 	 Screens and monitors	 Consumer equipment	2,49	12,08	Y
408	 Flat Display Panel TVs (LCD, LED, Plasma) 	 Screens and monitors	 Consumer equipment	2,01	11,75	Y
501	 Small lighting equipment (excl. LED & incandescent) 	 Small equipment	 Lighting equipment	1,42	8,72	Y
502	 Compact Fluorescent Lamps (incl. retrofit & non-retrofit) 	Lamps	 Lighting equipment	1,6	8,43	Y
503	 Straight Tube Fluorescent Lamps 	Lamps	 Lighting equipment	1,93	8,43	Y
504	 Special Lamps (e.g. professional mercury, high & low pressure sodium) 	Lamps	 Lighting equipment	1,6	6,9	N
505	 LED Lamps (incl. retrofit LED lamps) 	Lamps	 Lighting equipment	1,42	11	Y
506	 Household Luminaires (incl. household incandescent fittings & household LED luminaires) 	 Small equipment	 Lighting equipment	2,34	16,59	Y
507	 Professional Luminaires (offices, public space, industry) 	 Small equipment	 Lighting equipment	2	11,84	N
601	 Household Tools (e.g. drills, saws, high pressure cleaners, lawn mowers) 	 Small equipment	 Electrical and electronic tools	1,82	11,28	Y
602	 Professional Tools (e.g. for welding, soldering, milling)	 Large equipment	 Electrical and electronic tools	2,5	15,5	N
701	 Toys (e.g. car racing sets, electric trains, music toys, biking computers, drones) 	 Small equipment	 Toys	1,43	4,56	Y
702	 Game Consoles 	 Small IT	 Toys	1,14	4,78	Y
703	 Leisure equipment (e.g. sports equipment, electric bikes, juke boxes)	 Large equipment	 Toys	2,4	11,56	Y
801	 Household medical equipment (e.g. thermometers, blood pressure meters) 	 Small equipment	 Medical devices	1,99	13,46	Y
802	 Professional medical equipment (e.g. hospital, dentist, diagnostics)	 Large equipment	 Medical devices	2,41	13,52	N
901	 Household Monitoring & Control equipment (alarm, heat, smoke, excl. screens) 	 Small equipment	 Monitoring and control instruments	1,55	5,89	Y
902	 Professional Monitoring & Control equipment (e.g. laboratory, control panels)	 Large equipment	 Monitoring and control instruments	1,92	11,56	N
1001	 Non-cooled Dispensers (e.g. for vending, hot drinks, tickets, money)	 Large equipment	 Automatic dispensers	2	10,06	N
1002	 Cooled Dispensers (e.g. for vending, cold drinks) 	 Temperature exchange equipment	 Automatic dispensers	2	10,06	N
\.


--
-- Name: brand_category_model_seq; Type: SEQUENCE SET; Schema: public; Owner: dss
--

SELECT pg_catalog.setval('public.brand_category_model_seq', 50, false);


--
-- Name: brand_seq; Type: SEQUENCE SET; Schema: public; Owner: dss
--

SELECT pg_catalog.setval('public.brand_seq', 497, true);


--
-- Name: device_analysis_seq; Type: SEQUENCE SET; Schema: public; Owner: dss
--

SELECT pg_catalog.setval('public.device_analysis_seq', 50, false);


--
-- Name: device_category_model_seq; Type: SEQUENCE SET; Schema: public; Owner: dss
--

SELECT pg_catalog.setval('public.device_category_model_seq', 50, false);


--
-- Name: device_seq; Type: SEQUENCE SET; Schema: public; Owner: dss
--

SELECT pg_catalog.setval('public.device_seq', 50, false);


--
-- Name: device_type_seq; Type: SEQUENCE SET; Schema: public; Owner: dss
--

SELECT pg_catalog.setval('public.device_type_seq', 351, true);


--
-- Name: model__version_seq; Type: SEQUENCE SET; Schema: public; Owner: dss
--

SELECT pg_catalog.setval('public.model__version_seq', 50, true);


--
-- Name: model_parameter_set_seq; Type: SEQUENCE SET; Schema: public; Owner: dss
--

SELECT pg_catalog.setval('public.model_parameter_set_seq', 50, true);


--
-- Name: brand_category_model brand_category_model_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.brand_category_model
    ADD CONSTRAINT brand_category_model_pkey PRIMARY KEY (id);


--
-- Name: brand brand_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.brand
    ADD CONSTRAINT brand_pkey PRIMARY KEY (id);


--
-- Name: brand cs_brand_name_unique; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.brand
    ADD CONSTRAINT cs_brand_name_unique UNIQUE (name);


--
-- Name: device_type cs_device_type_unique; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_type
    ADD CONSTRAINT cs_device_type_unique UNIQUE (name);


--
-- Name: device cs_external_id_unique; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device
    ADD CONSTRAINT cs_external_id_unique UNIQUE (external_id);


--
-- Name: model_version cs_model_version_unique; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.model_version
    ADD CONSTRAINT cs_model_version_unique UNIQUE (version_id);


--
-- Name: device_analysis device_analysis_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_analysis
    ADD CONSTRAINT device_analysis_pkey PRIMARY KEY (id);


--
-- Name: device_category_model device_category_model_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_category_model
    ADD CONSTRAINT device_category_model_pkey PRIMARY KEY (id);


--
-- Name: device_category device_category_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_category
    ADD CONSTRAINT device_category_pkey PRIMARY KEY (id);


--
-- Name: device device_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device
    ADD CONSTRAINT device_pkey PRIMARY KEY (id);


--
-- Name: device_type device_type_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_type
    ADD CONSTRAINT device_type_pkey PRIMARY KEY (id);


--
-- Name: device_type_raw device_type_unique; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.device_type_raw
    ADD CONSTRAINT device_type_unique UNIQUE (device_type);


--
-- Name: model_parameter_set model_parameter_set_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.model_parameter_set
    ADD CONSTRAINT model_parameter_set_pkey PRIMARY KEY (id);


--
-- Name: model_version model_version_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.model_version
    ADD CONSTRAINT model_version_pkey PRIMARY KEY (id);


--
-- Name: ords_product_category ords_product_category_pkey; Type: CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.ords_product_category
    ADD CONSTRAINT ords_product_category_pkey PRIMARY KEY (id);


--
-- Name: unu_keys unu_keys_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.unu_keys
    ADD CONSTRAINT unu_keys_pkey PRIMARY KEY (unu_key);


--
-- Name: device_analysis bcm_model_version_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_analysis
    ADD CONSTRAINT bcm_model_version_fk FOREIGN KEY (model_version) REFERENCES public.model_version(id);


--
-- Name: device_category_model dcm_device_category_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_category_model
    ADD CONSTRAINT dcm_device_category_fk FOREIGN KEY (device_category) REFERENCES public.device_category(id);


--
-- Name: device_analysis device_analysis_device_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_analysis
    ADD CONSTRAINT device_analysis_device_fk FOREIGN KEY (device) REFERENCES public.device(id);


--
-- Name: device device_brand_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device
    ADD CONSTRAINT device_brand_fk FOREIGN KEY (brand) REFERENCES public.brand(id);


--
-- Name: device device_category_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device
    ADD CONSTRAINT device_category_fk FOREIGN KEY (category) REFERENCES public.device_category(id);


--
-- Name: device_type device_type_category_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.device_type
    ADD CONSTRAINT device_type_category_fk FOREIGN KEY (device_category) REFERENCES public.device_category(id);


--
-- Name: ords_product_category ords_product_category_device_category_fk; Type: FK CONSTRAINT; Schema: public; Owner: dss
--

ALTER TABLE ONLY public.ords_product_category
    ADD CONSTRAINT ords_product_category_device_category_fk FOREIGN KEY (device_category) REFERENCES public.device_category(id);


--
-- PostgreSQL database dump complete
--

\unrestrict Tpf561zzIDhGqidDKEjeMXkWW2LsvhqeVLkN2MamytceV0gGzZr5L9hR2fzaLdX

