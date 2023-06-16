package com.example.demoapp.fragment;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.chad.library.adapter.base.listener.GridSpanSizeLookup;
import com.example.demoapp.R;
import com.example.demoapp.brvah.adapter.ProviderAdapter;
import com.example.demoapp.brvah.bean.MultipleItemBean;
import com.example.demoapp.config.URLs;
import com.example.demoapp.factory.RequestSingletonFactory;
import com.example.demoapp.vollley.MySingleton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;


public class NewsFragment extends Fragment {

    //refresh刷新
    private SwipeRefreshLayout refresh_layout;
    //recycler_view列表
    private RecyclerView recycler_view;
    //适配器
    ProviderAdapter providerAdapter;
    //数据列表
    List<MultipleItemBean> dataList;
    //mContext
    private Context mContext;


    public NewsFragment() {
    }

    public static NewsFragment newInstance() {
        return new NewsFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = getContext();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_news,container,false);
        //初始化视图
        initView(view);
        //初始化RecycleView
        initRecycleView();
        //初始化数据
        initListData();
        return view;
    }

    public void  refreshData(List<MultipleItemBean> data){
        dataList.clear();
        dataList.addAll(data);
        providerAdapter.notifyDataSetChanged();
    }

    private void initRecycleView() {
        // 初始化RecyclerView
        recycler_view.setLayoutManager(new GridLayoutManager(mContext, 3));
        //初始化数据
        dataList =  new ArrayList<>();
        //初始化适配器
        providerAdapter = new ProviderAdapter(dataList);
        providerAdapter.setGridSpanSizeLookup(new GridSpanSizeLookup() {
            @Override
            public int getSpanSize(@NonNull GridLayoutManager gridLayoutManager, int viewType, int position) {
                return dataList.get(position).getSpanSize();
            }
        });
        //设置适配器
        recycler_view.setAdapter(providerAdapter);
    }

    /**
     * 获取数据
     * @return
     */
    private List<MultipleItemBean> initListData() {
        List<MultipleItemBean> data = new ArrayList<>();
        MySingleton.getInstance(mContext.getApplicationContext()).getRequestQueue().add(
                RequestSingletonFactory.getInstance().getGETStringRequest(mContext, URLs.articles,
                        response -> {
                            try{
                                JSONObject jsonObject = new JSONObject(response.toString());
                                int code = jsonObject.getInt("code");
                                if(code==200){
                                    // 从JSONObject中获取"data"字段对应的JSONArray
                                    JSONArray dataArray = jsonObject.getJSONArray("data");
                                    // 遍历JSONArray并解析每个对象
                                    for (int i = 0; i < dataArray.length(); i++) {
                                        JSONObject dataObject = dataArray.getJSONObject(i);
                                        MultipleItemBean multipleItemBean = new MultipleItemBean();
                                        multipleItemBean.setId(dataObject.getInt("id"));
                                        multipleItemBean.setTitle(dataObject.getString("title"));
                                        multipleItemBean.setIntroduction(dataObject.getString("introduction"));
                                        multipleItemBean.setLocUrl(dataObject.getString("locUrl"));
                                        multipleItemBean.setType(MultipleItemBean.TYPE_ARTICLE);
                                        data.add(multipleItemBean);
                                        Log.d("data",multipleItemBean.toString());
                                    }
                                    refreshData(data);
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }));
        return data;
    }


    private void initView(View view) {
        //refresh刷新
        refresh_layout =  (SwipeRefreshLayout) view.findViewById(R.id.refresh_layout);
        //设置下拉刷新的颜色
        refresh_layout.setColorSchemeResources(R.color.btn_pressed);
        //recycler_view列表
        recycler_view =  (RecyclerView) view.findViewById(R.id.recycler_view);
    }
}