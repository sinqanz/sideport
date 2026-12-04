# Security

Sideport talks to your phone with the same permissions as ADB, so security problems are taken seriously.

## Reporting a problem

Please don't open a public issue. Instead, open the **Security** tab of this repository and click **Report a vulnerability**. You'll get an answer within a few days.

Helpful details:

- what an attacker could do
- the steps to reproduce it
- the Sideport version and operating system

## Supported versions

Fixes go into the latest release. Please update before reporting.

## How Sideport is built to be safe

- No network access, accounts or analytics
- `adb` is started directly, never through a shell on your computer
- Every command sent to a device is part of the source code
- Actions that change a device ask for confirmation first
- Release installers are built by GitHub Actions from tagged commits and published with SHA-256 checksums
