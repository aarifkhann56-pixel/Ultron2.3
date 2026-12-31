package com.ultron.ai.engines

import java.util.concurrent.CopyOnWriteArrayList

data class AgentTask(val id: Long, val description: String, val status: String)

object AutonomousAgent {
    private val tasks = CopyOnWriteArrayList<AgentTask>()
    fun addTask(description: String): AgentTask {
        val task = AgentTask(System.currentTimeMillis(), description, "PLANNED")
        tasks.add(task)
        ActionHistory.add("Task planned: $description")
        return task
    }
    fun listTasks(): List<AgentTask> = tasks.toList()
    fun clear() = tasks.clear()
}
