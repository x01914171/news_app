package com.example.demoapp.activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Point;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.listener.GridSpanSizeLookup;
import com.chad.library.adapter.base.listener.OnItemClickListener;
import com.chad.library.adapter.base.listener.OnItemLongClickListener;
import com.example.demoapp.R;
import com.example.demoapp.bean.User;
import com.example.demoapp.brvah.adapter.CollectAdapter;
import com.example.demoapp.brvah.adapter.ProviderAdapter;
import com.example.demoapp.brvah.bean.CollectItemBean;
import com.example.demoapp.brvah.bean.MultipleItemBean;
import com.example.demoapp.brvah.ui.RecycleViewDivider;
import com.example.demoapp.config.URLs;
import com.example.demoapp.fragment.NewsChildFragment;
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

import butterknife.BindView;

public class MyCollectionActivity extends AppCompatActivity {
    //适配器
    SmartRefreshLayout smartRefreshLayout;
    private SharedPreferences preferences;
    private Context mContext;
    private User user;
    private int page;
    //recyclerView
    private RecyclerView recyclerView;
    //数据列表
    private List<CollectItemBean> dataList;
    //适配器
    private CollectAdapter collectAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_collection);
        preferences = getSharedPreferences("LoginPrefs", Context.MODE_PRIVATE);
        user = new Gson().fromJson(preferences.getString("user",""),User.class);
        smartRefreshLayout = findViewById(R.id.smartRefreshLayout);
        mContext = this;

        //recyclerView
        recyclerView = findViewById(R.id.recycler_view);

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setTitle("我的收藏");
            bar.setDisplayHomeAsUpEnabled(true);
            bar.setHomeButtonEnabled(true);
        }

        initRecyclerView();
        initListData(true);

        //刷新监听
        MaterialHeader materialHeader = (MaterialHeader) smartRefreshLayout.getRefreshHeader();
        materialHeader.setColorSchemeColors(getResources().getColor(R.color.theme_color));
        smartRefreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(RefreshLayout smartRefreshLayout) {
//                initListData(true);
                page=1;
                smartRefreshLayout.finishRefresh();//传入false表示刷新失败
                Toast.makeText(mContext, "刷新成功", Toast.LENGTH_SHORT).show();
            }
        });
        smartRefreshLayout.setOnLoadMoreListener(new OnLoadMoreListener() {
            @Override
            public void onLoadMore(RefreshLayout smartRefreshLayout) {
                page++;
//                initListData(true);
                smartRefreshLayout.finishLoadMore();//传入false表示加载失败
            }
        });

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
                // //获取点击的数据
                // NoteItemBean note = (NoteItemBean) noteAdapter.getItem(position);
                // Log.d("点击的note", note.toString());
                // //进入到记录视图，需要传入id，跳转到记录笔记的视图
                // Intent intent = new Intent();
                // intent.setClass(mContext, NoteActivity.class);
                // intent.putExtra("noteId", note.getId());
                // intent.putExtra("noteTitle", note.getTitle());
                // startActivity(intent);
            }
        });
        //设置Item长按事件
        // noteAdapter.setOnItemLongClickListener(new OnItemLongClickListener() {
        //     @Override
        //     public boolean onItemLongClick(@NonNull BaseQuickAdapter adapter, @NonNull View view, int position) {
        //         //获取点击的数据
        //         NoteItemBean note = (NoteItemBean) noteAdapter.getItem(position);
        //         Log.d("点击的note", note.toString());
        //         //弹出菜单
        //         initPopWindow(view, note, position);
        //         return true;
        //     }
        // });
    }

    /**
     * 刷新列表
     */
    // private void refreshList(List<CollectItemBean> data,Boolean isAdd) {
    //     //如果是下拉刷新
    //     if (isAdd){
    //         dataList.addAll(data);
    //         collectAdapter.notifyDataSetChanged();
    //     }else{
    //         //如果是上拉刷新
    //         dataList.clear();
    //         dataList.addAll(data);
    //         collectAdapter.notifyDataSetChanged();
    //     }
    // }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                onBackPressed();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // 再次进入刷新页数
    @Override
    protected void onResume() {
        super.onResume();
        page=1;
    }

    /**
     * 获取数据
     *
     * @return
     */
    private List<CollectItemBean> initListData(boolean isLoad) {
        if (!isLoad)dataList = new ArrayList<>();
        String token = preferences.getString("token","");
        HashMap map = new HashMap();
        map.put("page",String.valueOf(page));
        map.put("pageSize","50");
        map.put("collectUserid",user.getUserId());
//        map.put(headers[index]+"Program",this.tabType);
        MySingleton.getInstance(mContext.getApplicationContext()).getRequestQueue().add(new JsonObjectRequest(URLs.collect_list, new JSONObject(map),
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
                                // 遍历JSONArray并解析每个对象
                                if (dataArray.length()==0) {
                                    Toast.makeText(mContext, "没有更多数据了", Toast.LENGTH_SHORT).show();
                                    return;
                                }
                                for (int i = 0; i < dataArray.length(); i++) {
                                    JSONObject dataObject = dataArray.getJSONObject(i);
                                    CollectItemBean collectItemBean = new CollectItemBean();
                                    collectItemBean.setCollectTopicid(dataObject.getLong("collectTopicid"));
                                    collectItemBean.setCollectUserid(dataObject.getLong("collectUserid"));
                                    collectItemBean.setCollectId(dataObject.getLong("collectId"));
                                    collectItemBean.setCreateTime(dataObject.getString("createTime"));
                                    collectItemBean.setUserName(dataObject.getString("userName"));
                                    collectItemBean.setTopicTitle(dataObject.getString("topicTitle"));
                                    dataList.add(collectItemBean);
                                    Log.d("collectItemBean", collectItemBean.toString());
                                }
                                collectAdapter.notifyDataSetChanged();
                            }
                        } catch (Exception e) {
                            Log.i("加载列表错误",e.toString());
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
                headers.put("token", token);
                return headers;
            }
        });
        return dataList;
    }
}