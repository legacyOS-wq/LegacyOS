# LEGACY SECURITY CENTRE

## Purpose

LEGACY SECURITY gives the device owner understandable warnings and practical next steps when suspicious content is checked. It must not present itself as a certified antivirus product or claim that every scam can be detected.

## User experience

- A dedicated Security Centre entry point within LEGACY OS.
- Clear alert levels with the reason for each warning.
- A plain-language explanation and a safe next action.
- Feedback choices: **Scam**, **Safe**, and **Not sure**.
- A report action that lets the user choose what information to submit.
- A reviewable alert history that distinguishes confirmed reports from automated suspicion.

## Detection boundaries

- Start with content the user deliberately submits, such as a pasted URL or a link shared to LEGACY SECURITY.
- Do not read private messages, notification text, contacts, clipboard contents, or browsing activity in the background.
- Notification-listener access is not consent to analyse notification content. The current notification listener remains content-free.
- Any future message or call screening must be separately opt-in, clearly scoped, and designed to minimise on-device data access.
- A heuristic result is a warning signal, not proof that a site or person is malicious.
- Never label a link safe solely because no known indicator was found.
- Use reputable, maintained threat-intelligence sources only after their licensing, privacy, availability, and update behaviour have been reviewed.
- Do not transmit submitted URLs or personal content to a third party without clear disclosure and explicit user consent.

## Feedback handling

- Record the user's selected feedback separately from the automated assessment.
- Do not treat one user's feedback as a verified global verdict.
- Provide a way to correct an accidental report.
- Explain whether feedback stays on the device or is submitted to a service.
- Do not create fake alert history, threat counts, security scores, or detection statistics.

## Alert content

Every alert must identify:
1. What the user submitted or what event triggered the warning.
2. The specific indicator or source behind the warning.
3. The confidence or limitation of the assessment, where known.
4. What the user can do safely next.
5. How to provide feedback or report a false positive.

## Release requirements

A detection feature is not complete until its data sources, false-positive handling, privacy behaviour, offline behaviour, tests, and limitations are documented. A successful APK build alone does not validate detection quality.

## Supported URL input

The local heuristic checker accepts HTTP and HTTPS website addresses only. Other URI schemes are reported as not checkable, rather than being assessed as ordinary websites. This is input validation, not threat detection; the checker still does not query a reputation or threat-intelligence service.


## Current implementation note — 16 December 2026

The on-device checker now rejects explicit URI schemes other than HTTP and HTTPS before parsing the address as a website. Unit tests cover non-web schemes and whitespace handling. The checker remains a local heuristic only: it does not query reputation services, inspect private content, or establish that a destination is safe.

The feedback choice remains stored locally as the last selected category. It is not a verified global report and is not transmitted to a service. A share-sheet report action is available for the user to review and share the submitted URL and local assessment through an app they choose. LEGACY OS does not upload reports to a server; a central reporting service is not implemented.
