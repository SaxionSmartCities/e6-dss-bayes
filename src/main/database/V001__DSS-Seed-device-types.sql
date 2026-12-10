--
-- PostgreSQL database dump
--

\restrict 1Cs1AasMT0TjtSwrR78cIhXKLmnzlIxmy4zg3brnCqGeT0XfiD8yeeVSghZl0eb

-- Dumped from database version 17.10
-- Dumped by pg_dump version 17.10

-- Started on 2026-12-10 10:35:55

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

--
-- TOC entry 5003 (class 0 OID 72633)
-- Dependencies: 225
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
-- TOC entry 5004 (class 0 OID 72641)
-- Dependencies: 226
-- Data for Name: brand_category_model; Type: TABLE DATA; Schema: public; Owner: dss
--

COPY public.brand_category_model (weibull_scale_factor, weibull_shape_factor, end_time, id, start_time, brand_category) FROM stdin;
1.3	1.25	\N	1	2025-10-06 12:28:39.098006+02	A
1	1	\N	2	2025-10-06 12:28:39.100155+02	B
0.77	0.8	\N	3	2025-10-06 12:28:39.100691+02	C
\.


--
-- TOC entry 5007 (class 0 OID 72669)
-- Dependencies: 229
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
-- TOC entry 5009 (class 0 OID 72679)
-- Dependencies: 231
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
-- TOC entry 5011 (class 0 OID 72691)
-- Dependencies: 233
-- Data for Name: model_version; Type: TABLE DATA; Schema: public; Owner: dss
--

COPY public.model_version (id, model_timestamp, version_id, description) FROM stdin;
50	2025-10-06 12:28:39.142116+02	1	Initial version
\.



--
-- TOC entry 5008 (class 0 OID 72674)
-- Dependencies: 230
-- Data for Name: device_category_model; Type: TABLE DATA; Schema: public; Owner: dss
--

