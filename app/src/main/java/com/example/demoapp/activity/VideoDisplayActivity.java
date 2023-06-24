package com.example.demoapp.activity;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.solver.Cache;

import android.annotation.TargetApi;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.example.demoapp.R;
import com.google.android.exoplayer2.ExoPlayerFactory;
import com.google.android.exoplayer2.SimpleExoPlayer;
import com.google.android.exoplayer2.source.MediaSource;
import com.google.android.exoplayer2.source.ProgressiveMediaSource;
import com.google.android.exoplayer2.ui.AspectRatioFrameLayout;
import com.google.android.exoplayer2.ui.PlayerView;
import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory;
import com.google.android.exoplayer2.upstream.cache.CacheDataSourceFactory;
import com.google.android.exoplayer2.upstream.cache.LeastRecentlyUsedCacheEvictor;
import com.google.android.exoplayer2.upstream.cache.SimpleCache;

import java.io.File;

public class VideoDisplayActivity extends AppCompatActivity {
//    private SystemBarTintManager tintManager;
    private Context context;
    private PlayerView playerView;
    private SimpleExoPlayer player;
    private String link;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initWindow();
        setContentView(R.layout.activity_videos_display);
        context = this;

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setTitle(" ");
            bar.setDisplayHomeAsUpEnabled(true);
            bar.setHomeButtonEnabled(true);
        }
//
//
//        webView = (WebView) findViewById(R.id.myWebview_video);
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            link = extras.getString("LINK");
            Log.d("LINK",link);
        }
//        webView.getSettings().setJavaScriptEnabled(true);
//        webView.getSettings().setLoadWithOverviewMode(true);
//        webView.getSettings().setUseWideViewPort(true);
//        //访问网页
////        webView.loadUrl("file:///android_asset/video.html");
//        webView.loadData(changeVideo(link), "text/html", "UTF-8");
//        //系统默认会通过手机浏览器打开网页，为了能够直接通过WebView显示网页，则必须设置
//        webView.setWebViewClient(new WebViewClient(){
//            @Override
//            public boolean shouldOverrideUrlLoading(WebView view, String url) {
//                //使用WebView加载显示url
//                view.loadUrl(url);
//                //返回true
//                return true;
//            }
//        });
        //exo
        playerView = findViewById(R.id.player_view);
        playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FILL);
        player = ExoPlayerFactory.newSimpleInstance(this); // 创建SimpleExoPlayer实例
        playerView.setPlayer(player); // 将player关联到playerView
    }

    @Override
    protected void onResume() {
        super.onResume();
//        link = "https://v.api.aa1.cn/api/api-video-gaoxiao/index.php?aa1=rf7y8w5yf79u8hwf4";
        Uri videoUri = Uri.parse(link);

        // 创建一个默认的Cache实例
        SimpleCache cache = new SimpleCache(new File(getCacheDir(), "media_cache"), new LeastRecentlyUsedCacheEvictor(100 * 1024 * 1024)); // 设置缓存大小为100MB

        // 使用DefaultDataSourceFactory创建数据源工厂，并使用CacheDataSourceFactory包装它以支持缓存
        DataSource.Factory dataSourceFactory = new DefaultDataSourceFactory(this, "exoplayer-sample");
        DataSource.Factory cacheDataSourceFactory = new CacheDataSourceFactory(cache, dataSourceFactory);

        // 使用ProgressiveMediaSource.Factory创建媒体源，并设置缓存相关参数
        MediaSource mediaSource = new ProgressiveMediaSource.Factory(cacheDataSourceFactory)
                .createMediaSource(videoUri);

        player.prepare(mediaSource);
        player.setPlayWhenReady(true); // 自动开始播放视频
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

//    @Override
//    public boolean onCreateOptionsMenu(Menu menu) {
//        // Inflate the menu; this adds items to the action bar if it is present.
//        getMenuInflater().inflate(R.menu.menu_news_details, menu);
//        return true;
//    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                onBackPressed();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

}