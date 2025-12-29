# The Noun Project Java MCP Server

This project is a Java-based Model Context Protocol (MCP) server that integrates with the Noun Project Icon API to enable icon search and retrieval through MCP-compatible clients. It provides access to The Noun Project’s extensive library of icons, including metadata and image formats, via standardized MCP tools.

> [!NOTE]
> 
> This project currently provides an initial implementation for the Noun Project API. Additional functionality will be added incrementally over time as new pull requests and feature requests are submitted.

Special thanks to [The Noun Project](https://thenounproject.com/) for providing the amazing icons and API used by this project.

## Features

- `search-icons`: Search for icons on Noun Project by query.
- `get-icon-by-id`: Get details for a specific icon by ID.
- `get-collection-by-id`: Get details for a specific collection by ID.
- `search-collections`: Search for collections on Noun Project by query.
- `get-usage`: Get current API usage and limits.

For a more detailed overview of the system design and use cases, see the [Architecture Documentation](docs/ARCHITECTURE.md).

## Getting Started

Follow these steps to quickly get the Noun Project Java MCP Server up and running.

### 1. Prerequisites

- [Docker](https://www.docker.com/) and [Docker Compose](https://docs.docker.com/compose/)
- A Noun Project API Key and Secret. You can get them by creating an application on the [Noun Project Developer Portal](https://thenounproject.com/developers/apps/).

### 2. Clone and Setup

```bash
# Clone the project
git clone https://github.com/h2nguyen/Noun-Project-Java-MCP-Server.git
cd Noun-Project-Java-MCP-Server

# Create a .env file and add your Noun Project API Key and Secret
echo "NOUN_PROJECT_API_KEY=your_api_key_here" > .env
echo "NOUN_PROJECT_API_SECRET=your_api_secret_here" >> .env
```

### 3. Run the Application

The recommended way to run the server for demonstration and testing is using Docker Compose. This starts both the MCP Server and the MCP Inspector.

> [!NOTE]
> 
> The following commands work on Linux and macOS

```bash
# Build and run the application 
docker compose up -d --build
```

```bash
# Stop the application
docker compose down
```

### 4. Verify with MCP Inspector

1.  Open the MCP Inspector UI at [http://localhost:6274](http://localhost:6274).
2.  **Select Transport Type**: Choose `SSE`.
3.  **Enter Server URL**: In the "URL" field, enter `http://localhost:3001/sse`.
4.  **Select Connection Type**: Chose `Direct`.
5.  **Connect**: Click the **Connect** button.
6.  **Explore**: Use **List Tools** and **Call Tool** to test the available Noun Project tools.

#### Troubleshooting Tips
- **Connection**: If running inside the Docker network from another container, use `http://mcp-server:8080/sse`. From your host machine, use `http://localhost:3001/sse`.
- **Startup**: It may take a few seconds for the Spring Boot application and the MCP Inspector to be ready. Check status with `docker compose ps` and logs with `docker compose logs -f`.
- **MCP Inspector**: The inspector container includes a healthcheck. It will show as `starting` until `npm install` finishes and the inspector is actually running. Once it shows as `healthy`, you can access the UI.

## Configuration for Clients (mcp.json)

To use this server with MCP-compatible clients like Claude Desktop, use the following configuration.

### Connecting via SSE (Recommended)

Since this server is built using Spring Boot WebMVC, it uses the **SSE (Server-Sent Events)** transport. Ensure the server is running (e.g., via Docker Compose or `./gradlew bootRun`) before connecting.

```json
{
  "mcpServers": {
    "nounproject": {
      "type": "sse",
      "url": "http://localhost:3001/sse",
      "note": "This MCP server integrates with the Noun Project API. To use it with SSE transport, add this URL directly to the client configuration."
    }
  }
}
```

> [!CAUTION]
> If you are running the server locally without Docker Compose, the default port is `8080`, so the URL would be `http://localhost:8080/sse`.

### Running via Docker

If you prefer to run the server as a standalone Docker container, you can still connect via SSE.

1.  **Build the image**:
    ```shell
    docker build -t noun-project-java-mcp-server .
    ```

2.  **Run the container**:
    ```shell
    docker run -d -p 8080:8080 -e NOUN_PROJECT_API_KEY=your_api_key_here -e NOUN_PROJECT_API_SECRET=your_api_secret_here noun-project-java-mcp-server
    ```

3.  **Configure Client**:
    Use the SSE URL `http://localhost:8080/sse` in your `mcp.json`.

## Development

To run the server locally without Docker:

1.  Ensure you have **Java 21** installed.
2.  Export your keys: 
    ```bash
    export NOUN_PROJECT_API_KEY=your_api_key_here
    export NOUN_PROJECT_API_SECRET=your_api_secret_here
    ```
3.  Run: `./gradlew bootRun`

## License

This project is licensed under the Apache License 2.0 - see the [LICENSE](LICENSE) file for details.

## Contributing

Please read [CONTRIBUTING.md](CONTRIBUTING.md) for details on our code of conduct and the process for submitting pull requests.

## Reference Documentation

### Noun Project API
- [Noun Project Developer Portal](https://thenounproject.com/developers/)
- [Noun Project API Documentation](https://thenounproject.com/developers/documentation/v2/)

### Model Context Protocol (MCP)
- [Official MCP Website](https://modelcontextprotocol.io)
- [MCP Specification](https://modelcontextprotocol.io/specification/)
- [Spring AI MCP Server Documentation](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-server-boot-starter-docs.html)

### Build and Deployment
- [Spring Boot Gradle Plugin Reference Guide](https://docs.spring.io/spring-boot/3.5.9/gradle-plugin)
- [Packaging OCI Images with Spring Boot](https://docs.spring.io/spring-boot/3.5.9/gradle-plugin/packaging-oci-image.html)
