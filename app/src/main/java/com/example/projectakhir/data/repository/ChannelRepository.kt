/*
 * File    : ChannelRepository.kt
 * Package : com.example.projectakhir.data.repository
 * Fungsi  : Penghubung ViewModel Message dan Panel Admin dengan REST API.
 * Isi     : Channel : list() (lihat + cari), detail(), create(), update(), delete()
 *           Anggota : members(), addMember(), removeMember()
 *           Pesan   : messages() (lihat + cari), send(), updateMessage(),
 *                     deleteMessage(), reportMessage()
 */
package com.example.projectakhir.data.repository

import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ApiService
import com.example.projectakhir.data.remote.ChannelRequest
import com.example.projectakhir.data.remote.MemberRequest
import com.example.projectakhir.data.remote.MessageRequest
import com.example.projectakhir.data.remote.ReportRequest

class ChannelRepository(api: ApiService, store: TokenStore) : BaseRepository(api, store) {

    // ----- Channel -----
    suspend fun list(query: String? = null) =
        call("Channels") { api.getChannels(it, query?.trim()?.ifBlank { null }) }

    suspend fun detail(id: Int) = call("Channel") { api.getChannel(it, id) }

    suspend fun create(body: ChannelRequest) = call("ChannelCreate") { api.createChannel(it, body) }

    suspend fun update(id: Int, body: ChannelRequest) =
        call("ChannelUpdate") { api.updateChannel(it, id, body) }

    suspend fun delete(id: Int) = call("ChannelDelete") { api.deleteChannel(it, id) }

    // ----- Anggota -----
    suspend fun members(id: Int) = call("Members") { api.getMembers(it, id) }

    suspend fun addMember(id: Int, email: String) =
        call("MemberAdd") { api.addMember(it, id, MemberRequest(email)) }

    suspend fun removeMember(id: Int, userId: Int) =
        call("MemberRemove") { api.removeMember(it, id, userId) }

    // ----- Pesan -----
    suspend fun messages(id: Int, query: String? = null) =
        call("Messages") { api.getMessages(it, id, query?.trim()?.ifBlank { null }) }

    suspend fun send(id: Int, content: String, announcement: Boolean) =
        call("MessageSend") { api.sendMessage(it, id, MessageRequest(content, announcement)) }

    suspend fun updateMessage(id: Int, messageId: Int, content: String) =
        call("MessageUpdate") { api.updateMessage(it, id, messageId, MessageRequest(content)) }

    suspend fun deleteMessage(id: Int, messageId: Int) =
        call("MessageDelete") { api.deleteMessage(it, id, messageId) }

    suspend fun reportMessage(messageId: Int, reason: String) =
        call("MessageReport") { api.report(it, ReportRequest(reason, messageId = messageId)) }
}
// ===== AKHIR FILE =====