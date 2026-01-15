# Teasydoc Pro ☕

[![Release](https://img.shields.io/badge/version-1.0.2-blue.svg)](https://github.com/Victor-armando18/teasydoc/releases)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Java: 17](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)

**Teasydoc** is a lightweight, professional-grade Java library designed to bridge the gap between automated testing and high-level documentation. Using custom annotations, it automatically generates beautiful, responsive, and data-driven HTML dashboards for your QA processes.

## 🚀 Key Features

-   **High-Fidelity Dashboard:** Executive summary with Success Rate (Efficiency), Total Duration, and Status counts.
-   **Requirement Tracking:** Automatically groups tests by Business Requirements.
-   **Ultra-Responsive UI:** Mobile-friendly cards that adapt to any screen size.
-   **Smart Filtering:** Search and filter tests by status (Passed, Failed, Aborted) in real-time.
-   **Evidence Integration:** Direct links to failure screenshots and error stack traces.
-   **Dark/Light Mode:** Full support for theme switching.

---

## 📦 Installation

### Using JitPack (Maven)

Add the JitPack repository to your `pom.xml`:

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>[https://jitpack.io](https://jitpack.io)</url>
    </repository>
</repositories>
```
Add the dependency:

```xml
<dependency>
    <groupId>ao.biprotic</groupId>
    <artifactId>teasydoc</artifactId>
    <version>1.0.0</version>
    <scope>test</scope>
</dependency>
```