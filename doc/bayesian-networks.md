# Introduction to Bayesian networks

A Bayesian network is a graphical model of variables and their probabilistic relationships. Nodes represent variables,
and directed arrows describe dependencies between them. Each node has a probability distribution conditioned on its
parent nodes. Together these form a directed acyclic graph that represents uncertainty about a situation.

When evidence is observed, Bayesian inference updates the probabilities of other variables. In the E6 decision support
system, information such as a device's age and condition can help assess its potential for reuse or recycling. The
result supports a decision; it does not eliminate uncertainty.

## BayesFusion and GeNIe

[BayesFusion](https://www.bayesfusion.com/) provides software for Bayesian networks. Its [GeNIe
Modeler](https://www.bayesfusion.com/genie/) is a graphical tool for creating, editing and analyzing networks. Models
can be used in applications through BayesFusion's SMILE engine.

Below is the graphical representation of the E6 decision support system Bayesian network in GeNIe:

![E6 DSS Bayesian network in GeNIe](BayesFusion%20GeNie%20screenshot%20DSS.png)

The network is provided in the same folder as this document: e6-dss-v7-devices.xdsl
