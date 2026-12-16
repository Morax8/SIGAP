// ==============================================
// FILE: src/models/incidentModel.js (CRUD laporan darurat)
// ==============================================
// CREATE: laporan darurat dikirim app setiap AI selesai menganalisis.
// READ  : daftar laporan milik satu instalasi, dipakai layar Riwayat.
// DELETE: "Hapus semua data saya" dari app.
//
// Pemilik laporan = owner_hash (SHA-256 token instalasi, lihat
// src/security/auth.js). Kolom device_id hanya untuk laporan dari APK lama
// (sebelum ada token); laporan itu tidak bisa dibaca lewat API.

const { pool } = require('../config/database');

/**
 * Perubahan skema yang aman dijalankan berulang (hanya menambah). Dipanggil
 * saat server start, jadi database tidak perlu dimigrasi manual.
 */
async function ensureIncidentSchema() {
    await pool.query(`ALTER TABLE incidents ADD COLUMN IF NOT EXISTS owner_hash TEXT NULL`);
    await pool.query(`ALTER TABLE incidents ALTER COLUMN device_id DROP NOT NULL`);
    await pool.query(
        `CREATE INDEX IF NOT EXISTS incidents_owner_idx ON incidents (owner_hash, created_at DESC)`
    );
}

// Simpan laporan baru. client_id dipakai sebagai kunci supaya retry
// (misal koneksi putus lalu dikirim ulang) tidak bikin data dobel.
// Update saat konflik hanya boleh oleh pemilik yang sama, supaya laporan
// orang lain tidak bisa ditimpa dengan menebak client_id.
async function createIncident({
    clientId,
    ownerHash = null,
    deviceId = null,
    report,
    instruction = null,
    state = null,
    hospitalName = null,
    hospitalPhone = null,
    latitude = null,
    longitude = null,
}) {
    const { rows } = await pool.query(
        `INSERT INTO incidents
            (client_id, owner_hash, device_id, report, instruction, state, hospital_name, hospital_phone, latitude, longitude)
         VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, $10)
         ON CONFLICT (client_id) DO UPDATE SET
            report = EXCLUDED.report,
            instruction = COALESCE(EXCLUDED.instruction, incidents.instruction),
            state = COALESCE(EXCLUDED.state, incidents.state),
            hospital_name = COALESCE(EXCLUDED.hospital_name, incidents.hospital_name),
            hospital_phone = COALESCE(EXCLUDED.hospital_phone, incidents.hospital_phone),
            latitude = COALESCE(EXCLUDED.latitude, incidents.latitude),
            longitude = COALESCE(EXCLUDED.longitude, incidents.longitude)
         WHERE incidents.owner_hash IS NOT DISTINCT FROM EXCLUDED.owner_hash
           AND incidents.device_id IS NOT DISTINCT FROM EXCLUDED.device_id
         RETURNING client_id, created_at`,
        [clientId, ownerHash, deviceId, report, instruction, state, hospitalName, hospitalPhone, latitude, longitude]
    );
    // Kosong = client_id sudah dipakai pemilik lain.
    return rows[0] || null;
}

// Ambil laporan milik satu instalasi, terbaru dulu.
async function listIncidents({ ownerHash, limit = 50 }) {
    const { rows } = await pool.query(
        `SELECT client_id, created_at, report, instruction, state, hospital_name, hospital_phone, latitude, longitude
         FROM incidents
         WHERE owner_hash = $1
         ORDER BY created_at DESC
         LIMIT $2`,
        [ownerHash, limit]
    );
    return rows;
}

// Hapus semua laporan milik satu instalasi. Mengembalikan jumlah baris.
async function deleteIncidents({ ownerHash }) {
    const { rowCount } = await pool.query(`DELETE FROM incidents WHERE owner_hash = $1`, [ownerHash]);
    return rowCount;
}

module.exports = { ensureIncidentSchema, createIncident, listIncidents, deleteIncidents };
