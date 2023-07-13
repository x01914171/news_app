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

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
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

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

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


}