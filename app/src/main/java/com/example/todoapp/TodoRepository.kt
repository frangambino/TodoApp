package com.example.todoapp

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class TodoRepository(context: Context) {

    private val prefs = context.getSharedPreferences("todos", Context.MODE_PRIVATE)

    fun load(): List<TodoItem> {
        val json = prefs.getString("todo_list", null) ?: return emptyList()
        val array = JSONArray(json)
        return (0 until array.length()).map { i ->
            val obj = array.getJSONObject(i)
            TodoItem(
                id = obj.getString("id"),
                text = obj.getString("text"),
                isCompleted = obj.getBoolean("isCompleted")
            )
        }
    }

    fun save(todos: List<TodoItem>) {
        val array = JSONArray()
        todos.forEach { todo ->
            array.put(JSONObject().apply {
                put("id", todo.id)
                put("text", todo.text)
                put("isCompleted", todo.isCompleted)
            })
        }
        prefs.edit().putString("todo_list", array.toString()).apply()
    }
}
