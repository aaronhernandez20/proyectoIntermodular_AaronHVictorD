# Executive summary · Vulnerability status

**To:** Chief Risk Officer, client financial entity (fictitious)
**From:** VulnFollowUp project team (Aarón Hernández Moreno, Víctor de Lucas Fernández)
**Date:** 10 December 2026
**Source:** VulnFollowUp platform, demonstration data (`data/*.json`)

## Purpose

VulnFollowUp is a platform that keeps in one place the organisation's **ICT assets**, the **vulnerabilities** that affect them, their **remediation** and the **ICT third-party providers** that support them. This summary describes the current status and recommends the actions that should be taken first, in line with the ICT risk management required by DORA (Regulation (EU) 2022/2554).

## Current status

- **23 vulnerabilities** have been registered across **10 assets**.
- **17 are still pending** (open or in remediation) and **6 of them are critical** (CVSS 9.0 or higher).
- **3 vulnerabilities are overdue**: their target date has already passed. All of them are critical or high.
- **5 of the 6 ICT providers are flagged as "at risk"**: four of them support assets with an unresolved critical vulnerability, and two have an overdue contract review.

| Severity | Pending |
|---|:-:|
| Critical | 6 |
| High | 3 |
| Medium | 6 |
| Low | 2 |
| **Total** | **17** |

## Key risks

1. **Internet-facing critical vulnerabilities.** The **payments API** (Spring4Shell, CVSS 9.8), the **corporate VPN** (BlueKeep, CVSS 9.8) and the **mail server** (ProxyLogon, CVSS 9.8) can be reached from the Internet. An attacker could take control of these systems remotely.
2. **Unassigned critical vulnerabilities.** Three critical vulnerabilities, including BlueKeep (VPN) and MOVEit (customer database), have **no person responsible** and no target date.
3. **Dependence on ICT providers.** The payments API and the customer database depend on providers with *Critical* criticality, and the VPN provider's contract review has been overdue since 31 October 2026.

## Recommended actions

| # | Action | Owner | Deadline |
|---|---|---|---|
| 1 | Patch the three Internet-facing critical vulnerabilities, or apply a temporary mitigation (for example, restrict access to the VPN). | Security analyst | 7 days |
| 2 | Assign a responsible person and a target date to every critical vulnerability. | Security manager | 2 days |
| 3 | Review the contracts of the providers at risk, starting with the VPN provider, and ask them for a remediation plan. | Provider manager | 30 days |
| 4 | Review the pending vulnerabilities every week using the VulnFollowUp dashboard. | Risk committee | Weekly |

## Next steps

In the next phase, the web client will include the vulnerability list, the dashboard charts and the provider reports. This will allow the risk team to follow these actions directly in the platform and to export the evidence for audits.
