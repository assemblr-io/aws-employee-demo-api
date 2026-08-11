package com.example.api

import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class EmployeeApiHandlerTest {

    @Test
    fun `get all employees returns expected payload`() {
        val handler = EmployeeApiHandler()
        val request = APIGatewayProxyRequestEvent().apply {
            path = "/employee/all"
            httpMethod = "GET"
        }
        val response = handler.handleRequest(request, null)

        assertEquals(200, response.statusCode)
        assertTrue(response.body.contains("\"id\":1"))
        assertTrue(response.body.contains("\"firstName\":\"Sarah\""))
    }

    @Test
    fun `get employee by id returns the requested employee`() {
        val handler = EmployeeApiHandler()
        val request = APIGatewayProxyRequestEvent().apply {
            path = "/employee/2"
            httpMethod = "GET"
            pathParameters = mapOf("id" to "2")
        }
        val response = handler.handleRequest(request, null)

        assertEquals(200, response.statusCode)
        assertTrue(response.body.contains("\"id\":2"))
        assertTrue(response.body.contains("\"firstName\":\"Michael\""))
    }

    @Test
    fun `unknown employee returns not found`() {
        val handler = EmployeeApiHandler()
        val request = APIGatewayProxyRequestEvent().apply {
            path = "/employee/999"
            httpMethod = "GET"
            pathParameters = mapOf("id" to "999")
        }
        val response = handler.handleRequest(request, null)

        assertEquals(404, response.statusCode)
        assertTrue(response.body.contains("EMPLOYEE_NOT_FOUND"))
    }

    @Test
    fun `missing employee id returns invalid request`() {
        val handler = EmployeeApiHandler()
        val request = APIGatewayProxyRequestEvent().apply {
            path = "/employee/"
            httpMethod = "GET"
        }
        val response = handler.handleRequest(request, null)

        assertEquals(400, response.statusCode)
        assertTrue(response.body.contains("INVALID_REQUEST"))
    }

    @Test
    fun `non numeric employee id returns invalid request`() {
        val handler = EmployeeApiHandler()
        val request = APIGatewayProxyRequestEvent().apply {
            path = "/employee/not-a-number"
            httpMethod = "GET"
        }
        val response = handler.handleRequest(request, null)

        assertEquals(400, response.statusCode)
        assertTrue(response.body.contains("Employee ID must be an integer."))
    }

    @Test
    fun `unknown route returns not found`() {
        val handler = EmployeeApiHandler()
        val request = APIGatewayProxyRequestEvent().apply {
            path = "/unknown"
            httpMethod = "GET"
        }
        val response = handler.handleRequest(request, null)

        assertEquals(404, response.statusCode)
        assertTrue(response.body.contains("Route not found."))
    }
}
