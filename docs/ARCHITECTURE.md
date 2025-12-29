# Architecture Documentation – Noun Project Java MCP Server

This document describes the architecture, use cases, and technical implementation of the Noun Project Model Context Protocol (MCP) server.

## Overview

The Noun Project Java MCP Server is a Spring Boot application that enables LLMs (Large Language Models) to interact with the Noun Project Icon API. It implements the [Model Context Protocol](https://modelcontextprotocol.io), allowing any MCP-compatible client (like Claude Desktop) to search and retrieve icons.

## Use Cases

### 1. Icon Search
**Goal:** Allow the LLM to find specific icons based on user descriptions.
- **Tool:** `search-icons`
- **Parameters:** `query`, `limit`, `limitToPublicDomain`, `includeSvg`, etc.
- **Functionality:** Forwards the search request to the Noun Project API and returns a structured JSON response containing icon details and URLs.

### 2. Icon Details
**Goal:** Retrieve detailed information about a specific icon.
- **Tool:** `get-icon-by-id`
- **Parameters:** `icon_id`.
- **Functionality:** Retrieves metadata for a single icon.

### 3. Icon Download
**Goal:** Download a specific icon file with customization options.
- **Tool:** `download-icon`
- **Parameters:** `icon_id` (required), `color` (required), `filetype` (required), `size` (required).
- **Functionality:** Returns the icon file (SVG or PNG) with the specified color and size. All parameters must be provided.

### 4. Collection Search
**Goal:** Find collections of icons.
- **Tool:** `search-collections`
- **Parameters:** `query`, `limit`.
- **Functionality:** Searches for icon collections.

### 5. Collection Details
**Goal:** Retrieve icons from a specific collection.
- **Tool:** `get-collection-by-id`
- **Parameters:** `collection_id`.
- **Functionality:** Retrieves details and icons within a collection.

### 6. Usage Statistics
**Goal:** Monitor API usage and limits.
- **Tool:** `get-usage`
- **Parameters:** None.
- **Functionality:** Returns the current client key usage and limits from the Noun Project API.

### Use Case Diagram

The following diagram illustrates the primary use cases and tools available in the Noun Project Java MCP Server.

```mermaid
mindmap
  root((Noun Project<br/>MCP Server))
    Icons
      Search Icons
        ::icon(fa fa-search)
      Get Icon Details
        ::icon(fa fa-info-circle)
      Download Icon
        ::icon(fa fa-file-download)
    Collections
      Search Collections
        ::icon(fa fa-layer-group)
      Get Collection Details
        ::icon(fa fa-images)
    Usage
      Get Usage Stats
        ::icon(fa fa-chart-bar)
```

## System Architecture

The server is built using Java 21 and Spring Boot, leveraging the `spring-ai-mcp` library for protocol implementation.

### Component Diagram

```mermaid
C4Component
    title Component Diagram for Noun Project Java MCP Server

    Person(user, "User", "Wants to find high-quality icons")
    System_Ext(mcp_client, "MCP Client", "Claude Desktop, etc.", "MCP Protocol")
    
    Container_Boundary(spring_boot, "Noun Project Java MCP Server") {
        Component(controller, "NounProjectMcpController", "Spring Controller", "Exposes MCP tools via annotations")
        Component(service, "NounProjectService", "Spring Service", "Handles business logic and API calls")
        Component(rest_client, "RestClient", "Spring RestClient", "Performs HTTP requests to Noun Project")
    }

    System_Ext(noun_project_api, "Noun Project API", "External icon provider", "HTTPS/REST")

    Rel(user, mcp_client, "Asks for icons")
    Rel(mcp_client, controller, "Invokes MCP tools", "SSE")
    
    Rel_D(controller, service, "Calls", "Java")
    Rel_D(service, rest_client, "Uses", "Java")

    Rel_R(rest_client, noun_project_api, "Fetches data", "HTTPS")

    UpdateElementStyle(user, $bgColor="#08427b", $fontColor="white")
    UpdateElementStyle(mcp_client, $bgColor="#01579b", $fontColor="white")
    UpdateElementStyle(spring_boot, $bgColor="none", $fontColor="#000000", $lineColor="#444444")
    UpdateElementStyle(controller, $bgColor="#e1f5fe", $fontColor="#01579b", $lineColor="#01579b")
    UpdateElementStyle(service, $bgColor="#e8f5e9", $fontColor="#1b5e20", $lineColor="#1b5e20")
    UpdateElementStyle(rest_client, $bgColor="#fff3e0", $fontColor="#e65100", $lineColor="#e65100")
    UpdateElementStyle(noun_project_api, $bgColor="#e65100", $fontColor="white")
```

### Sequence Diagram: Tool Execution

The following diagram illustrates how a tool call (e.g., `search-icons`) is processed.

```mermaid
sequenceDiagram
    participant Client as MCP Client
    participant Server as MCP Server (Spring Boot)
    participant Service as NounProjectService
    participant API as Noun Project API

    Client->>Server: Tool Call (search-icons, query="cat")
    Server->>Service: searchIcons("cat", ...)
    Service->>API: GET /v2/icon?query=cat
    API-->>Service: JSON Icon Data
    Service-->>Server: JSON String Result
    Server-->>Client: Tool Result (Content)
```

## Implementation Details

### Authentication (OAuth 1.0a)

The Noun Project API requires OAuth 1.0a authentication for all requests. The implementation uses the [Signpost](https://github.com/mttkay/signpost) library to handle request signing.

- **`OAuthSignerInterceptor`**: A custom Spring `ClientHttpRequestInterceptor` that wraps the `DefaultOAuthConsumer` from Signpost. It adapts the Spring `HttpRequest` to the Signpost `HttpRequest` interface, allowing the consumer to sign the request by adding the necessary `Authorization` header.
- **Service Integration**: In `NounProjectService`, the `RestClient` is configured with this interceptor, using the `consumerKey` and `consumerSecret` (API Key and Secret) provided via application properties.

### Technology Stack
- **Framework:** Spring Boot 3.5.9
- **Protocol:** Model Context Protocol (MCP)
- **Authentication:** OAuth 1.0a (via Signpost)
- **Library:** `spring-ai-starter-mcp-server-webmvc`
- **HTTP Client:** Spring `RestClient`
- **Language:** Java 21

### Key Components
- **`NounProjectMcpController`**: Defines the MCP tools using `@McpTool` and `@McpToolParam` annotations.
- **`NounProjectService`**: Encapsulates the logic for interacting with the Noun Project REST API.
- **`CorsProperties` & `WebConfig`**: Handles CORS configuration for SSE (Server-Sent Events) transport.

## References & Samples

For practical examples and configuration snippets, refer to:

- **[noun-project-api-specs.json](noun-project-api-specs.json)**: Noun Project API specification (Swagger 1.2), available from [the explorer](https://api.thenounproject.com/explorer) or downloaded from [the config](https://api.thenounproject.com/config/v2).
- **[nounproject.http](nounproject.http)**: HTTP client file for testing the Noun Project API and the MCP server endpoints.
- **[mcp.json](mcp.json)**: Example configuration for adding this server to an MCP client.
- **[README.md](../README.md)**: Main project documentation with setup and running instructions.
