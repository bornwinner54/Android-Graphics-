package com.ksk.window;

import androidx.appcompat.app.AppCompatActivity;

// import java.awt.Color;

import android.os.Bundle;

import androidx.appcompat.widget.AppCompatTextView;

import android.graphics.Color;

import android.view.Gravity;

import androidx.core.view.WindowCompat;

import androidx.core.view.WindowInsetsControllerCompat;

import androidx.core.view.WindowInsetsCompat;

import android.content.pm.ActivityInfo; // pm - package manager

public class MainActivity extends AppCompatActivity 
{
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        // fullscreen
        // get and hide action bar
        getSupportActionBar().hide();

        // do fullscreen
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        // get window insets controller object
        WindowInsetsControllerCompat windowInsetsControllerCompat = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());

        // tell above object to hide system bars i.e. status bar, navigation bar, caption and ime(input method editor)
        windowInsetsControllerCompat.hide(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime()); 

        // Landscape
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);

        // setting bg color to black
        getWindow().getDecorView().setBackgroundColor(Color.BLACK);

        AppCompatTextView myTextView = new AppCompatTextView(this);
        myTextView.setTextColor(Color.rgb(0,255,0));
        myTextView.setTextSize(45);
        myTextView.setGravity(Gravity.CENTER);
        myTextView.setText("Hello World !!!");

        setContentView(myTextView);
    }

    
}