package com.tat.sopaudit;

import android.content.Context;
import android.util.Base64;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class HttpEngine {
    private final Context ctx;
    private final Map<String,String> cookies = new LinkedHashMap<>();
    HttpEngine(Context c){ctx=c;}
    void clear(){cookies.clear();}

    public String request(String raw) {
        HttpURLConnection c = null;
        try {
            JSONObject q = new JSONObject(raw);
            c = (HttpURLConnection)new URL(q.getString("url")).openConnection();
            c.setInstanceFollowRedirects(false);
            c.setConnectTimeout(25000); c.setReadTimeout(60000);
            c.setRequestMethod(q.optString("method","GET"));
            c.setRequestProperty("User-Agent","TAT-SOP-Audit/1.0 Android");
            c.setRequestProperty("Accept","text/html,application/json,*/*");
            if(!cookies.isEmpty()) c.setRequestProperty("Cookie", cookieHeader());
            if(q.has("headers")){
                JSONObject h=q.getJSONObject("headers");
                Iterator<String> it=h.keys();
                while(it.hasNext()){String k=it.next(); c.setRequestProperty(k,h.optString(k));}
            }
            JSONArray parts=q.optJSONArray("parts");
            if(parts!=null){
                c.setDoOutput(true);
                String boundary="----TATSOP"+System.currentTimeMillis();
                c.setRequestProperty("Content-Type","multipart/form-data; boundary="+boundary);
                try(OutputStream os=c.getOutputStream()){
                    for(int i=0;i<parts.length();i++) writePart(os,boundary,parts.getJSONObject(i));
                    os.write(("--"+boundary+"--\r\n").getBytes(StandardCharsets.UTF_8));
                }
            } else if(q.has("body")){
                c.setDoOutput(true);
                byte[] b=q.getString("body").getBytes(StandardCharsets.UTF_8);
                try(OutputStream os=c.getOutputStream()){os.write(b);}
            }
            int code=c.getResponseCode(); saveCookies(c);
            InputStream in=(code>=400)?c.getErrorStream():c.getInputStream();
            String body=read(in); String loc=c.getHeaderField("Location");
            JSONObject out=new JSONObject(); out.put("ok",code>=200&&code<400); out.put("status",code); out.put("body",body); out.put("location",loc==null?"":loc);
            return out.toString();
        } catch(Exception e){
            try{return new JSONObject().put("ok",false).put("status",0).put("error",e.toString()).toString();}catch(Exception x){return "{\"ok\":false}";}
        } finally { if(c!=null)c.disconnect(); }
    }
    private void writePart(OutputStream os,String b,JSONObject p)throws Exception{
        String name=p.getString("name"); String filename=p.optString("filename",""); String type=p.optString("contentType","application/octet-stream");
        os.write(("--"+b+"\r\n").getBytes(StandardCharsets.UTF_8));
        if(filename.isEmpty()){
            os.write(("Content-Disposition: form-data; name=\""+name+"\"\r\n\r\n").getBytes(StandardCharsets.UTF_8));
            os.write(p.optString("value","").getBytes(StandardCharsets.UTF_8));
        }else{
            os.write(("Content-Disposition: form-data; name=\""+name+"\"; filename=\""+filename.replace("\"","")+"\"\r\n").getBytes(StandardCharsets.UTF_8));
            os.write(("Content-Type: "+type+"\r\n\r\n").getBytes(StandardCharsets.UTF_8));
            os.write(Base64.decode(p.optString("base64",""),Base64.DEFAULT));
        }
        os.write("\r\n".getBytes(StandardCharsets.UTF_8));
    }
    private String cookieHeader(){StringBuilder s=new StringBuilder(); for(Map.Entry<String,String> e:cookies.entrySet()){if(s.length()>0)s.append("; ");s.append(e.getKey()).append("=").append(e.getValue());}return s.toString();}
    private void saveCookies(HttpURLConnection c){
        Map<String,List<String>> h=c.getHeaderFields(); if(h==null)return;
        for(Map.Entry<String,List<String>> e:h.entrySet()) if(e.getKey()!=null&&e.getKey().equalsIgnoreCase("Set-Cookie")) for(String v:e.getValue()){String x=v.split(";",2)[0];int k=x.indexOf('=');if(k>0)cookies.put(x.substring(0,k),x.substring(k+1));}
    }
    private String read(InputStream in)throws Exception{if(in==null)return "";ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] b=new byte[8192];int n;while((n=in.read(b))>0)o.write(b,0,n);return o.toString("UTF-8");}
}
