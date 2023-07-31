package com.example.demoapp.activity;

import static com.example.demoapp.bean.util.HttpServer.IP;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.solver.Cache;

import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AbsListView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.demoapp.R;
import com.example.demoapp.bean.Res;
import com.example.demoapp.bean.User;
import com.example.demoapp.bean.util.HttpServer;
import com.example.demoapp.bean.util.JSONParser;
import com.example.demoapp.config.URLs;
import com.example.demoapp.vollley.MySingleton;
import com.google.android.exoplayer2.C;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.ExoPlayerFactory;
import com.google.android.exoplayer2.Format;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.Player;
import com.google.android.exoplayer2.SimpleExoPlayer;
import com.google.android.exoplayer2.source.MediaSource;
import com.google.android.exoplayer2.source.ProgressiveMediaSource;
import com.google.android.exoplayer2.source.TrackGroupArray;
import com.google.android.exoplayer2.source.hls.HlsMediaSource;
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector;
import com.google.android.exoplayer2.trackselection.MappingTrackSelector;
import com.google.android.exoplayer2.trackselection.TrackSelector;
import com.google.android.exoplayer2.ui.AspectRatioFrameLayout;
import com.google.android.exoplayer2.ui.PlayerView;
import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory;
import com.google.android.exoplayer2.upstream.cache.CacheDataSource;
import com.google.android.exoplayer2.upstream.cache.CacheDataSourceFactory;
import com.google.android.exoplayer2.upstream.cache.LeastRecentlyUsedCacheEvictor;
import com.google.android.exoplayer2.upstream.cache.SimpleCache;
import com.google.android.exoplayer2.util.Util;
import com.google.gson.Gson;
import com.jidcoo.android.widget.commentview.CommentView;
import com.jidcoo.android.widget.commentview.callback.OnCommentLoadMoreCallback;
import com.jidcoo.android.widget.commentview.callback.OnItemClickCallback;
import com.jidcoo.android.widget.commentview.callback.OnPullRefreshCallback;
import com.jidcoo.android.widget.commentview.callback.OnReplyLoadMoreCallback;
import com.jidcoo.android.widget.commentview.callback.OnScrollCallback;
import com.jidcoo.android.widget.commentview.defaults.DefaultCommentModel;
import com.jidcoo.android.widget.commentview.defaults.DefaultViewStyleConfigurator;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import butterknife.ButterKnife;

public class VideoDisplayActivity extends AppCompatActivity {
//    private SystemBarTintManager tintManager;

    private User user;
    private Context context;
    private PlayerView playerView;
    private SimpleExoPlayer player;
    private String link;
    private String uuid;
    @BindView(R.id.like)
    ImageButton like;
    @BindView(R.id.collect)
    ImageButton collect;
    private SimpleCache cache;

    //comment
    private CommentView commentView;
    private String data;
    private Gson gson;
    private EditText editor;
    private Button button;
    private boolean isReply = false;
    private boolean isChildReply = false;
    private int cp, rp;
    private long fid, pid;


    // 用户信息
    private SharedPreferences preferences;
    private DefaultCommentModel.Comment.Reply reply;


    private Boolean likeStatus;
    private Boolean collectStatus;
    private String likeID;
    private String collectID;
    private boolean clikeLike = false;
    private boolean clikeCollection= false;

    private boolean isLike;
    private boolean isCollect;
    /**
     * 数据处理
     */
    private Handler myHandler = new Handler() {
        @Override
        public void handleMessage(@NonNull Message msg) {
            data = (String) msg.obj;
            switch (msg.what) {
                case 1:
                    if (data == null) {
                        commentView.loadFailed(true);
                        return;
                    }
                    commentView.loadComplete(JSONParser.getConmment(data));

                    break;
                case 2:
                    if (data == null) {
                        commentView.refreshFailed("请求数据失败，刷新失败", true);
                        return;
                    }
                    commentView.loadComplete(JSONParser.getConmment(data));
                    break;
                case 3:
                    if (data == null) {
                        commentView.loadMoreFailed("请求数据失败，加载更多失败", false);
                        return;
                    }
                    commentView.loadComplete(JSONParser.getConmment(data));
                    break;
                case 4:
                    if (data == null) {
                        commentView.loadMoreReplyFailed("请求数据失败，加载更多回复失败", false);
                        return;
                    }
                    commentView.loadComplete(JSONParser.getConmment(data));
                    break;
                case 5:
                    commentView.addReply(reply, cp);
                    break;
                case 6:
                    load(URLs.getCommentsByUuid + "?uuid="+uuid, 2);
                    break;
            }
        }
    };

