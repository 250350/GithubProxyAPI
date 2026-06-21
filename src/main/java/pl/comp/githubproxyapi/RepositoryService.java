package pl.comp.githubproxyapi;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.util.ArrayList;
import java.util.List;

@Service
public class RepositoryService {

    private final GithubClient client;
    private final RepositoryMapper repositoryMapper;
    private final BranchMapper branchMapper;

    public RepositoryService(GithubClient client, RepositoryMapper repositoryMapper, BranchMapper branchMapper) {
        this.client = client;
        this.repositoryMapper = repositoryMapper;
        this.branchMapper = branchMapper;
    }

    public List<RepositoryDto> getRepositories(String username) {

        try {
            List<GithubRepositoryDto> githubRepositories = client.getRepositoriesFromGithub(username);
            List<RepositoryDto> repositories = new ArrayList<RepositoryDto>();

            for (GithubRepositoryDto githubRepository : githubRepositories) {

                if (githubRepository.isFork()) {
                    continue;
                }

                List<GithubBranchDto> githubBranches = client.getBranchesFromRepositories(
                        githubRepository.getOwner().getLogin(),
                        githubRepository.getName()
                );

                List<BranchDto> branches = branchMapper.mapBranchToRepository(githubBranches);

                RepositoryDto repository = repositoryMapper.mapToRepositoryDto(
                        githubRepository,
                        branches
                );

                repositories.add(repository);
            }

            return repositories;

        } catch (RestClientException e) {
            String message = "User not found";
            throw new UserNotFoundException(message);
        }
    }
}
