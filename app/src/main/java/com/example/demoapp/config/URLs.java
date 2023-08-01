package com.example.demoapp.config;



/**
 * Created by HHX on 15/8/20.
 *
 */
public class URLs {

    public static String art_tabName[] = {};
    public static String video_tabName[] = {};
    public static String info_tabName[] = {};
    public static String audio_tabName[] = {};
    public static final String host = "http://120.27.232.26:9527";

    // 用户登录
    public static final String Login = host+"/user/login";
    //用户注册
    public static final String Register = host+"/user/register";


    // 下载文件
    public static final String Download = host+"/file/download";
    // 上传文件
    public static final String Upload = host+"/file/upload";

    // 文章详情
    public static final String article_getArticleById = host+"/bqNews/getNewsById";
    //文章分页列表
    public static final String article_list = host+"/bqNews/getListApp";

    //视频详情
    public static final String video_getVideoById = host+"/bqVideo/getVideoById";
    //视频分页列表
    public static final String video_list = host+"/bqVideo/getListApp";

    //文档详情
    public static final String information_getInformationById = host+"/bqDocument/getDocumentById";
    //文档分页列表
    public static final String information_list = host+"/bqDocument/getListApp";

    //音频
    public static final String music_getMusicById = host+"/bqAudio/getAudioById";
    //分页列表
    public static final String music_list =host+"/bqAudio/getListApp";

    // 获取栏目信息
    public static String getsysDictData = host+"/sysDictData/list";

    //点赞
    public static String add_like = host+"/bqAgree/addAgree";
    //点赞列表
    public static String like_list = host+"/bqAgree/getList";
    //修改点赞
    public static String change_like_status = host+"/bqAgree/updateAgreeStatus";

    //收藏
    public static String add_collect = host+"/bqCollection/addCollection";
    //收藏列表
    public static String collect_list = host+"/bqCollection/getList";
    //修改点赞转台
    public static String change_collect_status = host+"/bqCollection/updateCollectionStatus";

    // 添加浏览记录
    public static String add_browse = host+"/bqBrowse/addBrowse";
    // 浏览列表
    public static String browse_list = host+"/bqBrowse/getList";


    // 评论内容
    public static String comment_list = host+"/bqComment/commentList";
    // 添加评论
    public static String addComment = host+"/bqComment/addComment";
    // 添加回复
    public static String add_reply = host+"/bqComment/addReply";
    // 回复内容
    public static String reply_list = host+ "/bqComment/replyList";

    public static String searchall = host+ "/status/searchAll";
}
