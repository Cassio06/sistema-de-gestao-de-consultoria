# Planilha Certa — Consulting Management System

An object-oriented programming course project at iCEV, based on assignment S10a.

<a name="executar"></a>

## Run the demo

Use JDK 17 or later. The first build downloads Maven and its dependencies.

On Windows, run the following in PowerShell. The script builds the project and opens the menu with UTF-8 output.

```powershell
.\run.ps1
```

On Linux or macOS:

```sh
./mvnw clean verify
java -jar target/planilha-certa.jar
```

The JAR opens the integrated menu. Option **9** loads sample data. Choose **6** to generate the report, **7** to export a CSV file, **10** to issue an invoice, or **11** to record a payment. The demo includes one completed, one overdue, and one pending project stage.

Enter `/cancelar` in any field to discard the current operation and return to the main menu.

To run the demo with a separate data store, specify the directories before `-jar`:

```text
java "-Dconsultoria.dados=data-demo" "-Dconsultoria.relatorios=relatorios-demo" -jar target/planilha-certa.jar
```

On Windows, `.\run.ps1 -Test` also runs the regression executables from the branches.

## Integrated workflow

- **Cássio** implemented customers, consultants, contracts, history, and the VIP allocation queue. The queue assigns work by specialization and workload, with up to three slots per consultant.
- **Arthur** implemented projects, stages, status, delays, and progress. Completing the final stage frees a slot and runs the queue again.
- **Cezar** implemented billing by stage or deliverable, VIP discounts, loyalty benefits after payment, and recommendations.
- **Lukas** implemented the menu, JSON persistence with backups, CSV exports, and console and PDF reports.

The system validates relationships when saving and loading. The integrated JSON file is `data/consultoria.json`. PDF reports are generated in `relatorios_pdf/`. See [Data and backups](data/README.md).

## P2 documentation

- [S10a assignment brief](docs/enunciados/S10a%20-%20Gest%C3%A3o%20de%20Consultoria.docx.pdf)
- [P2 assignment](docs/enunciados/Trabalho%20P2.pdf)
- [Architecture](docs/ARQUITETURA.md)
- [P2 report (PDF)](docs/RELATORIO_FINAL_P2.pdf)
- [Editable report](docs/RELATORIO_P2.md)
