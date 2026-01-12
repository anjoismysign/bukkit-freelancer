package io.github.anjoismysign.bukkitfreelancer;

public class BukkitFreelancerConfiguration {
    private SerializableChatModel orchestrator;
    private SerializableChatModel underlying;
    private String projectsPath;

    public SerializableChatModel getOrchestrator() {
        return orchestrator;
    }

    public void setOrchestrator(SerializableChatModel orchestrator) {
        this.orchestrator = orchestrator;
    }

    public SerializableChatModel getUnderlying() {
        return underlying;
    }

    public void setUnderlying(SerializableChatModel underlying) {
        this.underlying = underlying;
    }

    public String getProjectsPath() {
        return projectsPath;
    }

    public void setProjectsPath(String projectsPath) {
        this.projectsPath = projectsPath;
    }
}
