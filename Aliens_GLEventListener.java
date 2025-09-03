import gmaths.*;

import java.nio.*;
import com.jogamp.common.nio.*;
import com.jogamp.opengl.*;
import com.jogamp.opengl.util.*;
import com.jogamp.opengl.util.awt.*;
import com.jogamp.opengl.util.glsl.*;
import com.jogamp.opengl.util.texture.*;
import com.jogamp.opengl.util.texture.awt.*;
import com.jogamp.opengl.util.texture.spi.JPEGImage;

/* I declare all the codes marked as NEW are my own work*/
/* Author <Yupeng MAO> <ymao24@sheffield.ac.uk> */

public class Aliens_GLEventListener implements GLEventListener {
  
  private static final boolean DISPLAY_SHADERS = false;
    
  public Aliens_GLEventListener(Camera camera) {
    this.camera = camera;
    this.camera.setPosition(new Vec3(0f,15f,30f));
  }
  
  // ***************************************************
  /*
   * METHODS DEFINED BY GLEventListener
   */

  /* Initialisation */
  public void init(GLAutoDrawable drawable) {   
    GL3 gl = drawable.getGL().getGL3();
    System.err.println("Chosen GLCapabilities: " + drawable.getChosenGLCapabilities());
    gl.glClearColor(0.0f, 0.0f, 0.0f, 1.0f); 
    gl.glClearDepth(1.0f);
    gl.glEnable(GL.GL_DEPTH_TEST);
    gl.glDepthFunc(GL.GL_LESS);
    gl.glFrontFace(GL.GL_CCW);    // default is 'CCW'
    gl.glEnable(GL.GL_CULL_FACE); // default is 'not enabled'
    gl.glCullFace(GL.GL_BACK);   // default is 'back', assuming CCW
    initialise(gl);
    startRockTime = getSeconds();
    startRollTime = getSeconds();
    startTime = getSeconds();
  }
  
  /* Called to indicate the drawing surface has been moved and/or resized  */
  public void reshape(GLAutoDrawable drawable, int x, int y, int width, int height) {
    GL3 gl = drawable.getGL().getGL3();
    gl.glViewport(x, y, width, height);
    float aspect = (float)width/(float)height;
    camera.setPerspectiveMatrix(Mat4Transform.perspective(45, aspect));
  }

  /* Draw */
  public void display(GLAutoDrawable drawable) {
    GL3 gl = drawable.getGL().getGL3();
    render(gl);
  }

  /* Clean up memory, if necessary */
  public void dispose(GLAutoDrawable drawable) {
    GL3 gl = drawable.getGL().getGL3();
    lights[0].dispose(gl);
    lights[1].dispose(gl);
    lights[2].dispose(gl);
    floor.dispose(gl);
    backplane.dispose(gl);
    pole.dispose(gl);
    poleHead.dispose(gl);
    
    alienLeft.dispose(gl);
    alienRight.dispose(gl);
   
    //robot.dispose(gl);
  }
  
  
  // ***************************************************
  /* INTERACTION
   *
   *
   */
   
  private boolean rock = false;
  private boolean roll = false;
  private double savedRockTime = 0;
  private double savedRollTime = 0;
   
  public void onoffslight() {
    Vec3 slightAmbient = lights[2].getMaterial().getAmbient();
    boolean status = (slightAmbient.x != 0||slightAmbient.y != 0||slightAmbient.z != 0);
    if (status) {
      lights[2].setMaterial(new Material(new Vec3(0,0,0),new Vec3(0,0,0),new Vec3(0,0,0),0));
    }
    else{
      lights[2].setMaterial(new Material(new Vec3(0.5f, 0.5f, 0.5f),new Vec3(0.8f, 0.8f, 0.8f),new Vec3(0.8f, 0.8f, 0.8f),32));
    }
  }

  public void onofflight1() {
    Vec3 light1Ambient = lights[0].getMaterial().getAmbient();
    boolean status = (light1Ambient.x != 0||light1Ambient.y != 0||light1Ambient.z != 0);
    if (status) {
      lights[0].setMaterial(new Material(new Vec3(0,0,0),new Vec3(0,0,0),new Vec3(0,0,0),0));
    }
    else{
      lights[0].setMaterial(new Material(new Vec3(0.5f, 0.5f, 0.5f),new Vec3(0.8f, 0.8f, 0.8f),new Vec3(0.8f, 0.8f, 0.8f),32));
    }
  }

  public void onofflight2() {
    Vec3 light2Ambient = lights[1].getMaterial().getAmbient();
    boolean status = (light2Ambient.x != 0||light2Ambient.y != 0||light2Ambient.z != 0);
    if (status) {
      lights[1].setMaterial(new Material(new Vec3(0,0,0),new Vec3(0,0,0),new Vec3(0,0,0),0));
    }
    else{
      lights[1].setMaterial(new Material(new Vec3(0.5f, 0.5f, 0.5f),new Vec3(0.8f, 0.8f, 0.8f),new Vec3(0.8f, 0.8f, 0.8f),32));
    }
  }

