package com.story;

import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.*;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.*;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;
import javafx.scene.PerspectiveCamera;
import javafx.scene.Group;
import javafx.scene.SubScene;
import javafx.scene.SceneAntialiasing;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

public final class MainAnimator {
    private static final int WIDTH=1280, HEIGHT=720, FPS=30, FRAME_COUNT=300;
    private static final Color SPACE=Color.rgb(3,5,17);
    private final Group world=new Group(), clockHands=new Group(), crystalRings=new Group(), starField=new Group(), portal=new Group();
    private final PerspectiveCamera camera=new PerspectiveCamera(true);
    private final SubScene viewport;
    private final Sphere clock=new Sphere(92,48);
    private final Random random=new Random(17);

    private MainAnimator() {
        buildWorld();
        viewport=new SubScene(world,WIDTH,HEIGHT,true,SceneAntialiasing.BALANCED);
        viewport.setFill(SPACE); viewport.setCamera(camera);
        camera.setNearClip(.1); camera.setFarClip(5000); camera.setFieldOfView(38);
        camera.getTransforms().add(new Translate(0,0,-1050));
    }
    private static PhongMaterial mat(Color c) {
        PhongMaterial m=new PhongMaterial(c); m.setSpecularColor(c.brighter()); m.setSpecularPower(48); return m;
    }
    private void buildWorld() {
        AmbientLight ambient=new AmbientLight(Color.color(.35,.36,.48));
        PointLight gold=new PointLight(Color.web("#ffcf70")); gold.setTranslateX(-180); gold.setTranslateY(-120); gold.setTranslateZ(-180);
        PointLight blue=new PointLight(Color.web("#397dff")); blue.setTranslateX(260); blue.setTranslateY(130); blue.setTranslateZ(-80);
        world.getChildren().addAll(ambient,gold,blue);
        for(int i=0;i<240;i++){
            Sphere star=new Sphere(1.2+random.nextDouble()*2.4,6); star.setMaterial(mat(Color.color(.55+random.nextDouble()*.4,.62+random.nextDouble()*.35,.8+random.nextDouble()*.2)));
            star.setTranslateX((random.nextDouble()-.5)*2400); star.setTranslateY((random.nextDouble()-.5)*1400); star.setTranslateZ(250+random.nextDouble()*1500); starField.getChildren().add(star);
        }
        clock.setMaterial(mat(Color.web("#c98a27")));
        Sphere face=new Sphere(76,40); face.setMaterial(mat(Color.web("#17121a"))); face.setTranslateZ(-18);
        Torus rim=new Torus(88,8,Color.web("#ffd36c")); rim.setTranslateZ(-24);
        Box hour=new Box(7,49,5); hour.setMaterial(mat(Color.web("#fff0c2"))); hour.setTranslateY(-22); hour.setTranslateZ(-94); hour.getTransforms().add(new Rotate(35,Rotate.Z_AXIS));
        Box minute=new Box(5,67,4); minute.setMaterial(mat(Color.web("#ffcf68")); minute.setTranslateY(-31); minute.setTranslateZ(-96); minute.getTransforms().add(new Rotate(-42,Rotate.Z_AXIS));
        Sphere pin=new Sphere(8); pin.setMaterial(mat(Color.WHITE)); pin.setTranslateZ(-100);
        clockHands.getChildren().addAll(face,rim,hour,minute,pin);
        for(int i=0;i<4;i++){ Torus ring=new Torus(170+i*30,3.5,Color.color(.28,.72,1,.8-i*.12)); ring.getTransforms().addAll(new Rotate(30+i*37,Rotate.X_AXIS),new Rotate(i*23,Rotate.Y_AXIS)); crystalRings.getChildren().add(ring); }
        for(int i=0;i<34;i++){ Sphere shard=new Sphere(5+random.nextDouble()*9,8); shard.setMaterial(mat(Color.web(i%2==0?"#a5e8ff":"#c5b5ff"))); double a=i*Math.PI*2/34; shard.setTranslateX(Math.cos(a)*(205+random.nextDouble()*30)); shard.setTranslateY(Math.sin(a)*(205+random.nextDouble()*30)); shard.setTranslateZ((random.nextDouble()-.5)*70); crystalRings.getChildren().add(shard); }
        crystalRings.setVisible(false);
        Sphere glow=new Sphere(125,48); glow.setMaterial(mat(Color.web("#d7f7ff"))); glow.setScaleX(.12);
        Torus outer=new Torus(165,9,Color.web("#8cecff")), inner=new Torus(138,4,Color.web("#fff1b8"));
        outer.getTransforms().add(new Rotate(90,Rotate.Y_AXIS)); inner.getTransforms().add(new Rotate(90,Rotate.Y_AXIS));
        portal.getChildren().addAll(glow,outer,inner); portal.setTranslateZ(-350); portal.setVisible(false);
        world.getChildren().addAll(starField,crystalRings,clock,clockHands,portal);
    }
    private void renderFrame(Path file,int frame)throws IOException{
        double t=frame/(double)FPS;
        if(t<3){
            crystalRings.setVisible(false); portal.setVisible(false); clock.setVisible(true); clockHands.setVisible(true);
            double pulse=1+.012*Math.sin(t*5); clock.setScaleX(pulse); clock.setScaleY(pulse); clockHands.setRotate(-t*3); camera.setTranslateZ(-1050+Math.min(t,2.5)*22);
        }else if(t<7){
            clock.setVisible(true); clockHands.setVisible(true); crystalRings.setVisible(true); portal.setVisible(false);
            double s=t-3; crystalRings.setRotationAxis(Rotate.Y_AXIS); crystalRings.setRotate(s*82); crystalRings.setScaleX(1+s*.09); crystalRings.setScaleY(1+s*.09);
            starField.setTranslateZ(-s*95); camera.setTranslateZ(-1100+s*38); clockHands.setRotate(-9-s*62);
        }else{
            clock.setVisible(false); clockHands.setVisible(false); crystalRings.setVisible(true); portal.setVisible(true);
            double s=t-7; crystalRings.setScaleX(Math.max(.05,1.36-s*.55)); crystalRings.setScaleY(Math.max(.05,1.36-s*.55)); crystalRings.setOpacity(Math.max(0,1-s*1.7));
            portal.setScaleX(.35+s*.62); portal.setScaleY(.35+s*.62); portal.setScaleZ(.35+s*.62); portal.setRotate(s*28);
            camera.setTranslateZ(-1250+s*480); starField.setTranslateZ(-380-s*180);
        }
        WritableImage image=new WritableImage(WIDTH,HEIGHT); viewport.snapshot(null,image); ImageIO.write(SwingFXUtils.fromFXImage(image,null),"png",file.toFile());
    }
    private static void fx(Callable<Void> action)throws Exception{ FutureTask<Void> task=new FutureTask<>(action); Platform.runLater(task); task.get(); }
    private static void command(List<String> args,Path cwd)throws Exception{
        System.out.println("$ "+String.join(" ",args)); Process p=new ProcessBuilder(args).directory(cwd.toFile()).redirectErrorStream(true).start();
        try(Scanner sc=new Scanner(p.getInputStream())){while(sc.hasNextLine())System.out.println(sc.nextLine());}
        int code=p.waitFor(); if(code!=0)throw new IllegalStateException("Process exited "+code+": "+args.get(0));
    }
    private static String filterPath(Path p){return p.toAbsolutePath().toString().replace("\\","/").replace(":","\\:").replace("'","\\'");}
    private static Map<String,String> args(String[] a){Map<String,String> m=new HashMap<>();for(int i=0;i<a.length;i++){if(!a[i].startsWith("--")||i+1>=a.length)throw new IllegalArgumentException("Use --option value pairs.");m.put(a[i].substring(2),a[++i]);}return m;}
    public static void main(String[] argv)throws Exception{
        Map<String,String> a=args(argv); String audioValue=a.get("audio"), modelValue=a.getOrDefault("model",System.getenv("WHISPER_MODEL"));
        String whisper=a.getOrDefault("whisper",System.getenv().getOrDefault("WHISPER_CPP","whisper-cli"));
        String ffmpeg=a.getOrDefault("ffmpeg",System.getenv().getOrDefault("FFMPEG","ffmpeg"));
        Path output=Paths.get(a.getOrDefault("output","build/story-output")).toAbsolutePath();
        if(audioValue==null||modelValue==null)throw new IllegalArgumentException("Required: --audio <narration-file> --model <whisper.cpp-model.bin>. Optional: --whisper <executable> --ffmpeg <executable> --output <directory>.");
        Path audio=Paths.get(audioValue).toAbsolutePath(), model=Paths.get(modelValue).toAbsolutePath();
        if(!Files.isRegularFile(audio)||!Files.isRegularFile(model))throw new IllegalArgumentException("Audio and model paths must both exist.");
        Path frames=output.resolve("frames"), srt=output.resolve("story.srt"), video=output.resolve("final_story.mp4"); Files.createDirectories(frames);
        CountDownLatch ready=new CountDownLatch(1); Platform.startup(ready::countDown); if(!ready.await(30,TimeUnit.SECONDS))throw new IllegalStateException("JavaFX startup timed out.");
        MainAnimator animator=new MainAnimator();
        fx(()->{ javafx.scene.Scene scene=new javafx.scene.Scene(new javafx.scene.layout.StackPane(animator.viewport),WIDTH,HEIGHT,true); javafx.stage.Stage stage=new javafx.stage.Stage(); stage.setScene(scene); stage.show(); scene.getRoot().applyCss(); scene.getRoot().layout(); stage.hide(); return null; });
        for(int frame=0;frame<FRAME_COUNT;frame++){final int n=frame;fx(()->{animator.renderFrame(frames.resolve(String.format(Locale.ROOT,"frame_%05d.png",n)),n);return null;});if(frame%30==0)System.out.println("Rendered "+(frame+1)+"/"+FRAME_COUNT+" frames");}
        Platform.exit();
        String whisperBase=output.resolve("whisper-transcript").toString();
        command(List.of(whisper,"-m",model.toString(),"-f",audio.toString(),"-l","auto","-osrt","-of",whisperBase),output);
        Path whisperSrt=Paths.get(whisperBase+".srt"); if(!Files.isRegularFile(whisperSrt))throw new IllegalStateException("whisper.cpp did not create "+whisperSrt);
        Files.copy(whisperSrt,srt,StandardCopyOption.REPLACE_EXISTING);
        command(List.of(ffmpeg,"-y","-framerate",Integer.toString(FPS),"-i",frames.resolve("frame_%05d.png").toString(),"-i",audio.toString(),
                "-vf","subtitles='"+filterPath(srt)+"'","-c:v","libx264","-preset","medium","-crf","18","-pix_fmt","yuv420p",
                "-c:a","aac","-b:a","192k","-shortest","-movflags","+faststart",video.toString()),output);
        System.out.println("Created "+video);
    }
}
