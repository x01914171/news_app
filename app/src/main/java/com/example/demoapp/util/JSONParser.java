package com.example.demoapp.util;


import com.example.demoapp.bean.Res;

import org.json.JSONObject;

public class JSONParser {

    public static Res parseJson(String json) {
        try{
            JSONObject jsonObject = new JSONObject(json);
            Res res = new Res();
            res.setCode(jsonObject.getInt("code"));
            res.setMessage(jsonObject.getString("message"));
            res.setType(jsonObject.getString("type"));
            res.setSuccess(jsonObject.getBoolean("success"));
            res.setData(null);
            return res;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
