package pl.comp.githubproxyapi;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.List;

@Component
public class GithubClient {

    @Value("${github.api.url}")
    private String githubUrl;

    public List<GithubRepositoryDto> getRepositoriesFromGithub(String username) {

        RestClient client = RestClient.builder().baseUrl(githubUrl).build();
        GithubRepositoryDto[] repo = client
                .get()
                .uri("/users/{username}/repos", username)
                .retrieve().body(GithubRepositoryDto[].class);

        assert repo != null;
        return Arrays.stream(repo).toList();
    }

    public List<GithubBranchDto> getBranchesFromRepositories(String username, String repository) {
        RestClient client = RestClient.builder().baseUrl(githubUrl).build();
        GithubBranchDto[] branch = client
                .get()
                .uri("/repos/{username}/{repository}/branches", username, repository)
                .retrieve().body(GithubBranchDto[].class);

        assert branch != null;
        return Arrays.stream(branch).toList();
    }
}
