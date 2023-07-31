package com.example.demoapp.brvah.bean;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CollectItemBean {
    private String id;
    private String targetId;
    private int targetType;
    private String createBy;
    private String createTime;
    private String updateTime;
    private String title;
    private String link;

}
