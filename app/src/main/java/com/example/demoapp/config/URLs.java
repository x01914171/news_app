package com.example.demoapp.config;



/**
 * Created by HHX on 15/8/20.
 *
 */
public class URLs {

    public static String art_tabName[] = {"小说", "科技", "体育", "安徽", "财经", "足球", "娱乐", "电影", "汽车", "博客", "社会", "旅游"};
    public static String video_tabName[] = {"头条", "科技", "体育", "安徽", "财经", "足球", "娱乐", "电影", "汽车", "博客", "社会", "旅游"};
    public static String info_tabName[] = {"头条", "科技", "体育", "安徽", "财经", "足球", "娱乐", "电影", "汽车", "博客", "社会", "旅游"};
    public static String audio_tabName[] = {"头条", "科技", "体育", "安徽", "财经", "足球", "娱乐", "电影", "汽车", "博客", "社会", "旅游"};
    public static final String host = "http://120.27.232.26:9527";

    // 用户登录
    public static final String Login = host+"/user/login";
    //用户注册
    public static final String Register = host+"/user/register";
    // 用户注销
    public static final String Logout = host+"/user/logout";


    // 下载文件
    public static final String Download = host+"/file/download";
    // 上传文件
    public static final String Upload = host+"/file/upload";


    // 文章详情
    public static final String article_getArticleById = host+"/article/getArticleById";
    //文章分页列表
    public static final String article_list = host+"/article/list";

    //视频详情
    public static final String video_getVideoById = host+"/video/getVideoById";
    //视频分页列表
    public static final String video_list = host+"/video/list";

    //资讯详情
    public static final String information_getInformationById = host+"/information/getInformationById";
    //资讯分页列表
    public static final String information_list = host+"/information/list";

    //音频
    public static final String music_getMusicById = host+"/music/getMusicById";
    //分页列表
    public static final String music_list =host+"/music/list";




    // 评论内容
    public static String getCommentsByUuid = "comment/getCommentsByUuid";
    // 添加评论
    public static String addComment = host+"comment/add";
}
