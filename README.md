# Secure File Sharing with Self-Destructing Files

### Using IPFS and Spring Boot

A privacy-focused file-sharing system designed to maintain control over sensitive data throughout its entire lifecycle, even after it has been shared.

---

## Overview

In modern digital environments, organizations frequently share sensitive information such as legal documents, academic materials, and internal reports. Most existing file-sharing platforms prioritize convenience over security, resulting in limited control once access is granted.

Shared links can be forwarded, files can be duplicated, and even deleted content may persist in caches or logs. These limitations create significant risks around unauthorized access and prolonged exposure of sensitive data.

This project addresses these challenges by implementing a secure file-sharing system that enforces confidentiality, access control, and time-bound usage by design.

---

## Problem Statement

Traditional file-sharing systems lack:

* Fine-grained access control mechanisms
* Reliable file expiration and lifecycle enforcement
* Protection against link sharing and reuse
* Effective monitoring of file access and usage

As a result, organizations often lose control over files after they are shared, increasing the risk of data leakage and unauthorized access.

---

## Proposed Solution

This system introduces a secure file-sharing platform that:

* Encrypts files before storage
* Utilizes decentralized storage through IPFS
* Enforces strict access control policies
* Implements time-based and usage-based access restrictions
* Enables self-destruct behavior through controlled key management

The objective is to shift file sharing from a storage-focused approach to a control-focused model, ensuring that access to sensitive data remains intentional, traceable, and time-bound.

---

## System Architecture

### High-Level Workflow

1. A user uploads a file through the web interface
2. The file is encrypted using AES-GCM
3. The encrypted file is stored on IPFS
4. A Content Identifier (CID) is generated
5. The backend stores the CID along with access policies and encrypted key material
6. When a user requests access, the system verifies:

   * Authentication and authorization
   * One-Time Password (OTP) validation
   * Role-based permissions
   * Expiry conditions and download limits
7. If approved, the file is retrieved and decrypted
8. Access is revoked once defined conditions are met

---

## Key Features

### Encryption and Confidentiality

* Files are encrypted prior to upload
* Ensures data confidentiality even when stored on public or distributed systems

---

### Decentralized Storage

* Files are stored using the InterPlanetary File System (IPFS)
* Eliminates reliance on a single central server
* Ensures integrity through content-based addressing

---

### Access Control

* One-Time Password (OTP) verification
* Role-Based Access Control (RBAC)
* Token-based authentication
* Download limits and time-based expiry

---

### Self-Destruct Mechanism

* Files become inaccessible after predefined conditions
* Implemented through key revocation and controlled access to decryption keys

This approach ensures that even if a file remains on a device, it cannot be decrypted once access is revoked.

---

### Logging and Monitoring

* Tracks access attempts, downloads, and expiry events
* Provides an audit trail for security and compliance purposes

---

## Technology Stack

* Backend: Spring Boot (Java)
* Storage: IPFS (InterPlanetary File System)
* Encryption: AES-GCM, RSA (hybrid encryption)
* Authentication: JWT, OTP
* Logging: Logback
* Frontend: Web-based interface

---

## Limitations

* No full control after a file has been downloaded to a user’s device
* Inability to enforce physical deletion of files on client systems
* Performance variability due to IPFS network conditions
* Potential exposure of embedded file metadata
* Current design is best suited for controlled or internal environments

---

## Future Work

* Implementation of secure file viewers to prevent downloads
* Integration of DRM-based controls for post-download enforcement
* Advanced key management using time-bound or session-based keys
* Metadata sanitization prior to encryption and storage
* Enterprise integration (e.g., Single Sign-On, Active Directory)
* Development of audit dashboards and analytics tools
* Integration of anomaly detection for suspicious access patterns
* Exploration of immutable audit logs using distributed ledger technologies

---

## Use Cases

* Healthcare data sharing
* Legal document exchange
* Academic and research environments
* Enterprise internal communication
* Secure information exchange in regulated industries

---

## Author

Stephanie M. Marende
Bachelor of Science in Computer Networks and Cyber Security
Strathmore University

---

## Conclusion

This project demonstrates how combining cryptographic techniques, decentralized storage, and enforced access control can provide a more secure and accountable approach to file sharing. By focusing on control rather than storage alone, the system offers a practical model for managing sensitive data in modern digital environments.
