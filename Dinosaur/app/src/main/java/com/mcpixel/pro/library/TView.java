package com.mcpixel.pro.library;
import android.annotation.SuppressLint;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.content.Context;
import android.view.View;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ScrollView;
import android.view.ViewGroup;

public class TView extends LinearLayout{
    private Context ct1;
    public TView(Context context){
        super(context);
        ct1=context;
    }

    /*父组件*/
    public TView children(View view){
        if (view instanceof LinearLayout){
            ((LinearLayout) view).addView(this);
        }else if (view instanceof ScrollView){
            ((ScrollView) view).addView(this);
        }else if (view instanceof FrameLayout){
            ((FrameLayout) view).addView(this);
        }else if (view instanceof ViewGroup){
            ((ViewGroup) view).addView(this);
        }
        return this;
    }
    /*长宽*/
    public TView WH(Object W,Object H){
        if(W!=null&&H!=null){
        setLayoutParams(new LayoutParams((int)(W),(int)(H)));
        }
    return this;
    }
    /*颜色*/
    public TView setBgD(Object color,Object round,String f,Object s){
        setBackgroundDrawable(local.roundBG(color, round, f, s));
        return this;
    }
    /*方向*/
    public TView ori(int ori){
        setOrientation(ori);
        return this;
    }
    @SuppressLint("RtlHardcoded")
    /*重心*/
    public TView gravity(String gravity){
        if (gravity.equals("CT")) {
            setGravity(Gravity.CENTER | Gravity.TOP);//重心
        } else if (gravity.equals("CC")) {
            setGravity(Gravity.CENTER);//重心
        } else if (gravity.equals("CB")) {
            setGravity(Gravity.CENTER | Gravity.BOTTOM);//重心
        } else if (gravity.equals("LT")) {
            setGravity(Gravity.LEFT | Gravity.TOP);//重心
        } else if (gravity.equals("LC")) {
            setGravity(Gravity.LEFT | Gravity.CENTER);//重心
        } else if (gravity.equals("LB")) {
            setGravity(Gravity.LEFT | Gravity.BOTTOM);//重心
        } else if (gravity.equals("RT")) {
            setGravity(Gravity.RIGHT | Gravity.TOP);//重心
        } else if (gravity.equals("RC")) {
            setGravity(Gravity.RIGHT | Gravity.CENTER);//重心
        } else if (gravity.equals("RB")) {
            setGravity(Gravity.RIGHT | Gravity.BOTTOM);//重心
            }

        return this;
    }
    /*点击*/
    public TView onClick(final OnClickListener click){
        setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View view) {
                    click.onClick(view);
                }
            });
         return this;
    }
    public TView Blur(final int r){
        final View view=this;
        post(new Runnable() {
            @Override
            public void run() {
                setBackground(BlurUtil.Blur(ct1,view,r));
            }
        });
        return this;
    }
    /*滑动布局(Horizontal) */
    public TView TViewHSV(LinearLayout view,Object W,Object H,Object color,Object round,OnClickListener click){
        HorizontalScrollView SV=new HorizontalScrollView(getContext());
        if (view != null) {
            view.addView(SV);
        }
        if(W!=null&&H!=null){
            SV.setLayoutParams(new LayoutParams((int)(W),(int)(H)));
        }
        SV.setBackground(local.roundBG(color, round,"TB", 0));
        SV.setVerticalScrollBarEnabled(false);
        TView TGUI1s=new TView(getContext()).gravity("CT").WH(-1,-1).setBgD(color,round,"TB",0).ori(0).onClick(click);
        SV.addView(TGUI1s);
        return TGUI1s;
    }
}
