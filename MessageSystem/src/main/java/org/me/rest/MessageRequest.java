package org.me.rest;

import java.io.Serializable;

public class MessageRequest implements Serializable {

    private String version;
    private String fileType;
    private String content;

    public MessageRequest() {
    }

    public MessageRequest(String version, String fileType, String content) {
        this.version = version;
        this.fileType = fileType;
        this.content = content;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @Override
    public String toString() {
        return "MessageRequest{" +
                "version='" + version + '\'' +
                ", fileType='" + fileType + '\'' +
                ", content='" + content + '\'' +
                '}';
    }
}