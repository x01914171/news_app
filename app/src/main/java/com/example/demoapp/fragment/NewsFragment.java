package com.example.demoapp.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.chad.library.adapter.base.listener.GridSpanSizeLookup;
import com.example.demoapp.R;
import com.example.demoapp.brvah.adapter.MyBannerAdapter;
import com.example.demoapp.brvah.adapter.ProviderAdapter;
import com.example.demoapp.brvah.bean.MultipleItemBean;
import com.example.demoapp.config.URLs;
import com.example.demoapp.factory.RequestSingletonFactory;
import com.example.demoapp.vollley.MySingleton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.youth.banner.Banner;
import com.youth.banner.config.IndicatorConfig;
import com.youth.banner.holder.BannerImageHolder;
import com.youth.banner.indicator.CircleIndicator;
import com.youth.banner.listener.OnPageChangeListener;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class NewsFragment extends Fragment {


    //mContext
    private Context mContext;
    //tabLayout
    private TabLayout tab_layout;
    //ViewPager2
    private ViewPager2 view_pager;
    //tabLayout标题
    private List<String> tabTitles;
    //切换的Fragment
    private List<Fragment> fragmentList;

    SwipeRefreshLayout swipeRefreshLayout;

    public static final String INTENT_INT_INDEX = "intent_int_index";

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
        View view = inflater.inflate(R.layout.fragment_news, container, false);
        //初始化视图
        initView(view);
        //初始化Fragment
        initFragment();
        //初始化tab
        initTab();
        return view;
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        // 设置ViewPager的适配器
        view_pager.setAdapter(new FragmentAdapter(getActivity(), fragmentList));
        //最大预加载
        view_pager.setOffscreenPageLimit(fragmentList.size());
        // 创建TabLayout和ViewPager2之间的关联
        new TabLayoutMediator(tab_layout, view_pager,
                (tab, position) -> tab.setText(tabTitles.get(position))).attach();
        //当tab改变是调用View.post()方法来请求在下一帧中重新绘制视图，解决空白的问题
        tab_layout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                view_pager.setCurrentItem(tab.getPosition(), true);
                view_pager.post(() -> view_pager.requestLayout());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
        swipeRefreshLayout.setColorSchemeResources(R.color.theme_color);
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                // 执行下拉刷新操作
                // 例如重新加载数据
                initFragment();
                Toast.makeText(mContext, "刷新成功", Toast.LENGTH_SHORT).show();
                // 刷新完成后停止刷新动画
                swipeRefreshLayout.setRefreshing(false);
            }
        });
    }
    //视图绑定
    private void initView(View view) {
        //tab
        tab_layout =  (TabLayout) view.findViewById(R.id.tab_layout);
        //ViewPager2
        view_pager =  (ViewPager2) view.findViewById(R.id.view_pager);
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
    }
    //初始化Tab
    private void initTab() {
        tabTitles =new ArrayList<>();
        Collections.addAll(tabTitles, URLs.art_tabName);
        //设置tab可以滑动
        tab_layout.setTabMode(TabLayout.MODE_SCROLLABLE);
        //设置指示器选中与未选中时的颜色
        int selectedColor = ContextCompat.getColor(mContext, R.color.tab_top_text_2);
        int unselectedColor = ContextCompat.getColor(mContext, R.color.tab_top_text_1);
        tab_layout.setTabTextColors(unselectedColor, selectedColor);
        //指示器颜色
        int indicatorColor = ContextCompat.getColor(mContext, R.color.theme_color);
        tab_layout.setSelectedTabIndicatorColor(indicatorColor);
    }
    //初始化Fragment
    private void initFragment() {
        fragmentList = new ArrayList<>();
        for (String s : URLs.art_tabName) {
            fragmentList.add(new NewsChildFragment(URLs.article_list,s,0));
        }
    }

    /**
     * FragmentAdapter，管理Fragment
     */
    private static class FragmentAdapter extends FragmentStateAdapter {
        private final List<Fragment> fragmentList;

        public FragmentAdapter(FragmentActivity activity, List<Fragment> fragmentList) {
            super(activity);
            this.fragmentList = fragmentList;
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            return fragmentList.get(position);
        }

        @Override
        public int getItemCount() {
            return fragmentList.size();
        }

    }
}