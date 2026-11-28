package com.mcpixel.pro.vapelibrary;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.media.MediaPlayer;
import android.view.View;

import com.mcpixel.pro.library.TView;
import com.mcpixel.pro.library.Ttext;
import com.mcpixel.pro.library.local;
import com.mcpixel.pro.page.Picture;
import com.mcpixel.pro.page.search.ModuleSearch;

import java.io.IOException;

public class NewButton {
    private MediaPlayer mediaPlayer;
    private boolean tf=false;
    private boolean add=false;
    private TView b3;
    public NewButton(final Context context, String text, View view, boolean of, final View.OnClickListener click,final TView addview,final Object r){
        final TView b1=new TView(context).WH(local.dip2px(150),-2).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC").children(view);
        new TView(context).WH(local.dip2px(150),1).setBgD("#1e1e1e",local.dip2px(2),"TB",0).ori(1).gravity("CC").children(b1);
        b3=new TView(context).WH(local.dip2px(150),local.dip2px(26)-1).setBgD("#1e1e1e",r,"TB",0).ori(0).gravity("CC").children(b1);
        // 登记模块行，供顶部搜索框命中后定位与高亮
        ModuleSearch.registerRow(view, b3, text);
        TView bTs=new TView(context).WH(local.dip2px(80),local.dip2px(26)-1).setBgD("#00000000",local.dip2px(2),"TB",0).ori(1).gravity("CC").children(b3);
        final Ttext bT=new Ttext(context).Text(text).Color("#c1c1c1").Size(11).gravity("LC").children(bTs);
        b3.onClick(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (click!=null) {
                    click.onClick(view);
                }
                if (!tf) {
                    on(context);
                    tf=true;
                    local.ValueAnimatorAGB(b3,local.hexColor("#1e1e1e"),local.hexColor("#ffffff"),400,0,r,"TB");
                    bT.setTextColor(local.hexColor("#484848"));
                }else {
                    off(context);
                    tf=false;
                    local.ValueAnimatorAGB(b3,local.hexColor("#ffffff"),local.hexColor("#1e1e1e"),400,0,r,"TB");
                    bT.setTextColor(local.hexColor("#c1c1c1"));
                }
            }
        });
        new TView(context).WH(local.dip2px(38),local.dip2px(26)-1).setBgD("#00000000",local.dip2px(1),"TB",0).ori(1).gravity("CC").children(b3);
        TView b5=new TView(context).WH(local.dip2px(26),local.dip2px(26)-1).setBgD("#00000000",local.dip2px(1),"TB",0).ori(1).gravity("CC").children(b3);
        // 无子设置时不显示展开箭头，也不响应展开点击
        if (addview!=null) {
            b5.addView(Picture.zk(context));
            b5.onClick(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (!add){
                        add=true;
                        b1.addView(addview);
                    }else {
                        add=false;
                        b1.removeView(addview);
                    }
                }
            });
        }

        if (of){
            tf=true;
            b3.setBgD("#ffffff",r, "TB", 0);
            bT.setTextColor(local.hexColor("#484848"));
        }else {
            tf=false;
            b3.setBgD("#1e1e1e",r, "TB", 0);
            bT.setTextColor(local.hexColor("#c1c1c1"));
        }
    }
    public NewButton setRadius(int r){
        if (tf) {
            b3.setBgD("#ffffff", new int[]{1000, r, 1000, r}, "TB", 0);
        }else {
            b3.setBgD("#1e1e1e", new int[]{1000, r, 1000, r}, "TB", 0);
        }
        return this;
    }
    private void on(Context context){
        mediaPlayer = new MediaPlayer();
        AssetManager assetManager = context.getAssets();
        try {
            AssetFileDescriptor assetFileDescriptor = assetManager.openFd("sounds/on.mp3");
            mediaPlayer.setDataSource(assetFileDescriptor.getFileDescriptor(), assetFileDescriptor.getStartOffset(), assetFileDescriptor.getLength());
            mediaPlayer.prepare();
            mediaPlayer.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private void off(Context context){
        mediaPlayer = new MediaPlayer();
        AssetManager assetManager = context.getAssets();
        try {
            AssetFileDescriptor assetFileDescriptor = assetManager.openFd("sounds/off.mp3");
            mediaPlayer.setDataSource(assetFileDescriptor.getFileDescriptor(), assetFileDescriptor.getStartOffset(), assetFileDescriptor.getLength());
            mediaPlayer.prepare();
            mediaPlayer.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
