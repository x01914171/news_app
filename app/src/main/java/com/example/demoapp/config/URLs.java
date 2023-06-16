package com.example.demoapp.config;



/**
 * Created by HHX on 15/8/20.
 *
 */
public class URLs {

    public static String tabName[] = {"头条", "科技", "体育", "安徽", "财经", "足球", "娱乐", "电影", "汽车", "博客", "社会", "旅游"};

    public static final String host = "http://8.130.117.66:8888/";
    // 用户登录
    public static final String Login = host+"admin/login/status";
    //用户注册
    public static final String Register = host+"user/add";
    // 获取新闻
    public static final String articles = "http://8.130.117.66:8888/articles";
}
