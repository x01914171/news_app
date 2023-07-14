package com.example.demoapp.activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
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
import com.example.demoapp.R;
import com.example.demoapp.bean.User;
import com.example.demoapp.brvah.adapter.ProviderAdapter;
import com.example.demoapp.brvah.bean.MultipleItemBean;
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

public class MyHistoryActivity extends AppCompatActivity {
    //适配器
    ProviderAdapter providerAdapter;
    SmartRefreshLayout smartRefreshLayout;
    private SharedPreferences preferences;
    private Context mContext;
    private User user;
    private int page;
    private List<MultipleItemBean> data;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_history);
        preferences = getSharedPreferences("LoginPrefs", Context.MODE_PRIVATE);
        user = new Gson().fromJson(preferences.getString("user",""),User.class);
        smartRefreshLayout = findViewById(R.id.smartRefreshLayout);
        mContext=this;

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setTitle("历史浏览记录");
            bar.setDisplayHomeAsUpEnabled(true);
            bar.setHomeButtonEnabled(true);
        }
//
//        providerAdapter = new ProviderAdapter(mContext,dataList);
//        providerAdapter.setGridSpanSizeLookup(new GridSpanSizeLookup() {
//            @Override
//            public int getSpanSize(@NonNull GridLayoutManager gridLayoutManager, int viewType, int position) {
//                return dataList.get(position).getSpanSize();
//            }
//        });
//        //条目点击事件，查看具体信息
//        providerAdapter.setOnItemClickListener(new OnItemClickListener() {
//            @Override
//            public void onItemClick(@NonNull BaseQuickAdapter<?, ?> adapter, @NonNull View view, int position) {
//                MultipleItemBean oneMultipleItemBean = dataList.get(position);
//                String html = oneMultipleItemBean.getLink();
//                String name = oneMultipleItemBean.getId();
//                Log.i("RVA", html);
//                Intent i = new Intent();
//                switch (oneMultipleItemBean.getItemType()){
//                    case 0:
//                        i = new Intent(mContext, NewsDisplayActivity.class);
//                        break;
//                    case 1:
//                        i = new Intent(mContext, VideoDisplayActivity.class);
//                        break;
//                    case 2:
//                        i = new Intent(mContext, AudioPlayActivity.class);
//                        break;
//                    case 3:
//                        i = new Intent(mContext, InformationDisplayActivity.class);
//                        i.putExtra("downloadEnable",oneMultipleItemBean.isEnabled());
//                        break;
//                };
//                i.putExtra("LINK", html);
//                i.putExtra("NAME",name);
//                mContext.startActivity(i);
//            }
//        });
//        //设置适配器
//        recycler_view.setAdapter(providerAdapter);
//
//        //刷新监听
//        MaterialHeader materialHeader = (MaterialHeader) smartRefreshLayout.getRefreshHeader();
//        materialHeader.setColorSchemeColors(getResources().getColor(R.color.theme_color));
//        smartRefreshLayout.setOnRefreshListener(new OnRefreshListener() {
//            @Override
//            public void onRefresh(RefreshLayout smartRefreshLayout) {
//                initListData(true);
//                page=1;
//                smartRefreshLayout.finishRefresh();//传入false表示刷新失败
//                Toast.makeText(mContext, "刷新成功", Toast.LENGTH_SHORT).show();
//            }
//        });
//        smartRefreshLayout.setOnLoadMoreListener(new OnLoadMoreListener() {
//            @Override
//            public void onLoadMore(RefreshLayout smartRefreshLayout) {
//                page++;
//                initListData(true);
//                smartRefreshLayout.finishLoadMore();//传入false表示加载失败
//            }
//        });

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
    private List<MultipleItemBean> initListData(boolean isLoad) {
        if (!isLoad)data = new ArrayList<>();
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
                                    MultipleItemBean multipleItemBean = new MultipleItemBean();
                                    multipleItemBean.setTitle(dataObject.getString("collectTopicid"));
                                    multipleItemBean.setTitle(dataObject.getString("topicTitle"));
                                    data.add(multipleItemBean);
                                    Log.d("data", multipleItemBean.toString());
                                }
//                                refreshData(data, data);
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
        return data;
    }
}