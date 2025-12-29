package de.nextviets.mcps.nounproject.controller;

import de.nextviets.mcps.nounproject.service.NounProjectService;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Controller;

/**
 * MCP Controller for Noun Project tools.
 * Exposes Noun Project API functionality as MCP tools.
 */
@Controller
public class NounProjectMcpController {

    private final NounProjectService nounProjectService;

    public NounProjectMcpController(final NounProjectService nounProjectService) {
        this.nounProjectService = nounProjectService;
    }

    @McpTool(name = "search-icons", description = "Public os icon search. Returns a list of icons.")
    public String searchIcons(
            @McpToolParam(description = "Search term", required = false) final String query,
            @McpToolParam(description = "Filter results by style (solid, line)", required = false) final String styles,
            @McpToolParam(description = "Filter results by line weight (must be an integer or range of integers from 1 to 60)", required = false) final String lineWeight,
            @McpToolParam(description = "Limit results to public domain icons only (1 or 0)", required = false) final Integer limitToPublicDomain,
            @McpToolParam(description = "The thumbnail size to be returned (42, 84, 200)", required = false) final Integer thumbnailSize,
            @McpToolParam(description = "Include svgs in the results (1 or 0)", required = false) final Integer includeSvg,
            @McpToolParam(description = "Maximum number of results", required = false) final Integer limit,
            @McpToolParam(description = "Token for paging to the previous page", required = false) final String prevPage,
            @McpToolParam(description = "Token for paging to the next page", required = false) final String nextPage
    ) {
        return nounProjectService.searchIcons(query, styles, lineWeight, limitToPublicDomain, thumbnailSize, includeSvg, limit, prevPage, nextPage);
    }

    @McpTool(name = "get-icon-by-id", description = "Public os get icon by id. Returns a single icon.")
    public String getIconById(
            @McpToolParam(description = "Icon id") final Integer iconId,
            @McpToolParam(description = "The thumbnail size to be returned (42, 84, 200)", required = false) final Integer thumbnailSize
    ) {
        return nounProjectService.getIconById(iconId, thumbnailSize);
    }

    @McpTool(name = "download-icon", description = "Public download edited icon. Returns a single icon file of desired color and filetype.")
    public String downloadIcon(
            @McpToolParam(description = "Icon id") final Integer iconId,
            @McpToolParam(description = "Hexadecimal color value, e.g. #FF0000") final String color,
            @McpToolParam(description = "Svg or png filetype") final String filetype,
            @McpToolParam(description = "Size of png (minimum of 20, maximum of 1200)") final Integer size
    ) {
        return nounProjectService.downloadIcon(iconId, color, filetype, size);
    }

    @McpTool(name = "search-collections", description = "Public os collection search. Returns a list of collections.")
    public String searchCollections(
            @McpToolParam(description = "Search term", required = false) final String query,
            @McpToolParam(description = "Maximum number of results", required = false) final Integer limit,
            @McpToolParam(description = "Token for paging to the previous page", required = false) final String prevPage,
            @McpToolParam(description = "Token for paging to the next page", required = false) final String nextPage
    ) {
        return nounProjectService.searchCollections(query, limit, prevPage, nextPage);
    }

    @McpTool(name = "get-collection-by-id", description = "Public os get collection by id. Returns a single collection.")
    public String getCollectionById(
            @McpToolParam(description = "Collection id") final Integer collectionId,
            @McpToolParam(description = "The thumbnail size to be returned (42, 84, 200)", required = false) final Integer thumbnailSize,
            @McpToolParam(description = "Include svgs in the results (1 or 0)", required = false) final Integer includeSvg,
            @McpToolParam(description = "Maximum number of icon results", required = false) final Integer limit,
            @McpToolParam(description = "Token for paging to the previous page of icons", required = false) final String prevPage,
            @McpToolParam(description = "Token for paging to the next page of icons", required = false) final String nextPage
    ) {
        return nounProjectService.getCollectionById(collectionId, thumbnailSize, includeSvg, limit, prevPage, nextPage);
    }

    @McpTool(name = "get-usage", description = "Get client usage. Returns current client key usage and limits.")
    public String getUsage() {
        return nounProjectService.getUsage();
    }
}
