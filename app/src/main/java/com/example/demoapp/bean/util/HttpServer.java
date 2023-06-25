package com.example.demoapp.bean.util;

import android.os.Handler;
import android.os.Message;

import com.jidcoo.android.widget.commentview.defaults.DefaultCommentModel;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.ProtocolException;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HttpServer {
    public static final String IP = "http://8.130.117.66:8888//comment/getCommentsByUuid";
    public static ExecutorService threadPool = Executors.newSingleThreadExecutor();

    public static void getData(final String url, final Handler handler, final int code) {
        threadPool.execute(new Runnable() {
            @Override
            public void run() {
                String data = get(url);
                Message msg = Message.obtain();
                msg.what = code;
                msg.obj = data;
                handler.sendMessage(msg);
            }
        });
    }
    public static void sendData(final DefaultCommentModel.Comment.Reply reply, final Handler handler, final int code) {
        threadPool.execute(new Runnable() {
            @Override
            public void run() {
                Message msg = Message.obtain();
                msg.what = code;
                msg.obj = null;
                handler.sendMessage(msg);
            }
        });
    }

    public static String get(String urlStr) {
        //get的方式提交就是url拼接的方式
        HttpURLConnection connection = null;
        String res = null;
        try {
            URL url = new URL(urlStr);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(5000);
            connection.setRequestMethod("GET");
            //获得结果码
            int responseCode = connection.getResponseCode();
            if (responseCode == 200) {
                //请求成功 获得返回的流
                InputStream is = connection.getInputStream();
                res = inputStream2String(is);
            }
        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (ProtocolException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            connection.disconnect();
        }
        return res;
    }


    public static String inputStream2String(InputStream in) throws IOException {
        StringBuffer out = new StringBuffer();
        byte[] b = new byte[4096];

        for (int n; (n = in.read(b)) != -1; ) {
            out.append(new String(b, 0, n));
        }
        in.close();
        return out.toString();
    }
}
