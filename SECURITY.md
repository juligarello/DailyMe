# Security Policy

## Supported versions

Security fixes are applied only to the latest version on the `main` branch.

## Reporting a vulnerability

Please **do not open a public issue** for security problems.

Use GitHub's private reporting instead: go to the **Security** tab of this repository and click **Report a vulnerability**.

Include, if you can:

- What the problem is and what it could affect.
- Steps to reproduce it.
- Your operating system, Java version and the commit you tested.

This is a personal project, so response times may vary. Please allow time for a fix before sharing the details publicly.

## Your data

DailyMe is a desktop application that stores its data in a local SQLite file on your computer. The database is **not encrypted**, so anyone with access to your user account can read it.

Do not attach your `dailyme.db` file to issues or reports, since it contains your personal tasks and goals.
