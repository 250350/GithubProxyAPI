package pl.comp.githubproxyapi;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "github.api.url=http://localhost:64645")
@AutoConfigureMockMvc
class IntegrationTests {

    @Autowired
    MockMvc mockMvc;

    static WireMockServer wireMockServer;

    @BeforeAll
    static void start() {
        wireMockServer = new WireMockServer(64645);
        wireMockServer.start();
    }

    @AfterAll
    static void stop() {
        wireMockServer.stop();
    }

    @Test
    void isForkFillterWorking() throws Exception {

        wireMockServer.stubFor(
                com.github.tomakehurst.wiremock.client.WireMock.get(
                        com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo("/users/250350/repos")
                ).willReturn(
                        com.github.tomakehurst.wiremock.client.WireMock.aResponse()
                                .withStatus(200)
                                .withHeader("Content-Type", "application/json")
                                .withBody("""
                                [
                                  {
                                    "name": "repo1",
                                    "fork": false,
                                    "owner": { "login": "250350" }
                                  },
                                  {
                                    "name": "repo2",
                                    "fork": true,
                                    "owner": { "login": "250350" }
                                  },
                                  {
                                    "name": "repo3",
                                    "fork": false,
                                    "owner": { "login": "250350" }
                                  }
                                ]
                                """)
                )
        );

        wireMockServer.stubFor(
                com.github.tomakehurst.wiremock.client.WireMock.get(
                        urlEqualTo("/repos/250350/repo1/branches")
                ).willReturn(
                        com.github.tomakehurst.wiremock.client.WireMock.aResponse()
                                .withStatus(200)
                                .withHeader("Content-Type", "application/json")
                                .withBody("""
                            [
                              {
                                "name": "master",
                                "commit": { "sha": "abc123" }
                              },
                              {
                                "name": "main",
                                "commit": { "sha": "adfadfa" }
                              }
                            ]
                            """)
                )
        );

        wireMockServer.stubFor(
                com.github.tomakehurst.wiremock.client.WireMock.get(
                        urlEqualTo("/repos/250350/repo3/branches")
                ).willReturn(
                        com.github.tomakehurst.wiremock.client.WireMock.aResponse()
                                .withStatus(200)
                                .withHeader("Content-Type", "application/json")
                                .withBody("""
                            [
                              {
                                "name": "hello-world",
                                "commit": { "sha": "kjkhl" }
                              }
                            ]
                            """)
                )
        );

        mockMvc.perform(get("/repositories/250350"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[*].repositoryName")
                        .value(containsInAnyOrder("repo1", "repo3")))


                .andExpect(jsonPath("$[?(@.repositoryName=='repo1')].ownerLogin")
                        .value(containsInAnyOrder("250350")))
                .andExpect(jsonPath("$[?(@.repositoryName=='repo3')].ownerLogin")
                        .value(containsInAnyOrder("250350")))


                .andExpect(jsonPath("$[?(@.repositoryName=='repo1')].branches[0].branchName")
                        .value("master"))
                .andExpect(jsonPath("$[?(@.repositoryName=='repo1')].branches[0].commitSha")
                        .value("abc123"))

                .andExpect(jsonPath("$[?(@.repositoryName=='repo1')].branches[1].branchName")
                        .value("main"))
                .andExpect(jsonPath("$[?(@.repositoryName=='repo1')].branches[1].commitSha")
                        .value("adfadfa"))


                .andExpect(jsonPath("$[?(@.repositoryName=='repo3')].branches[0].branchName")
                        .value("hello-world"))
                .andExpect(jsonPath("$[?(@.repositoryName=='repo3')].branches[0].commitSha")
                        .value("kjkhl"));
    }

    @Test
    void userDoesNotExist() throws Exception {

        wireMockServer.stubFor(
                com.github.tomakehurst.wiremock.client.WireMock.get(
                        com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo("/users/baduser/repos")
                ).willReturn(
                        com.github.tomakehurst.wiremock.client.WireMock.aResponse()
                                .withStatus(404)
                )
        );

        mockMvc.perform(get("/repositories/baduser"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("User not found"));
    }
}