COPY public.device_category_model (warranty_months, weibull_scale, weibull_shape, device_category, end_time, id, start_time) FROM stdin;
\N	14.21	2	1	\N	1	2025-10-06 12:28:39.113856+02
\N	25	3.5	2	\N	2	2025-10-06 12:28:39.113856+02
\N	17.52	1.95	101	\N	101	2025-10-06 12:28:39.113856+02
\N	14.2	1.64	102	\N	102	2025-10-06 12:28:39.113856+02
\N	18.04	2.47	103	\N	103	2025-10-06 12:28:39.113856+02
\N	15.16	2.2	104	\N	104	2025-10-06 12:28:39.113856+02
\N	15.73	2.58	105	\N	105	2025-10-06 12:28:39.113856+02
\N	13.47	2	106	\N	106	2025-10-06 12:28:39.113856+02
\N	16.43	2.2	108	\N	108	2025-10-06 12:28:39.113856+02
\N	24.2	2.74	109	\N	109	2025-10-06 12:28:39.113856+02
\N	14.52	2.69	111	\N	111	2025-10-06 12:28:39.113856+02
\N	13.56	2.39	112	\N	112	2025-10-06 12:28:39.113856+02
\N	20.56	2.44	113	\N	113	2025-10-06 12:28:39.113856+02
\N	14.07	1.9	114	\N	114	2025-10-06 12:28:39.113856+02
\N	8.17	1.25	201	\N	201	2025-10-06 12:28:39.113856+02
\N	11.22	2.06	202	\N	202	2025-10-06 12:28:39.113856+02
\N	7.8	1.73	203	\N	203	2025-10-06 12:28:39.113856+02
\N	10.25	1.45	204	\N	204	2025-10-06 12:28:39.113856+02
\N	10.67	1.26	205	\N	205	2025-10-06 12:28:39.113856+02
\N	5.91	1.25	301	\N	301	2025-10-06 12:28:39.113856+02
\N	8.95	1.58	302	\N	302	2025-10-06 12:28:39.113856+02
\N	6.57	1.6	303	\N	303	2025-10-06 12:28:39.113856+02
\N	9.91	1.68	304	\N	304	2025-10-06 12:28:39.113856+02
\N	7.22	1.24	305	\N	305	2025-10-06 12:28:39.113856+02
\N	6.26	1.56	306	\N	306	2025-10-06 12:28:39.113856+02
\N	7.78	1.46	307	\N	307	2025-10-06 12:28:39.113856+02
\N	12.53	2.41	308	\N	308	2025-10-06 12:28:39.113856+02
\N	7.39	2.33	309	\N	309	2025-10-06 12:28:39.113856+02
\N	9.87	1.3	401	\N	401	2025-10-06 12:28:39.113856+02
\N	7.97	0.79	402	\N	402	2025-10-06 12:28:39.113856+02
\N	15.54	2.09	403	\N	403	2025-10-06 12:28:39.113856+02
\N	10.47	1.67	404	\N	404	2025-10-06 12:28:39.113856+02
\N	10.78	1.49	405	\N	405	2025-10-06 12:28:39.113856+02
\N	8.12	1.41	406	\N	406	2025-10-06 12:28:39.113856+02
\N	12.08	2.49	407	\N	407	2025-10-06 12:28:39.113856+02
\N	11.75	2.01	408	\N	408	2025-10-06 12:28:39.113856+02
\N	8.72	1.42	501	\N	501	2025-10-06 12:28:39.113856+02
\N	8.43	1.6	502	\N	502	2025-10-06 12:28:39.113856+02
\N	8.43	1.93	503	\N	503	2025-10-06 12:28:39.113856+02
\N	6.9	1.6	504	\N	504	2025-10-06 12:28:39.113856+02
\N	11	1.42	505	\N	505	2025-10-06 12:28:39.113856+02
\N	16.59	2.34	506	\N	506	2025-10-06 12:28:39.113856+02
\N	11.84	2	507	\N	507	2025-10-06 12:28:39.113856+02
\N	11.28	1.82	601	\N	601	2025-10-06 12:28:39.113856+02
\N	15.5	2.5	602	\N	602	2025-10-06 12:28:39.113856+02
\N	4.56	1.43	701	\N	701	2025-10-06 12:28:39.113856+02
\N	4.78	1.14	702	\N	702	2025-10-06 12:28:39.113856+02
\N	11.56	2.4	703	\N	703	2025-10-06 12:28:39.113856+02
\N	13.46	1.99	801	\N	801	2025-10-06 12:28:39.113856+02
\N	13.52	2.41	802	\N	802	2025-10-06 12:28:39.113856+02
\N	5.89	1.55	901	\N	901	2025-10-06 12:28:39.113856+02
\N	11.56	1.92	902	\N	902	2025-10-06 12:28:39.113856+02
\N	10.06	2	1001	\N	1001	2025-10-06 12:28:39.113856+02
\N	10.06	2	1002	\N	1002	2025-10-06 12:28:39.113856+02
\.

--
-- TOC entry 5013 (class 0 OID 72767)
-- Dependencies: 235
-- Data for Name: harmonized_system_codes; Type: TABLE DATA; Schema: public; Owner: dss
--

