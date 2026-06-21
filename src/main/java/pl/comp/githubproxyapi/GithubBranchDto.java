package pl.comp.githubproxyapi;

public class GithubBranchDto {
    private GithubCommitDto commit;
    private String name;

    public String getName() {
        return name;
    }

    public GithubCommitDto getCommit() {
        return commit;
    }

    public void setCommitDto(GithubCommitDto commit) {
        this.commit = commit;
    }

    public void setName(String name) {
        this.name = name;
    }
}
