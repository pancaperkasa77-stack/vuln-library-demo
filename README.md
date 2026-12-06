# 📚 PustakaKu

PustakaKu is a small digital library web application. Members can browse the
catalog, read and post book reviews, and manage their profile, while librarians
manage book covers, import catalog data, and run basic maintenance tools.

## Architecture

```
Browser ──► gateway (nginx :8000) ──┬─► core-java     (/login, /books, /profile, /css)
                                    └─► report-python (/covers, /admin, /greeting)
```

| Service | Stack | Responsibilities |
|---|---|---|
| `gateway/` | nginx | Single entry point, path-based routing |
| `core-java/` | Java 8, Spring Boot 2.3, H2 | Authentication, catalog, book details, reviews, member profile, XML import |
| `report-python/` | Python 3.6, Flask | Book cover upload / download / import from URL, admin tools |
| `infra/` | Kubernetes, Terraform | Deployment manifests and cloud resources |

## Getting started

Requirements: Docker with Docker Compose.

```bash
docker compose up -d --build
```

Open http://localhost:8000 and sign in with a test account:

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | Admin |
| `budi` | `budi123` | Member |

To reset all data to its initial state:

```bash
docker compose up -d --force-recreate
```

## Features

- **Catalog** – search books by title and sort by title, author, or year
- **Book details** – book information, cover download, and member reviews
- **Profile** – member contact details
- **Import** – bulk-add books from an XML file (see `samples/books.xml`)
- **Book Covers** – upload covers, download covers, or import a cover from a URL
- **Admin** – server connectivity check and welcome message preview

## Project structure

```
.
├── core-java/          Spring Boot application
├── report-python/      Flask application
├── gateway/            nginx configuration
├── infra/
│   ├── k8s/            Kubernetes manifests
│   └── terraform/      AWS resources
├── samples/            Sample import files
└── docker-compose.yml
```

## Branches

- `main` – stable branch
- `develop` – active development; open pull requests from `develop` into `main`
