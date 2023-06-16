package com.example.demoapp.brvah.bean;


import com.chad.library.adapter.base.entity.MultiItemEntity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MultipleItemBean implements MultiItemEntity {
    public static final int TYPE_ARTICLE = 1;
    public static final int TYPE_VIDEO = 2;
    public static final int TYPE_BANNER = 3;


    //必须的属性，用于表示当前Bean类型与占用空间
    private int type;
    private int spanSize = 3;
    //自定义属性
    private int id;
    private String title;
    private String introduction;
    private String locUrl;


    @Override
    public int getItemType() {
        return type;
    }
}