COPY public.harmonized_system_codes (hs_code, hs_description, unu_key) FROM stdin;
840310	Boilers; central heating boilers (excluding those of heading no. 8402)	1
854140	Electrical apparatus; photosensitive, including photovoltaic cells, whether or not assembled in modules or made up into panels, light emitting diodes	1
845110	Dry-cleaning machines	101
845130	Ironing machines and presses (including fusing presses)	101
842211	Dish washing machines; of the household type	102
842219	Dish washing machines; of other than household type	102
851660	Ovens, cookers, cooking plates, boiling rings, grillers and roasters; of a kind used for domestic purposes (excluding microwaves)	103
845011	Washing machines; household or laundry-type, fully-automatic, (of a dry linen capacity not exceeding 10kg)	104
845012	Washing machines; household or laundry-type, with built-in centrifugal drier, (not fully-automatic), of a dry linen capacity not exceeding 10kg	104
845019	Washing machines; household or laundry-type, not fully-automatic, without built-in centrifugal drier, of a dry linen capacity not exceeding 10kg	104
845020	Washing machines; household or laundry-type, of a dry linen capacity exceeding 10kg	104
842112	Centrifuges; clothes-dryers	105
845121	Drying machines; of a dry linen capacity not exceeding 10kg	105
845129	Drying machines; of a dry linen capacity exceeding 10kg	105
841460	Hoods; ventilating or recycling hoods incorporating a fan, whether or not fitted with filters, having a maximum horizontal side not exceeding 120cm	106
851621	Heating apparatus; electric storage heating radiators	106
851629	Heating apparatus; electric soil heating apparatus and space heating apparatus (excluding storage heating radiators)	106
841810	Refrigerators and freezers; combined refrigerator-freezers, fitted with separate external doors, electric or other	108
841821	Refrigerators; for household use, compression-type, electric or other	108
841829	Refrigerators; household, electric or not, other than compression or absorption-type	108
841830	Freezers; of the chest type, not exceeding 800l capacity	109
841840	Freezers; of the upright type, not exceeding 900l capacity	109
841510	Air conditioning machines; comprising a motor-driven fan and elements for changing the temperature and humidity, window or wall types, self-contained	111
841581	Air conditioning machines; incorporating a refrigerating unit and a valve for reversal of the cooling or heat cycle	111
841582	Air conditioning machines; incorporating a refrigerating unit but not a valve for reversal of the cooling or heat cycle, other than window or wall type	111
841861	Refrigerating or freezing equipment; compression type units whose condensers are heat exchangers	112
841869	Refrigerating or freezing equipment; heat pumps, other than compression type units whose condensers are heat exchangers	112
841583	Air conditioning machines; n.e.s. in heading no. 8415 and not incorporating a refrigerating unit	113
841850	Refrigerating or freezing equipment; display counters, cabinets, show-cases and the like	113
851650	Ovens; microwave, of a kind used for domestic purposes	114
630110	Blankets; electric	201
841451	Fans; table, floor, wall, window, ceiling or roof fans, with a self-contained electric motor of an output not exceeding 125W	201
842310	Weighing machines; personal (including baby scales) and household scales	201
845210	Sewing machines; of the household type	201
850980	Electro-mechanical domestic appliances; n.e.s. in heading no. 8509, with self-contained electric motor	201
851640	Smoothing irons; electric	201
910111	Wrist-watches; battery or accumulator powered, whether or not incorporating a stop-watch facility, with case of precious metal or of metal clad with precious metal, with mechanical display only	201
910119	Wrist-watches; battery or accumulator powered, with or without a stop-watch, with case of precious metal or metal clad with precious metal, without mechanical or opto-electronic display	201
910191	Pocket-watches and other watches, including stop-watches; battery or accumulator powered	201
910211	Wrist-watches; battery or accumulator powered, whether or not incorporating a stop-watch facility, with mechanical display only, other than those of heading no. 9101	201
910212	Wrist-watches; battery or accumulator powered, whether or not incorporating a stop-watch facility, with opto-electronic display only, other than those of heading no. 9101	201
910219	Wrist-watches; battery or accumulator powered, whether or not incorporating a stop-watch facility, with other than mechanical or opto-electronic display, excluding those of heading no. 9101	201
910221	Wrist-watches; whether or not incorporating a stop-watch facility,with automatic winding	201
910291	Pocket watches and other watches, including stop-watches; battery or accumulator powered	201
910299	Pocket watches and other watches, including stop-watches; other than battery or accumulator powered	201
910310	Clocks; with watch movements, excluding instrument panel clocks, battery or accumulator powered	201
910390	Clocks; with watch movements, excluding instrument panel clocks, other than battery or accumulator powered	201
910511	Clocks; alarm clocks, battery, accumulator or mains powered	201
910519	Clocks; alarm clocks, other than battery, accumulator or mains powered	201
910521	Clocks; wall clocks, battery, accumulatoror mains powered	201
910529	Clocks; wall clocks, other than battery, accumulator or mains powered	201
910591	Clocks; (other than alarm or wall clocks), battery, accumulator or mains powered	201
910599	Clocks; (other than alarm or wall clocks), other than battery, accumulator or mains powered	201
910700	Time switches; with clock, watch movement or synchronous motor	201
910811	Watch movements; complete and assembled, battery or accumulator powered, with mechanical display only or with a device to which a mechanical display can be incorporated	201
910812	Watch movements; complete and assembled, battery or accumulator powered, with opto-electronic display only	201
910819	Watch movements; complete and assembled, battery or accumulator powered, with other than mechanical display only or opto-electronic display only	201
910890	Watch movements; complete and assembled, not automatic winding or electrically operated	201
910910	Clock movements; complete and assembled, electrically operated	201
910990	Clock movements; complete and assembled, other than battery, accumulator or mains powered	201
850940	Electro-mechanical domestic appliances; food grinders and mixers, fruit or vegetable juice extractors, with self-contained electric motor	202
851672	Electro-thermic appliances; toasters, of a kind used for domestic purposes	202
851679	Electro-thermic appliances; n.e.s. in heading no. 8516, used for domestic purposes	202
851610	Heaters; electric, instantaneous or storage water and immersion heaters	203
851671	Electro-thermic appliances; coffee or tea makers, of a kind used for domestic purposes	203
850819	Vacuum cleaners, with self-contained electric motor, n.e.c. in item no. 8508.1	204
850860	Vacuum cleaners, other than with a self-contained electric motor	204
851010	Shavers; with self-contained electric motor	205
851020	Hair clippers; with a self-contained electric motor	205
851030	Hair-removing appliances; with self-contained electric motor	205
851631	Hair-dressing apparatus; electro-thermic hair dryers	205
851632	Hair-dressing apparatus; electro-thermic, other than hair dryers	205
851633	Hand-drying apparatus; electro-thermic	205
901910	Mechano-therapy appliances; massage apparatus andpsychological aptitude-testing apparatus	205
846900	Typewriters (other than printers of heading no. 8443) and word-processing machines	301
847010	Calculators; electronic, capable of operation without an external source of electric power	301
847021	Calculating machines; electronic, incorporating a printing device, needing an external source of power	301
847029	Calculating machines; electronic, (not incorporating a printing device), needing an external power source	301
847160	Data processing machines; input or output units, whether or not containing storage units in the same housing	301
847170	Data processing machines; storage units 	301
847180	Data processing machines; automatic, units thereof n.e.s. in heading no. 8471	301
847190	Data processing machines; n.e.s. in heading no. 8471	301
847141	Data processing machines; digital, automatic, (not portable, analogue or hybrid), comprising in the same housing at least a central processing unit, an input and output unit, whether or not combined	302
847149	Data processing machines; digital, automatic, (not portable, analogue or hybrid), presented in the form of systems, n.e.s. in item no. 8471.41	302
847150	Digital processing units; other than those of subheadings 8471.41 and 8471.49, whether or not containing in the same housing one or two of the following types of unit: storage units, input units or output units	302
847130	Data processing machines; portable, digital and automatic, weighing not more than 10kg, consisting of at least a central processing unit, a keyboard and a display	303
844315	Printing machinery; letterpress, other than reel-fed, excluding flexographic printing	304
844319	Printing machinery; offset, (excluding reel or sheet fed)	304
844331	Printing, copying, and facsimile machines; machines which perform two or more of thefunctions of printing, copying or facsimile transmission, capable of connecting to an automatic data processing machine or to a network	304
844332	Printing, copying, and facsimile machines; single-function printing, copying or facsimile machines, capable of connecting to an automatic data processing machine or to a network	304
851711	Line telephony or telegraphy apparatus; line telephone sets with cordless handsets	305
851718	Telephone sets n.e.c. in item no. 8517.1	305
851761	Base stations 	305
851762	Communication apparatus (excluding telephone sets or base stations); machines for the reception, conversion and transmission or regeneration of voice, images or other data, including switching and routing apparatus	305
851769	Communication apparatus (excluding telephone sets or base stations); machines for the transmission or reception of voice, images or other data (including wired/wireless networks), n.e.c. in item no. 8517.6	305
851950	Sound recording or reproducing apparatus; telephone answering machines	305
903040	Instruments and apparatus; specially designed for telecommunications (eg cross-talk meters, gain measuring instruments, distortion factor meters, psophometers)	305
851712	Telephones for cellular networks or for other wireless networks	306
844312	Printing machinery; offset, sheet fed, office type (sheet size not exceeding 22 x 36cm) 	307
844339	Printing, copying, and facsimile machines; single-function printing, copying or facsimile machines, not capable of connecting to an automatic data processing machine or to a network	307
847050	Cash registers 	307
847090	Postage-franking machines, ticket-issuing machines which print tickets	307
847210	Duplicating machines	307
847230	Machines; for sorting or folding mail or for inserting mail in envelopes or bands, for opening, closing or sealing mail, for affixing or cancelling postage stamps	307
852841	Cathode-ray tube monitors; of a kind solely or principally used in an automatic data processing system of heading 84.71	308
852849	Cathode-ray tube monitors; other than of a kind solely or principally used in an automatic data processing system of heading 84.71	308
852851	Monitors other than cathode-ray tube; of a kind solely or principally used in an automatic data processing system of heading 84.71	309
852859	Monitors other than cathode-ray tube; other than of a kind solely or principally used in an automatic data processing system of heading 84.71	309
853120	Signalling apparatus; electric, sound or visual, indicator panels incorporating liquid crystal devices (LCD) or light emitting diodes (LED), excluding those of heading no. 8512 or 8530	309
851810	Microphones and stands therefor	401
851830	Headphones, earphones and combined microphone/speaker sets	401
852712	Radio (telephony, telegraphy, broadcast) broadcast receivers; pocket-size radio cassette-players, operational without external power source, combined or not with sound recording or reproducing apparatus	402
852713	Radio (telephony, telegraphy, broadcast) broadcast receivers; apparatus (other than pocket-size radio cassette-players), combined with sound recording or reproducing apparatus, not needing external power	402
852719	Radio-broadcast receivers; operational without external power source, without sound recording or reproducing apparatus, including apparatus capable of receiving radio-telephony or radio-telegraphy	402
852791	Radio-broadcast receivers n.e.c. in heading no. 8527; combined with sound recording or reproducing apparatus	402
852792	Radio-broadcast receivers n.e.c. in heading no. 8527; not combined with sound recording or reproducing apparatus but combined with a clock	402
852799	Radio-broadcast receivers n.e.c. in heading no. 8527; not combined with sound recording or reproducing apparatus and not combined with a clock	402
847290	Office machines; automatic banknote dispensers, coin-sorting machines, coin-counting or wrapping machines, pencil-sharpening machines, perforating or stapling machines	403
851840	Amplifiers; audio-frequency electric	403
851850	Amplifier sets; electric sound	403
851930	Sound recording or reproducing apparatus; turntables (record-decks)	403
851981	Sound recording or reproducing apparatus; using magnetic, optical or semiconductor media, n.e.c. in item no 8519.20, 8519.30 or 8519.50	403
851989	Sound recording or reproducing apparatus; n.e.c. in heading no 8519	403
852721	Radio-broadcast receivers; (not operational without external power source), combined with sound recording or reproducing apparatus, including apparatus capable of receiving radio-telephony or radio-telegraphy	403
852729	Radio-broadcast receivers; (not operational without external power source), without sound recording or reproducing apparatus, including apparatus capable of receiving radio-telephony or radio-telegraphy	403
920710	Musical instruments; keyboard, (other than accordions), the sound of which is produced or must be amplified electrically UNU-KEY UNU KEY DESCRIPTION HS HS DESCRIPTION	403
920790	Musical instruments; (other than keyboard), the sound of which is produced or must be amplified electrically	403
852110	Video recording or reproducing apparatus; magnetic tape-type	404
852190	Video recording or reproducing apparatus; other than magnetic tape-type	404
852560	Transmission apparatus for radio-broadcasting or television, whether or not incorporating sound recording or reproducing apparatus, incorporating reception apparatus	404
852861	Projectors; of a kind solely or principally used in an automatic data processing system of heading 84.71	404
852869	Projectors; other than of a kind solely or principally used in an automaticdata processing system of heading 84.71	404
852871	Reception apparatus for television, whether or not incorporating radio-broadcast receivers or sound or video recording or reproducing apparatus; not designed to incorporate a video display or screen	404
900720	Projectors, cinematographic; whether or not incorporating sound recordingor reproducing apparatus	404
900850	Image projectors, photographic enlargers and reducers, excluding cinematographic	404
901010	Photographic laboratory apparatus and equipment; for automatically developing photographic (including cinematographic) film or paper in rolls or for automatically exposing developed film to rolls of paper	404
901050	Photographic laboratory apparatus and equipment; n.e.s. in item no. 9010.10 or 9010.4, for photographic (including cinematographic) laboratories; negatoscopes	404
901060	Photographic laboratory apparatus and equipment (including cinematographic); projection screens	404
851821	Loudspeakers; single, mounted in their enclosures	405
851822	Loudspeakers; multiple, mounted in the same enclosure	405
852580	Television cameras, digital cameras and video camera recorders	406
900661	Photographic flashlight apparatus; discharge lamp (electronic")"	406
900669	Photographic flashlight apparatus; n.e.s. in heading no. 9006	406
900710	Cameras, cinematographic; whether or not incorporating sound recording apparatus	406
852873	Reception apparatus for television, whether or not incorporating radio-broadcast receivers or sound or video recording or reproducing apparatus; incorporating a black and white or other monochrome video display or screen	407
852872	Reception apparatus for television, whether or not incorporating radio-broadcast receivers or sound or video recording or reproducing apparatus; incorporating a colour video display or screen	408
851210	Lighting or visual signalling equipment; electrical, of a kind used on bicycles, excluding articles of heading no. 8539	501
851310	Lamps; portable, electric, designed to function by their own source of energy (excluding lighting equipment of heading no. 8512)	501
853941	Lamps; arc-lamps	503
853949	Lamps; ultra-violet or infra-red lamps, (excluding arc-lamps)	503
853931	Lamps; discharge, (excluding ultra-violet), fluorescent, hot cathode	504
853932	Lamps; discharge, (excluding ultra-violet), mercury or sodium vapour lamps, metal halide lamps	504
853939	Lamps; discharge, (excluding ultra-violet, excluding fluorescent, hot cathode)	504
940510	Chandeliers and other electric ceiling or wall light fittings; excluding those used for lighting public open spaces or thoroughfares	506
940520	Lamps, electric; floor-standing or for table, desk or bedside	506
940530	Lighting sets; of a kind used for Christmas trees	506
940540	Lamps and light fittings; electric, n.e.s. in heading no. 9405	507
846721	Tools; for working in the hand, with self-contained electric motor; drills of all kinds	601
846722	Tools; for working in the hand, with self-contained electric motor; saws	601
846729	Tools; for working in the hand, with self-contained electric motor; other than saws and drills	601
851511	Brazing or soldering machines and apparatus; soldering irons and guns, whether or not capable of cutting	601
851519	Brazing or soldering machines and apparatus; other than soldering irons and guns, whether or not capable of cutting	601
851521	Welding machines and apparatus; for resistance welding of metal, fully or partly automatic, whether or not capable of cutting	601
851529	Welding machines and apparatus; for resistance welding of metal, other than fully or partly automatic, whether or not capable of cutting	601
851531	Welding machines and apparatus; for arc (including plasma arc) welding of metals, fully or partly automatic, whether or not capable of cutting	601
843311	Mowers; lawn, parks or sports-grounds, powered, with the cutting device rotating in a horizontal plane 0602 Professional Tools (e.g. for welding, soldering, milling)	602
950300	Tricycles, scooters, pedal cars and similar wheeled toys; dolls carriages; dolls; other toys; reduced-size (scale) models and similar recreational models, working or not; puzzles of all kinds	701
950490	Games; articles for funfair, table or parlour games, including pintables, tables for casino games, bowling alley equipment, n.e.s. in heading no. 9504	701
950450	Games; video game consoles and machines, other than those of subheading 9504.30 	702
851920	Sound recording or reproducing apparatus; operated by coins, banknotes, bank cards, tokens or by other means of payment	703
871190	Motorcycles (including mopeds) and cycles; n.e.s. in heading no. 8711, fitted with auxiliary motor, with or without side-cars; side-cars	703
902140	Hearing aids (excluding parts and accessories)	801
901811	Medical, surgical instruments and appliances; electro-cardiographs	802
901812	Medical, surgical instruments and appliances; ultrasonic scanning apparatus	802
901813	Medical, surgical instruments and appliances; magnetic resonance imaging apparatus	802
901814	Medical, surgical instruments and appliances; scintigraphic apparatus	802
901819	Medical, surgical instruments and appliances; electro-diagnostic apparatus (including apparatus for functional exploratory examination or for checking physiological parameters), not electro-cardiographs	802
901841	Dental instruments and appliances; dental drill engines, whether or not combined on a single base with other dental equipment	802
853110	Signalling apparatus; electric, sound or visual, burglar or fire alarms and similar, other than those of heading no. 8512 or 8530	901
853180	Signalling apparatus; electric, sound or visual, apparatus n.e.s. in heading no. 8531, excluding those of heading no. 8512 or 8530	901
854370	Electrical machines and apparatus; having individual functions, not specified or included elsewhere in this chapter, n.e.c. in heading no. 8543	901
902519	Thermometers and pyrometers; (other than liquid filled, for direct reading), not combined with other instruments	901
902580	Hydrometers and similar floating instruments, barometers, hygrometers, psychrometers, thermometers, pyrometers; recording or not, any combination of these instruments (excluding thermometers and barometers not combined with other instruments)	901
902610	Instruments and apparatus; for measuring or checking the flow or level of liquids	901
902620	Instruments and apparatus; for measuring or checking pressure	901
902680	Instruments and apparatus; for measuring or checking variables of liquids or gases (excluding pressure or the flow and level of liquids and those of heading no. 9014, 9015, 9028 and 9032)	901
902710	Instruments and apparatus; gas or smoke analysis apparatus, for physical or chemical analysis	901
902780	Instruments and apparatus; for physical or chemical analysis, for measuring or checking viscosity, porosity, expansion, surface tension or quantities of heat, sound or light, n.e.s. in heading no. 9025	901
903033	Instruments and apparatus; for measuring or checking voltage, current, resistance or power, without a recording device (excluding multimeters)	901
903089	Instruments and apparatus; for measuring or detecting alpha, beta, gamma, x-ray, cosmic or other ionising radiations, without a recording device	901
903180	Instruments, appliances and machines; for measuring or checking n.e.s. in chapter 90	901
903210	Regulating or controlling instruments and apparatus; automatic type, thermostats	901
901510	Rangefinders	902
901520	Surveying equipment; theodolites and tacheometers	902
901540	Surveying equipment; photogrammetrical surveying instruments and appliances	902
901580	Surveying equipment; articles n.e.s. in heading no. 9015, including hydrographic, oceanographic, hydrological, meteorological or geophysical instruments and appliances (excluding compasses)	902
902410	Machines and appliances; for testing the hardness, strength, compressibility, elasticity or other mechanical properties of metals	902
902480	Machines and appliances; for testing the hardness, strength, compressibility, elasticity or other mechanical properties of materials other than metals	902
902830	Meters; electricity supply or production meters, including calibrating meters thereof	902
903020	Cathode-ray oscilloscopes and cathode-ray oscillographs	902
847629	Machines; automatic beverage-vending machines, not incorporating heating or refrigerating devices	1001
847689	Machines; automatic goods-vending machines, (eg postage stamp, cigarette, food or money-changing machines, excluding beverage-vending machines), not incorporating heating or refrigerating devices	1001
847621	Machines; automatic beverage-vending machines, incorporating heating or refrigerating devices	1002
847681	Machines; automatic goods-vending machines, (eg postage stamp, cigarette, food or money-changing machines, excluding beverage-vending machines), incorporating heating or refrigerating devices0204 Vacuum Cleaners (excl. professional)	1002
\.


--
-- TOC entry 5010 (class 0 OID 72686)
-- Dependencies: 232
-- Data for Name: model_parameter_set; Type: TABLE DATA; Schema: public; Owner: dss
--

COPY public.model_parameter_set (default_warranty_months, default_weibull_scale, default_weibull_shape, max_fail_in_warranty_chance, min_saleability_good_chance, min_spare_parts_good_chance, end_time, id, start_time) FROM stdin;
6	10	2	0.06	0.5	0.5	\N	50	2025-10-06 12:28:39+02
\.


--
-- TOC entry 5024 (class 0 OID 0)
-- Dependencies: 217
-- Name: brand_category_model_seq; Type: SEQUENCE SET; Schema: public; Owner: dss
--

SELECT pg_catalog.setval('public.brand_category_model_seq', 50, false);


--
-- TOC entry 5025 (class 0 OID 0)
-- Dependencies: 218
-- Name: brand_seq; Type: SEQUENCE SET; Schema: public; Owner: dss
--

SELECT pg_catalog.setval('public.brand_seq', 497, true);


--
-- TOC entry 5026 (class 0 OID 0)
-- Dependencies: 219
-- Name: device_analysis_seq; Type: SEQUENCE SET; Schema: public; Owner: dss
--

SELECT pg_catalog.setval('public.device_analysis_seq', 75, true);


--
-- TOC entry 5027 (class 0 OID 0)
-- Dependencies: 220
-- Name: device_category_model_seq; Type: SEQUENCE SET; Schema: public; Owner: dss
--

SELECT pg_catalog.setval('public.device_category_model_seq', 50, false);


--
-- TOC entry 5028 (class 0 OID 0)
-- Dependencies: 221
-- Name: device_seq; Type: SEQUENCE SET; Schema: public; Owner: dss
--

SELECT pg_catalog.setval('public.device_seq', 76, true);


--
-- TOC entry 5029 (class 0 OID 0)
-- Dependencies: 222
-- Name: device_type_seq; Type: SEQUENCE SET; Schema: public; Owner: dss
--

SELECT pg_catalog.setval('public.device_type_seq', 351, true);


--
-- TOC entry 5030 (class 0 OID 0)
-- Dependencies: 236
-- Name: file_descriptor_seq; Type: SEQUENCE SET; Schema: public; Owner: dss
--

SELECT pg_catalog.setval('public.file_descriptor_seq', 248, true);


--
-- TOC entry 5031 (class 0 OID 0)
-- Dependencies: 223
-- Name: model__version_seq; Type: SEQUENCE SET; Schema: public; Owner: dss
--

SELECT pg_catalog.setval('public.model__version_seq', 50, true);


--
-- TOC entry 5032 (class 0 OID 0)
-- Dependencies: 224
-- Name: model_parameter_set_seq; Type: SEQUENCE SET; Schema: public; Owner: dss
--

SELECT pg_catalog.setval('public.model_parameter_set_seq', 50, true);


--
-- TOC entry 5033 (class 0 OID 0)
-- Dependencies: 240
-- Name: user_seq; Type: SEQUENCE SET; Schema: public; Owner: dss
--

SELECT pg_catalog.setval('public.user_seq', 51, true);


-- Completed on 2026-12-10 10:35:55

--
-- PostgreSQL database dump complete
--

\unrestrict 1Cs1AasMT0TjtSwrR78cIhXKLmnzlIxmy4zg3brnCqGeT0XfiD8yeeVSghZl0eb

