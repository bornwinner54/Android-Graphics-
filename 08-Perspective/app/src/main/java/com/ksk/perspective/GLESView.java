package com.ksk.perspective;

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

// java io packages
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import android.opengl.Matrix;

public class GLESView extends GLSurfaceView implements GLSurfaceView.Renderer, OnDoubleTapListener,OnGestureListener
{
    // variable declaration
    private GestureDetector gestureDetector;
    private int shaderProgramObject;
    private int[] vao = new int[1];
    private int[] vbo = new int[1];
    private int mvpMatrixUniform;
    private float[] perspectiveProjectionMatrix = new float[16];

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

        // vertex shader
        final String vertexShaderSourceCode = String.format
        (
            "#version 320 es" +
            "\n" +
            "in vec4 aPosition;" +
            "uniform mat4 uMVPMatrix;" +
            "void main(void)" +
            "{" +
            "gl_Position = uMVPMatrix * aPosition;" +
            "}"
        );

        int vertexShaderObject = GLES32.glCreateShader(GLES32.GL_VERTEX_SHADER);
        GLES32.glShaderSource(vertexShaderObject, vertexShaderSourceCode);
        GLES32.glCompileShader(vertexShaderObject);

        int[] shaderCompileStatus = new int[1];
        int[] infoLogLenght = new int[1];
        String infoLog = null;

        GLES32.glGetShaderiv(vertexShaderObject, GLES32.GL_COMPILE_STATUS, shaderCompileStatus, 0);
        if(shaderCompileStatus[0] == GLES32.GL_FALSE)
        {
            GLES32.glGetShaderiv(vertexShaderObject, GLES32.GL_INFO_LOG_LENGTH, infoLogLenght, 0);
            if(infoLogLenght[0] > 0)
            {
                infoLog = GLES32.glGetShaderInfoLog(vertexShaderObject);
                System.out.println("KSK: Vertex shader compilation log" + infoLog);
                unInitialize();
                System.exit(0);
            }
        }

        // fragment shader
        final String fragmentShaderSourceCode = String.format
        (
        "#version 320 es" +
        "\n" +
        "precision highp float;" +
        "out vec4 FragColor;"  +
        "void main(void)" +
        "{" +
        "FragColor = vec4(1.0); " +
        "}"
        );

        int fragmentShaderObject = GLES32.glCreateShader(GLES32.GL_FRAGMENT_SHADER);
        GLES32.glShaderSource(fragmentShaderObject, fragmentShaderSourceCode);
        GLES32.glCompileShader(fragmentShaderObject);

        shaderCompileStatus[0] = 0;
        infoLogLenght[0] = 0;
        infoLog = null;

        GLES32.glGetShaderiv(fragmentShaderObject, GLES32.GL_COMPILE_STATUS, shaderCompileStatus, 0);
        if(shaderCompileStatus[0] == GLES32.GL_FALSE)
        {
            GLES32.glGetShaderiv(fragmentShaderObject, GLES32.GL_INFO_LOG_LENGTH, infoLogLenght, 0);
            if(infoLogLenght[0] > 0)
            {
                infoLog = GLES32.glGetShaderInfoLog(fragmentShaderObject);
                System.out.println("KSK: Fragment shader compilation log" + infoLog);
                unInitialize();
                System.exit(0);
            }
        }

        // shader program
        shaderProgramObject = GLES32.glCreateProgram();
        GLES32.glAttachShader(shaderProgramObject, vertexShaderObject);
        GLES32.glAttachShader(shaderProgramObject, fragmentShaderObject);
        GLES32.glBindAttribLocation(shaderProgramObject, VertexAttributesEnum.AMC_ATTRIBUTE_POSITION, "aPosition");
        GLES32.glLinkProgram(shaderProgramObject);

        int[] programLinkStatus = new int[1];
        infoLogLenght[0] = 0;
        infoLog = null;

        GLES32.glGetProgramiv(shaderProgramObject, GLES32.GL_LINK_STATUS, programLinkStatus, 0);
        if(programLinkStatus[0] == GLES32.GL_FALSE)
        {
            GLES32.glGetShaderiv(shaderProgramObject, GLES32.GL_INFO_LOG_LENGTH, infoLogLenght, 0);
            if(infoLogLenght[0] > 0)
            {
                infoLog = GLES32.glGetProgramInfoLog(shaderProgramObject);
                System.out.println("KSK: Shader program link error log" + infoLog);
                unInitialize();
                System.exit(0);
            }
        }

        mvpMatrixUniform = GLES32.glGetUniformLocation(shaderProgramObject, "uMVPMatrix");

