const { onRequest } = require("firebase-functions/v2/https");
const logger = require("firebase-functions/logger");
const admin = require("firebase-admin");

// Inisialisasi Admin SDK agar server bisa mengakses database Firestore Anda
admin.initializeApp();

exports.prosesTopUp = onRequest(async (req, res) => {
    try {
        // 1. Ambil data yang dikirimkan oleh aplikasi Android TopUpKu
        const { userId, productId, harga } = req.body;

        if (!userId || !productId || !harga) {
            return res.status(400).send({ status: "Gagal", message: "Data tidak lengkap" });
        }

        const db = admin.firestore();
        const userRef = db.collection("users").doc(userId);
        const userDoc = await userRef.get();

        if (!userDoc.exists) {
            return res.status(404).send({ status: "Gagal", message: "User tidak ditemukan" });
        }

        // 2. Ambil saldo user saat ini langsung dari server (Aman dari manipulasi cheat HP)
        const saldoSekarang = userDoc.data().saldo || 0;

        // 3. Validasi apakah saldo user cukup untuk membeli produk
        if (saldoSekarang < harga) {
            return res.status(400).send({ status: "Gagal", message: "Saldo tidak mencukupi" });
        }

        // 4. Jalankan Firestore Transaction (Potong saldo & catat riwayat sekaligus)
        await db.runTransaction(async (transaction) => {
            // Update saldo baru user
            transaction.update(userRef, { saldo: saldoSekarang - harga });

            // Buat dokumen riwayat transaksi baru di folder 'transactions'
            const transaksiBaruRef = db.collection("transactions").doc();
            transaction.set(transaksiBaruRef, {
                userId: userId,
                productId: productId,
                jumlahPotong: harga,
                status: "Sukses",
                timestamp: admin.firestore.FieldValue.serverTimestamp()
            });
        });

        logger.info(`TopUp Sukses untuk User: ${userId} pada produk: ${productId}`);
        return res.status(200).send({ status: "Sukses", message: "TopUp berhasil diproses!" });

    } catch (error) {
        logger.error("Eror pada transaksi backend:", error);
        return res.status(500).send({ status: "Eror Server", message: error.message });
    }
});