  public void rock() {
    if (rock){
      rock = false;
      double elapsedTime = getSeconds()-startTime;
      savedRockTime = elapsedTime;
    }
    else{
      rock = true;
      startRockTime = getSeconds()-savedRockTime;
    }
  }

  public void roll() {
    if (roll){
      roll = false;
      double elapsedTime = getSeconds()-startTime;
      savedRollTime = elapsedTime;
    }
    else{
      roll = true;
      startRollTime = getSeconds()-savedRollTime;
    }
  }

  
  // ***************************************************
  /* THE SCENE
   * Now define all the methods to handle the scene.
   * This will be added to in later examples.
   */

  // textures
  private TextureLibrary textures;

  private Camera camera;
  private Mat4 perspective;
  private Model floor;
  //NEW
  private Model backplane; 
  private Model pole;
  private Model poleHead;
  private Mat4 poleHeadMatrix;
  private Light[] lights = new Light[3];

  
  private Alien alienLeft;
  private Alien alienRight;
 
  
  //private Robot robot;

  private float backdropSize = 8; //NEW

  private void initialise(GL3 gl) {
    createRandomNumbers();

    textures = new TextureLibrary();
    //NEW
    
    textures.add(gl, "ground_plane", "textures/snow_hor_plane.jpg");
    textures.add(gl, "back_plane", "textures/snow_ver_plane.jpg");
    textures.add(gl, "snowing", "textures/snowflake-304521_1920.png");
    textures.add(gl, "robe", "textures/poncho-155447_1280.png");
    textures.add(gl,"musle", "textures/muscle.jpg");
    textures.add(gl,"boyhead", "textures/boy_no_eyes.png");
    textures.add(gl,"rinnegan", "textures/rinnegan-6049194_1280.png");
    textures.add(gl,"rinnegan_specular", "textures/rinnegan_specular.png");
    textures.add(gl,"steel", "textures/metal-5783835_1280.jpg");
    textures.add(gl,"honey","textures/honey.jpg");
    textures.add(gl,"candycane","textures/candycane.png");
    textures.add(gl,"gingerbread","textures/gingerbread.png");
    textures.add(gl,"stainedglass", "textures/stained-glass-63204_1280.jpg");
    textures.add(gl,"stainedglass_specular", "textures/stainedglass_specular.jpg");
    textures.add(gl,"drumstick","textures/wood-1284440_1280.jpg");
    
    lights[0] = new Light(gl);
    lights[0].setCamera(camera);
    lights[0].setPosition(new Vec3((float)(-1f*backdropSize),3.5f,(float)(backdropSize)));
    lights[1] = new Light(gl);
    lights[1].setCamera(camera);
    lights[1].setPosition(new Vec3(-1f*(float)(backdropSize),2*(float)(backdropSize),0.0f));
    lights[2] = new Light(gl);
    lights[2].setCamera(camera);
    lights[2].setPosition(new Vec3(1.7f*(float)backdropSize,1.5f*(float)backdropSize,0.0f));

    // floor
    String name = "floor";
    Mesh mesh = new Mesh(gl, TwoTriangles.vertices.clone(), TwoTriangles.indices.clone());
    Shader shader = new Shader(gl, "vs_standard.txt", "fs_standard_1t.txt");
    Material material = new Material(new Vec3(0.0f, 0.5f, 0.81f), new Vec3(0.0f, 0.5f, 0.81f), new Vec3(0.3f, 0.3f, 0.3f), 16.0f);//NEW
    Mat4 modelMatrix = Mat4Transform.scale(4*backdropSize,1f,2*backdropSize); //NEW

    //NEW
    floor = new Model(name, mesh, modelMatrix, shader, material, lights, camera, textures.get("ground_plane"));

    //NEW pole
    Mesh sphereMesh = new Mesh(gl, Sphere.vertices.clone(), Sphere.indices.clone());
    Mat4 poleMatrix = new Mat4(1);
    poleMatrix = Mat4.multiply(poleMatrix, Mat4Transform.translate(1.5f*(float)backdropSize,0f,0f));
    poleMatrix = Mat4.multiply(poleMatrix, Mat4Transform.scale(0.2f,1.5f*(float)backdropSize,0.2f));
    poleMatrix = Mat4.multiply(poleMatrix, Mat4Transform.translate(0,0.5f,0));
    pole = new Model("pole", sphereMesh, poleMatrix, shader, material, lights, camera, textures.get("candycane"));

    //NEW poleHead
    poleHeadMatrix = new Mat4(1);
    poleHeadMatrix = Mat4.multiply(poleHeadMatrix, Mat4Transform.translate(1.5f*(float)backdropSize,1.5f*(float)backdropSize,0f));
    poleHeadMatrix = Mat4.multiply(poleHeadMatrix, Mat4Transform.scale(0.8f,0.2f,0.4f));
    poleHeadMatrix = Mat4.multiply(poleHeadMatrix,Mat4Transform.translate(new Vec3(0.5f,0,0)));
    poleHead = new Model("poleHead", sphereMesh, poleHeadMatrix, shader, material, lights, camera, textures.get("candycane"));


    //NEW backplane
    Shader backplaneShader = new Shader(gl, "vs_standard.txt", "fs_standard_mt.txt");
    Mat4 backplaneMatrix = new Mat4(1);
    backplaneMatrix = Mat4.multiply(backplaneMatrix, Mat4Transform.translate(0f,backdropSize,-backdropSize));
    backplaneMatrix = Mat4.multiply(backplaneMatrix, Mat4Transform.rotateAroundX(90));
    backplaneMatrix = Mat4.multiply(backplaneMatrix, Mat4Transform.scale(4*backdropSize,1f,2*backdropSize));
    Material backplaneMaterial = new Material(new Vec3(0.0f, 0.5f, 0.81f), new Vec3(0.0f, 0.5f, 0.81f), new Vec3(0f,0f,0f), 0f);
    backplane = new Model("backplane", mesh, backplaneMatrix, backplaneShader, backplaneMaterial, lights, camera, textures.get("back_plane"), null, textures.get("snowing"));
    alienLeft = new Alien(gl, camera, lights,
                    textures.get("robe"), textures.get("muscle"),
                    textures.get("boyhead"), textures.get("rinnegan"),
                    textures.get("rinnegan_specular"), textures.get("steel")
                    );
    alienLeft.setXPosition(backdropSize);
    alienRight = new Alien(gl, camera, lights,
                    textures.get("honey"), textures.get("candycane"),
                    textures.get("gingerbread"), textures.get("stainedglass"),
                    textures.get("stainedglass_specular"), textures.get("drumstick")
                    );
    alienRight.setXPosition(-backdropSize);
   
    /*robot = new Robot(gl, camera, lights, 
                      textures.get("jade_diffuse"), textures.get("jade_specular"),
                      textures.get("container_diffuse"), textures.get("container_specular"),
                      textures.get("watt_diffuse"), textures.get("watt_specular")); 
  */
  }
 
