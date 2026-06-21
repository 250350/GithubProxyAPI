package pl.comp.githubproxyapi;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RepositoryMapper {

    public RepositoryDto mapToRepositoryDto(GithubRepositoryDto githubRepo,
                                                    List<BranchDto> branches) {

            RepositoryDto repository = new RepositoryDto(githubRepo.getName(),
                    githubRepo.getOwner().getLogin(),
                    branches);

        return repository;
    }
}
