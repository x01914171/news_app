package com.example.demoapp.activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.MenuItemCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.listener.OnItemClickListener;
import com.example.demoapp.R;
import com.example.demoapp.bean.User;
import com.example.demoapp.brvah.adapter.CollectAdapter;
import com.example.demoapp.brvah.bean.CollectItemBean;
import com.example.demoapp.brvah.bean.MultipleItemBean;
import com.example.demoapp.config.URLs;
import com.example.demoapp.vollley.MySingleton;
import com.google.gson.Gson;
import com.scwang.smart.refresh.header.MaterialHeader;
import com.scwang.smart.refresh.layout.SmartRefreshLayout;
import com.scwang.smart.refresh.layout.api.RefreshLayout;
import com.scwang.smart.refresh.layout.listener.OnLoadMoreListener;
import com.scwang.smart.refresh.layout.listener.OnRefreshListener;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SearchInfoActivity extends AppCompatActivity {
    //适配器
    private SharedPreferences preferences;
    private Context mContext;
    private User user;
    //recyclerView
    private RecyclerView recyclerView;
    //数据列表
    private List<CollectItemBean> dataList;
    //适配器
    private CollectAdapter collectAdapter;
    private String keyword;

    private SearchView searchview;
    private ImageView back;
    public static String tabtype_adress[] = {URLs.information_getInformationById,URLs.article_getArticleById,URLs.video_getVideoById,URLs.music_getMusicById};
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_info);
        preferences = getSharedPreferences("LoginPrefs", Context.MODE_PRIVATE);
        user = new Gson().fromJson(preferences.getString("user",""),User.class);
        mContext = this;
        //recyclerView
        recyclerView = findViewById(R.id.recycler_view);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            keyword = extras.getString("keyword");
        }
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setDisplayHomeAsUpEnabled(true);
            bar.setHomeButtonEnabled(true);
        }

        initRecyclerView();
        initListData(keyword);

        //刷新监听
        View toptoolbar = findViewById(R.id.toptoolbar);
        searchview = toptoolbar.findViewById(R.id.searchview);
        back = toptoolbar.findViewById(R.id.image);

        searchview.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextChange(String queryText) {
                return false;
            }

            @Override
            public boolean onQueryTextSubmit(String queryText) {
                Log.d("submit", "onKey: ");
                //更新新的数组信息
                keyword=queryText;
                initListData(queryText);
                return true;
            }
        });
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        searchview.setQuery(keyword,false);
    }


    /**
     * 初始化RecyclerView
     */
    private void initRecyclerView() {
        // 初始化RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        //设置分割线
        // recyclerView.addItemDecoration(new RecycleViewDivider(
        //         this, LinearLayoutManager.VERTICAL, R.drawable.divider_mileage));
        //初始化数据
        dataList = new ArrayList<>();
        //初始化适配器
        collectAdapter = new CollectAdapter(R.layout.layout_collect);
        collectAdapter.setNewInstance(dataList);
        //添加加载动画
        collectAdapter.setAnimationWithDefault(BaseQuickAdapter.AnimationType.SlideInLeft);
        //设置空布局
        // collectAdapter.setEmptyView(R.layout.layout_empty);
        //设置适配器
        recyclerView.setAdapter(collectAdapter);
        //设置Item点击事件
        collectAdapter.setOnItemClickListener(new OnItemClickListener() {
            @Override
            public void onItemClick(@NonNull BaseQuickAdapter<?, ?> adapter, @NonNull View view, int position) {
                CollectItemBean oneMultipleItemBean = dataList.get(position);
                String ID = oneMultipleItemBean.getTargetId();
                int index = oneMultipleItemBean.getTargetType();
                Uri.Builder builder = Uri.parse(tabtype_adress[index]).buildUpon();
                builder.appendQueryParameter("id",ID);
                String url = builder.build().toString();
                MySingleton.getInstance(mContext.getApplicationContext()).getRequestQueue().add(new JsonObjectRequest(Request.Method.GET,url, null,
                        new Response.Listener() {
                            @Override
                            public void onResponse(Object response) {
                                try {
                                    JSONObject jsonObject = new JSONObject(response.toString());
                                    int code = jsonObject.getInt("code");
                                    if (code == 200) {
                                        JSONObject dataObject = jsonObject.getJSONObject("data");
                                        MultipleItemBean multipleItemBean = new Gson().fromJson(dataObject.toString(), MultipleItemBean.class);
                                        changeView(multipleItemBean,index);
                                    }
                                } catch (Exception e) {
                                    Log.i("dochangeCollect出现错误",e.toString());
                                    e.printStackTrace();
                                }
                            }
                        }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(mContext, "网络出错", Toast.LENGTH_SHORT).show();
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
        });
    }

    /**
     * 获取数据
     *
     * @return
     */
    private List<CollectItemBean> initListData(String keyword) {
        Log.d("搜索", "getSearchInfo: ");
        dataList.clear();
        Uri.Builder builder = Uri.parse(URLs.searchall).buildUpon();
        builder.appendQueryParameter("title", keyword);
        String url = builder.build().toString();
        MySingleton.getInstance(mContext.getApplicationContext()).getRequestQueue().add(new JsonObjectRequest(Request.Method.GET,url, null,
                new Response.Listener() {
                    @Override
                    public void onResponse(Object response) {
                        try {
                            JSONObject jsonObject = new JSONObject(response.toString());
                            int code = jsonObject.getInt("code");
                            if (code == 200) {
                                JSONArray dataArray = jsonObject.getJSONArray("data");
                                for (int i = 0; i < dataArray.length(); i++) {
                                    JSONObject dataObject = dataArray.getJSONObject(i);
                                    CollectItemBean collectItemBean = new Gson().fromJson(dataObject.toString(), CollectItemBean.class);
                                    collectItemBean.setTargetId(collectItemBean.getId());
                                    collectItemBean.setUpdateTime(collectItemBean.getCreateTime());
                                    dataList.add(collectItemBean);
                                    Log.d("collectItemBean", collectItemBean.toString());
                                }
                                if (dataList.size()==0)
                                    Toast.makeText(mContext, "没有搜索到相关内容", Toast.LENGTH_SHORT).show();
                                collectAdapter.notifyDataSetChanged();
                            }
                        } catch (Exception e) {
                            Log.i("dochangeLike出现错误",e.toString());
                            e.printStackTrace();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(mContext, "网络出错", Toast.LENGTH_SHORT).show();
            }
        }){
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("token", user.getToken());
                return headers;
            }
        });
        return dataList;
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

    private void changeView(MultipleItemBean oneMultipleItemBean, int index){
        if (oneMultipleItemBean.isSource().equals("1") && oneMultipleItemBean.getLink().startsWith("h")){
            Uri uri = Uri.parse(oneMultipleItemBean.getLink());
            Intent intent = new Intent();
            intent.setAction("android.intent.action.VIEW");
            intent.setData(uri);
            startActivity(intent);
        } else{
            String html = oneMultipleItemBean.getLink();
            String name = oneMultipleItemBean.getId();
            Intent i = new Intent();
            switch (index){
                case 0:
                    i = new Intent(mContext, DocumentsDisplayActivity.class);
                    i.putExtra("downloadEnable",oneMultipleItemBean.isDownload());
                    html = oneMultipleItemBean.getRichText();
                    break;
                case 1:
                    i = new Intent(mContext, InformationDisplayActivity.class);
                    html = oneMultipleItemBean.getRichText();
                    break;
                case 2:
                    i = new Intent(mContext, VideoDisplayActivity.class);
                    break;
                case 3:
                    i = new Intent(mContext, AudioPlayActivity.class);
                    break;
            };
            i.putExtra("isLiked", oneMultipleItemBean.getIsAgree());
            i.putExtra("isCollected", oneMultipleItemBean.getIsCollect());
            i.putExtra("LINK", html);
            i.putExtra("NAME", name);
            mContext.startActivity(i);
        }

    }
}