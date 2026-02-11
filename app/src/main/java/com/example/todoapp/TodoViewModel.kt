package com.example.todoapp

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel

class TodoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TodoRepository(application)
    private val _todos = mutableStateListOf<TodoItem>()
    val todos: List<TodoItem> get() = _todos

    init {
        _todos.addAll(repository.load())
    }

    private fun persist() {
        repository.save(_todos.toList())
    }

    fun addTodo(text: String) {
        if (text.isNotBlank()) {
            _todos.add(0, TodoItem(text = text.trim()))
            persist()
        }
    }

    fun toggleTodo(id: String) {
        val index = _todos.indexOfFirst { it.id == id }
        if (index != -1) {
            _todos[index] = _todos[index].copy(isCompleted = !_todos[index].isCompleted)
            persist()
        }
    }

    fun editTodo(id: String, newText: String) {
        if (newText.isNotBlank()) {
            val index = _todos.indexOfFirst { it.id == id }
            if (index != -1) {
                _todos[index] = _todos[index].copy(text = newText.trim())
                persist()
            }
        }
    }

    fun strikeOutTodo(id: String) {
        val index = _todos.indexOfFirst { it.id == id }
        if (index != -1 && !_todos[index].isCompleted) {
            _todos[index] = _todos[index].copy(isCompleted = true)
            persist()
        }
    }

    fun buildEmailBody(): String {
        val pending = _todos.filter { !it.isCompleted }
        val completed = _todos.filter { it.isCompleted }
        return buildString {
            appendLine("My Todo List")
            appendLine("============")
            if (pending.isNotEmpty()) {
                appendLine()
                appendLine("Pending:")
                pending.forEachIndexed { i, todo -> appendLine("  ${i + 1}. ${todo.text}") }
            }
            if (completed.isNotEmpty()) {
                appendLine()
                appendLine("Completed:")
                completed.forEachIndexed { i, todo -> appendLine("  ${i + 1}. ${todo.text}") }
            }
        }
    }
}
