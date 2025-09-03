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

/* This file stores the alien */

public class Alien {

  private Camera camera;
  private Light[] lights;

  private Model body;
  private Model arm;
  private Model head;
  private Model eye;
  private Model ear;
  private Model antenna;

  private SGNode alienRoot;
  private float xPosition = 0;
  private TransformNode alienMoveTranslate, leftArmRotate, rightArmRotate, headRotate, bodyRotate;
   
  public Alien(GL3 gl, Camera cameraIn, Light[] lightsIn, Texture t1, Texture t2, Texture t3, Texture t4, Texture t5, Texture t6) {

    this.camera = cameraIn;
    this.lights = lightsIn;


    body = makeSphere(gl, t1, null);
    arm = makeSphere(gl, t2, null);
    head = makeSphere(gl, t3, null);
    eye = makeSphere(gl, t4, t5);
    ear = makeSphere(gl, t6, null);
    antenna = makeSphere(gl, t6, null);

    // alien
    
    float bodyScale = 4.0f;
    float headScale = 3.0f;
    float armLength = 2.5f;
    float armScale = 0.5f;
    float eyeLength = 1.0f;
    float eyeScale = 0.3f;
    float earLength = 1.75f;
    float earWidth = 0.5f;
    float earScale = 0.3f;
    float antennaLength = 1.0f;
    float antennaScale = 0.1f;
    float upperAntennaScale = 0.2f;
    
    alienRoot = new NameNode("root");
    alienMoveTranslate = new TransformNode("alien transform",Mat4Transform.translate(xPosition,0,0));
    
    NameNode bodyNode = new NameNode("body");
      bodyRotate = new TransformNode("body rotate",Mat4Transform.rotateAroundZ(0));
      Mat4 m = Mat4Transform.scale(bodyScale,bodyScale,bodyScale);
      m = Mat4.multiply(m, Mat4Transform.translate(0,0.5f,0));
      TransformNode bodyTransform = new TransformNode("body transform", m);
        ModelNode bodyShape = new ModelNode("body", body);

   // This set of nodes includes nodes for creating the arm and controlling its animation and attaching it to the body.
    NameNode leftarm = new NameNode("left arm");
      TransformNode leftArmTranslate = new TransformNode("leftarm translate", 
                                           Mat4Transform.translate(-(bodyScale*0.5f),bodyScale*0.5f,0));
      leftArmRotate = new TransformNode("leftarm rotate", Mat4Transform.rotateAroundZ(30));
      m = new Mat4(1);
      m = Mat4.multiply(m, Mat4Transform.scale(armScale,armLength,armScale));
      m = Mat4.multiply(m, Mat4Transform.translate(0,0.5f,0));
      TransformNode leftArmScaleNode = new TransformNode("leftarm scale", m);
        ModelNode leftArmShape = new ModelNode("left arm", arm);

    // similar to the left arm
    NameNode rightarm = new NameNode("right arm");
      TransformNode rightArmTranslate = new TransformNode("rightarm translate", 
                                            Mat4Transform.translate((bodyScale*0.5f),bodyScale*0.5f,0));
      rightArmRotate = new TransformNode("rightarm rotate",Mat4Transform.rotateAroundZ(-30));
      m = new Mat4(1);
      m = Mat4.multiply(m, Mat4Transform.scale(armScale,armLength,armScale));
      m = Mat4.multiply(m, Mat4Transform.translate(0,0.5f,0));
      TransformNode rightArmScaleNode = new TransformNode("rightarm scale", m);
        ModelNode rightArmShape = new ModelNode("right arm", arm);

    NameNode headNode = new NameNode("head"); 
      TransformNode headTranslate = new TransformNode("head translate",
                                        Mat4Transform.translate(0,bodyScale,0));
      headRotate = new TransformNode("head rotate",new Mat4(1));
      m = new Mat4(1);
      m = Mat4.multiply(m, Mat4Transform.scale(headScale,headScale,headScale));
      m = Mat4.multiply(m, Mat4Transform.translate(0,0.5f,0));
      TransformNode headTransform = new TransformNode("head transform", m);
        ModelNode headShape = new ModelNode("head", head);
    
    NameNode lefteye = new NameNode("left eye");
      TransformNode leftEyeTranslate = new TransformNode("righteye translate",
                                           Mat4Transform.translate(-(headScale*0.2f),headScale*0.5f,headScale*0.45f));      TransformNode leftEyeScaleNode = new TransformNode("lefteye scale", Mat4Transform.scale(eyeLength,eyeScale,eyeScale));
      TransformNode leftEyeShapeNode = new TransformNode("lefteye scale", Mat4Transform.scale(eyeLength,eyeScale,eyeScale));    
        ModelNode leftEyeShape = new ModelNode("left eye", eye);

    NameNode righteye = new NameNode("right eye");
      TransformNode rightEyeTranslate = new TransformNode("righteye translate",
                                           Mat4Transform.translate(headScale*0.2f,headScale*0.5f,headScale*0.45f));
      TransformNode rightEyeScaleNode = new TransformNode("righteye scale", Mat4Transform.scale(eyeLength,eyeScale,eyeScale));
        ModelNode rightEyeShape = new ModelNode("right eye", eye);
        
    NameNode leftear = new NameNode("left ear");
      TransformNode leftEarTranslate = new TransformNode("leftear translate",
                                           Mat4Transform.translate(headScale*0.5f,headScale*0.5f,0.0f));
      m = new Mat4(1);
      m = Mat4.multiply(m, Mat4Transform.scale(earScale,earLength,earWidth));
      m = Mat4.multiply(m, Mat4Transform.translate(0,0.5f,0));
      TransformNode leftEarScaleNode = new TransformNode("leftear scale", m);
        ModelNode leftEarShape = new ModelNode("left ear", ear);

    NameNode rightear = new NameNode("right ear");
      TransformNode rightEarTranslate = new TransformNode("rightear translate",
                                           Mat4Transform.translate(-headScale*0.5f,headScale*0.5f,0.0f));
      m = new Mat4(1);
      m = Mat4.multiply(m, Mat4Transform.scale(earScale,earLength,earWidth));
      m = Mat4.multiply(m, Mat4Transform.translate(0,0.5f,0));
      TransformNode rightEarScaleNode = new TransformNode("rightear scale", m);
        ModelNode rightEarShape = new ModelNode("right ear", ear);
    
    NameNode antennaNode = new NameNode("antenna");
      TransformNode antennaTranslate = new TransformNode("antenna translate",
                                           Mat4Transform.translate(0.0f,headScale,0.0f));
      m = new Mat4(1);
      m = Mat4.multiply(m, Mat4Transform.scale(antennaScale,antennaLength,antennaScale));
      m = Mat4.multiply(m, Mat4Transform.translate(0,0.5f,0));
      TransformNode antennaScaleNode = new TransformNode("antenna scale", m);
        ModelNode antennaShape = new ModelNode("antenna", antenna);

    NameNode upperantenna = new NameNode("upper antenna");
      TransformNode upperAntennaTranslate = new TransformNode("antenna translate",
                                           Mat4Transform.translate(0.0f,antennaLength,0.0f));
      m = new Mat4(1);
      m = Mat4.multiply(m, Mat4Transform.scale(upperAntennaScale,upperAntennaScale,upperAntennaScale));
      m = Mat4.multiply(m, Mat4Transform.translate(0,0.5f,0));
      TransformNode upperAntennaScaleNode = new TransformNode("upper antenna scale", m);
        ModelNode upperAntennaShape = new ModelNode("upper antenna", antenna);
    //Once all the pieces are created, then the whole alien can be created.
    alienRoot.addChild(alienMoveTranslate);
      alienMoveTranslate.addChild(bodyRotate);
        bodyRotate.addChild(bodyNode);
        bodyNode.addChild(bodyTransform);
        bodyTransform.addChild(bodyShape);
        bodyRotate.addChild(leftArmTranslate);
          leftArmTranslate.addChild(leftarm);
          leftarm.addChild(leftArmRotate);
          leftArmRotate.addChild(leftArmScaleNode);
          leftArmScaleNode.addChild(leftArmShape);
        bodyRotate.addChild(rightArmTranslate);
          rightArmTranslate.addChild(rightarm);
          rightarm.addChild(rightArmRotate);
          rightArmRotate.addChild(rightArmScaleNode);
          rightArmScaleNode.addChild(rightArmShape);
        bodyRotate.addChild(headTranslate);
          headTranslate.addChild(headNode);
          headNode.addChild(headRotate);
          headRotate.addChild(headTransform);
          headTransform.addChild(headShape);
          headRotate.addChild(leftEyeTranslate);
            leftEyeTranslate.addChild(lefteye);
            lefteye.addChild(leftEyeScaleNode);
            leftEyeScaleNode.addChild(leftEyeShape);
          headRotate.addChild(rightEyeTranslate);
            rightEyeTranslate.addChild(righteye);
            righteye.addChild(rightEyeScaleNode);
            rightEyeScaleNode.addChild(rightEyeShape);
          headRotate.addChild(leftEarTranslate);
            leftEarTranslate.addChild(leftear);
            leftear.addChild(leftEarScaleNode);
            leftEarScaleNode.addChild(leftEarShape);
          headRotate.addChild(rightEarTranslate);
            rightEarTranslate.addChild(rightear);
            rightear.addChild(rightEarScaleNode);
            rightEarScaleNode.addChild(rightEarShape);
          headRotate.addChild(antennaTranslate);
            antennaTranslate.addChild(antennaNode);
            antennaNode.addChild(antennaScaleNode);
            antennaScaleNode.addChild(antennaShape);
            antennaTranslate.addChild(upperAntennaTranslate);
              upperAntennaTranslate.addChild(upperantenna);
              upperantenna.addChild(upperAntennaScaleNode);
              upperAntennaScaleNode.addChild(upperAntennaShape);
    
    alienRoot.update();
  }

