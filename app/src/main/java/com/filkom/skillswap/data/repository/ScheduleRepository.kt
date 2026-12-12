
package com.filkom.skillswap.data.repository

import com.filkom.skillswap.data.SupabaseClientProvider
import com.filkom.skillswap.model.Schedule
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import com.filkom.skillswap.model.ExchangeRequest

class ScheduleRepository {

    private val client = SupabaseClientProvider.client

    // Mengambil seluruh jadwal yang boleh diakses pengguna
    suspend fun getSchedules(): List<Schedule> {
        return client
            .from("exchange_schedules")
            .select()
            .decodeList<Schedule>()
    }

    // Mengambil Exchange Request yang sudah disetujui
    suspend fun getApprovedExchangeRequests(): List<ExchangeRequest> {
        return client
            .from("exchange_requests")
            .select {
                filter {
                    eq("status", "approved")
                }
            }
            .decodeList<ExchangeRequest>()
    }



    // Mengambil jadwal berdasarkan exchange request
    suspend fun getSchedulesByRequest(
        requestId: Long
    ): List<Schedule> {
        return client
            .from("exchange_schedules")
            .select {
                filter {
                    eq("exchange_request_id", requestId)
                }
                order("scheduled_at", Order.ASCENDING)
            }
            .decodeList<Schedule>()
    }

    // Membuat jadwal baru
    suspend fun createSchedule(schedule: Schedule) {
        client
            .from("exchange_schedules")
            .insert(schedule)
    }
}
