package com.filkom.skillswap.data

import com.filkom.skillswap.model.NewSkillCategory
import com.filkom.skillswap.model.SkillCategory
import com.filkom.skillswap.model.SkillOffer
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Repository fitur Kategori dan Pencarian Keterampilan.
 * Hak akses sebenarnya dijaga oleh RLS di Supabase;
 * pengecekan di sini hanya untuk pesan error yang jelas.
 */
object SkillDiscoveryRepository {

    private val client get() = SupabaseClientProvider.client

    // ---------- Kategori ----------

    suspend fun getCategories(): List<SkillCategory> {
        return client
            .from("skill_categories")
            .select {
                order("name", Order.ASCENDING)
            }
            .decodeList<SkillCategory>()
    }

    suspend fun addCategory(name: String) {
        val cleanName = name.trim()
        require(cleanName.isNotBlank()) {
            "Nama kategori wajib diisi."
        }

        client
            .from("skill_categories")
            .insert(NewSkillCategory(name = cleanName))
    }

    suspend fun updateCategory(id: Long, name: String) {
        val cleanName = name.trim()
        require(cleanName.isNotBlank()) {
            "Nama kategori wajib diisi."
        }

        // select() membuat Supabase mengembalikan baris yang berubah.
        // Jika RLS menolak, hasilnya kosong (bukan error), jadi kita cek manual.
        val updated = client
            .from("skill_categories")
            .update({
                set("name", cleanName)
            }) {
                select()
                filter { eq("id", id) }
            }
            .decodeList<SkillCategory>()

        check(updated.isNotEmpty()) {
            "Kategori tidak berubah. Hanya admin yang boleh mengubah kategori."
        }
    }

    suspend fun deleteCategory(id: Long) {
        val deleted = client
            .from("skill_categories")
            .delete {
                select()
                filter { eq("id", id) }
            }
            .decodeList<SkillCategory>()

        check(deleted.isNotEmpty()) {
            "Kategori tidak terhapus. Hanya admin yang boleh menghapus kategori."
        }
    }

    @Serializable
    private data class OfferCategoryRow(
        @SerialName("category_id") val categoryId: Long? = null
    )

    /** Jumlah penawaran (yang boleh dilihat user) untuk tiap kategori. */
    suspend fun getOfferCountByCategory(): Map<Long, Int> {
        return client
            .from("skill_offers")
            .select(Columns.list("category_id"))
            .decodeList<OfferCategoryRow>()
            .mapNotNull { it.categoryId }
            .groupingBy { it }
            .eachCount()
    }

    // ---------- Pencarian dan filter penawaran ----------

    suspend fun searchOffers(
        query: String,
        categoryId: Long?
    ): List<SkillOffer> {
        // Koma dan kurung merusak sintaks filter "or" milik PostgREST
        val keyword = query
            .replace(Regex("[,()]"), " ")
            .trim()

        return client
            .from("skill_offers")
            .select {
                filter {
                    if (categoryId != null) {
                        eq("category_id", categoryId)
                    }
                    if (keyword.isNotEmpty()) {
                        or {
                            ilike("title", "%$keyword%")
                            ilike("description", "%$keyword%")
                        }
                    }
                }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<SkillOffer>()
    }

    // ---------- Role admin ----------

    @Serializable
    private data class RoleRow(val role: String? = null)

    /**
     * Dipakai hanya untuk menampilkan/menyembunyikan tombol admin di UI.
     * Jika kolom role belum ada atau query gagal, dianggap bukan admin.
     */
    suspend fun isAdmin(userId: String): Boolean {
        return try {
            val row = client
                .from("profiles")
                .select(Columns.list("role")) {
                    filter { eq("id", userId) }
                }
                .decodeSingleOrNull<RoleRow>()

            row?.role == "admin"
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }
}