  private Model makeSphere(GL3 gl, Texture t1, Texture t2) {
    String name= "sphere";
    Mesh mesh = new Mesh(gl, Sphere.vertices.clone(), Sphere.indices.clone());
    Shader shader = new Shader(gl, "vs_standard.txt", "fs_standard_2t.txt");
    Material material = new Material(new Vec3(1.0f, 0.5f, 0.31f), new Vec3(1.0f, 0.5f, 0.31f), new Vec3(0.5f, 0.5f, 0.5f), 32.0f);
    Mat4 modelMatrix = new Mat4(1);
    Model sphere = new Model(name, mesh, modelMatrix, shader, material, lights, camera, t1, t2);
    return sphere;
  } 

  public void render(GL3 gl) {
    alienRoot.draw(gl);
  }

  public void setXPosition(float xPos) {
    this.xPosition = xPos;
    updateMove();
  }
 
  private void updateMove() {
    alienMoveTranslate.setTransform(Mat4Transform.translate(xPosition,0,0));
    alienMoveTranslate.update();
  }

  public void updateRock(double elapsedTime, boolean reverse) {
    float rotateXAngle = 40f*(float)Math.sin(2*elapsedTime);
    if (reverse) {
      bodyRotate.setTransform(Mat4.multiply(Mat4Transform.rotateAroundZ(rotateXAngle),
                                            Mat4Transform.rotateAroundY(180)));
    }
    else{
      bodyRotate.setTransform(Mat4Transform.rotateAroundZ(rotateXAngle));
    }
    bodyRotate.update();
  }

  public void updateRoll(double elapsedTime, boolean reverse) {
    float rotateXAngle = 70f*(float)Math.sin(4*elapsedTime);
    float rotateZAngle = 70f*(float)Math.cos(4*elapsedTime);
    if (reverse){
      headRotate.setTransform(Mat4.multiply(Mat4Transform.rotateAroundX(rotateXAngle),
                                            Mat4Transform.rotateAroundZ(rotateZAngle)));
    }
    else{
      headRotate.setTransform(Mat4.multiply(Mat4Transform.rotateAroundX(rotateZAngle),
                                            Mat4Transform.rotateAroundZ(rotateXAngle)));

    }
  }

  public void dispose(GL3 gl) {
    body.dispose(gl);
    arm.dispose(gl);
    head.dispose(gl);
    eye.dispose(gl);
    ear.dispose(gl);
    antenna.dispose(gl);
  }
}