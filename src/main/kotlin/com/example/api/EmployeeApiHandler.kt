package com.example.api

import com.amazonaws.services.lambda.runtime.Context
import com.amazonaws.services.lambda.runtime.RequestHandler
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper

class EmployeeApiHandler : RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {
    private val objectMapper: ObjectMapper = jacksonObjectMapper()

    override fun handleRequest(input: APIGatewayProxyRequestEvent?, context: Context?): APIGatewayProxyResponseEvent {
        val path = input?.path ?: "/"
        val method = input?.httpMethod?.uppercase() ?: "GET"
        val pathParameters = input?.pathParameters ?: emptyMap()

        val responseBody = when {
            method == "GET" && path == "/employee/all" -> listEmployees()
            method == "GET" && path.startsWith("/employee/") -> {
                val id = pathParameters["id"] ?: path.substringAfterLast('/')
                if (id.isNullOrBlank()) {
                    mapOf("code" to "INVALID_REQUEST", "message" to "Employee ID is required.")
                } else {
                    getEmployeeById(id.toIntOrNull())
                }
            }
            else -> mapOf("code" to "NOT_FOUND", "message" to "Route not found.")
        }

        return APIGatewayProxyResponseEvent().apply {
            statusCode = when (responseBody) {
                is Employee -> 200
                is List<*> -> 200
                is Map<*, *> -> if ((responseBody as Map<*, *>).get("code") == "EMPLOYEE_NOT_FOUND") 404 else if ((responseBody as Map<*, *>).get("code") == "INVALID_REQUEST") 400 else 404
                else -> 500
            }
            headers = mapOf("Content-Type" to "application/json")
            body = objectMapper.writeValueAsString(responseBody)
        }
    }

    private fun listEmployees(): List<Employee> {
        return listOf(
            Employee(1, "Sarah", "Thompson", "sarah.thompson@example.com", "Finance Manager", "Finance", "Perth", "Active"),
            Employee(2, "Michael", "Chen", "michael.chen@example.com", "Senior Software Engineer", "Technology", "Sydney", "Active"),
            Employee(3, "Emily", "Williams", "emily.williams@example.com", "Human Resources Advisor", "Human Resources", "Melbourne", "Active")
        )
    }

    private fun getEmployeeById(id: Int?): Any {
        if (id == null) {
            return mapOf("code" to "INVALID_REQUEST", "message" to "Employee ID must be an integer.")
        }

        val employee = listEmployees().firstOrNull { it.id == id }
        return if (employee != null) {
            employee
        } else {
            mapOf("code" to "EMPLOYEE_NOT_FOUND", "message" to "Employee with ID $id was not found.")
        }
    }
}

data class Employee(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val email: String,
    val jobTitle: String,
    val department: String,
    val location: String,
    val employmentStatus: String
)
