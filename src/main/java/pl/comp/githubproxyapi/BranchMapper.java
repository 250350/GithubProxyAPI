package pl.comp.githubproxyapi;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class BranchMapper {

    public List<BranchDto> mapBranchToRepository(List<GithubBranchDto> githubBranches) {

        List<BranchDto> branches = new ArrayList<BranchDto>();

        for (GithubBranchDto githubBranch : githubBranches) {
            BranchDto branch = new BranchDto(githubBranch.getName(), githubBranch.getCommit().getSha());
            branches.add(branch);
        }
        return branches;
    }
}
