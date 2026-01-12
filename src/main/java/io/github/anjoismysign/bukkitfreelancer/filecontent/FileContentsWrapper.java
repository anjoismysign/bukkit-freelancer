package io.github.anjoismysign.bukkitfreelancer.filecontent;

import java.util.List;

public class FileContentsWrapper {
    private List<FileContent> contents;
    private String walkthrough;

    public FileContentsWrapper(){}

    public FileContentsWrapper(List<FileContent> contents, String walkthrough) {
        this.contents = contents;
        this.walkthrough = walkthrough;
    }

    public List<FileContent> getContents() {
        return contents;
    }

    public void setContents(List<FileContent> contents) {
        this.contents = contents;
    }

    public String getWalkthrough() {
        return walkthrough;
    }

    public void setWalkthrough(String walkthrough) {
        this.walkthrough = walkthrough;
    }
}