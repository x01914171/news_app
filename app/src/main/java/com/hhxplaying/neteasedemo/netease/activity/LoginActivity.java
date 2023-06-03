package com.hhxplaying.neteasedemo.netease.activity;

import android.content.Context;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.hhxplaying.neteasedemo.netease.R;
import com.hhxplaying.neteasedemo.netease.bean.Res;
import com.hhxplaying.neteasedemo.netease.util.JSONParser;
import com.hhxplaying.neteasedemo.netease.vollley.MySingleton;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private Context mContext;
    //登录按钮
    private Button btn_login;
    //用户账号
    private EditText user_name;
    //用户密码
    private EditText user_password;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        //绑定当前activity
        mContext = LoginActivity.this;
        //绑定视图
        btn_login = findViewById(R.id.btn_login);
        user_name = findViewById(R.id.user_name);
        user_password = findViewById(R.id.user_password);
        user_name.setText("Admin");
        user_password.setText("123");
        //点击事件
        btn_login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String url = "http://8.130.117.66:8888/admin/login/status";
                Map map=new HashMap();
                // 输入参数
                map.put("username", user_name.getText().toString());//Admin
                map.put("password", user_password.getText().toString());//123
                MySingleton.getInstance(mContext.getApplicationContext()).getRequestQueue().add(new JsonObjectRequest(url, new JSONObject(map),
                        new Response.Listener() {
                            @Override
                            public void onResponse(Object response) {
                                Res res = JSONParser.parseJson(response.toString());
                                if (res.isSuccess()){
                                    Log.d("login_response",res.toString());
                                    Toast.makeText(mContext, "登录成功", Toast.LENGTH_SHORT).show();
                                    // 跳转回去，用户数据回显
                                    finish();
                                }else{
                                    Toast.makeText(mContext, "登录失败，请检查用户名与密码", Toast.LENGTH_SHORT).show();
                                    // 清空密码
                                    user_name.setText("");
                                    user_password.setText("");
                                }
                            }
                        }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(mContext, "登录失败，请检查用户名与密码", Toast.LENGTH_SHORT).show();
                        // 清空密码
                        user_name.setText("");
                        user_password.setText("");
                    }
                }));
            }
        });
    }
}