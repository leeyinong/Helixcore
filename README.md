<div align="center">

# Helixcore

**A bioinformatics data management and analysis platform built on the RuoYi framework**

Supports sequencing data upload, MD5 validation, multi-level project management, and automated analysis pipelines — from raw data to visual reports.

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.5.15-6DB33F?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
[![Spring Framework](https://img.shields.io/badge/Spring%20Framework-5.3.x-6DB33F?style=flat-square)](https://spring.io/)
[![Apache Shiro](https://img.shields.io/badge/Apache%20Shiro-1.13.0-4A90D9?style=flat-square)](https://shiro.apache.org/)
[![RuoYi](https://img.shields.io/badge/RuoYi-4.7.9-red?style=flat-square)](https://gitee.com/y_project/RuoYi)
[![Java](https://img.shields.io/badge/Java-1.8-007396?style=flat-square&logo=java)](https://www.oracle.com/java/)
[![Maven](https://img.shields.io/badge/Maven-3.x-C71A36?style=flat-square&logo=apachemaven)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/license-MIT-green?style=flat-square)](LICENSE)

</div>

---

## 📋 Project Overview

This system is designed for bioinformatics research teams, providing a unified platform for managing experimental sequencing data and public datasets, executing automated analysis pipelines, and delivering interactive visual reports.

**Core highlights:**

- **Four-level data model**: Project → Experiment → Sample → Sequencing Run, with full traceability
- **Data integrity**: End-to-end MD5 checksum validation during upload and result return
- **Multi-pipeline support**: Built-in Bulk RNA-Seq, scRNA-Seq, and TCR-Seq pipelines; open API for custom workflows
- **Flexible sample combination**: Mix private samples with public NCBI datasets across pipeline steps
- **Fine-grained permissions**: User / role / menu / project-level data access control
- **Production scale**: ~90 TB of data managed; 200+ transcriptome analyses completed

---

## 🛠️ Technology Stack

| Category | Technology |
|----------|------------|
| Backend Framework | Spring Boot 2.5.15, Spring Framework 5.3.x |
| Security & Auth | Apache Shiro 1.13.0 |
| Java Version | Java 1.8 / Servlet 3.0 |
| Build Tool | Apache Maven 3 |
| Database | MySQL 5.7+ |
| ORM / Pagination | MyBatis, PageHelper 1.4.7 |
| Connection Pool | Druid 1.2.23 |
| Frontend | Thymeleaf + Bootstrap (RuoYi built-in) |
| Data Processing | Apache POI 4.1.2 (Excel import/export) |
| Base System | RuoYi v4.7.9 |

---

## ✨ Feature Modules

### 1. System Management (enhanced from RuoYi)

| Module | Description |
|--------|-------------|
| User Management | Registration, login, profile modification for research center users |
| Role Management | Multi-role definition with menu and data-scope permission control |
| Permission Management | Fine-grained CRUD permissions per user for detection and sample records |
| Log Management | Operation logs and login audit trail for all users and admins |
| Notifications | Admins and authorized users can publish site-wide announcements |

### 2. Detection & Sample Management

| Module | Description |
|--------|-------------|
| Detection Info | CRUD operations on test records within the user's permission scope |
| Sample Info | View and manage samples under each detection record |
| Batch Import | Import large numbers of samples via a downloadable Excel template |
| MD5 Validation | Checksum consistency check before submission and after return to prevent data corruption |

### 3. Research Project Management

Structured around a **Project → Experiment → Sample → Sequencing Run** four-level hierarchy:

- Visual web interface for uploading sequencing files (FASTQ, BAM, etc.)
- Automatic MD5 verification on every uploaded file
- Full metadata association for end-to-end traceability
- Project-level role control (`ProjectRole`) for team collaboration

### 4. Public Data Management

- Follows NCBI SRA storage conventions
- Supports uploading public datasets for downstream reuse
- Public data can be directly integrated into analysis pipelines without re-downloading

### 5. Data Analysis Management

Built around a two-layer analysis model: **Analysis Task (`AnalysisItems`) → Sub-step Task (`SubAnalysisItems`)**

| Feature | Description |
|---------|-------------|
| One-click RNA-Seq | Automated Bulk RNA-Seq pipeline (pre-QC → alignment → post-QC → DEG → enrichment) generating interactive visual reports |
| scRNA-Seq | Single-cell RNA-Seq pipeline with cellranger and QC steps |
| TCR-Seq | TCR sequencing analysis pipeline |
| Open Pipeline Interface | Register new pipeline types via `da_pipelines`; add steps via `da_process` |
| Flexible Sample Selection | Different pipeline steps can use different sample sets; combine private and public data seamlessly |
| Real-time Execution | Sub-task status pushed to frontend via SSE (`SseEventManager`) |
| Result Download | Analysis results downloadable directly from the web interface |

---

## 🚀 Quick Start

### Prerequisites

- JDK 1.8+
- Maven 3.x
- MySQL 5.7+ / 8.0
- Sufficient disk space for sequencing data (the system manages data in the TB range)

### Deployment Steps

```bash
# 1. Clone the repository
git clone https://github.com/yourname/sysjglxt.git
cd sysjglxt

# 2. Import the database schema
mysql -u root -p < sql/sysjglxt.sql

# 3. Configure database connection
#    Edit src/main/resources/application-druid.yml
#    Set your MySQL host, username, and password

# 4. Configure file storage paths in application.yml
#    profile      — general file upload path
#    seqroot      — sequencing raw data root directory
#    seqresultroot — analysis result root directory
#    pipelinesroot — pipeline script config directory (SeqAnalysis/config/)

# 5. Build
mvn clean package -Dmaven.test.skip=true

# 6. Run
java -jar target/ruoyi.jar
```

Access **http://localhost:8080** in your browser.  
Default credentials: `admin` / `admin123` *(change on first login)*

### Key Configuration (`application.yml`)

```yaml
ruoyi:
  profile: /home/liyinong/dbms/uploadPath     # general upload dir
  seqroot: /home/Data/SeqData                  # sequencing raw data
  seqresultroot: /home/Data/SeqAnalysis        # analysis results
  pipelinesroot: /home/SeqAnalysis/config      # pipeline script configs
```

---

## 📁 Project Structure

```
sysjglxt/
├── SeqAnalysis/
│   └── config/
│       ├── BulkRNASeq/          # Bulk RNA-Seq pipeline steps
│       │   ├── preQc/           # Pre-alignment QC
│       │   ├── align/           # Read alignment
│       │   ├── postQc/          # Post-alignment QC
│       │   ├── downStreamDEG/   # Differential expression analysis
│       │   └── downStreamEnrich/ # GO/KEGG enrichment analysis
│       ├── scRNAseq/            # Single-cell RNA-Seq pipeline
│       │   ├── cellranger/
│       │   └── preQc/
│       └── TCRseq/              # TCR-Seq pipeline
│           └── preQc/
├── src/
│   └── main/
│       ├── java/com/ruoyi/
│       │   ├── project/
│       │   │   ├── system/          # System management (user, role, menu, notice)
│       │   │   │   ├── pipelines/   # Pipeline type registry (DaPipelines)
│       │   │   │   └── process/     # Pipeline step definitions (DaProcess)
│       │   │   ├── project/         # Project management + project-level roles
│       │   │   ├── experiment/      # Experiment management
│       │   │   ├── sample/          # Sample management (with AnalysisRequestDTO)
│       │   │   ├── sequencing/      # Sequencing run management + file upload
│       │   │   ├── analysis/        # Analysis task management (AnalysisItems)
│       │   │   ├── subAnalysis/     # Sub-step execution engine
│       │   │   │   └── service/impl/
│       │   │   │       ├── ScriptExecutor.java     # Shell script execution
│       │   │   │       ├── SseEventManager.java    # Real-time status push
│       │   │   │       └── AnalysisValidator.java  # Pre-run validation
│       │   │   ├── upload/          # Sequencing file upload management
│       │   │   ├── view/            # Cross-entity relational views
│       │   │   │   ├── sample/      # Project-Experiment-Sample joined view
│       │   │   │   ├── seqSample/   # Sample-SequencingRun relation
│       │   │   │   ├── anaSample/   # Sample-Analysis relation
│       │   │   │   └── taskSample/  # Sample-SubTask relation
│       │   │   └── monitor/         # System monitoring (jobs, cache, online users)
│       │   ├── framework/           # Shiro config, interceptors, AOP logging
│       │   └── common/              # Utilities (file, POI, UUID, security, etc.)
│       └── resources/
│           ├── application.yml
│           ├── application-druid.yml
│           ├── mybatis/             # MyBatis mapper XML files
│           └── templates/           # Thymeleaf HTML templates
├── doc/                             # Documentation
├── pom.xml
├── ry.sh                            # Linux startup script
└── ry.bat                           # Windows startup script
```

---

## 🔧 Developer Guide

### Add a New Analysis Pipeline

1. Register the new pipeline type in the **Pipeline Management** page (`da_pipelines` table), or insert a record directly.
2. Define each step under **Process Management** (`da_process` table), linking to the `typeNo` of the new pipeline and specifying the `scriptPath`, `jsonPath`, and `configPath` for each step.
3. Place the corresponding shell scripts and config files under `SeqAnalysis/config/<YourPipelineName>/`.
4. The `SubAnalysisItemsServiceImpl` will pick up the new pipeline automatically via the step registry.

### Connect External Storage

The upload path is configured via `ruoyi.seqroot` in `application.yml`. To switch to NAS or object storage, modify `UploadedFilesServiceImpl` and `FileUploadController` accordingly.

### Extend Data Validation

Pre-run sample and data checks are implemented in `AnalysisValidator`. Add custom rules (e.g., file format checks, minimum sample count) directly in that class.

### Real-time Analysis Status

Sub-task execution status is pushed to the browser in real time via Server-Sent Events. The `SseEventManager` manages connections; `ScriptExecutor` streams script output and updates task status.

---

## 📄 License

This project is open-sourced under the [MIT License](LICENSE).  
The underlying [RuoYi framework](https://gitee.com/y_project/RuoYi) is used under its original open-source license.

---

## 🙏 Acknowledgments

- [RuoYi](https://gitee.com/y_project/RuoYi) — the foundational framework this system is built upon
- All team members who contributed to development, testing, and bioinformatics pipeline design

---

> **Note:** This platform is intended for bioinformatics research use. Please ensure compliance with relevant data privacy and ethics regulations when handling patient or human genomic data.
