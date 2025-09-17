//Upload Page:

import React, { useState } from "react";
import api from "../services/api";
import {
  generateAesKey,
  exportKeyToBase64,
  encryptArrayBuffer,
  importKeyFromBase64
} from "../crypto/aes";

export default function Upload() {
  const [file, setFile] = useState<File | null>(null);
  const [status, setStatus] = useState("");

  async function handleUpload() {
    if (!file) return alert("Choose a file");
    setStatus("Encrypting...");
    const array = await file.arrayBuffer();

    // generate per-file AES key
    const key = await generateAesKey();

    // encrypt
    const { ciphertext, iv } = await encryptArrayBuffer(array, key);

    // prepare FormData
    const form = new FormData();
    // ciphertext is ArrayBuffer; convert to Blob
    form.append("blob", new Blob([ciphertext]), file.name);
    form.append("filename", file.name);

    // AES metadata: IV + algorithm (do NOT include the raw key here)
    form.append("aesMeta", JSON.stringify({ alg: "AES-GCM", iv }));

    setStatus("Uploading...");

    const res = await api.post("/files", form, {
      headers: { "Content-Type": "multipart/form-data" },
    });

    const { fileId, cid } = res.data;

    // store exported key locally (for demo only) so user can download later
    const keyB64 = await exportKeyToBase64(key);
    // keep mapping fileId -> key in sessionStorage (volatile)
    const mapRaw = sessionStorage.getItem("fileKeys") || "{}";
    const map = JSON.parse(mapRaw);
    map[fileId] = keyB64;
    sessionStorage.setItem("fileKeys", JSON.stringify(map));

    setStatus(`Uploaded. fileId=${fileId}, cid=${cid}`);
  }

  return (
    <div className="p-6">
      <h2>Upload (encrypts in browser)</h2>
      <input type="file" onChange={e => setFile(e.target.files?.[0] ?? null)} />
      <button onClick={handleUpload} disabled={!file}>Encrypt & Upload</button>
      <div>{status}</div>
    </div>
  );
}

// User selects file, browser encrypts it, sends encrypted file + metadata to backend.
// Saves the AES key in sessionStorage (local only).
// Backend side: Receives encrypted 'blob', stores in IPFS.
// Stores AES metadata (IV, algorithm), but not the key.
// Importance: Protects user’s file. Backend never touches plaintext.