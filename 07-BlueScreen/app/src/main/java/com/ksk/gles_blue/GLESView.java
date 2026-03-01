package com.ksk.gles_blue;

import android.content.Context;

// opengl es related imports
import android.opengl.GLSurfaceView;
import android.opengl.GLES32; // for opengl version 3.2
import javax.microedition.khronos.opengles.GL10; // for opengl 1.0 for some legacy 
import javax.microedition.khronos.egl.EGLConfig; // for bridging api

// imports for events
import android.view.MotionEvent;
import android.view.GestureDetector;
import android.view.GestureDetector.OnDoubleTapListener;
import android.view.GestureDetector.OnGestureListener;

public class GLESView extends GLSurfaceView implements GLSurfaceView.Renderer, OnDoubleTapListener,OnGestureListener
{
    // variable declaration
    private GestureDetector gestureDetector;

    // methods
    public GLESView(Context context)
    {
        super(context);

        // openglES related
        setEGLContextClientVersion(3); //include major version as 3 and set context
        setRenderer(this);
        setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);

        // Create and set GestureDetector object
        gestureDetector = new GestureDetector(context, this, null, false);
        gestureDetector.setOnDoubleTapListener(this);
    }

    //Implementation of 3 methods GLSurfaceView interface
    @Override 
    public void onSurfaceCreated(GL10 gl, EGLConfig config)
    {
        // code
        initialize(gl);
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height)
    {
        // code
        resize(width, height);
    }

    @Override
    public void onDrawFrame(GL10 gl)
    {
        // code
        display();
    }

    // Implementation of onTouchEvent of view class
    @Override
    public boolean onTouchEvent(MotionEvent e)
    {
        // code
        if(!gestureDetector.onTouchEvent(e))
        {
            super.onTouchEvent(e);
        }

        return true;
    }

    // Implementation of 3 methods of onDoubleTapListener interface
    @Override
    public boolean onDoubleTap(MotionEvent e)
    {
        // code
        return true;
    }

    @Override
    public boolean onDoubleTapEvent(MotionEvent e)
    {
        return true;
    }

    @Override
    public boolean onSingleTapConfirmed(MotionEvent e)
    {
        // code
        return true;
    }

    // Implementation of 6 methods of onGestureListener interface
    @Override
    public boolean onDown(MotionEvent e)
    {
        // code
        return true;
    }

    @Override
    public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY)
    {
        // code
        return true;
    }

    @Override
    public void onLongPress(MotionEvent e)
    {
        // code
    }

    @Override
    public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY)
    {
        // code
        unInitialize();

        System.exit(0);
        return true;
    }

    @Override
    public void onShowPress(MotionEvent e)
    {
        // code
    }

    @Override
    public boolean onSingleTapUp(MotionEvent e)
    {
        // code
        return true;
    }

    // implementation of private methods
    private void initialize(GL10 gl)
    {
        // code
        // printGLES info
        printGLInfo(gl);

        // depth setting
        GLES32.glClearDepthf(1.0f);
        GLES32.glEnable(GLES32.GL_DEPTH_TEST);
        GLES32.glDepthFunc(GLES32.GL_LEQUAL);

        // enable culling
        GLES32.glEnable(GLES32.GL_CULL_FACE);

        // clear color
        GLES32.glClearColor(0.0f,0.0f,1.0f,1.0f);
    }

    private void printGLInfo(GL10 gl)
    {
        // code
        System.out.println("KSK: openGL-ES Renderer :" + gl.glGetString(GL10.GL_RENDERER));
        System.out.println("KSK: openGL-ES Version :" + gl.glGetString(GL10.GL_VERSION));
        System.out.println("KSK: openGL-ES Shading Language Version" + gl.glGetString(GLES32.GL_SHADING_LANGUAGE_VERSION));
    }

    private void resize(int width, int height)
    {
        // code
        if(height <= 0)
        {
            height = 1;
        }
        GLES32.glViewport(0,0,width,height);
    }

    private void display()
    {
        // code
        GLES32.glClear(GLES32.GL_COLOR_BUFFER_BIT | GLES32.GL_DEPTH_BUFFER_BIT);

        // render
        requestRender(); // swap buffer
    }

    private void unInitialize()
    {
        // code
    }

}


// appcompattextview comes from view class