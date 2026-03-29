package tn.smartfight.models;

public class FightHighlight {
    private int fightResultId;
    private String videoLocalPath;
    private String videoUrl;
    private String normalizedSource;

    public int getFightResultId() {
        return fightResultId;
    }

    public void setFightResultId(int fightResultId) {
        this.fightResultId = fightResultId;
    }

    public String getVideoLocalPath() {
        return videoLocalPath;
    }

    public void setVideoLocalPath(String videoLocalPath) {
        this.videoLocalPath = videoLocalPath;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public String getNormalizedSource() {
        return normalizedSource;
    }

    public void setNormalizedSource(String normalizedSource) {
        this.normalizedSource = normalizedSource;
    }
}

