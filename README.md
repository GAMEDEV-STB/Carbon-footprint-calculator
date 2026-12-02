# EcoPulse — Pure Java Carbon Footprint Calculator (GUI)

A pure Java (JDK Swing & Java 2D) desktop application for calculating personal monthly and annual carbon footprints ($\text{kg CO}_2\text{e}$ and tonnes), visualizing category shares, comparing against global and Paris 2030 benchmarks, and exporting detailed sustainability reports.

## OOP Concepts Demonstrated

| Concept | Where Used |
| :--- | :--- |
| **Packages** | `com.carboncalc.app`, `com.carboncalc.interfaces`, `com.carboncalc.exceptions`, `com.carboncalc.model`, `com.carboncalc.service`, `com.carboncalc.threads`, `com.carboncalc.ui` |
| **Interfaces & `implements`** | `CarbonCalculable`, `Validatable`, `Reportable`, `CalculationListener`, `Runnable`, `ActionListener`, `ReportExportTask.ExportCallback` |
| **Abstract Class** | `EmissionSource` (`abstract` base class with concrete helpers and abstract `calculateMonthlyEmission()`) |
| **Inheritance (`extends`)** | `TransportEmission`, `HomeEnergyEmission`, `DietEmission`, `LifestyleEmission` extend `EmissionSource`; `InvalidInputException` & `CalculationException` extend `Exception`; `CalculationThread` & `EcoTipThread` extend `Thread`; `CarbonCalculatorFrame` extends `JFrame`; `ChartPanel` extends `JPanel` |
| **Constructors** | Default constructors with `this(...)` chaining, parameterized constructors with `super(...)` calls, and overloaded exception constructors |
| **Methods** | Overridden methods (`@Override`), overloaded methods (`FootprintCalculatorService.calculate(...)`), static input parsers, and instance helper methods |
| **Exception Handling** | Custom checked exceptions (`InvalidInputException`, `CalculationException`), `try-catch-finally`, `throw`, `throws`, and Swing error dialogs |
| **Threads** | `CalculationThread` (extends `Thread` for asynchronous calculation + progress bar), `EcoTipThread` (daemon `Thread` rotating eco tips), and `ReportExportTask` (implements `Runnable` for background file export) |

## Compile & Run

From the project root (`d:\oop aat`):

```powershell
mkdir bin -Force
javac -d bin (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
java -cp bin com.carboncalc.app.Main
```
