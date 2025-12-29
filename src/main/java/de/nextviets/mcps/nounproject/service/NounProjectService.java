package de.nextviets.mcps.nounproject.service;

import de.nextviets.mcps.nounproject.config.OAuthSignerInterceptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriBuilder;

@Service
public class NounProjectService {

    private static final Logger log = LoggerFactory.getLogger(NounProjectService.class);
    private final RestClient restClient;

    public NounProjectService(
            final RestClient.Builder builder,
            @Value("${nounproject.api-key}") final String apiKey,
            @Value("${nounproject.api-secret}") final String apiSecret
    ) {
        this.restClient = builder
                .baseUrl("https://api.thenounproject.com")
                .requestInterceptor(new OAuthSignerInterceptor(apiKey, apiSecret))
                .build();
    }

    public String searchIcons(
            final String query,
            final String styles,
            final String lineWeight,
            final Integer limitToPublicDomain,
            final Integer thumbnailSize,
            final Integer includeSvg,
            final Integer limit,
            final String prevPage,
            final String nextPage
    ) {
        log.info("Searching icons with query: {}", query);
        try {
            return restClient.get()
                    .uri(uriBuilder -> {
                        uriBuilder.path("/v2/icon");
                        if (StringUtils.hasText(query)) uriBuilder.queryParam("query", query);
                        if (StringUtils.hasText(styles)) uriBuilder.queryParam("styles", styles);
                        if (StringUtils.hasText(lineWeight)) uriBuilder.queryParam("line_weight", lineWeight);
                        if (limitToPublicDomain != null) uriBuilder.queryParam("limit_to_public_domain", limitToPublicDomain);
                        populateQueryParams(thumbnailSize, includeSvg, limit, prevPage, nextPage, uriBuilder);
                        return uriBuilder.build();
                    })
                    .retrieve()
                    .body(String.class);
        } catch (final Exception e) {
            log.error("Error searching icons: {}", e.getMessage());
            return "Error searching icons: " + e.getMessage();
        }
    }

    public String getIconById(final Integer iconId, final Integer thumbnailSize) {
        log.info("Getting icon by id: {}", iconId);
        try {
            return restClient.get()
                    .uri(uriBuilder -> {
                        uriBuilder.path("/v2/icon/{icon_id}");
                        if (thumbnailSize != null) uriBuilder.queryParam("thumbnail_size", thumbnailSize);
                        return uriBuilder.build(iconId);
                    })
                    .retrieve()
                    .body(String.class);
        } catch (final Exception e) {
            log.error("Error getting icon by id: {}", e.getMessage());
            return "Error getting icon by id: " + e.getMessage();
        }
    }

    public String downloadIcon(
            final Integer iconId,
            final String color,
            final String filetype,
            final Integer size
    ) {
        log.info("Downloading icon with id: {}, color: {}, filetype: {}, size: {}", iconId, color, filetype, size);
        try {
            return restClient.get()
                    .uri(uriBuilder -> {
                        uriBuilder.path("/v2/icon/{icon_id}/download");
                        if (StringUtils.hasText(color)) uriBuilder.queryParam("color", color);
                        if (StringUtils.hasText(filetype)) uriBuilder.queryParam("filetype", filetype);
                        if (size != null) uriBuilder.queryParam("size", size);
                        return uriBuilder.build(iconId);
                    })
                    .retrieve()
                    .body(String.class);
        } catch (final Exception e) {
            log.error("Error downloading icon: {}", e.getMessage());
            return "Error downloading icon: " + e.getMessage();
        }
    }

    public String searchCollections(
            final String query,
            final Integer limit,
            final String prevPage,
            final String nextPage
    ) {
        log.info("Searching collections with query: {}", query);
        try {
            return restClient.get()
                    .uri(uriBuilder -> {
                        uriBuilder.path("/v2/collection");
                        if (StringUtils.hasText(query)) uriBuilder.queryParam("query", query);
                        if (limit != null) uriBuilder.queryParam("limit", limit);
                        if (StringUtils.hasText(prevPage)) uriBuilder.queryParam("prev_page", prevPage);
                        if (StringUtils.hasText(nextPage)) uriBuilder.queryParam("next_page", nextPage);
                        return uriBuilder.build();
                    })
                    .retrieve()
                    .body(String.class);
        } catch (final Exception e) {
            log.error("Error searching collections: {}", e.getMessage());
            return "Error searching collections: " + e.getMessage();
        }
    }

    public String getCollectionById(
            final Integer collectionId,
            final Integer thumbnailSize,
            final Integer includeSvg,
            final Integer limit,
            final String prevPage,
            final String nextPage
    ) {
        log.info("Getting collection by id: {}", collectionId);
        try {
            return restClient.get()
                    .uri(uriBuilder -> {
                        uriBuilder.path("/v2/collection/{collection_id}");
                        populateQueryParams(thumbnailSize, includeSvg, limit, prevPage, nextPage, uriBuilder);
                        return uriBuilder.build(collectionId);
                    })
                    .retrieve()
                    .body(String.class);
        } catch (final Exception e) {
            log.error("Error getting collection by id: {}", e.getMessage());
            return "Error getting collection by id: " + e.getMessage();
        }
    }

    public String getUsage() {
        log.info("Getting client usage");
        try {
            return restClient.get()
                    .uri("/v2/client/usage")
                    .retrieve()
                    .body(String.class);
        } catch (final Exception e) {
            log.error("Error getting usage: {}", e.getMessage());
            return "Error getting usage: " + e.getMessage();
        }
    }

    private void populateQueryParams(final Integer thumbnailSize, final Integer includeSvg, final Integer limit, final String prevPage, final String nextPage, final UriBuilder uriBuilder) {
        if (thumbnailSize != null) uriBuilder.queryParam("thumbnail_size", thumbnailSize);
        if (includeSvg != null) uriBuilder.queryParam("include_svg", includeSvg);
        if (limit != null) uriBuilder.queryParam("limit", limit);
        if (StringUtils.hasText(prevPage)) uriBuilder.queryParam("prev_page", prevPage);
        if (StringUtils.hasText(nextPage)) uriBuilder.queryParam("next_page", nextPage);
    }
}
