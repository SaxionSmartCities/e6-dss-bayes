# E6 Decision Support System for Lifetime Extension

Decision Support System for deciding on reuse or recycle for Electrical and Electronic Equipment using a bayesian
network.

![E6 logo](e6-images/img-0004.png)

## E6 Ecosystems for Extended-lifetime of End-of-Use Electrical and Electronic Equipment

- E6 aims to increase the capacity of cities and regions in facilitating Re-use, Repair and Refurbishment (RRR)
  practices for electrical and electronic equipment
- Led by Saxion University of Applied Sciences (NL)
- 19 European Partners
- Total budget of €8,150,000.00

![E6 Illustration](e6-images/img-0002.png)

### What issue does E6 address?

- Throwaway society
- Buy first
- E-waste is growing
- Focus on recycling
- Poor second-hand markets
- Poor ecosystem
- Poor repair support

How is it relevant to North-West Europe?

- Circular economy
- Right to repair

## Challenge (for Collection Agents)

How to recognize high residual value while minimizing time spent on diagnosing?

- < 1 minute intake
- Non-expert person

![Vacuum cleaners](e6-images/img-0005.png)

## Commercial Approach

Assume simple business model:

- A second hand sell pays better than recycling kilos.
- Spare parts harvesting (if allowed) if commercial beneficial
- A warranty is obligatory: 6 or 12 months → Manage the risk on warranty claim
- Don’t waste time on equipment that:
    - Doesn’t sell
    - Is not reliable enough

## Recognize Residual Value

Assuming the device is fully functional and does only need a good scrub, would it be a candidate for reuse?

- Marketability
    - can I sell it or is it a shelf warmer?
- Technical reliability
    - Satisfied customers (my reputation as seller)
    - financial risk of warranty claims (i.e. returns)

Problem: How to assess? Do we have data?

## Marketability

Data on attractiveness of second-hands products?

Do thrift-shops maintain detailed records?

Data examples:

- Model, type, production date, pictures of rating plate and device
- Period of time shelved
- Selling price

For analysis useful:

- Digital product passport (all information by manufacturer)
- On-board diagnostics
- Any other information on this particular device
- User-generated content about this model

However, we do not have this data!

## Reliability

Engineering approach: Estimate life span with Bathtub curve (Weibull)

![Graphic Weibull](e6-images/img-0007.png)

## Weibull Distribution

![Weibull curves and quality](e6-images/img-0008.png)

Premium product has higher quality

A budget brand has more random failures

## Weibull parameters

E-waste Statistics: Guidelines on Classifications, Reporting and Indicators, 2nd edition, Forti V., Baldé C.P., Kuehr R.
(2018), UN University, ViE – SCYCLE, Bonn, Germany.
See [E-waste Statistics](../doc/RZ_EWaste_Guidelines_LoRes.pdf)

UNU-KEYS: Parameters for 54 product types

- Vacuum cleaners
- Washing machines
- Personal audio
- Toys
- ....

## Reliability Assessment

Nominal use leads to a nominal lifetime

What is the real technical age of the device?

Which variables affect the real age?

- Brand reputation (prime, standard, budget)
- Age (production date)
- Maintenance history
- What does it look like now?
- How intensive is it used?

Approach: probability-based assessment

Each piece of evidence increases confidence in the decision – Recycle or Potential Reuse

## DSS Web Application

![Slide 13 image](e6-images/img-0009.png)

## Testplan

Initial limited to single class, e.g. Vacuum cleaners

Data to collect:

- Brand, model, product type
- Production date
- Visual condition
- Usage Intensity
- Photo of rating plate
- Multiple photos of device

Labeled set of data!

- Expert decision
- Expert explanation

## App Expert Decision

![Slide 15 image](e6-images/img-0010.png)

## Testing at Foenix

![Slide 16 image 1](e6-images/img-0011.png)

![Slide 16 image 4](e6-images/img-0014.png)

## Results of testing at Foenix

65 canister vacuum cleaners

Expert opinion

- Total Agreement: 53,9%
- Disagreement on Recycle: 0%

Quick scan analysis:

- Expert: Old models are still good to sell
- Model does not recognize spare parts option (0%)
- Expert takes a lot of spare parts
- Premium brands always sell unless in bad shape or very old
