package de.nextviets.mcps.nounproject.service;

import de.nextviets.mcps.nounproject.config.OAuthSignerInterceptor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.client.RestClientTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;

@RestClientTest(NounProjectService.class)
class NounProjectServiceTest {

    @Autowired
    private NounProjectService nounProjectService;

    @Autowired
    private MockRestServiceServer server;

    @Test
    void searchIcons_shouldIncludeOAuthHeader() {
        server.expect(requestTo(startsWith("https://api.thenounproject.com/v2/icon")))
                .andExpect(header("Authorization", startsWith("OAuth ")))
                .andExpect(header("Authorization", containsString("oauth_consumer_key=")))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        nounProjectService.searchIcons("cat", null, null, null, null, null, null, null, null);

        server.verify();
    }

    @Test
    void searchIcons_shouldOnlyIncludeNonNullParameters() {
        server.expect(requestTo(startsWith("https://api.thenounproject.com/v2/icon")))
                .andExpect(queryParam("query", "cat"))
                .andExpect(arg -> {
                    String uri = arg.getURI().toString();
                    if (uri.contains("limit=")) {
                        throw new AssertionError("Should not contain null parameters: " + uri);
                    }
                })
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        nounProjectService.searchIcons("cat", null, null, null, null, null, null, null, null);

        server.verify();
    }

    @Test
    void downloadIcon_shouldIncludeCustomParameters() {
        server.expect(requestTo("https://api.thenounproject.com/v2/icon/123/download?color=FF0000&filetype=svg&size=200"))
                .andExpect(header("Authorization", startsWith("OAuth ")))
                .andRespond(withSuccess("fake-file-content", MediaType.APPLICATION_JSON));

        nounProjectService.downloadIcon(123, "FF0000", "svg", 200);

        server.verify();
    }
}
