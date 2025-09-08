//Download Page:

import React, { useState } from "react";
import api from "../services/api";
import { importKeyFromBase64, decryptArrayBuffer } from "../crypto/aes";
import { saveAs } from "file-saver";

export default function Download() {
  const [fileId, setFileId] = useState("");
  const [status, setStatus] = useState("");

  async function handleDownload() {
    if (!fileId) return;
    setStatus("Requesting...");

    // fetch encrypted raw from backend endpoint
    // backend path used earlier: GET /files/{id}/raw
    const res = await api.get(`/files/${fileId}/raw`, { responseType: "arraybuffer" });

    // get AES metadata from server (you may store AES meta in DB; for demo, assume server returns header with iv)
    // For our Upload implementation we sent aesMeta separately; backend saved it in DB and should be able to return it.
    // Here we fetch metadata:
    const metaRes = await api.get(`/files/${fileId}/meta`);
    const aesMeta = metaRes.data.aesMeta; // { iv: "...", alg: "AES-GCM" }

    // retrieve key from sessionStorage (demo-only)
    const mapRaw = sessionStorage.getItem("fileKeys") || "{}";
    const map = JSON.parse(mapRaw);
    const keyB64 = map[fileId];
    if (!keyB64) return setStatus("No key found in sessionStorage. Upload must have saved key.");

    const key = await importKeyFromBase64(keyB64);

    setStatus("Decrypting...");
    const pt = await decryptArrayBuffer(res.data, aesMeta.iv, key);
    // convert ArrayBuffer to Blob for download
    const blob = new Blob([pt]);
    saveAs(blob, "downloaded-file"); // ideally supply original filename from metaRes
    setStatus("Done — file saved.");
  }

  return (
    <div className="p-6">
      <h2>Download + Decrypt</h2>
      <input value={fileId} onChange={e => setFileId(e.target.value)} placeholder="fileId" />
      <button onClick={handleDownload} disabled={!fileId}>Download & Decrypt</button>
      <div>{status}</div>
    </div>
  )
}


// User enters fileId, frontend fetches encrypted blob + metadata.
// Uses locally stored AES key to decrypt and downloads plaintext file.
// User: download their file, decrypted in-browser.
// Backend: Only serves encrypted data. Backend never decrypts.
// Importance: Completes the E2E flow. Backend stores files safely, user decrypts with their private key.
