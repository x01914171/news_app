package com.example.demoapp.fragment;

import static android.content.ContentValues.TAG;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewpager2.widget.ViewPager2;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.chad.library.adapter.base.BaseProviderMultiAdapter;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.listener.GridSpanSizeLookup;
import com.chad.library.adapter.base.listener.OnItemClickListener;
import com.example.demoapp.R;
import com.example.demoapp.activity.AudioPlayActivity;
import com.example.demoapp.activity.InformationDisplayActivity;
import com.example.demoapp.activity.NewsDisplayActivity;
import com.example.demoapp.activity.VideoDisplayActivity;
import com.example.demoapp.bean.Res;
import com.example.demoapp.bean.util.JSONParser;
import com.example.demoapp.brvah.adapter.MyBannerAdapter;
import com.example.demoapp.brvah.adapter.ProviderAdapter;
import com.example.demoapp.brvah.bean.MultipleItemBean;
import com.example.demoapp.config.URLs;
import com.example.demoapp.factory.RequestSingletonFactory;
import com.example.demoapp.vollley.MySingleton;
import com.google.android.material.tabs.TabLayout;
import com.youth.banner.Banner;
import com.youth.banner.config.IndicatorConfig;
import com.youth.banner.indicator.CircleIndicator;
import com.youth.banner.listener.OnPageChangeListener;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NewsChildFragment extends Fragment {
    private String title;

    //refresh刷新
    private SwipeRefreshLayout refresh_layout;
    //recycler_view列表
    private RecyclerView recycler_view;
    //适配器
    ProviderAdapter providerAdapter;
    //数据列表
    List<MultipleItemBean> dataList;

    //Banner
    private Banner banner;
    //banner数据列表
    List<MultipleItemBean> bannerList;
    //MyBannerAdapter
    private MyBannerAdapter myBannerAdapter;
    //mContext
    private Context mContext;

    //  主界面四选项下标
    private int index;
    private String url;

    private SharedPreferences preferences;
    public NewsChildFragment() {
    }

    public NewsChildFragment(String url,String title,int index) {
        this.title = title;
        this.url = url;
        this.index = index;
    }

    public static NewsChildFragment newInstance() {
        NewsChildFragment fragment = new NewsChildFragment();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = getContext();
        preferences = getContext().getSharedPreferences("LoginPrefs", Context.MODE_PRIVATE);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_news_child, container, false);
        //绑定视图
        initView(view);
        //初始化数据
        initListData();
        return view;
    }

    //视图绑定
    private void initView(View view) {
        //refresh刷新
        refresh_layout = (SwipeRefreshLayout) view.findViewById(R.id.refresh_layout);
        //设置下拉刷新的颜色
        refresh_layout.setColorSchemeResources(R.color.btn_pressed);
        //recycler_view列表
        recycler_view = (RecyclerView) view.findViewById(R.id.recycler_view);
    }
    private void initRecycleView() {
        // 初始化RecyclerView
        recycler_view.setLayoutManager(new GridLayoutManager(mContext, 3));
        //初始化数据
        dataList = new ArrayList<>();
        //初始化适配器
        providerAdapter = new ProviderAdapter(mContext,dataList);
        providerAdapter.setGridSpanSizeLookup(new GridSpanSizeLookup() {
            @Override
            public int getSpanSize(@NonNull GridLayoutManager gridLayoutManager, int viewType, int position) {
                return dataList.get(position).getSpanSize();
            }
        });


        //条目点击事件，查看具体信息
        providerAdapter.setOnItemClickListener(new OnItemClickListener() {
            @Override
            public void onItemClick(@NonNull BaseQuickAdapter<?, ?> adapter, @NonNull View view, int position) {
                Log.d("RVA", "TextViewHolderListener :" );
                MultipleItemBean oneMultipleItemBean = dataList.get(position);
                String html = URLs.host+oneMultipleItemBean.getLink();
                String name = oneMultipleItemBean.getId();
                Log.i("RVA", html);
                Intent i = new Intent();
                switch (index){
                    case 0:
                        i = new Intent(mContext, NewsDisplayActivity.class);
                        break;
                    case 1:
                        i = new Intent(mContext, VideoDisplayActivity.class);
                        break;
                    case 2:
                        i = new Intent(mContext, AudioPlayActivity.class);
                        break;
                    case 3:
                        i = new Intent(mContext, InformationDisplayActivity.class);
                        break;
                };
                i.putExtra("LINK", html);
                i.putExtra("NAME",name);
                mContext.startActivity(i);
            }
        });
        //设置适配器
        recycler_view.setAdapter(providerAdapter);
    }
    public void initBanner() {
        //初始化Banner视图与控件
        View headView = LayoutInflater.from(mContext).inflate(R.layout.banner_layout, recycler_view, false);
        banner = headView.findViewById(R.id.banner);
        TextView title = headView.findViewById(R.id.title);
        //添加Banner头部
        providerAdapter.setHeaderView(headView);
        //bannerList初始化
        bannerList = new ArrayList<>();
        //设置BannerAdapter
        myBannerAdapter = new MyBannerAdapter(bannerList);
        //添加生命周期观察者
        banner.addBannerLifecycleObserver(this)
                .setAdapter(myBannerAdapter)
                .setIndicator(new CircleIndicator(mContext))
                .setIndicatorGravity(IndicatorConfig.Direction.RIGHT)
                .setIndicatorSelectedColorRes(R.color.indicator_selected)
                .setIndicatorNormalColorRes(R.color.indicator_normal);
        //指示器改变监听
        banner.addOnPageChangeListener(new OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                title.setText(bannerList.get(position).getTitle());
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
    }
    public void refreshData(List<MultipleItemBean> data, List<MultipleItemBean> bannerData) {
        //Banner数据刷新
        bannerList.clear();
        bannerList.addAll(data);
        myBannerAdapter.notifyDataSetChanged();
        //recycleView数据刷新
        dataList.clear();
        dataList.addAll(bannerData);
        providerAdapter.notifyDataSetChanged();
    }
    /**
     * 获取数据
     *
     * @return
     */
    private List<MultipleItemBean> initListData() {
        List<MultipleItemBean> data = new ArrayList<>();
        if (!preferences.contains("token")) return data;
        String token = preferences.getString("token","");
        HashMap map = new HashMap();
        map.put("page","0");
        map.put("pageSize","10");
        MySingleton.getInstance(mContext.getApplicationContext()).getRequestQueue().add(new JsonObjectRequest(url, new JSONObject(map),
                new Response.Listener() {
                    @Override
                    public void onResponse(Object response) {
                        try {
                            JSONObject jsonObject = new JSONObject(response.toString());
                            int code = jsonObject.getInt("code");
                            if (code == 200) {
                                JSONObject jdata = jsonObject.getJSONObject("data");
                                int total = jdata.getInt("total");
                                int currentPage = jdata.getInt("currentPage");
                                int currentPageSize = jdata.getInt("currentPageSize");
                                // 从JSONObject中获取"data"字段对应的JSONArray
                                JSONArray dataArray = jdata.getJSONArray("records");
                                // 遍历JSONArray并解析每个对象
                                for (int i = 0; i < dataArray.length(); i++) {
                                    JSONObject dataObject = dataArray.getJSONObject(i);
                                    MultipleItemBean multipleItemBean = new MultipleItemBean();
                                    multipleItemBean.setId(dataObject.getString("artId"));
                                    multipleItemBean.setTitle(dataObject.getString("artTitle"));
                                    multipleItemBean.setSubtitle(dataObject.getString("artSubtitle"));
                                    multipleItemBean.setProgram(dataObject.getString("artProgram"));
                                    multipleItemBean.setSource(dataObject.getBoolean("artSource"));
                                    multipleItemBean.setEnabled(dataObject.getBoolean("artEnabled"));
                                    multipleItemBean.setLink(dataObject.getString("artLink"));
                                    multipleItemBean.setSupdl(dataObject.getBoolean("artSupdl"));
                                    multipleItemBean.setCreateTime(dataObject.getString("createTime"));
                                    multipleItemBean.setChangeTime(dataObject.getString("changeTime"));
                                    multipleItemBean.setType(MultipleItemBean.TYPE_ARTICLE);
                                    data.add(multipleItemBean);
                                    Log.d("data", multipleItemBean.toString());
                                }
                                //初始化RecycleView
                                initRecycleView();
                                //初始化Banner
                                initBanner();
                                refreshData(data, data);
                            }
                        } catch (Exception e) {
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
//
//        MySingleton.getInstance(mContext.getApplicationContext()).getRequestQueue().add(
//                RequestSingletonFactory.getInstance().getPOSTStringRequest(mContext, url, map, token,
//                        response -> {
//                            try {
//                                JSONObject jsonObject = new JSONObject(response.toString());
//                                int code = jsonObject.getInt("code");
//                                if (code == 200) {
//                                    // 从JSONObject中获取"data"字段对应的JSONArray
//                                    JSONArray dataArray = jsonObject.getJSONArray("data");
//                                    // 遍历JSONArray并解析每个对象
//                                    for (int i = 0; i < dataArray.length(); i++) {
//                                        JSONObject dataObject = dataArray.getJSONObject(i);
//                                        MultipleItemBean multipleItemBean = new MultipleItemBean();
//                                        multipleItemBean.setId(dataObject.getInt("id"));
//                                        multipleItemBean.setTitle(dataObject.getString("title"));
//                                        multipleItemBean.setIntroduction(dataObject.getString("introduction"));
//                                        multipleItemBean.setLocUrl(dataObject.getString("locUrl"));
//                                        multipleItemBean.setType(MultipleItemBean.TYPE_ARTICLE);
//                                        data.add(multipleItemBean);
//                                        Log.d("data", multipleItemBean.toString());
//                                    }
//                                    //初始化RecycleView
//                                    initRecycleView();
//                                    //初始化Banner
//                                    initBanner();
//                                    refreshData(data, data);
//                                }
//                            } catch (Exception e) {
//                                e.printStackTrace();
//                            }
//                        }, new Response.ErrorListener() {
//                            @Override
//                            public void onErrorResponse(VolleyError error) {
//
//                                Log.i("加载列表错误",error.toString());
//                            }
//                        }));
        return data;
    }
}