    /**
     * 网络请求
     * @param url
     * @param code
     */
    private void load(String url, int code) {
        HttpServer.getData(url, myHandler, code);
    }
    private void send(DefaultCommentModel.Comment.Reply reply, int code) {
        HttpServer.sendData(reply, myHandler, code);
        Map map=new HashMap();
        // 输入参数
        map.put("commentUuid",uuid);//Admin
        map.put("content",reply.reply );//123
        map.put("createTime",reply.date);
        map.put("userId",reply.replierName);
        MySingleton.getInstance(context.getApplicationContext()).getRequestQueue().add(new JsonObjectRequest(URLs.addComment, new JSONObject(map),
                new Response.Listener() {
                    @Override
                    public void onResponse(Object response) {
                        Res res = JSONParser.parseJson(response.toString());
                        if (res.isSuccess()){
                            Log.d("login_response",res.toString());
                            Toast.makeText(context, "评论成功", Toast.LENGTH_SHORT).show();
                            load(IP + "?uuid="+uuid, 2);
                        }else{
                            Toast.makeText(context, "登录失败，请检查用户名与密码", Toast.LENGTH_SHORT).show();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(context, "评论失败", Toast.LENGTH_SHORT).show();
            }
        }));


    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initWindow();
        setContentView(R.layout.activity_videos_display);
        context = this;
        ButterKnife.bind(this);// bindview
        // comment
        gson = new Gson();
        editor = findViewById(R.id.reply_editor);
        button = findViewById(R.id.sendReply);
        //用户信息
        //获取用户信息
        preferences = getSharedPreferences("LoginPrefs", Context.MODE_PRIVATE);
        user = new Gson().fromJson(preferences.getString("user",""), User.class);
        //获取点赞收藏状态与ID
        getLikeID();
        getCollectID();
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setTitle(" ");
            bar.setDisplayHomeAsUpEnabled(true);
            bar.setHomeButtonEnabled(true);
        }

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            link = extras.getString("LINK");
            uuid = extras.getString("NAME");
            isCollect= (extras.getInt("isCollected")!=0)?true:false;
            isLike = (extras.getInt("isLiked")!=0)?true:false;
        }

        //改变图标
        if (isLike) {
            like.setImageResource(R.drawable.ic_like);
        }
        else {
            like.setImageResource(R.drawable.ic_notlike);
        }
        //改变图标
        if (isCollect) {
            collect.setImageResource(R.drawable.ic_iscollect);
        }
        else {
            collect.setImageResource(R.drawable.ic_notcollect);
        }

