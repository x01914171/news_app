package com.example.demoapp.brvah.bean;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CollectItemBean {
    private Long collectId;
    private Long collectTopicid;
    private String userName;
    private Long collectUserid;
    private String createTime;
    private String topicTitle;
}