        // geometry/shape
        final float[] triangle_position = new float[]
        {
            0.0f,1.0f,0.0f,
		    -1.0f,-1.0f,0.0f,
		    1.0f,-1.0f,0.0f
        };

        // VAO
        GLES32.glGenVertexArrays(1, vao, 0);
        GLES32.glBindVertexArray(vao[0]);


        GLES32.glGenBuffers(1, vbo, 0);
        GLES32.glBindBuffer(GLES32.GL_ARRAY_BUFFER, vbo[0]);

        // prepare triangle vertices array for glbufferdata
        // step 1 allocate enough size
        // step 2 set byte order before filling the data
        // step 3 now treat this buffer as float buffer
        // step 4 now fill the array
        // step 5 now bring the buffer to 0th index

        ByteBuffer byteBuffer = ByteBuffer.allocateDirect(triangle_position.length * 4);
        byteBuffer.order(ByteOrder.nativeOrder());
        FloatBuffer positionBuffer = byteBuffer.asFloatBuffer();
        positionBuffer.put(triangle_position);
        positionBuffer.position(0);

        GLES32.glBufferData(GLES32.GL_ARRAY_BUFFER, triangle_position.length * 4, positionBuffer, GLES32.GL_STATIC_DRAW);
        GLES32.glVertexAttribPointer(VertexAttributesEnum.AMC_ATTRIBUTE_POSITION, 3, GLES32.GL_FLOAT, false, 0, 0);
        GLES32.glEnableVertexAttribArray(VertexAttributesEnum.AMC_ATTRIBUTE_POSITION);
        GLES32.glBindBuffer(GLES32.GL_ARRAY_BUFFER, 0);
        GLES32.glBindVertexArray(0);

        Matrix.setIdentityM(perspectiveProjectionMatrix, 0);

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

        Matrix.perspectiveM(perspectiveProjectionMatrix, 0, 45.0f, width/height , 0.1f, 100.0f);
    }

    private void display()
    {
        // code
        GLES32.glClear(GLES32.GL_COLOR_BUFFER_BIT | GLES32.GL_DEPTH_BUFFER_BIT);

        GLES32.glUseProgram(shaderProgramObject);
        
        // tranformations
        float[] modelViewMatrix = new float[16];
        float[] modelViewProjectionMatrix = new float[16];

        Matrix.setIdentityM(modelViewMatrix, 0);
        Matrix.setIdentityM(modelViewProjectionMatrix, 0);

        Matrix.translateM(modelViewMatrix, 0, 0.0f, 0.0f, -3.0f);
        Matrix.multiplyMM
        (
            modelViewProjectionMatrix, 0,
            perspectiveProjectionMatrix, 0,
            modelViewMatrix, 0
        );

        // push above mvp into vertex shaders mvp uniform
        GLES32.glUniformMatrix4fv(mvpMatrixUniform, 1, false, modelViewProjectionMatrix, 0);

        // bind with vao
        GLES32.glBindVertexArray(vao[0]);

        // draw the geometry
        GLES32.glDrawArrays(GLES32.GL_TRIANGLES, 0, 3);

        // unbind vao
        GLES32.glBindVertexArray(0);

        // unuse shaderProgramObject
        GLES32.glUseProgram(0);

        // render
        requestRender(); // swap buffer
    }

    private void unInitialize()
    {
        // code
        if(shaderProgramObject > 0)
        {
            GLES32.glUseProgram(shaderProgramObject);
            int[] rateVal = new int[1];
            GLES32.glGetProgramiv(shaderProgramObject, GLES32.GL_ATTACHED_SHADERS, rateVal, 0);
            if(rateVal[0] > 0)
            {
                int numAttachedShaders = rateVal[0];
                int[] shaderObjects = new int[numAttachedShaders];
                GLES32.glGetAttachedShaders(shaderProgramObject, numAttachedShaders, rateVal, 0, shaderObjects, 0);
                for(int i = 0; i < numAttachedShaders; i++)
                {
                    GLES32.glDetachShader(shaderProgramObject, shaderObjects[i]);
                    GLES32.glDeleteShader(shaderObjects[i]);
                    shaderObjects[i] = 0;
                }
            }
            GLES32.glUseProgram(0);
            GLES32.glDeleteProgram(shaderProgramObject);
            shaderProgramObject = 0;
        }

        if(vbo[0] > 0)
        {
            GLES32.glDeleteBuffers(1, vbo, 0);
            vbo[0] = 0;
        }

        if(vao[0] > 0)
        {
            GLES32.glDeleteVertexArrays(1, vao, 0);
            vao[0] = 0;
        }

    }

}


// appcompattextview comes from view class