        //exo
        playerView = findViewById(R.id.player_view);
        playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_ZOOM);
        player = ExoPlayerFactory.newSimpleInstance(this); // 创建SimpleExoPlayer实例
        playerView.setPlayer(player); // 将player关联到playerView

        // 获取轨道选择器的实例
        DefaultTrackSelector trackSelector = (DefaultTrackSelector) player.getTrackSelector();

        player.addListener(new Player.EventListener() {
            @Override
            public void onPlayerStateChanged(boolean playWhenReady, int playbackState) {
                if (playbackState == Player.STATE_READY && trackSelector != null) {
                    // 获取轨道选择器的实例
                    DefaultTrackSelector trackSelector = (DefaultTrackSelector) player.getTrackSelector();

                    // 获取当前选择的视频轨道索引
                    int videoRendererIndex = 0; // 假设这是视频轨道所在的渲染器索引
                    MappingTrackSelector.MappedTrackInfo mappedTrackInfo = trackSelector.getCurrentMappedTrackInfo();
                    if (mappedTrackInfo != null) {
                        TrackGroupArray trackGroups = mappedTrackInfo.getTrackGroups(videoRendererIndex);
                        if (trackGroups.length > 0) {
                            Format videoFormat = trackGroups.get(0).getFormat(videoRendererIndex);

                            // 获取视频的宽度和高度
                            int videoWidth = videoFormat.width;
                            int videoHeight = videoFormat.height;
                            Log.d("width", String.valueOf(videoWidth));
                            Log.d("height", String.valueOf(videoHeight));
                            // 在此处使用视频的宽度和高度进行操作
                            // 设置 PlayerView 的宽度和高度
                            LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) playerView.getLayoutParams();
//                            layoutParams.width = videoWidth;
                            layoutParams.height = videoHeight;
                            playerView.setLayoutParams(layoutParams);
                        }
                    }
                }
            }
        });

        DataSource.Factory dataSourceFactory = new DefaultDataSourceFactory(context, Util.getUserAgent(context, "DemoApp"));
        // 创建一个 HlsMediaSource，传入 m3u8 的 URL
        HlsMediaSource mediaSource = new HlsMediaSource.Factory(dataSourceFactory).createMediaSource(Uri.parse(link));
        // 开始加载媒体并准备播放器
        player.prepare(mediaSource);
        player.setPlayWhenReady(true);

        // 回复事件
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // 隐藏输入法
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(editor.getWindowToken(), 0);
                String userStr = preferences.getString("username", "");
                String data = editor.getText().toString();
                if (!userStr.isEmpty() && !data.isEmpty()) {
//                    if (isReply && isChildReply) {
                    if (true) {
                        //现在需要构建一个回复数据实体类
                        reply = new DefaultCommentModel.Comment.Reply();
                        reply.setKid(fid);
                        reply.setReplierName(userStr);
                        reply.setReply(data);
                        reply.setDate(System.currentTimeMillis());
                        reply.setPid(pid);
                        send(reply,5);
                    } else if (isReply && !isChildReply) {
                        //现在需要构建一个回复数据实体类
                        reply = new DefaultCommentModel.Comment.Reply();
                        reply.setKid(fid);
                        reply.setReplierName(userStr);
                        reply.setReply(data);
                        reply.setDate(System.currentTimeMillis());
                        reply.setPid(0);
                        send(reply,5);
                    } else {
                        send(reply,5);
                    }
                } else {
                    Toast.makeText(context, "用户名和内容都不能为空", Toast.LENGTH_LONG).show();
                }
            }
        });
        commentView = findViewById(R.id.myCommentView);//初始化控件
        commentView.setViewStyleConfigurator(new DefaultViewStyleConfigurator(this));
        ViewGroup.LayoutParams lp = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        TextView tv1 = new TextView(this);
        tv1.setText("没有评论哦，快去抢沙发吧~");
        tv1.setGravity(Gravity.CENTER);
        TextView tv2 = new TextView(this);
        tv2.setText("网络出现异常，无法获取数据。\n如果需要服务端程序进行测试，请联系我：jidcoo@163.com");
        tv2.setGravity(Gravity.CENTER);
        tv1.setLayoutParams(lp);
        tv2.setLayoutParams(lp);
        //设置空数据视图
        commentView.setEmptyView(tv1);
        //设置错误视图
        commentView.setErrorView(tv2);
        //获取callbackBuilder添加事件回调
        commentView.callbackBuilder()
                .setOnPullRefreshCallback(new MyOnPullRefreshCallback())
                .setOnCommentLoadMoreCallback(new MyOnCommentLoadMoreCallback())
                .setOnReplyLoadMoreCallback(new MyOnReplyLoadMoreCallback())
                .setOnItemClickCallback(new MyOnItemClickCallback())
                .setOnScrollCallback(new MyOnScrollCallback())
                //设置完成后必须调用CallbackBuilder的buildCallback()方法，否则设置的回调无效
                .buildCallback();
        load(IP + "?uuid="+uuid, 1);


        // 点赞
        like.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isLike=!isLike;
                clikeLike = true;
                //改变图标
                if (isLike) {
                    like.setImageResource(R.drawable.ic_like);
                }
                else {
                    like.setImageResource(R.drawable.ic_notlike);
                }

            }
        });
        //        收藏
        collect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clikeCollection=true;
                isCollect = !isCollect;
                //改变图标
                if (isCollect){
                    collect.setImageResource(R.drawable.ic_iscollect);
                }
                else {
                    collect.setImageResource(R.drawable.ic_notcollect);
                }
            }
        });

    }

    @Override
    public void onBackPressed() {
        // 在用户按下返回按钮时设置返回结果并关闭当前 Activity
        Intent resultIntent = new Intent();
        resultIntent.putExtra("isLike", isLike);
        resultIntent.putExtra("isCollect", isCollect);
        setResult(Activity.RESULT_OK, resultIntent);

        if (clikeLike){
            if (likeID.length()>=1){
                changeLike(likeID);
            } else if (!isLike){
                addcollect();
            }
        }
        if(clikeCollection){
            if (collectID.length()>=1){
                changeCollect(collectID);
            } else if (!isCollect){
                addlike();
            }
        }
        clikeLike = false;
        clikeCollection = false;

        super.onBackPressed();
    }

    @Override
    protected void onResume() {
        super.onResume();
        link = "https://mooc2vod.stu.126.net/nos/hls/2020/04/06/1216402421_beb258e5a69d4db983784577fb7abca5_sd.m3" +
                "u8?ak=7909bff134372bffca53cdc2c17adc27a4c38c6336120510aea1ae1790819de8d94949db467cb6edafe4d0eefb675786016c88189f39fe8d81967cee5eb92d7d3" +
                "059f726dc7bb86b92adbc3d5b34b1326a0e2dca50c43dff4be25d6b9b59bff6623591d5e74d0640a136e4a4f0e4eb71" ;

        // 创建一个默认的Cache实例
        cache = MySingleton.getCache(context);

        // 创建数据源工厂，并包装在CacheDataSourceFactory中以实现缓存功能
        // 创建数据源工厂，并包装在CacheDataSourceFactory中以实现缓存功能
        DefaultDataSourceFactory dataSourceFactory = new DefaultDataSourceFactory(this,
                Util.getUserAgent(this, "ExoPlayer"));
        CacheDataSource.Factory cacheDataSourceFactory = new CacheDataSource.Factory()
                .setCache(cache)
                .setUpstreamDataSourceFactory(dataSourceFactory)
                .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_FOR_UNSET_LENGTH_REQUESTS |
                        CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR);

        // 创建HlsMediaSource
        MediaSource mediaSource = new HlsMediaSource.Factory(cacheDataSourceFactory)
                .createMediaSource(MediaItem.fromUri(Uri.parse(link)));

        // 准备播放
        player.setMediaSource(mediaSource) ;
        player.setPlayWhenReady(true);

    }
    @Override
    protected void onPause() {
        super.onPause();
        player.setPlayWhenReady(false); // 暂停播放视频
        player.release(); // 释放player资源
    }
    private MediaSource buildMediaSource(Uri uri) {
        DataSource.Factory dataSourceFactory = new DefaultDataSourceFactory(this, "exoplayer-sample");
        return new ProgressiveMediaSource.Factory(dataSourceFactory).createMediaSource(uri);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        player.release();
//        if(cache!=null){cache.release();}
    }


    @TargetApi(19)
    private void initWindow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT){
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
//            tintManager = new SystemBarTintManager(this);
//            tintManager.setStatusBarTintColor(getResources().getColor(R.color.tab_top_background));
//            tintManager.setStatusBarTintEnabled(true);
        }
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                onBackPressed();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }
    private void addcollect(){
        HashMap map = new HashMap();
        map.put("status",1);
        map.put("collectTopicid",uuid);
        map.put("collectUserid",user.getUserId());
        MySingleton.getInstance(context.getApplicationContext()).getRequestQueue().add(new JsonObjectRequest(URLs.add_collect, new JSONObject(map),
                new Response.Listener() {
                    @Override
                    public void onResponse(Object response) {
                        try {
                            JSONObject jsonObject = new JSONObject(response.toString());
                            int code = jsonObject.getInt("code");
                            if (code == 200) {
                                if (!isCollect) {
                                    Toast.makeText(context, "收藏成功", Toast.LENGTH_SHORT).show();
                                    //修改颜色
                                }
                                else {
                                    Toast.makeText(context, "取消收藏成功", Toast.LENGTH_SHORT).show();
                                    //修改颜色
                                }
                                isLike=!isLike;

                            }
                        } catch (Exception e) {
                            Log.i("出现错误",e.toString());
                            e.printStackTrace();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(context, "网络出错", Toast.LENGTH_SHORT).show();
            }
        }){
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("token", user.getToken());
                return headers;
            }
        });
    }
    private void addlike(){
        HashMap map = new HashMap();
        map.put("status",1);
        map.put("topicId",uuid);
        map.put("userId",user.getUserId());
        MySingleton.getInstance(context.getApplicationContext()).getRequestQueue().add(new JsonObjectRequest(URLs.add_like, new JSONObject(map),
                new Response.Listener() {
                    @Override
                    public void onResponse(Object response) {
                        try {
                            JSONObject jsonObject = new JSONObject(response.toString());
                            int code = jsonObject.getInt("code");
                            if (code == 200) {
                                if (!isLike) {
                                    Toast.makeText(context, "点赞成功", Toast.LENGTH_SHORT).show();
                                    //修改颜色
                                }
                                else {
                                    Toast.makeText(context, "取消点赞成功", Toast.LENGTH_SHORT).show();
                                    //修改颜色
                                }
                                isLike=!isLike;

                            }
                        } catch (Exception e) {
                            Log.i("出现错误",e.toString());
                            e.printStackTrace();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(context, "网络出错", Toast.LENGTH_SHORT).show();
            }
        }){
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("token", user.getToken());
                return headers;
            }
        });
    }

    private void changeCollect(String ID){
        Uri.Builder builder = Uri.parse(URLs.change_collect_status).buildUpon();
        builder.appendQueryParameter("id",ID);
        builder.appendQueryParameter("status", String.valueOf(isCollect ? 1 : 0));
        String url = builder.build().toString();
        MySingleton.getInstance(context.getApplicationContext()).getRequestQueue().add(new JsonObjectRequest(Request.Method.GET,url, null,
                new Response.Listener() {
                    @Override
                    public void onResponse(Object response) {
                        try {
                            JSONObject jsonObject = new JSONObject(response.toString());
                            int code = jsonObject.getInt("code");
                            if (code == 200) {
                                if (!isCollect) {
                                    Toast.makeText(context, "收藏成功", Toast.LENGTH_SHORT).show();
                                    //修改颜色
                                }
                                else {
                                    Toast.makeText(context, "取消收藏成功", Toast.LENGTH_SHORT).show();
                                    //修改颜色
                                }
                                isCollect=!isCollect;

                            }
                        } catch (Exception e) {
                            Log.i("出现错误",e.toString());
                            e.printStackTrace();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(context, "网络出错", Toast.LENGTH_SHORT).show();
            }
        }){
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("token", user.getToken());
                return headers;
            }
        });
    }
    private void changeLike(String ID){
        Uri.Builder builder = Uri.parse(URLs.change_like_status).buildUpon();
        builder.appendQueryParameter("id",ID);
        builder.appendQueryParameter("status", String.valueOf(isLike ? 1 : 0));
        String url = builder.build().toString();
        MySingleton.getInstance(context.getApplicationContext()).getRequestQueue().add(new JsonObjectRequest(Request.Method.GET,url, null,
                new Response.Listener() {
                    @Override
                    public void onResponse(Object response) {
                        try {
                            JSONObject jsonObject = new JSONObject(response.toString());
                            int code = jsonObject.getInt("code");
                            if (code == 200) {
                                if (!isLike) {
                                    Toast.makeText(context, "点赞", Toast.LENGTH_SHORT).show();
                                    //修改颜色
                                }
                                else {
                                    Toast.makeText(context, "取消收藏成功", Toast.LENGTH_SHORT).show();
                                    //修改颜色
                                }
                                isLike=!isLike;

                            }
                        } catch (Exception e) {
                            Log.i("出现错误",e.toString());
                            e.printStackTrace();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(context, "网络出错", Toast.LENGTH_SHORT).show();
            }
        }){
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("token", user.getToken());
                return headers;
            }
        });
    }

    private void getCollectID(){
        HashMap map = new HashMap();
        map.put("targetId",uuid);
        map.put("page",0);
        map.put("pageSize", 50);
        MySingleton.getInstance(context.getApplicationContext()).getRequestQueue().add(new JsonObjectRequest(URLs.collect_list, new JSONObject(map),
                new Response.Listener() {
                    @Override
                    public void onResponse(Object response) {
                        try {
                            JSONObject jsonObject = new JSONObject(response.toString());
                            int code = jsonObject.getInt("code");
                            if (code == 200) {
                                JSONObject jdata = jsonObject.getJSONObject("data");
                                // 从JSONObject中获取"data"字段对应的JSONArray
                                JSONArray dataArray = jdata.getJSONArray("records");
                                for (int i = 0; i < dataArray.length(); i++) {
                                    JSONObject dataObject = dataArray.getJSONObject(i);
                                    collectID = dataObject.getString("id");
                                    collectStatus = dataObject.getBoolean("status");
                                }
                            }
                        } catch (Exception e) {
                            Log.i("出现错误",e.toString());
                            e.printStackTrace();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(context, "网络出错", Toast.LENGTH_SHORT).show();
            }
        }){
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("token", user.getToken());
                return headers;
            }
        });
    }
    private void getLikeID(){
        HashMap map = new HashMap();
        map.put("targetId",uuid);
        map.put( "page",0);
        map.put( "pageSize", 50);
        MySingleton.getInstance(context.getApplicationContext()).getRequestQueue().add(new JsonObjectRequest(URLs.like_list, new JSONObject(map),
                new Response.Listener() {
                    @Override
                    public void onResponse(Object response) {
                        try {
                            JSONObject jsonObject = new JSONObject(response.toString());
                            int code = jsonObject.getInt("code");
                            if (code == 200) {
                                JSONObject jdata = jsonObject.getJSONObject("data");
                                // 从JSONObject中获取"data"字段对应的JSONArray
                                JSONArray dataArray = jdata.getJSONArray("records");
                                for (int i = 0; i < dataArray.length(); i++) {
                                    JSONObject dataObject = dataArray.getJSONObject(i);
                                    likeID = dataObject.getString("id");
                                    likeStatus = dataObject.getBoolean("status");
                                }
                            }
                        } catch (Exception e) {
                            Log.i("出现错误",e.toString());
                            e.printStackTrace();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(context, "网络出错", Toast.LENGTH_SHORT).show();
            }
        }){
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("token", user.getToken());
                return headers;
            }
        });
    }



    // 回调类

    /**
     * 下拉刷新回调类
     */
    class MyOnPullRefreshCallback implements OnPullRefreshCallback {

        @Override
        public void refreshing() {
            load(IP + "?uuid="+uuid, 2);
        }

        @Override
        public void complete() {
            //加载完成后的操作
            Toast.makeText(VideoDisplayActivity.this, "刷新成功", Toast.LENGTH_LONG).show();

        }

        @Override
        public void failure(String msg) {
            if (msg != null)
                Toast.makeText(VideoDisplayActivity.this, msg, Toast.LENGTH_LONG).show();
        }
    }

    /**
     * 上拉加载更多回调类
     */
    class MyOnCommentLoadMoreCallback implements OnCommentLoadMoreCallback {

        @Override
        public void loading(int currentPage, int willLoadPage, boolean isLoadedAllPages) {
            if (!isLoadedAllPages) {
                load(IP + "?uuid="+uuid, 2);;
            }
        }

        @Override
        public void complete() {
            //加载完成后的操作
        }

        @Override
        public void failure(String msg) {
            if (msg != null)
                Toast.makeText(VideoDisplayActivity.this, msg, Toast.LENGTH_LONG).show();
        }
    }

    /**
     * 回复加载更多回调类
     */
    class MyOnReplyLoadMoreCallback implements OnReplyLoadMoreCallback<DefaultCommentModel.Comment.Reply> {

        @Override
        public void loading(DefaultCommentModel.Comment.Reply reply, int willLoadPage) {
            //在默认回复数据模型中，kid作为父级索引
            //为了扩展性，把对应的具体模型传了出来，可根据具体需求具体使用
            load(IP + "/api?do=gr&kid=" + reply.getKid() + "&currentPage=" + willLoadPage, 4);
        }

        @Override
        public void complete() {
            //加载完成后的操作
        }

        @Override
        public void failure(String msg) {
            if (msg != null)
                Toast.makeText(VideoDisplayActivity.this, msg, Toast.LENGTH_LONG).show();
        }
    }

    /**
     * 点击事件回调
     */
    class MyOnItemClickCallback implements OnItemClickCallback<DefaultCommentModel.Comment, DefaultCommentModel.Comment.Reply> {

        @Override
        public void commentItemOnClick(int position, DefaultCommentModel.Comment comment, View view) {
            isReply = true;
            cp = position;
            isChildReply = false;
            fid = comment.getFid();
            editor.setText("");
            editor.setHint("回复@" + comment.getPosterName() + ":");
        }

        @Override
        public void replyItemOnClick(int c_position, int r_position, DefaultCommentModel.Comment.Reply reply, View view) {
            isReply = true;
            cp = c_position;
            rp = r_position;
            isChildReply = true;
            fid = reply.getKid();
            pid = reply.getId();
            editor.setText("");
            editor.setHint("回复@" + reply.getReplierName() + ":");
        }
    }

    class MyOnScrollCallback implements OnScrollCallback {

        @Override
        public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
//            isReply = false;
//            if (editor.getText().toString().length() > 0) {
//                editor.setText("");
//            }
//            editor.setHint("发表你的评论吧~");
        }

        @Override
        public void onScrollStateChanged(AbsListView view, int scrollState) {

        }

        @Override
        public void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {

        }
    }


}