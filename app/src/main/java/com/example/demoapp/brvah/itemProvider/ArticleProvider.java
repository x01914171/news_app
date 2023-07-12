package com.example.demoapp.brvah.itemProvider;

import android.view.ViewGroup;

import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.chad.library.adapter.base.viewholder.BaseViewHolder;
import com.example.demoapp.R;
import com.example.demoapp.brvah.bean.MultipleItemBean;

import org.jetbrains.annotations.NotNull;


public class ArticleProvider extends BaseItemProvider<MultipleItemBean> {
    @Override
    public int getItemViewType() {
        return MultipleItemBean.TYPE_ARTICLE;
    }

    @Override
    public int getLayoutId() {
        return R.layout.provider_article;
    }

    @NotNull
    @Override
    public BaseViewHolder onCreateViewHolder(@NotNull ViewGroup parent, int viewType) {
        return super.onCreateViewHolder(parent, viewType);
    }
    @Override
    public void convert(@NotNull BaseViewHolder baseViewHolder, MultipleItemBean multipleItemBean) {
        baseViewHolder.setText(R.id.title, multipleItemBean.getTitle());
        baseViewHolder.setText(R.id.desc, multipleItemBean.getSubtitle());
        baseViewHolder.setText(R.id.author, multipleItemBean.getAuthor());
        baseViewHolder.setText(R.id.date, multipleItemBean.getCreateTime().split(" ")[0]);
    }
}
