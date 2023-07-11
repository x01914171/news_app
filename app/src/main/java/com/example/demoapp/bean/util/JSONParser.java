package com.example.demoapp.bean.util;


import com.example.demoapp.bean.Res;
import com.example.demoapp.bean.User;
import com.google.gson.Gson;
import com.jidcoo.android.widget.commentview.defaults.DefaultCommentModel;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class JSONParser {

    public static Res parseJson(String json) {
        try{
            JSONObject jsonObject = new JSONObject(json);
            Res res = new Res();
            res.setCode(jsonObject.getInt("code"));
            res.setMessage(jsonObject.getString("msg"));
            res.setData(jsonObject.get("data"));
            return res;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    public static User parseUserJson(String json) {
        try{
            JSONObject jsonObject = new JSONObject(json);
            JSONObject usr = new JSONObject(jsonObject.getString("user"));
            final Gson gson = new Gson();
            User user = gson.fromJson(usr.toString(), User.class);
            user.setToken(jsonObject.getString("token"));
            return user;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    public static DefaultCommentModel getConmment(String json){
        DefaultCommentModel DefaultCommentModel = new DefaultCommentModel();
        try {
            JSONObject jsonObject = new JSONObject(json);
            ArrayList<DefaultCommentModel.Comment> commentList = new ArrayList<DefaultCommentModel.Comment>();
            JSONArray dataArray = jsonObject.getJSONArray("data");
            for (int i = 0; i < dataArray.length(); i++){
                JSONObject jsonDetailInfo = dataArray.getJSONObject(i);
                DefaultCommentModel.Comment comment = new DefaultCommentModel.Comment();
                comment.setId(jsonDetailInfo.getLong("id"));
                comment.setPosterName("123");
                comment.setFid(jsonDetailInfo.getLong("createTime"));
                comment.setComment(jsonDetailInfo.getString("content"));
                comment.setDate(jsonDetailInfo.getLong("createTime"));
                comment.setPrizes(0);
                comment.setPid(0);
                comment.setReplies(new ArrayList<DefaultCommentModel.Comment.Reply>());
                commentList.add(comment);
            }
            DefaultCommentModel.setComments(commentList);
            DefaultCommentModel.setCurrentPage(1);
            DefaultCommentModel.setNextPage(2);
            DefaultCommentModel.setPageSize(2);    // 每一页数据量
            DefaultCommentModel.setPrefPage(0);     // 上一页
            DefaultCommentModel.setTotalDataSize(2);
            DefaultCommentModel.setTotalPages(1);
        } catch (JSONException e) {
            return null;
        }

        return DefaultCommentModel;
    }

}