  private void render(GL3 gl) {
    gl.glClear(GL.GL_COLOR_BUFFER_BIT | GL.GL_DEPTH_BUFFER_BIT);
    //lights[0].setPosition(getLight0Position()); 
    //lights[1].setPosition(getLight1Position()); 
    double elapsedTime = getSeconds()-startTime;
    lights[2].setPosition(getLight2Position());
    lights[0].render(gl);
    lights[1].render(gl);
    lights[2].render(gl);
    floor.render(gl); 
    backplane.render(gl);
    pole.render(gl);
    poleHeadMatrix = Mat4.multiply(poleHeadMatrix,Mat4Transform.rotateAroundY((float)elapsedTime*50));
    poleHead.render(gl);
    if (rock) {
      alienLeft.updateRock(elapsedTime, true);
      alienRight.updateRock(elapsedTime, false);
    }
    if (roll) {
      alienLeft.updateRoll(elapsedTime, true);
      alienRight.updateRoll(elapsedTime, false);
    }
    alienLeft.render(gl);
    alienRight.render(gl);
  }

  private Vec3 getLight2Position() {
    double elapsedTime = getSeconds()-startTime;
    float x = (float)backdropSize*0.2f*(float)(Math.sin(Math.toRadians(elapsedTime*50)))+1.5f*(float)(backdropSize);
    float y = (float)backdropSize*1.5f;
    float z = (float)backdropSize*0.2f*(float)(Math.cos(Math.toRadians(elapsedTime*50)));
    return new Vec3(x,y,z);   
    //return new Vec3(5f,3.4f,5f);
  }

  // ***************************************************
  /* TIME
   */ 
  
  private double startRockTime;
  private double startRollTime;
  private double startTime;
  
  private double getSeconds() {
    return System.currentTimeMillis()/1000.0;
  }

  // ***************************************************
  /* An array of random numbers
   */ 
  
  private int NUM_RANDOMS = 1000;
  private float[] randoms;
  
  private void createRandomNumbers() {
    randoms = new float[NUM_RANDOMS];
    for (int i=0; i<NUM_RANDOMS; ++i) {
      randoms[i] = (float)Math.random();
    }
  }
  
}