package pl.comp.githubproxyapi;

public class BranchDto {

    private String branchName;
    private String commitSha;

    public BranchDto(String branchName, String commitSha) {
        this.branchName = branchName;
        this.commitSha = commitSha;
    }

    public String getBranchName() {
        return branchName;
    }

    public String getCommitSha() {
        return commitSha;
    }
}
