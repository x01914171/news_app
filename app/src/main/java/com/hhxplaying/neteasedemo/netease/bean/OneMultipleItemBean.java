package com.hhxplaying.neteasedemo.netease.bean;



public class OneMultipleItemBean {

    public static final int TEXT_TYPE = 0;
    public static final int TEXT_VIDEO = 1;
    public static final int TEXT_AUDIO = 2;

    private int id = -1;
    private String title = "";
    private String introduction = "";
    private String locUrl = "";
    private String style = "";
    private String source = "XXXX";
    private int replyCount = 23;
    private String imgsrc = "https://img95.699pic.com/photo/50067/1029.jpg_wh860.jpg";
    private int type;
    private int order;
    public OneMultipleItemBean() {
    }
    public OneMultipleItemBean(int id, String title, String introduction, String locUrl, String style, String source, int replyCount, String imgsrc, int type, int order) {
        this.id = id;
        this.title = title;
        this.introduction = introduction;
        this.locUrl = locUrl;
        this.style = style;
        this.source = source;
        this.replyCount = replyCount;
        this.imgsrc = imgsrc;
        this.type = type;
        this.order = order;
    }

    @Override
    public String toString() {
        return "OneMultipleItemBean{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", introduction='" + introduction + '\'' +
                ", locUrl='" + locUrl + '\'' +
                ", style='" + style + '\'' +
                ", source='" + source + '\'' +
                ", replyCount=" + replyCount +
                ", imgsrc='" + imgsrc + '\'' +
                ", type=" + type +
                ", order=" + order +
                '}';
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getIntroduction() {
        return introduction;
    }

    public void setIntroduction(String introduction) {
        this.introduction = introduction;
    }

    public String getLocUrl() {
        return locUrl;
    }

    public void setLocUrl(String locUrl) {
        this.locUrl = locUrl;
    }

    public String getStyle() {
        return style;
    }

    public void setStyle(String style) {
        this.style = style;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public int getReplyCount() {
        return replyCount;
    }

    public void setReplyCount(int replyCount) {
        this.replyCount = replyCount;
    }

    public String getImgsrc() {
        return imgsrc;
    }

    public void setImgsrc(String imgsrc) {
        this.imgsrc = imgsrc;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }
}
