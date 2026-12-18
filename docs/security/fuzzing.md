# Data starter input review

Reviewed on 2026-12-17 for the QQQ 4.3 candidate. Review again by 2027-03-17 or before the next minor or major release, whichever comes first.

## Scope of K22-TEST-25

The sync reads a fixed JSON resource packaged with the application. No request parameter selects the resource or supplies JSON. The generator reads a bundled changelog template.

ExampleDataSyncStep loads /data/example-data.json and merges rows by natural key. ExampleLiquibaseGenerator substitutes a host-configured prefix in /db/changelog-template.xml and writes to a path chosen by its Java caller. Both resources belong to the build. Keep the prefix and destination under host control.

No complex parser of untrusted input was identified in this starter. No fuzz campaign is claimed.
The [integration tests](../../src/test/java/com/kingsrook/qbits/example/ExampleDataQBitTest.java) exercise the example behavior. They do not establish parser coverage for applications built from this starter.

## When to review again

Reassess before introducing an external feed, uploads, user-selected resource paths, tenant-provided prefixes or editable changelog templates.
Ask the [code owner](../../.github/CODEOWNERS) to review the boundary when it changes. If a complex parser accepts untrusted input, add bounded pull request and main-branch tests, weekly and pre-release runs, and replay instructions before shipping it.
