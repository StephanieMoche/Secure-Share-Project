// Web Crypto Helper: For encryption (AES and RSA) ONLY

// Utilities for Web Crypto AES-GCM 256
export const utf8ToArray = (s: string) => new TextEncoder().encode(s);
export const arrayToBase64 = (buf: ArrayBuffer) =>
  btoa(String.fromCharCode(...new Uint8Array(buf)));
export const base64ToArray = (b64: string) =>
  Uint8Array.from(atob(b64), c => c.charCodeAt(0)).buffer;

export async function generateAesKey(): Promise<CryptoKey> {
  return crypto.subtle.generateKey(
    { name: "AES-GCM", length: 256 },
    true, // extractable for export (you may set false in prod)
    ["encrypt", "decrypt"]
  );
}

export async function exportKeyToBase64(key: CryptoKey) {
  const raw = await crypto.subtle.exportKey("raw", key); // ArrayBuffer
  return arrayToBase64(raw);
}

export async function importKeyFromBase64(b64: string) {
  const raw = base64ToArray(b64);
  return crypto.subtle.importKey(
    "raw",
    raw,
    { name: "AES-GCM" },
    true,
    ["encrypt", "decrypt"]
  );
}

// Takes raw file bytes; Encrypts with AES key; Returns encrypted bytes + IV needed to decrypt.
export async function encryptArrayBuffer(buffer: ArrayBuffer, key: CryptoKey) {
  const iv = crypto.getRandomValues(new Uint8Array(12)); // 96-bit IV
  const ct = await crypto.subtle.encrypt(
    { name: "AES-GCM", iv },
    key,
    buffer
  );
  return { ciphertext: ct, iv: arrayToBase64(iv.buffer) };
}

export async function decryptArrayBuffer(ciphertext: ArrayBuffer, ivB64: string, key: CryptoKey) {
  const iv = new Uint8Array(base64ToArray(ivB64));
  const pt = await crypto.subtle.decrypt(
    { name: "AES-GCM", iv },
    key,
    ciphertext
  );
  return pt; // ArrayBuffer
}


// This API generates a random AES-256 key.
// When user uploads a file, the browser creates an AES key for that file.
// Backend never receives this key, only the encrypted file. So end-to-end encryption.