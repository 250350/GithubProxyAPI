package pl.comp.githubproxyapi;

public class GithubRepositoryDto {

    private String name;
    private GithubOwnerDto owner;
    private boolean fork;

    public void setFork(boolean fork) {
        this.fork = fork;
    }

    public void setOwnerDto(GithubOwnerDto owner) {
        this.owner = owner;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public GithubOwnerDto getOwner() {
        return owner;
    }

    public boolean isFork() {
        return fork;
    }
}
