/*
 * File    : TodoRepository.kt
 * Package : com.example.projectakhir.data.repository
 * Fungsi  : Penghubung TodoViewModel dengan REST API untuk fitur To Do List.
 * Isi     : list(), detail(), create(), update(), setDone(), delete()
 */
package com.example.projectakhir.data.repository

import com.example.projectakhir.data.local.TokenStore
import com.example.projectakhir.data.remote.ApiService
import com.example.projectakhir.data.remote.DoneRequest
import com.example.projectakhir.data.remote.TodoRequest

class TodoRepository(api: ApiService, store: TokenStore) : BaseRepository(api, store) {

    suspend fun list(query: String? = null) =
        call("TodoList") { api.getTodos(it, query?.trim()?.ifBlank { null }) }

    suspend fun detail(id: Int) = call("TodoDetail") { api.getTodo(it, id) }

    suspend fun create(body: TodoRequest) = call("TodoCreate") { api.createTodo(it, body) }

    suspend fun update(id: Int, body: TodoRequest) = call("TodoUpdate") { api.updateTodo(it, id, body) }

    suspend fun setDone(id: Int, done: Boolean) =
        call("TodoDone") { api.setTodoDone(it, id, DoneRequest(done)) }

    suspend fun delete(id: Int) = call("TodoDelete") { api.deleteTodo(it, id) }
}