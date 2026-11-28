package com.mcpixel.pro;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;

import com.mcpixel.pro.library.local;
import com.mcpixel.pro.load.Loading;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        local.hideStatusBar(this);
        new Loading(this);
    }

}
