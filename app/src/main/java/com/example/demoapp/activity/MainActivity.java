package com.example.demoapp.activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.demoapp.R;
import com.example.demoapp.bean.Res;
import com.example.demoapp.bean.User;
import com.example.demoapp.bean.util.JSONParser;
import com.example.demoapp.config.URLs;
import com.example.demoapp.fragment.AudioFragment;
import com.example.demoapp.fragment.InformationFragment;
import com.example.demoapp.fragment.NewsFragment;
import com.example.demoapp.fragment.PersonFragment;
import com.example.demoapp.fragment.VideoFragment;
import com.example.demoapp.vollley.MySingleton;
import com.google.gson.Gson;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity implements RadioGroup.OnCheckedChangeListener{
    //底部
    private RadioGroup tabmain_bottomNav;
    private RadioButton maintab_1;
    //主页的Fragment管理器
    private FragmentManager fManager;
    private NewsFragment newsFragment;
    private VideoFragment videoFragment;
    private AudioFragment audioFragment;
    private PersonFragment personFragment;
    private InformationFragment informationFragment;
    private SharedPreferences  sharedPreferences;
    private Context mContext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mContext = this;
        //加载Toolbar
        // Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        // setSupportActionBar(toolbar);
        //加载页面
        fManager = getSupportFragmentManager();
        tabmain_bottomNav = (RadioGroup) findViewById(R.id.tabmain_bottomNav);
        tabmain_bottomNav.setOnCheckedChangeListener(this);
        //获取第一个单选按钮，并设置其为选中状态
        maintab_1 = (RadioButton) findViewById(R.id.maintab_1);
        maintab_1.setChecked(true);
    }

    @Override
    public void onCheckedChanged(RadioGroup group, int checkedId) {
        FragmentTransaction fTransaction = fManager.beginTransaction();
        hideAllFragment(fTransaction);

        switch (checkedId){
            case R.id.maintab_1:
                if(newsFragment == null){
                    newsFragment = new NewsFragment();
                    fTransaction.add(R.id.ly_content,newsFragment);
                }else{
                    fTransaction.show(newsFragment);
                }
                break;
            case R.id.maintab_2:
                if(videoFragment == null){
                    videoFragment = new VideoFragment();
                    fTransaction.add(R.id.ly_content,videoFragment);
                }else{
                    fTransaction.show(videoFragment);
                }
                break;
            case R.id.maintab_3:
                if(audioFragment == null){
                    audioFragment = new AudioFragment();
                    fTransaction.add(R.id.ly_content,audioFragment);
                }else{
                    fTransaction.show(audioFragment);
                }
                break;
            case R.id.maintab_4:
                if(personFragment == null){
                    personFragment = new PersonFragment();
                    fTransaction.add(R.id.ly_content,personFragment);
                }else{
                    fTransaction.show(personFragment);
                }
                break;
            case R.id.maintab_5:
                if(informationFragment == null){
                    informationFragment = new InformationFragment();
                    fTransaction.add(R.id.ly_content,informationFragment);
                }else{
                    fTransaction.show(informationFragment);
                }
                break;
        }
        fTransaction.commit();
    }

    //隐藏所有Fragment
    private void hideAllFragment(FragmentTransaction fragmentTransaction){
        if(newsFragment != null)fragmentTransaction.hide(newsFragment);
        if(videoFragment != null)fragmentTransaction.hide(videoFragment);
        if(audioFragment != null)fragmentTransaction.hide(audioFragment);
        if(personFragment != null)fragmentTransaction.hide(personFragment);
        if(informationFragment != null)fragmentTransaction.hide(informationFragment);
    }

    private void startLogin(){
        sharedPreferences = mContext.getSharedPreferences("LoginPrefs", Context.MODE_PRIVATE);
        if(sharedPreferences.contains("username")){
            String username = sharedPreferences.getString("username","");
            String password = sharedPreferences.getString("password","");
            Map map=new HashMap();
            // 输入参数
            map.put("userName", username);//Admin
            map.put("password", password);//123
            //直接登录，更新token
            MySingleton.getInstance(mContext.getApplicationContext()).getRequestQueue().add(new JsonObjectRequest(URLs.Login, new JSONObject(map),
                    new Response.Listener() {
                        @Override
                        public void onResponse(Object response) {
                            Res res = JSONParser.parseJson(response.toString());
                            if (res.isSuccess()){
                                Log.d("login_response",res.toString());
                                Toast.makeText(mContext, "登录成功", Toast.LENGTH_SHORT).show();
                                // 保存用户信息
                                User user = JSONParser.parseUserJson(res.getData().toString());
                                SharedPreferences.Editor editor = sharedPreferences.edit();
                                editor.putString("username", username);
                                editor.putString("password", password);
                                editor.putString("user",new Gson().toJson(user));
                                editor.putString("token",user.getToken());
                                editor.apply();
                                Toast.makeText(mContext, user.getToken(), Toast.LENGTH_SHORT).show();
                                finish();
                            }
                        }
                    }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    Toast.makeText(mContext, "网络出错", Toast.LENGTH_SHORT).show();
                }
            }));
        }else {

        }
    }
}